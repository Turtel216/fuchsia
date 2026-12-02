package app.fuchsia.shared.persistence;

import java.util.List;
import java.util.Objects;
import org.postgresql.util.PGobject;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.convert.converter.Converter;
import org.springframework.data.convert.ReadingConverter;
import org.springframework.data.jdbc.core.convert.JdbcCustomConversions;
import org.springframework.data.jdbc.core.dialect.JdbcDialect;

@Configuration(proxyBeanMethods = false)
class JdbcConversionsConfiguration {

    @Bean
    JdbcCustomConversions jdbcCustomConversions(JdbcDialect dialect) {
        return JdbcCustomConversions.of(dialect, List.of(PgObjectToString.INSTANCE));
    }

    /**
     * The PostgreSQL driver returns values of extension types, such as {@code citext}, as {@link PGobject}. Their text
     * form is exactly what a {@code String} property wants.
     */
    @ReadingConverter
    enum PgObjectToString implements Converter<PGobject, String> {
        INSTANCE;

        @Override
        public String convert(PGobject source) {
            // SQL NULL never reaches a converter, so a PGobject always carries a value.
            return Objects.requireNonNull(source.getValue(), "PGobject without a value");
        }
    }
}
