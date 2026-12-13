package dev.pka.catalog;

import dev.pka.product.Product;
import dev.pka.product.ProductRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.io.InputStream;
import java.util.List;

/**
 * TODO (T1.5): Loads the catalog into the repository when the application starts.
 *
 * <p>Read docs/lessons/01-from-new-to-spring-di.md first. Then:
 * <ol>
 *   <li>Mark {@code InMemoryProductRepository}, {@code ProductService} and {@code CsvProductLoader}
 *       so that Spring creates them (which annotation fits each one?).</li>
 *   <li>Mark this class too, and ask for {@code CsvProductLoader} and {@code ProductRepository}
 *       in its constructor. Do NOT write {@code new} for them.</li>
 *   <li>In {@code run}: open {@code /catalog/products.csv} from the classpath
 *       ({@code getClass().getResourceAsStream(...)}), load it, save it to the repository.</li>
 *   <li>Log "Loaded 16 products into the catalog" with an SLF4J logger
 *       ({@code LoggerFactory.getLogger(CatalogInitializer.class)}), not System.out.</li>
 * </ol>
 *
 * <p>Why ApplicationRunner? Spring calls {@code run} once, after all beans are created and wired.
 */
@Component
public class CatalogInitializer implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(CatalogInitializer.class);
    private static final String CATALOG_PATH = "/catalog/products.csv";

    private final CsvProductLoader loader;
    private final ProductRepository repository;

    public CatalogInitializer(CsvProductLoader loader, ProductRepository repository) {
        this.loader = loader;
        this.repository = repository;
    }

    @Override
    public void run(ApplicationArguments args) {
        InputStream input = getClass().getResourceAsStream(CATALOG_PATH);
        if(input == null) {
            throw new CatalogLoadException("Catalog not found: " + CATALOG_PATH);
        }
        List<Product> products = loader.load(input);
        repository.saveAll(products);
        log.info("Loaded {} products into the catalog", repository.count());
    }
}
