package dev.pka.assistant;

import dev.pka.product.Product;
import dev.pka.product.ProductService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class AskService {
    private final ProductService productService;
    private final ProductAdvisor productAdvisor;

    public AskService(ProductService productService, ProductAdvisor productAdvisor) {
        this.productService = productService;
        this.productAdvisor = productAdvisor;
    }

    private String catalogText() {
        String catalog = productService.findAll().stream()
                .map(AskService::toLine)
                .collect(Collectors.joining("\n"));
        return catalog;
    }

    public String ask(String question) {
        return productAdvisor.ask(catalogText(), question);
    }

    private static String toLine(Product p) {
        return "%s | %s | %s | %s TL | %s".formatted(
                p.getId(),
                p.getName(),
                p.getCategory(),
                p.getPrice(),
                p.isInStock() ? "in stock" : "out of stock");
    }

    /**
     * Product recommendations as data, not text (week 3, T3.4).
     *
     * <p>LLM output is untrusted input. Treat it like a request body from a stranger:
     * <ol>
     *   <li>Send the same catalog text and the question to {@code productAdvisor.recommend(...)}.</li>
     *   <li>A {@code null} result or {@code null} items → empty list.</li>
     *   <li>Drop every item whose {@code productId} is not in the catalog (hallucination guard).</li>
     *   <li>Replace {@code productName} and {@code price} with the catalog's values. The catalog is the
     *       source of truth, the model only chooses and explains.</li>
     *   <li>Keep the model's order, return at most 3 items.</li>
     * </ol>
     * Test: {@code AskServiceTest}.
     */
    public List<Recommendation> recommend(String question) {
        Recommendations answer = productAdvisor.recommend(catalogText(), question);
        if(answer == null || answer.items() == null) {
            return List.of();
        }
        Map<String, Product> byId = productService.findAll().stream()
                .collect(Collectors.toMap(Product::getId, p -> p));

        return answer.items().stream()
                .filter(item -> byId.containsKey(item.productId()))
                .map(item -> toRecommendation(item, byId.get(item.productId())))
                .limit(3)
                .toList();
    }

    private static Recommendation toRecommendation(Recommendation item, Product product) {
        return new Recommendation(
                product.getId(),
                product.getName(),
                product.getPrice(),
                item.reason());
    }
}
