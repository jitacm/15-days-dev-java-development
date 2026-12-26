
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.NoSuchElementException;
import java.util.Scanner;

public class Main {

    private static final ArrayList<Product> inventory = new ArrayList<>();
    private static final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {

        while (true) {
            System.out.println("\n===== StockMate Inventory Management =====");
            System.out.println("1. Add product");
            System.out.println("2. View inventory");
            System.out.println("3. Set stock quantity");
            System.out.println("4. Search product by name");
            System.out.println("5. Exit");

            int choice = readInteger("Enter your choice: ");

            switch (choice) {
                case 1:
                    addProduct();
                    break;

                case 2:
                    showInventory();
                    break;

                case 3:
                    updateStock();
                    break;

                case 4:
                    searchProduct();
                    break;

                case 5:
                    System.out.println("Thank you for using StockMate!");
                    scanner.close();
                    return;

                default:
                    System.out.println("Invalid choice. Please try again.");
            }
        }
    }

    private static String readLine(String message) {
        System.out.print(message);
        return scanner.nextLine();
    }

    private static int readInteger(String message) {
        while (true) {
            try {
                return Integer.parseInt(readLine(message));
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }
    }

    private static BigDecimal readPrice(String message) {
        while (true) {
            try {
                BigDecimal price = new BigDecimal(readLine(message));

                if (price.compareTo(BigDecimal.ZERO) < 0) {
                    System.out.println("Price cannot be negative.");
                    continue;
                }

                return price;
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid price.");
            }
        }
    }

    private static Product findProduct(int id) {
        for (Product product : inventory) {
            if (product.getId() == id) {
                return product;
            }
        }
        return null;
    }

    private static void addProduct() {
        int id = readInteger("Enter product ID: ");

        if (findProduct(id) != null) {
            System.out.println("Product ID already exists.");
            return;
        }

        String name = readLine("Enter product name: ");
        BigDecimal price = readPrice("Enter product price: ");
        int quantity = readInteger("Enter quantity: ");

        if (quantity < 0) {
            System.out.println("Quantity cannot be negative.");
            return;
        }

        inventory.add(new Product(id, name, price, quantity));
        System.out.println("Product added successfully!");
    }

    private static void showInventory() {
        if (inventory.isEmpty()) {
            System.out.println("Inventory is empty.");
            return;
        }

        System.out.printf("%-6s %-24s %10s %12s %18s%n",
                "ID", "Name", "Quantity", "Price", "Stock Value");

        for (Product product : inventory) {
            product.display();
        }
    }

    private static void updateStock() {
        int id = readInteger("Enter product ID: ");
        Product product = findProduct(id);

        if (product == null) {
            System.out.println("Product not found.");
            return;
        }

        int quantity = readInteger("Enter new quantity: ");

        if (quantity < 0) {
            System.out.println("Quantity cannot be negative.");
            return;
        }

        product.setQuantity(quantity);
        System.out.println("Stock updated successfully!");
    }

    private static void searchProduct() {
        String searchName = readLine("Enter product name to search: ")
                .trim().toLowerCase();

        if (searchName.isEmpty()) {
            System.out.println("Please enter a product name.");
            return;
        }

        boolean found = false;

        System.out.printf("%-6s %-24s %10s %12s %18s%n",
                "ID", "Name", "Quantity", "Price", "Stock Value");

        for (Product product : inventory) {
            if (product.getName().toLowerCase().contains(searchName)) {
                product.display();
                found = true;
            }
        }

        if (!found) {
            System.out.println("No matching product found.");
        }
    }
}
