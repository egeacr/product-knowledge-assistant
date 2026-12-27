package dev.pka.assistant;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * T3.1: request validation on /chat. Ready-made test: make it green.
 * The LLM must never be called with an invalid request (cost + garbage prompts).
 */
@WebMvcTest(ChatController.class)
class ChatControllerTest {

    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    ShopAssistant shopAssistant;

    @Test
    @DisplayName("blank message → 400 with field error, LLM not called")
    void blankMessageIsRejected() throws Exception {
        mockMvc.perform(post("/chat")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"message\": \"   \"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Validation failed"))
                .andExpect(jsonPath("$.errors.message").value("message must not be blank"));

        verifyNoInteractions(shopAssistant);
    }

    @Test
    @DisplayName("message longer than 1000 characters → 400")
    void tooLongMessageIsRejected() throws Exception {
        String longMessage = "a".repeat(1001);

        mockMvc.perform(post("/chat")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"message\": \"" + longMessage + "\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.message").value("message must be at most 1000 characters"));

        verifyNoInteractions(shopAssistant);
    }

    @Test
    @DisplayName("exactly 1000 characters is accepted")
    void maxLengthMessageIsAccepted() throws Exception {
        String longMessage = "a".repeat(1000);

        mockMvc.perform(post("/chat")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"message\": \"" + longMessage + "\"}"))
                .andExpect(status().isOk());

    }

    @Test
    @DisplayName("malformed JSON → 400, not 500")
    void malformedJsonIsBadRequest() throws Exception {
        mockMvc.perform(post("/chat")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"message\": "))
                .andExpect(status().isBadRequest());
    }
}
