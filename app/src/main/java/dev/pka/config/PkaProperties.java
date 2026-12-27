package dev.pka.config;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

/**
 * Our own settings from application.yml, bound to a record (week 3, T3.2).
 *
 * <pre>
 * pka:
 *   catalog:
 *     location: classpath:catalog/products.csv
 * </pre>
 *
 * Spring reads the {@code pka.*} keys and calls this record's constructor with them.
 * Nested keys become nested records: {@code pka.catalog.location} → {@code catalog().location()}.
 *
 * <p>TODO (T3.2): make a missing or blank location fail at startup, not later at runtime.
 * <ul>
 *   <li>add {@code @Validated} to this record,</li>
 *   <li>add {@code @NotNull @Valid} to the {@code catalog} component,</li>
 *   <li>add {@code @NotBlank} to {@code location}.</li>
 * </ul>
 * Test: {@code PkaPropertiesTest}.
 */
@ConfigurationProperties("pka")
@Validated
public record PkaProperties(@NotNull @Valid Catalog catalog) {

    public record Catalog(
            @NotBlank
            String location) {
    }
}
