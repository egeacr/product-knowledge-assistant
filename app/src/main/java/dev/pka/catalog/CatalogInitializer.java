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
