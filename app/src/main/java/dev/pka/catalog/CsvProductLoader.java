package dev.pka.catalog;

import dev.pka.product.Category;
import dev.pka.product.Product;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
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
@Component
public class CsvProductLoader {

    public List<Product> load(InputStream input) {
        List<Product> products = new ArrayList<>();
        try(BufferedReader reader = new BufferedReader(new InputStreamReader(input, StandardCharsets.UTF_8))){
            String line;
            int lineNumber = 0;
            while((line = reader.readLine()) != null) {
                lineNumber++;
                if(lineNumber == 1 || line.isBlank()) {
                    continue;
                }
                products.add(parseLine(line, lineNumber));
            }
        } catch (IOException e) {
            throw new CatalogLoadException("Could not read catalog", e);
        }
        return products;
    }

    private Product parseLine(String line, int lineNumber) {
        String[] columns = line.split(";", -1);
        if(columns.length != 7) {
            throw new CatalogLoadException("Line " + lineNumber + ": expected 7 columns but got " + columns.length);
        }
        try{
            return new Product(
                    columns[0].trim(),
                    columns[1].trim(),
                    Category.fromString(columns[2]),
                    new BigDecimal(columns[3].trim()),
                    Integer.parseInt(columns[4].trim()),
                    Double.parseDouble(columns[5].trim()),
                    columns[6].trim());
        }
        catch (IllegalArgumentException e) {
            throw new CatalogLoadException("Line " + lineNumber + ": " + e.getMessage(), e);        }
    }
}
