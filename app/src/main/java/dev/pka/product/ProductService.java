package dev.pka.product;

import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * TODO (T1.3): Business logic for the catalog.
 *
 * <p>The repository comes in through the constructor (constructor injection). Keep it in a
 * {@code private final} field. This week: use loops, no streams. In week 2 you will refactor to streams
 * and the tests will tell you if you broke anything.
 *
 * <p>Tests: {@code ProductServiceTest}.
 */
@Service
public class ProductService {

    private final ProductRepository repository;

    public ProductService(ProductRepository repository) {
        this.repository = Objects.requireNonNull(repository);
    }

    /** All products, in insertion order. */
    public List<Product> findAll() {
        return repository.findAll();
    }

    /** The product, or {@link ProductNotFoundException}. */
    public Product getById(String id) {
        Optional<Product> product = repository.findById(id);
        if(product.isEmpty()) {
            throw new ProductNotFoundException(id);
        }
        return product.get();
    }

    /** Products whose name contains the query, case-insensitive. Null or blank query → all products. */
    public List<Product> searchByName(String query) {
        if(query == null ||query.isBlank()) {
            return findAll();
        }
        String lowerQuery = query.toLowerCase();
        List<Product> result = new ArrayList<>();
        for (Product product: repository.findAll()){
            if(product.getName().toLowerCase().contains(lowerQuery)){
                result.add(product);
            }
        }
        return result;
    }

    public List<Product> findByCategory(Category category) {
        List<Product> result = new ArrayList<>();
        for (Product product : repository.findAll()) {
            if (product.getCategory() == category) {
                result.add(product);
            }
        }
        return result;
    }

    /** The cheapest product of the category that is in stock, or empty. */
    public Optional<Product> cheapestInStock(Category category) {
        Product cheapest = null;
        for(Product product: findByCategory(category)) {
            if(!product.isInStock()){
                continue;
            }
            if(cheapest==null ||product.getPrice().compareTo(cheapest.getPrice()) < 0){
                cheapest=product;
            }
        }
        return Optional.ofNullable(cheapest);
    }
}
