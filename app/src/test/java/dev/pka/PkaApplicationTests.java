package dev.pka;

import static org.assertj.core.api.Assertions.assertThat;

import dev.pka.product.ProductRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * Starts the whole application (the real Spring context) once.
 * This is the acceptance test for T1.5: it passes when Spring creates and wires your beans
 * and the CatalogInitializer loads the catalog at startup.
 */
@SpringBootTest
class PkaApplicationTests {

    @Autowired
    private ProductRepository productRepository;

    @Test
    @DisplayName("T1.5: the catalog is loaded into the repository at startup")
    void catalogIsLoadedAtStartup() {
        assertThat(productRepository.count()).isEqualTo(16);
    }
}
