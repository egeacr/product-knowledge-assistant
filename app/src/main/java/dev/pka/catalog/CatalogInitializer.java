package dev.pka.catalog;

import dev.pka.config.PkaProperties;
import dev.pka.product.Product;
import dev.pka.product.ProductRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;


@Component
public class CatalogInitializer implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(CatalogInitializer.class);

    private final CsvProductLoader loader;
    private final ProductRepository repository;
    private final PkaProperties properties;
    private final ResourceLoader resourceLoader;

    public CatalogInitializer(CsvProductLoader loader, ProductRepository repository,
                              PkaProperties properties, ResourceLoader resourceLoader) {
        this.loader = loader;
        this.repository = repository;
        this.properties = properties;
        this.resourceLoader = resourceLoader;
    }

    /**
     * TODO (T3.2): stop using the hard-coded CATALOG_PATH. Read the location from
     * {@code properties.catalog().location()} (e.g. {@code classpath:catalog/products.csv}) and open it with
     * {@code resourceLoader.getResource(location)}.
     * <ul>
     *   <li>{@code resource.exists()} is false → {@code CatalogLoadException} whose message contains the location.</li>
     *   <li>{@code resource.getInputStream()} throws the checked {@code IOException} → wrap it in
     *       {@code CatalogLoadException} with the cause (same rule as week 1).</li>
     *   <li>Use try-with-resources so the stream is always closed.</li>
     * </ul>
     * Then delete {@code CATALOG_PATH}. Test: {@code CatalogInitializerTest}.
     */
    @Override
    public void run(ApplicationArguments args) {
        String location = properties.catalog().location();
        Resource resource = resourceLoader.getResource(location);

        if (!resource.exists()) {
            throw new CatalogLoadException("Catalog not found: " + location);

        }

        try (InputStream input = resource.getInputStream()) {
            List<Product> products = loader.load(input);
            repository.saveAll(products);
            log.info("Loaded {} products into the catalog", repository.count());

        } catch (IOException e) {
            throw new CatalogLoadException("Cannot read catalog: " + location, e);
        }
    }
}
