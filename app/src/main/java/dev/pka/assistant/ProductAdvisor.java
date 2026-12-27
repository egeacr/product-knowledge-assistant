package dev.pka.assistant;

import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.V;
import dev.langchain4j.service.spring.AiService;

@AiService
public interface ProductAdvisor {

    @SystemMessage("""
            You are a product advisor for an online store.
            Answer only using the product catalog below.
            Give prices exactly as in the catalog, in TL
            If the product is not in the catalog, say so. Never invent products or prices.
            Answer in the user's language.
            Keep answers short.
            Mention products by name and price. Never copy catalog lines or product IDs.
            """)
    @UserMessage("""
            Product catalog:
            {{catalog}}
            
            Question: {{question}}
            """)
    String ask(@V("catalog") String catalog, @V("question") String question);

    /**
     * Structured output (week 3, T3.4): the return type is a record, not a String.
     * TODO (T3.4): write the system message rules (only catalog products, max 3, short reason,
     * use the exact productId from the catalog).
     */
    @SystemMessage("""
            TODO (T3.4): write the rules here.
            """)
    @UserMessage("""
            Product catalog:
            {{catalog}}

            Question: {{question}}
            """)
    Recommendations recommend(@V("catalog") String catalog, @V("question") String question);
}
