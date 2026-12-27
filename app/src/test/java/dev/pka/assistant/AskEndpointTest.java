package dev.pka.assistant;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * T3.6: the whole app runs, only the LLM is fake. It always answers "ok" and records every request,
 * so we can check what our code SENDS to the model, not how good the answer is.
 */
@SpringBootTest(properties = "spring.autoconfigure.exclude=dev.langchain4j.ollama.spring.OllamaAutoConfiguration")
@AutoConfigureMockMvc
@Import(ChatMemoryTest.FakeModelConfig.class)
class AskEndpointTest {

    @Autowired
    MockMvc mockMvc;

    @Autowired
    ChatMemoryTest.RecordingChatModel model;

    @BeforeEach
    void clear() {
        model.requests.clear();
    }

    private ResultActions ask(String message) throws Exception {
        return mockMvc.perform(post("/ask")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"message\": \"" + message + "\"}"));
    }

    @Test
    @DisplayName("the model receives the question and the catalog")
    void sendsQuestionAndCatalog() throws Exception {
        ask("Do you sell tents?").andExpect(status().isOk());

        assertThat(model.lastRequestText())
                .contains("Do you sell tents?")
                .contains("P011 | Camping Tent | SPORTS | 4200.00 TL");
    }

    @Test
    @DisplayName("the model's answer is returned to the client")
    void returnsModelAnswer() throws Exception {
        ask("Do you sell tents?")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.answer").value("ok"));
    }

    @Test
    @DisplayName("blank message: 400 and the model is never called")
    void blankMessageNeverReachesModel() throws Exception {
        ask("").andExpect(status().isBadRequest());

        assertThat(model.requests).isEmpty();
    }
}
