package dev.pka.assistant;

import dev.langchain4j.service.MemoryId;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.spring.AiService;

@AiService
public interface ShopAssistant {

    @SystemMessage("""
             You are an assistant for an e-commerce platform.
                    Keep answers short and clear.
                    Always answer in the user's language.
                    If the question is unclear, ask a clarifying question.
                    If you don't know something, say so. Never invent products or prices.
            """)
    String chat(@MemoryId String sessionId, @UserMessage String message);
}
