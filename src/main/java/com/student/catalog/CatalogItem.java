package com.student.catalog;

import java.util.Objects;

public class CatalogItem {
    private final String sku;
    private String title;
    private String category;
    private double unitPrice;
    private int quantity;

    public CatalogItem(String sku, String title, String category, double unitPrice, int quantity) {
        this.sku = validateNonBlank(sku, "SKU must not be blank");
        setTitle(title);
        setCategory(category);
        setUnitPrice(unitPrice);
        setQuantity(quantity);
    }

    public String getSku() {
        return sku;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = validateNonBlank(title, "Title must not be blank");
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = validateNonBlank(category, "Category must not be blank");
    }

    public double getUnitPrice() {
        return unitPrice;
    }

    public void setUnitPrice(double unitPrice) {
        if (!Double.isFinite(unitPrice) || unitPrice < 0) {
            throw new IllegalArgumentException("Unit price must be a finite non-negative number");
        }
        this.unitPrice = unitPrice;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        if (quantity < 0) {
            throw new IllegalArgumentException("Quantity must not be negative");
        }
        this.quantity = quantity;
    }

    public double getLineTotal() {
        return unitPrice * quantity;
    }

    private static String validateNonBlank(String value, String message) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(message);
        }
        return value.trim();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof CatalogItem that)) return false;
        return Objects.equals(sku, that.sku);
    }

    @Override
    public int hashCode() {
        return Objects.hash(sku);
    }

    @Override
    public String toString() {
        return String.format("[%s] %s (%s) — %.2f, qty: %d", sku, title, category, unitPrice, quantity);
    }
}