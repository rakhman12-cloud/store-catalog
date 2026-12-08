package com.student.catalog;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class InventoryServiceTest {
    private InventoryService service;
    private CsvCatalogRepository repository;

    @BeforeEach
    void setUp() {
        service = new InventoryService();
        repository = new CsvCatalogRepository();
    }

    @Test
    void addsItemSuccessfully() {
        CatalogItem item = new CatalogItem("A-101", "Mechanical Keyboard", "Peripherals", 75.0, 4);
        service.addItem(item);

        assertTrue(service.findBySku("A-101").isPresent());
        assertEquals("Mechanical Keyboard", service.findBySku("A-101").get().getTitle());
    }

    @Test
    void rejectsDuplicateSku() {
        service.addItem(new CatalogItem("A-101", "Mouse", "Peripherals", 25.0, 5));

        assertThrows(IllegalArgumentException.class,
                () -> service.addItem(new CatalogItem("A-101", "Another Mouse", "Peripherals", 30.0, 2)));
    }

    @Test
    void rejectsNegativePrice() {
        assertThrows(IllegalArgumentException.class,
                () -> new CatalogItem("A-102", "USB Hub", "Peripherals", -10.0, 3));
    }

    @Test
    void computesStreamReportsAccurate() {
        service.addItem(new CatalogItem("K-1", "Desk Lamp", "Home", 40.0, 2));
        service.addItem(new CatalogItem("K-2", "Chair", "Home", 120.0, 1));
        service.addItem(new CatalogItem("K-3", "Sold Out Mug", "Kitchen", 15.0, 0));

        List<CatalogItem> inStock = service.getInStockSortedByPrice();
        assertEquals(List.of("K-1", "K-2"), inStock.stream().map(CatalogItem::getSku).toList());
        assertEquals(200.0, service.calculateTotalInventoryValue(), 0.001);
        assertEquals(Map.of("Home", 2L, "Kitchen", 1L), service.countItemsByCategory());
    }

    @Test
    void reportsLineNumberOnMalformedCsv(@TempDir Path tempDir) throws Exception {
        Path badCsv = tempDir.resolve("bad.csv");
        Files.writeString(badCsv, """
                sku;title;category;unitPrice;quantity
                OK-1;Notebook;Stationery;5.0;10
                BAD-2;Pen;Stationery;not_a_number;3
                """);

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> repository.load(badCsv));
        assertTrue(ex.getMessage().contains("line 3"));
    }
}
