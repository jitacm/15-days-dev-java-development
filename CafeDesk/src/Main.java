
import java.util.Scanner;
import java.util.NoSuchElementException;
import service.CafeService;
import util.InputHelper;

/** Runs the CafeDesk terminal session. */
public class Main {
    public static void main(String[] args) {
        System.out.println("CafeDesk | Cafe ordering and billing");
        System.out.println("Build an order, check line totals and print a receipt.");
        System.out.println("Session data clears on exit.");

        try (Scanner scanner = new Scanner(System.in)) {
            InputHelper in = new InputHelper(scanner);
            CafeService service = new CafeService(in);

            while (true) {
                System.out.println("""

                        -- Main menu --
                        1. View menu
                        2. Add item to order
                        3. View current order
                        4. Remove item
                        5. Generate bill
                        6. Start new order
                        7. Filter menu by category
                        8. Exit""");

                switch (in.number("Choice", 1, 8)) {
                    case 1 -> service.menu();
                    case 2 -> service.add();
                    case 3 -> service.show();
                    case 4 -> service.remove();
                    case 5 -> service.receipt();
                    case 6 -> service.start();
                    case 7 -> service.filterByCategory();
                    case 8 -> {
                        System.out.println("Goodbye.");
                        return;
                    }
                }
            }
        } catch (NoSuchElementException end) {
            System.out.println("Input closed. Goodbye.");
        }
    }
}
