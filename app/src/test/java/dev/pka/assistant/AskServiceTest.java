package dev.pka.assistant;

import dev.pka.product.Category;
import dev.pka.product.InMemoryProductRepository;
import dev.pka.product.Product;
import dev.pka.product.ProductService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * T3.4: LLM output is untrusted input. Ready-made test: make it green.
 * The LLM (ProductAdvisor) is mocked: we test OUR code around the model, not the model.
 */
class AskServiceTest {

    private final ProductAdvisor advisor = mock(ProductAdvisor.class);
    private AskService service;

    @BeforeEach
    void setUp() {
        InMemoryProductRepository repository = new InMemoryProductRepository();
        repository.saveAll(List.of(
                new Product("P011", "Camping Tent", Category.SPORTS, new BigDecimal("4200.00"), 5, 4.4, "-"),
                new Product("P013", "Sleeping Bag", Category.SPORTS, new BigDecimal("1100.00"), 3, 4.2, "-"),
                new Product("P010", "Yoga Mat", Category.SPORTS, new BigDecimal("350.00"), 0, 4.1, "-"),
                new Product("P009", "Running Shoes", Category.SPORTS, new BigDecimal("1800.00"), 2, 4.6, "-")));
        service = new AskService(new ProductService(repository), advisor);
    }

    private static Recommendation rec(String id, String name, String price) {
        return new Recommendation(id, name, new BigDecimal(price), "good for camping");
    }

    @Test
    @DisplayName("sends the catalog and the question to the model")
    void sendsCatalogAndQuestion() {
        when(advisor.recommend(anyString(), anyString())).thenReturn(new Recommendations(List.of()));

        service.recommend("What do I need for camping?");

        verify(advisor).recommend(contains("P011 | Camping Tent | SPORTS | 4200.00 TL | in stock"),
                eq("What do I need for camping?"));
    }

    @Test
    @DisplayName("drops products the model invented (not in the catalog)")
    void dropsHallucinatedProducts() {
        when(advisor.recommend(anyString(), anyString())).thenReturn(new Recommendations(List.of(
                rec("P011", "Camping Tent", "4200.00"),
                rec("P017", "Drone", "999.00"))));

        List<Recommendation> result = service.recommend("camping?");

        assertThat(result).extracting(Recommendation::productId).containsExactly("P011");
    }

    @Test
    @DisplayName("name and price come from the catalog, not from the model")
    void catalogIsTheSourceOfTruth() {
        when(advisor.recommend(anyString(), anyString())).thenReturn(new Recommendations(List.of(
                rec("P011", "Tent (great!)", "99.99"))));

        Recommendation result = service.recommend("camping?").getFirst();

        assertThat(result.productName()).isEqualTo("Camping Tent");
        assertThat(result.price()).isEqualByComparingTo("4200.00");
        assertThat(result.reason()).isEqualTo("good for camping");
    }

    @Test
    @DisplayName("null answer or null items → empty list, never an exception")
    void nullAnswerGivesEmptyList() {
        when(advisor.recommend(anyString(), anyString())).thenReturn(null);
        assertThat(service.recommend("camping?")).isEmpty();

        when(advisor.recommend(anyString(), anyString())).thenReturn(new Recommendations(null));
        assertThat(service.recommend("camping?")).isEmpty();
    }

    @Test
    @DisplayName("keeps the model's order and returns at most 3 items")
    void atMostThreeInModelOrder() {
        when(advisor.recommend(anyString(), anyString())).thenReturn(new Recommendations(List.of(
                rec("P013", "x", "1"),
                rec("P011", "x", "1"),
                rec("P009", "x", "1"),
                rec("P010", "x", "1"))));

        assertThat(service.recommend("camping?"))
                .extracting(Recommendation::productId)
                .containsExactly("P013", "P011", "P009");
    }
}
