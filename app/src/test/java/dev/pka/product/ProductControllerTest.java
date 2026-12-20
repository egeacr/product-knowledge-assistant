package dev.pka.product;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static dev.pka.product.Category.SPORTS;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ProductController.class)
class ProductControllerTest {

    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    ProductService productService;

    private static Product product(String id, String name, Category category) {
        return new Product(id, name, category, new BigDecimal("100.00"), 5, 4.5, "secret description");
    }

    @Test
    void getByIdReturnsProduct() throws Exception {
        when(productService.getById("P001")).thenReturn(product("P001", "Tent", SPORTS));


        mockMvc.perform(get("/products/P001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Tent"))
                .andExpect(jsonPath("$.inStock").value(true))
                .andExpect(jsonPath("$.description").doesNotExist());
    }

    @Test
    void getByIdReturns404WhenMissing() throws Exception {

        when(productService.getById("P999")).thenThrow(new ProductNotFoundException("P999"));

        mockMvc.perform(get("/products/P999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void findAllFiltersByCategory() throws Exception {
        when(productService.findByCategory(SPORTS)).thenReturn(List.of(
                product("P001", "Tent", SPORTS),
                product("P001", "Tent", SPORTS)));


        mockMvc.perform(get("/products").param("category","SPORTS"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("[1].category").value("SPORTS"));
    }

    @Test
    void findAllSearchesByName() throws Exception {
        when(productService.searchByName("bag")).thenReturn(List.of(
                product("P001", "bag", SPORTS)));

        mockMvc.perform(get("/products").param("q","bag"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("[0].name").value("bag"));
        // TODO: sen yaz: searchByName("bag") → 1 ürün
        // TODO: sen yaz: GET /products?q=bag → 200, ilk ürünün adı doğru. İpucu: "$[0].name"
    }
}