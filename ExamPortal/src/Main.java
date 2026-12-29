
import java.util.Scanner;
import java.util.NoSuchElementException;
import service.ExamService;
import util.InputHelper;
import java.io.IOException;

/** Runs the ExamPortal terminal session. */
public class Main {
    public static void main(String[] args) {
        System.out.println("ExamPortal | Local examination simulator");
        System.out.println("Register for a ten-question computer science practice paper.");
        System.out.println("Session data clears on exit.");

        try (Scanner scanner = new Scanner(System.in)) {
            InputHelper in = new InputHelper(scanner);
            ExamService service = new ExamService(in);
            service.load();

            while (true) {
                System.out.println("""

                        -- Main menu --
                        1. Register student
                        2. View student details
                        3. Examination instructions
                        4. Start examination
                        5. View latest result
                        6. Set passing percentage
                        7. Exit""");

                switch (in.number("Choice", 1, 7)) {
                    case 1 -> service.register();
                    case 2 -> service.details();
                    case 3 -> service.instructions();
                    case 4 -> service.start();
                    case 5 -> service.result();
                    case 6 -> service.setPassingPercentage();
                    case 7 -> {
                        System.out.println("Goodbye.");
                        return;
                    }
                }
            }
        } catch (IOException error) {
            System.out.println("Cannot load data/sample_data.csv. Check file and format. "
                    + error.getMessage());
        } catch (NoSuchElementException end) {
            System.out.println("Input closed. Goodbye.");
        }
    }
}
