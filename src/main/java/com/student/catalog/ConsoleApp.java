package com.student.catalog;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Scanner;

public class ConsoleApp {
    private static final Path DEFAULT_FILE = Path.of("catalog.csv");

    public static void main(String[] args) {
        InventoryService service = new InventoryService();
        CsvCatalogRepository repository = new CsvCatalogRepository();

        try (Scanner scanner = new Scanner(System.in)) {
            boolean running = true;
            while (running) {
                printMenu();
                String choice = scanner.nextLine().trim();
                try {
                    switch (choice) {
                        case "1" -> addItemInteractive(scanner, service);
                        case "2" -> service.getAllSortedByPrice().forEach(System.out::println);
                        case "3" -> printReports(service);
                        case "4" -> {
                            repository.save(DEFAULT_FILE, service.getAllSortedByPrice());
                            System.out.println("Saved to " + DEFAULT_FILE.toAbsolutePath());
                        }
                        case "5" -> {
                            service.replaceAll(repository.load(DEFAULT_FILE));
                            System.out.println("Loaded from " + DEFAULT_FILE.toAbsolutePath());
                        }
                        case "0" -> running = false;
                        default -> System.out.println("Unknown option");
                    }
                } catch (IllegalArgumentException | IOException e) {
                    System.out.println("Error: " + e.getMessage());
                }
            }
        }
    }

    private static void printMenu() {
        System.out.println("\n--- Store Catalog ---");
        System.out.println("1. Add item");
        System.out.println("2. List items sorted by price");
        System.out.println("3. Show reports");
        System.out.println("4. Save to CSV");
        System.out.println("5. Load from CSV");
        System.out.println("0. Exit");
        System.out.print("Select: ");
    }

    private static void addItemInteractive(Scanner scanner, InventoryService service) {
        System.out.print("SKU: ");
        String sku = scanner.nextLine();
        System.out.print("Title: ");
        String title = scanner.nextLine();
        System.out.print("Category: ");
        String category = scanner.nextLine();
        System.out.print("Unit price: ");
        double price = Double.parseDouble(scanner.nextLine().trim());
        System.out.print("Quantity: ");
        int qty = Integer.parseInt(scanner.nextLine().trim());

        service.addItem(new CatalogItem(sku, title, category, price, qty));
        System.out.println("Item added.");
    }

    private static void printReports(InventoryService service) {
        System.out.println("In-stock items sorted by price:");
        service.getInStockSortedByPrice().forEach(System.out::println);
        System.out.printf("Total inventory value: %.2f%n", service.calculateTotalInventoryValue());
        System.out.println("Count by category: " + service.countItemsByCategory());
    }
}
