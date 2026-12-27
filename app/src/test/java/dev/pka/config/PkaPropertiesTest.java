package dev.pka.config;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.boot.validation.autoconfigure.ValidationAutoConfiguration;
import org.springframework.context.annotation.Configuration;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * T3.2: binding application.yml keys to a record. Ready-made test: make it green.
 * ApplicationContextRunner starts a tiny Spring context in milliseconds (no web server, no LLM).
 */
class PkaPropertiesTest {

    private final ApplicationContextRunner runner = new ApplicationContextRunner()
            .withConfiguration(AutoConfigurations.of(ValidationAutoConfiguration.class))
            .withUserConfiguration(Config.class);

    @Test
    @DisplayName("binds pka.catalog.location into the record")
    void bindsLocation() {
        runner.withPropertyValues("pka.catalog.location=classpath:catalog/products.csv")
                .run(context -> {
                    assertThat(context).hasNotFailed();
                    PkaProperties properties = context.getBean(PkaProperties.class);
                    assertThat(properties.catalog().location()).isEqualTo("classpath:catalog/products.csv");
                });
    }

    @Test
    @DisplayName("blank location → the application refuses to start (fail fast)")
    void blankLocationFailsAtStartup() {
        runner.withPropertyValues("pka.catalog.location= ")
                .run(context -> assertThat(context).hasFailed());
    }

    @Test
    @DisplayName("missing catalog section → the application refuses to start")
    void missingCatalogFailsAtStartup() {
        runner.run(context -> assertThat(context).hasFailed());
    }

    @Configuration
    @EnableConfigurationProperties(PkaProperties.class)
    static class Config {
    }
}
