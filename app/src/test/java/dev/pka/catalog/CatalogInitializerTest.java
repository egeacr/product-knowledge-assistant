package dev.pka.catalog;

import dev.pka.config.PkaProperties;
import dev.pka.product.InMemoryProductRepository;
import dev.pka.product.ProductRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.core.io.DefaultResourceLoader;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** T3.2: the catalog location comes from configuration. Ready-made test: make it green. Plain unit test, no Spring. */
class CatalogInitializerTest {

    private final ProductRepository repository = new InMemoryProductRepository();

    private CatalogInitializer initializer(String location) {
        PkaProperties properties = new PkaProperties(new PkaProperties.Catalog(location));
        return new CatalogInitializer(new CsvProductLoader(), repository, properties, new DefaultResourceLoader());
    }

    @Test
    @DisplayName("loads the catalog from the configured location")
    void loadsFromConfiguredLocation() {
        initializer("classpath:catalog/test-products.csv").run(null);

        assertThat(repository.count()).isEqualTo(2);
        assertThat(repository.findById("T001")).isPresent();
    }

    @Test
    @DisplayName("missing file → CatalogLoadException that names the location")
    void missingFileFailsWithLocationInMessage() {
        assertThatThrownBy(() -> initializer("classpath:catalog/nope.csv").run(null))
                .isInstanceOf(CatalogLoadException.class)
                .hasMessageContaining("classpath:catalog/nope.csv");
    }
}
