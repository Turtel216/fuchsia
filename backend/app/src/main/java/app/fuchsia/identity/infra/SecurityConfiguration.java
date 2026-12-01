package app.fuchsia.identity.infra;

import app.fuchsia.identity.domain.PasswordAuthenticator;
import java.time.Clock;
import java.util.List;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.security.autoconfigure.actuate.web.servlet.EndpointRequest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationEventPublisher;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.annotation.web.configurers.AuthorizeHttpRequestsConfigurer;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.security.web.authentication.logout.CompositeLogoutHandler;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.security.web.authentication.session.ChangeSessionIdAuthenticationStrategy;
import org.springframework.security.web.authentication.session.CompositeSessionAuthenticationStrategy;
import org.springframework.security.web.context.DelegatingSecurityContextRepository;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.RequestAttributeSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextHolderFilter;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.security.web.csrf.CsrfAuthenticationStrategy;
import org.springframework.security.web.csrf.CsrfFilter;
import org.springframework.security.web.csrf.CsrfLogoutHandler;
import org.springframework.security.web.csrf.CsrfTokenRepository;
import org.springframework.web.servlet.HandlerExceptionResolver;

/**
 * Every request is authenticated unless it is listed here as public. Browsers authenticate with the server-side session
 * cookie; unsafe methods additionally need the CSRF token from the {@code XSRF-TOKEN} cookie echoed in the
 * {@code X-XSRF-TOKEN} header.
 */
@Configuration(proxyBeanMethods = false)
@EnableWebSecurity
@EnableConfigurationProperties(SessionProperties.class)
class SecurityConfiguration {

    @Bean
    SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            CsrfTokenRepository csrfTokenRepository,
            SecurityContextRepository securityContextRepository,
            @Qualifier("handlerExceptionResolver") HandlerExceptionResolver exceptionResolver,
            SessionProperties sessions,
            Clock clock) {
        // Security failures are rendered by the same exception handling as every other error, as problem details.
        AuthenticationEntryPoint unauthenticated = (request, response, exception) ->
                exceptionResolver.resolveException(request, response, null, exception);
        AccessDeniedHandler denied = (request, response, exception) ->
                exceptionResolver.resolveException(request, response, null, exception);

        return http.authorizeHttpRequests(SecurityConfiguration::authorize)
                .csrf(csrf -> csrf.spa().csrfTokenRepository(csrfTokenRepository))
                .addFilterAfter(new CsrfCookieFilter(), CsrfFilter.class)
                .addFilterBefore(
                        new AbsoluteSessionTimeoutFilter(sessions.absoluteTimeout(), clock),
                        SecurityContextHolderFilter.class)
                .securityContext(context -> context.securityContextRepository(securityContextRepository))
                .exceptionHandling(handling ->
                        handling.authenticationEntryPoint(unauthenticated).accessDeniedHandler(denied))
                // A single-page app navigates by itself; there is no page to return to after signing in.
                .requestCache(AbstractHttpConfigurer::disable)
                .formLogin(AbstractHttpConfigurer::disable)
                .httpBasic(AbstractHttpConfigurer::disable)
                .logout(AbstractHttpConfigurer::disable)
                .build();
    }

    /** Public endpoints are listed one by one; everything else needs a signed-in user. */
    private static void authorize(
            AuthorizeHttpRequestsConfigurer<HttpSecurity>.AuthorizationManagerRequestMatcherRegistry requests) {
        requests.requestMatchers(EndpointRequest.to("health", "info")).permitAll();
        requests.requestMatchers(HttpMethod.GET, "/api/v1/setup/status").permitAll();
        requests.requestMatchers(HttpMethod.POST, "/api/v1/setup", "/api/v1/auth/login")
                .permitAll();
        // The API description is reachable only from inside the host: the proxy forwards /api alone.
        requests.requestMatchers("/v3/api-docs", "/v3/api-docs.yaml", "/v3/api-docs/**")
                .permitAll();
        // Error dispatches render the status of a request that was already authorized.
        requests.requestMatchers("/error").permitAll();
        requests.anyRequest().authenticated();
    }

    @Bean
    CsrfTokenRepository csrfTokenRepository() {
        var repository = CookieCsrfTokenRepository.withHttpOnlyFalse();
        repository.setCookieCustomizer(cookie -> cookie.secure(true).sameSite("Strict"));
        return repository;
    }

    @Bean
    SecurityContextRepository securityContextRepository() {
        return new DelegatingSecurityContextRepository(
                new RequestAttributeSecurityContextRepository(), new HttpSessionSecurityContextRepository());
    }

    @Bean
    AuthenticationManager authenticationManager(
            PasswordAuthenticator authenticator, AuthenticationEventPublisher eventPublisher) {
        var manager = new ProviderManager(new PasswordAuthenticationProvider(authenticator));
        manager.setAuthenticationEventPublisher(eventPublisher);
        return manager;
    }

    @Bean
    BrowserSessions browserSessions(
            CsrfTokenRepository csrfTokenRepository, SecurityContextRepository securityContextRepository) {
        var onSignIn = new CompositeSessionAuthenticationStrategy(List.of(
                new ChangeSessionIdAuthenticationStrategy(), new CsrfAuthenticationStrategy(csrfTokenRepository)));
        var clearContext = new SecurityContextLogoutHandler();
        clearContext.setSecurityContextRepository(securityContextRepository);
        var onSignOut = new CompositeLogoutHandler(new CsrfLogoutHandler(csrfTokenRepository), clearContext);
        return new BrowserSessions(onSignIn, securityContextRepository, onSignOut);
    }
}
