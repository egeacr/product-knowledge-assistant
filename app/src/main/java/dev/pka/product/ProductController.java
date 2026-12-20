package dev.pka.product;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/products")
public class ProductController {

    private final ProductService productService;
    public ProductController(ProductService productService) {
        this.productService = productService;
    }


    @GetMapping
    public List<ProductResponse> findAll(@RequestParam(required = false) String q,
                                 @RequestParam(required = false) Category category) {
        List<Product> products = category != null
                ? productService.findByCategory(category)
                : productService.searchByName(q);
        return products.stream().map(ProductResponse::from).toList();
    }

    @GetMapping("/{id}")
    public ProductResponse getById(@PathVariable String id) {
        return ProductResponse.from(productService.getById(id));
    }


}
