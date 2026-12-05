package dev.pka.catalog;

import dev.pka.product.Product;
import java.io.InputStream;
import java.util.List;

/**
 * TODO (T1.4): Reads products from a CSV file.
 *
 * <p>Format: separator {@code ;}, UTF-8, first line is a header:
 * <pre>id;name;category;price;stock;rating;description</pre>
 *
 * <p>Rules:
 * <ul>
 *   <li>The header (line 1) is skipped. Blank lines are skipped.</li>
 *   <li>Wrong number of columns → {@code CatalogLoadException("Line 3: expected 7 columns but got 6")}.
 *       Line numbers count the header as line 1.</li>
 *   <li>Invalid number, unknown category or invalid product →
 *       {@code CatalogLoadException("Line N: <what went wrong>", cause)}. Keep the cause!</li>
 *   <li>IOException while reading → {@code CatalogLoadException("Could not read catalog", cause)}.</li>
 * </ul>
 *
 * <p>Hints:
 * <ul>
 *   <li>{@code new BufferedReader(new InputStreamReader(input, StandardCharsets.UTF_8))} inside try-with-resources.</li>
 *   <li>{@code line.split(";", -1)}: what does the {@code -1} change?</li>
 *   <li>This week: a while loop with {@code readLine()}, no streams.</li>
 * </ul>
 *
 * <p>Tests: {@code CsvProductLoaderTest}.
 */
public class CsvProductLoader {

    public List<Product> load(InputStream input) {
        throw new UnsupportedOperationException("TODO: T1.4");
    }
}
