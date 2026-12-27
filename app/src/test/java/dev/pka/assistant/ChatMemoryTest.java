package dev.pka.assistant;

import dev.langchain4j.data.message.AiMessage;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.chat.request.ChatRequest;
import dev.langchain4j.model.chat.response.ChatResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Bean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * T3.5: conversation memory. Ready-made test: make it green.
 *
 * <p>The whole application starts, but Ollama is replaced by {@link RecordingChatModel}: a fake model that
 * answers "ok" and remembers every request it received. So we can check WHAT LangChain4j sent to the model.
 * The Ollama auto-configuration is excluded, so the fake is the only ChatModel bean.
 */
@SpringBootTest(properties = "spring.autoconfigure.exclude=dev.langchain4j.ollama.spring.OllamaAutoConfiguration")
@AutoConfigureMockMvc
class ChatMemoryTest {

    @Autowired
    MockMvc mockMvc;

    @Autowired
    RecordingChatModel model;

    @BeforeEach
    void clear() {
        model.requests.clear();
    }

    private void chat(String sessionId, String message) throws Exception {
        mockMvc.perform(post("/chat")
                        .header("X-Session-Id", sessionId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"message\": \"" + message + "\"}"))
                .andExpect(status().isOk());
    }

    private void ask(String message) throws Exception {
        mockMvc.perform(post("/ask")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"message\": \"" + message + "\"}"))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("same session: the second request contains the first message")
    void remembersWithinSession() throws Exception {
        chat("session-a", "My favourite sport is climbing");
        chat("session-a", "What is my favourite sport?");

        assertThat(model.lastRequestText()).contains("My favourite sport is climbing");
    }

    @Test
    @DisplayName("different sessions do not see each other's messages")
    void sessionsAreIsolated() throws Exception {
        chat("session-b", "My budget is 500 TL");
        chat("session-c", "What is my budget?");

        assertThat(model.lastRequestText()).doesNotContain("My budget is 500 TL");
    }

    @Test
    @DisplayName("/ask stays stateless: no history leaks between questions")
    void askHasNoMemory() throws Exception {
        ask("Secret question about tents");
        ask("Second question");

        assertThat(model.lastRequestText()).doesNotContain("Secret question about tents");
    }

    @TestConfiguration
    static class FakeModelConfig {
        // Same bean name as the real one from the Ollama auto-configuration ("ollamaChatModel"),
        // so @AiService(wiringMode = EXPLICIT, chatModel = "ollamaChatModel") works in tests too.
        @Bean("ollamaChatModel")
        RecordingChatModel recordingChatModel() {
            return new RecordingChatModel();
        }
    }

    /** A fake LLM. In unit tests you never call a real model: slow, costs money, different answer every time. */
    static class RecordingChatModel implements ChatModel {
        final List<ChatRequest> requests = new CopyOnWriteArrayList<>();

        @Override
        public ChatResponse doChat(ChatRequest request) {
            requests.add(request);
            return ChatResponse.builder().aiMessage(AiMessage.from("ok")).build();
        }

        String lastRequestText() {
            return requests.getLast().messages().toString();
        }
    }
}
