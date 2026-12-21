package dev.pka.assistant;

import dev.pka.product.Product;
import dev.pka.product.ProductService;
import org.springframework.stereotype.Service;

import java.util.stream.Collectors;

@Service
public class AskService {
    private final ProductService productService;
    private final ProductAdvisor productAdvisor;

    public AskService(ProductService productService, ProductAdvisor productAdvisor) {
        this.productService = productService;
        this.productAdvisor = productAdvisor;
    }

    public String ask(String question) {
        String catalog = productService.findAll().stream()
                .map(AskService::toLine)
                .collect(Collectors.joining("\n"));
        return productAdvisor.ask(catalog, question);
    }

    private static String toLine(Product p) {
        return "%s | %s | %s | %s TL | %s".formatted(
                p.getId(),
                p.getName(),
                p.getCategory(),
                p.getPrice(),
                p.isInStock() ? "in stock" : "out of stock");
    }
}
