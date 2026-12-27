package dev.pka.web;

import dev.pka.product.ProductController;
import dev.pka.product.ProductNotFoundException;
import dev.pka.product.ProductService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.containsString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** T3.1: error bodies are ProblemDetail (application/problem+json). Ready-made test: make it green. */
@WebMvcTest(ProductController.class)
class ApiErrorHandlingTest {

    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    ProductService productService;

    @Test
    @DisplayName("unknown product → 404 with a ProblemDetail body")
    void notFoundHasProblemDetailBody() throws Exception {
        when(productService.getById("P999")).thenThrow(new ProductNotFoundException("P999"));

        mockMvc.perform(get("/products/P999"))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.title").value("Product not found"))
                .andExpect(jsonPath("$.detail").value("Product not found: P999"));
    }

    @Test
    @DisplayName("unexpected error → 500, internal message is NOT sent to the client")
    void unexpectedErrorHidesInternals() throws Exception {
        when(productService.searchByName(null))
                .thenThrow(new IllegalStateException("db password=secret123"));

        mockMvc.perform(get("/products"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.title").value("Internal error"))
                .andExpect(jsonPath("$.detail").value("Unexpected error"))
                .andExpect(content().string(not(containsString("secret123"))));
    }
}
