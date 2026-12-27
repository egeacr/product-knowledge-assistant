package dev.pka.assistant;

import java.util.List;

/**
 * The LLM's structured answer for {@code /recommend}: a wrapper object with a list inside.
 * Models produce a JSON object more reliably than a bare JSON array, so we wrap the list.
 */
public record Recommendations(List<Recommendation> items) {
}
