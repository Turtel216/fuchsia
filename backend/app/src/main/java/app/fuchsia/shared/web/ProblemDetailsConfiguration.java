package app.fuchsia.shared.web;

import java.net.URI;
import java.util.List;
import org.jspecify.annotations.Nullable;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpRequest;
import org.springframework.http.ProblemDetail;
import org.springframework.web.ErrorResponse;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration(proxyBeanMethods = false)
class ProblemDetailsConfiguration implements WebMvcConfigurer {

    @Override
    public void addErrorResponseInterceptors(List<ErrorResponse.Interceptor> interceptors) {
        interceptors.add(new RequestPathAsInstance());
    }

    /** Names the failed request in every problem, so a user's report can be matched to the request that failed. */
    private static final class RequestPathAsInstance implements ErrorResponse.Interceptor {

        @Override
        public void handleError(ProblemDetail detail, @Nullable ErrorResponse errorResponse) {
            // Only the variant that knows the request can fill in the instance.
        }

        @Override
        public void handleError(ProblemDetail detail, @Nullable ErrorResponse errorResponse, HttpRequest request) {
            if (detail.getInstance() == null) {
                detail.setInstance(URI.create(request.getURI().getRawPath()));
            }
        }
    }
}
