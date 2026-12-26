import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.NoSuchElementException;
import java.util.Scanner;

public class Main {
    private static final Scanner input = new Scanner(System.in);
    private static final ArrayList<Product> inventory = new ArrayList<>();

    public static void main(String[] args) {
        System.out.println("StockMate | Inventory register");
        System.out.println("This session starts empty. Products are cleared on exit.");
        try {
            while (true) {
                System.out.println("\n1. Add product");
                System.out.println("2. View inventory");
                System.out.println("3. Set stock quantity");
                System.out.println("4. Exit");
                switch (readLine("Choice: ")) {
                    case "1": addProduct(); break;
                    case "2": showInventory(); break;
                    case "3": updateStock(); break;
                    case "4": return;
                    default: System.out.println("Choose an option from 1 to 4.");
                }
            }
        } catch (NoSuchElementException endOfInput) {
            System.out.println("\nInput closed.");
        }
    }

    private static String readLine(String prompt) {
        System.out.print(prompt);
        return input.nextLine().strip();
    }

    private static int readInteger(String prompt, int minimum) {
        while (true) {
            String text = readLine(prompt);
            try {
                int number = Integer.parseInt(text);
                if (number >= minimum) return number;
            } catch (NumberFormatException invalidNumber) {
                // Invalid text and out-of-range numbers both need another attempt.
            }
            System.out.println("Enter a whole number from " + minimum + " to " + Integer.MAX_VALUE + ".");
        }
    }

    private static BigDecimal readPrice() {
        while (true) {
            String text = readLine("Unit price (INR): ");
            // Use exact decimal arithmetic for rupees and paise.
            if (text.matches("[0-9]+([.][0-9]{1,2})?")) {
                BigDecimal price = new BigDecimal(text);
                if (price.signum() > 0) return price.setScale(2);
            }
            System.out.println("Enter a positive price with up to two decimal places, e.g. 12.50.");
        }
    }

    private static Product findProduct(int id) {
        for (Product product : inventory) {
            if (product.getId() == id) return product;
        }
        return null;
    }

    private static void addProduct() {
        int id = readInteger("Product ID: ", 1);
        if (findProduct(id) != null) {
            System.out.println("Product ID already exists.");
            return;
        }

        String name = readLine("Product name: ");
        while (name.isEmpty()) {
            name = readLine("Name cannot be blank. Product name: ");
        }
        BigDecimal price = readPrice();
        int quantity = readInteger("Opening quantity: ", 0);
        inventory.add(new Product(id, name, price, quantity));
        System.out.println("Added " + name + ".");
    }

    private static void showInventory() {
        if (inventory.isEmpty()) {
            System.out.println("Inventory is empty. Choose 1 to add a product.");
            return;
        }
        System.out.printf("%n%-6s %-24s %10s %12s %18s%n",
                "ID", "Product", "Quantity", "Unit (INR)", "Value (INR)");
        BigDecimal total = BigDecimal.ZERO;
        for (Product product : inventory) {
            product.display();
            total = total.add(product.stockValue());
        }
        System.out.println("Total stock value: INR " + total.toPlainString());
    }

    private static void updateStock() {
        Product product = findProduct(readInteger("Product ID: ", 1));
        if (product == null) {
            System.out.println("Product not found.");
            return;
        }
        product.setQuantity(readInteger("New total quantity: ", 0));
        System.out.println("Quantity updated.");
    }
}
