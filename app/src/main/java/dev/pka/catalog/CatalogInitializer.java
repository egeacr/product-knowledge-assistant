package dev.pka.catalog;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;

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
public class CatalogInitializer implements ApplicationRunner {

    @Override
    public void run(ApplicationArguments args) {
        throw new UnsupportedOperationException("TODO: T1.5");
    }
}
