package com.student.catalog;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class CsvCatalogRepository {

    public void save(Path filePath, List<CatalogItem> items) throws IOException {
        List<String> lines = new ArrayList<>();
        lines.add("sku;title;category;unitPrice;quantity");
        for (CatalogItem item : items) {
            lines.add(String.join(";",
                    sanitize(item.getSku()),
                    sanitize(item.getTitle()),
                    sanitize(item.getCategory()),
                    Double.toString(item.getUnitPrice()),
                    Integer.toString(item.getQuantity())));
        }
        Files.write(filePath, lines, StandardCharsets.UTF_8);
    }

    public List<CatalogItem> load(Path filePath) throws IOException {
        List<String> lines = Files.readAllLines(filePath, StandardCharsets.UTF_8);
        List<CatalogItem> result = new ArrayList<>();

        for (int i = 0; i < lines.size(); i++) {
            int lineNumber = i + 1;
            String rawLine = lines.get(i).trim();
            if (rawLine.isEmpty()) {
                continue;
            }
            if (lineNumber == 1 && rawLine.equalsIgnoreCase("sku;title;category;unitPrice;quantity")) {
                continue;
            }

            String[] parts = rawLine.split(";", -1);
            if (parts.length != 5) {
                throw new IllegalArgumentException("Invalid column count at line " + lineNumber);
            }

            try {
                String sku = parts[0];
                String title = parts[1];
                String category = parts[2];
                double price = Double.parseDouble(parts[3].trim());
                int quantity = Integer.parseInt(parts[4].trim());
                result.add(new CatalogItem(sku, title, category, price, quantity));
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("Invalid number format at line " + lineNumber, e);
            } catch (IllegalArgumentException e) {
                throw new IllegalArgumentException("Invalid data at line " + lineNumber + ": " + e.getMessage(), e);
            }
        }

        return result;
    }

    private static String sanitize(String value) {
        return value.replace(";", ",").replace("\r", " ").replace("\n", " ");
    }
}
