package com.student.catalog;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

public class InventoryService {
    private final Map<String, CatalogItem> itemsBySku = new HashMap<>();

    public void addItem(CatalogItem item) {
        if (item == null) {
            throw new IllegalArgumentException("Item must not be null");
        }
        if (itemsBySku.containsKey(item.getSku())) {
            throw new IllegalArgumentException("Duplicate SKU: " + item.getSku());
        }
        itemsBySku.put(item.getSku(), item);
    }

    public Optional<CatalogItem> findBySku(String sku) {
        if (sku == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(itemsBySku.get(sku.trim()));
    }

    public List<CatalogItem> getAllSortedByPrice() {
        return itemsBySku.values().stream()
                .sorted(Comparator.comparingDouble(CatalogItem::getUnitPrice))
                .toList();
    }

    public List<CatalogItem> getInStockSortedByPrice() {
        return itemsBySku.values().stream()
                .filter(item -> item.getQuantity() > 0)
                .sorted(Comparator.comparingDouble(CatalogItem::getUnitPrice))
                .toList();
    }

    public double calculateTotalInventoryValue() {
        return itemsBySku.values().stream()
                .mapToDouble(CatalogItem::getLineTotal)
                .sum();
    }

    public Map<String, Long> countItemsByCategory() {
        return itemsBySku.values().stream()
                .collect(Collectors.groupingBy(CatalogItem::getCategory, Collectors.counting()));
    }

    public void replaceAll(List<CatalogItem> newItems) {
        Map<String, CatalogItem> freshMap = new HashMap<>();
        for (CatalogItem item : newItems) {
            if (freshMap.containsKey(item.getSku())) {
                throw new IllegalArgumentException("Duplicate SKU in imported data: " + item.getSku());
            }
            freshMap.put(item.getSku(), item);
        }
        itemsBySku.clear();
        itemsBySku.putAll(freshMap);
    }
}
