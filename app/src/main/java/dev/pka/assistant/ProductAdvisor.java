package dev.pka.assistant;

import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.V;
import dev.langchain4j.service.spring.AiService;
import dev.langchain4j.service.spring.AiServiceWiringMode;

@AiService( wiringMode = AiServiceWiringMode.EXPLICIT,
        chatModel = "ollamaChatModel")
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


    @SystemMessage("""
            When giving recommendation use products which are ONLY exist in the catalog.
                                                                 Give recommendation with MAXIMUM 3 product.
                                                                 Cannot change productId value which exists in product catalog.
                                                                 Generate a brief reasoning using the user's language.
                                                                 Recommend products that are useful for the user's need or activity. Fewer than 3 is fine.
                                                                 If the user asks for a specific product that is not in the catalog, return an empty list.
            """)
    @UserMessage("""
            Product catalog:
            {{catalog}}
            
            Question: {{question}}
            """)
    Recommendations recommend(@V("catalog") String catalog, @V("question") String question);
}
