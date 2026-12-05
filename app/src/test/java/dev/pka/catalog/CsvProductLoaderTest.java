package dev.pka.catalog;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import dev.pka.product.Category;
import dev.pka.product.Product;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class CsvProductLoaderTest {

    private final CsvProductLoader loader = new CsvProductLoader();

    /** Text block (Java 15+): a multi-line string. You will use these for LLM prompts later. */
    private static InputStream csv(String content) {
        return new ByteArrayInputStream(content.getBytes(StandardCharsets.UTF_8));
    }

    @Test
    @DisplayName("parses every column, skips header and blank lines")
    void loadsValidCsv() {
        List<Product> products = loader.load(csv("""
                id;name;category;price;stock;rating;description
                P1;Laptop Bag;ACCESSORIES;450.00;25;4.0;Water-repellent bag.

                P2;Yoga Mat;sports;350.00;0;4.1;Non-slip mat.
                """));

        assertThat(products).hasSize(2);
        Product bag = products.get(0);
        assertThat(bag.getId()).isEqualTo("P1");
        assertThat(bag.getName()).isEqualTo("Laptop Bag");
        assertThat(bag.getCategory()).isEqualTo(Category.ACCESSORIES);
        assertThat(bag.getPrice()).isEqualByComparingTo("450.00");
        assertThat(bag.getStock()).isEqualTo(25);
        assertThat(bag.getRating()).isEqualTo(4.0);
        assertThat(bag.getDescription()).isEqualTo("Water-repellent bag.");
        assertThat(products.get(1).getCategory()).isEqualTo(Category.SPORTS);
    }

    @Test
    @DisplayName("loads the real catalog from the classpath")
    void loadsRealCatalog() {
        InputStream input = getClass().getResourceAsStream("/catalog/products.csv");

        List<Product> products = loader.load(input);

        assertThat(products).hasSize(16);
        assertThat(products.get(0).getId()).isEqualTo("P001");
    }

    @Test
    @DisplayName("wrong column count reports the line number")
    void wrongColumnCount() {
        assertThatThrownBy(() -> loader.load(csv("""
                id;name;category;price;stock;rating;description
                P1;Laptop Bag;ACCESSORIES;450.00;25;4.0;Bag.
                P2;Yoga Mat;SPORTS;350.00;0;4.1
                """)))
                .isInstanceOf(CatalogLoadException.class)
                .hasMessage("Line 3: expected 7 columns but got 6");
    }

    @Test
    @DisplayName("invalid number keeps the original exception as cause")
    void invalidNumber() {
        assertThatThrownBy(() -> loader.load(csv("""
                id;name;category;price;stock;rating;description
                P1;Laptop Bag;ACCESSORIES;abc;25;4.0;Bag.
                """)))
                .isInstanceOf(CatalogLoadException.class)
                .hasMessageStartingWith("Line 2:")
                .hasCauseInstanceOf(NumberFormatException.class);
    }

    @Test
    @DisplayName("unknown category keeps the original exception as cause")
    void unknownCategory() {
        assertThatThrownBy(() -> loader.load(csv("""
                id;name;category;price;stock;rating;description
                P1;Novel;BOOKS;100.00;5;4.0;A book.
                """)))
                .isInstanceOf(CatalogLoadException.class)
                .hasMessageStartingWith("Line 2:")
                .hasCauseInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("IOException is wrapped in an unchecked CatalogLoadException")
    void ioErrorIsWrapped() {
        // Anonymous class: a one-off subclass without a name. In week 2 you will see how lambdas replaced most of them.
        InputStream broken = new InputStream() {
            @Override
            public int read() throws IOException {
                throw new IOException("disk error");
            }
        };

        assertThatThrownBy(() -> loader.load(broken))
                .isInstanceOf(CatalogLoadException.class)
                .hasMessage("Could not read catalog")
                .hasCauseInstanceOf(IOException.class);
    }
}
