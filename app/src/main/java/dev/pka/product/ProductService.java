package dev.pka.product;

import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;


@Service
public class ProductService {

    private final ProductRepository repository;

    public ProductService(ProductRepository repository) {
        this.repository = Objects.requireNonNull(repository);
    }

    /**
     * All products, in insertion order.
     */
    public List<Product> findAll() {
        return repository.findAll();
    }

    /**
     * The product, or {@link ProductNotFoundException}.
     */
    public Product getById(String id) {
        return repository.findById(id).orElseThrow(() -> new ProductNotFoundException(id));
    }

    /**
     * Products whose name contains the query, case-insensitive. Null or blank query → all products.
     */
    public List<Product> searchByName(String query) {
        if (query == null || query.isBlank()) {
            return findAll();
        }
        String lowerQuery = query.toLowerCase();
        return repository.findAll().stream()
                .filter(product -> product.getName().toLowerCase().contains(lowerQuery))
                .toList();

    }

    public List<Product> findByCategory(Category category) {

        return repository.findAll().stream()
                .filter(product -> product.getCategory() == category)
                .toList();


    }

    /**
     * The cheapest product of the category that is in stock, or empty.
     */
    public Optional<Product> cheapestInStock(Category category) {

        return findByCategory(category).stream()
                .filter(Product::isInStock)
                .min(Comparator.comparing(Product::getPrice));

    }
}
