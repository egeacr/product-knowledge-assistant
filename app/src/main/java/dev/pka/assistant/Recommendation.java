package dev.pka.assistant;

import java.math.BigDecimal;

/**
 * One product the LLM recommends (week 3, T3.4, structured output).
 *
 * <p>LangChain4j turns this record into a JSON schema, sends it to the model, and parses the model's
 * JSON answer back into this record. The field names are part of the prompt: keep them clear.
 */
public record Recommendation(String productId, String productName, BigDecimal price, String reason) {
}
