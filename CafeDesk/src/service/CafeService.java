
package service;

import model.*;
import util.InputHelper;
import java.util.ArrayList;
import java.math.BigDecimal;

/** Build an order, check line totals and print a receipt. */
public class CafeService {
    private final InputHelper in;
    private final ArrayList<MenuItem> menu = new ArrayList<>();
    private Order order = new Order(1, new ArrayList<>(), "OPEN");

    public CafeService(InputHelper in) {
        this.in = in;
        menu.add(new MenuItem(1, "Masala Chai", "Beverages", new BigDecimal("25.50"), true));
        menu.add(new MenuItem(2, "Filter Coffee", "Beverages", new BigDecimal("45.00"), true));
        menu.add(new MenuItem(3, "Iced Latte", "Beverages", new BigDecimal("90.00"), true));
        menu.add(new MenuItem(4, "Lime Soda", "Beverages", new BigDecimal("40.00"), true));
        menu.add(new MenuItem(5, "Cocoa", "Beverages", new BigDecimal("80.00"), true));
        menu.add(new MenuItem(6, "Veg Sandwich", "Snacks", new BigDecimal("75.00"), true));
        menu.add(new MenuItem(7, "Samosa", "Snacks", new BigDecimal("20.00"), true));
        menu.add(new MenuItem(8, "Paneer Wrap", "Snacks", new BigDecimal("110.00"), true));
        menu.add(new MenuItem(9, "Poha", "Snacks", new BigDecimal("35.00"), true));
        menu.add(new MenuItem(10, "Garlic Toast", "Snacks", new BigDecimal("60.00"), true));
        menu.add(new MenuItem(11, "Brownie", "Desserts", new BigDecimal("65.00"), true));
        menu.add(new MenuItem(12, "Carrot Cake", "Desserts", new BigDecimal("90.00"), true));
        menu.add(new MenuItem(13, "Fruit Cup", "Desserts", new BigDecimal("50.00"), true));
        menu.add(new MenuItem(14, "Kulfi", "Desserts", new BigDecimal("40.00"), true));
        menu.add(new MenuItem(15, "Mango Tart", "Desserts", new BigDecimal("95.00"), false));
    }

    public void menu() {
        System.out.printf("%-4s %-20s %-12s %8s  %s%n", "ID", "Item", "Category", "INR", "Stock");
        for (MenuItem item : menu) {
            System.out.printf("%-4d %-20s %-12s %8s  %s%n", item.getId(), item.getName(),
                    item.getCategory(), item.getPrice(), item.getAvailable() ? "Ready" : "Sold out");
        }
    }

    /** Displays menu items belonging to the requested category. */
    public void filterByCategory() {
        String category = in.text("Enter category");
        ArrayList<MenuItem> filteredMenu = new ArrayList<>();

        for (MenuItem item : menu) {
            if (item.getCategory().equalsIgnoreCase(category.trim())) {
                filteredMenu.add(item);
            }
        }

        if (filteredMenu.isEmpty()) {
            System.out.println("No items found for category: " + category);
            return;
        }

        System.out.printf("%-4s %-20s %-12s %8s  %s%n",
                "ID", "Item", "Category", "INR", "Stock");

        for (MenuItem item : filteredMenu) {
            System.out.printf("%-4d %-20s %-12s %8s  %s%n",
                    item.getId(), item.getName(), item.getCategory(),
                    item.getPrice(), item.getAvailable() ? "Ready" : "Sold out");
        }
    }

    private boolean editable() {
        if (order.getStatus().equals("OPEN")) return true;
        System.out.println("Already billed. Start a new order.");
        return false;
    }

    public void add() {
        if (!editable()) return;
        int id = in.number("Item ID", 1, Integer.MAX_VALUE);
        for (MenuItem item : menu) {
            if (item.getId() != id) continue;
            if (!item.getAvailable()) {
                System.out.println("Sold out.");
                return;
            }
            int quantity = in.number("Quantity", 1, 999);
            order.add(new OrderItem(item, quantity));
            System.out.println("Added " + quantity + " x " + item.getName());
            return;
        }
        System.out.println("Item not found.");
    }

    public void show() {
        System.out.println("Order #" + order.getId() + " | " + order.getStatus());
        if (order.size() == 0) {
            System.out.println("Order is empty.");
            return;
        }
        System.out.printf("%-5s %-20s %5s %9s %12s%n", "Line", "Item", "Qty", "Unit", "Subtotal");
        for (int i = 1; i <= order.size(); i++) {
            OrderItem line = order.line(i);
            System.out.printf("%-5d %-20s %5d %9s %12s%n", i, line.getItem().getName(),
                    line.getQuantity(), line.getItem().getPrice(), line.subtotal());
        }
        System.out.println("Total INR " + order.total());
    }

    public void remove() {
        if (!editable()) return;
        show();
        if (order.size() == 0) return;
        int line = in.number("Line number", 1, order.size());
        if (in.number("Remove line? 1 Yes / 2 No", 1, 2) == 1) {
            order.remove(line);
            System.out.println("Line removed.");
        } else {
            System.out.println("Line kept.");
        }
    }

    public void receipt() {
        if (order.size() == 0) {
            System.out.println("Cannot bill an empty order.");
            return;
        }
        if (order.getStatus().equals("OPEN")) {
            if (in.number("Finalize bill? 1 Yes / 2 No", 1, 2) == 2) return;
            order.bill();
        }
        System.out.println("-- CafeDesk receipt --");
        show();
    }

    public void start() {
        if (order.size() > 0 && in.number("Replace current order? 1 Yes / 2 No", 1, 2) == 2) return;
        order = new Order(order.getId() + 1, new ArrayList<>(), "OPEN");
        System.out.println("Started order #" + order.getId());
    }
}
