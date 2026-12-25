
import java.util.ArrayList;
import java.util.Locale;
import java.util.Scanner;

public class Main {
    private static final Scanner input = new Scanner(System.in);
    private static final ArrayList<Student> students = new ArrayList<>();

    public static void main(String[] args) {
        System.out.println("GradeBook | Single-test marks register");
        System.out.println("Records are cleared when you exit.");

        while (true) {
            System.out.println("\n1. Add student");
            System.out.println("2. View register");
            System.out.println("3. Search student");
            System.out.println("4. Exit");
            System.out.print("Choose an option: ");

            if (!input.hasNextLine()) return;

            switch (input.nextLine().trim()) {
                case "1":
                    addStudent();
                    break;
                case "2":
                    showRegister();
                    break;
                case "3":
                    searchStudent();
                    break;
                case "4":
                    System.out.println("Goodbye!");
                    return;
                default:
                    System.out.println("Choose 1, 2, 3 or 4.");
            }
        }
    }

    private static Integer readNumber(String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            if (!input.hasNextLine()) return null;

            try {
                int value = Integer.parseInt(input.nextLine().trim());
                if (value >= min && value <= max) return value;
            } catch (NumberFormatException error) {
                // Invalid input
            }

            System.out.println("Enter a whole number from " + min + " to " + max + ".");
        }
    }

    private static void addStudent() {
        Integer roll = readNumber("Roll number (1-99999): ", 1, 99999);
        if (roll == null) return;

        for (Student student : students) {
            if (student.getRollNumber() == roll) {
                System.out.println("That roll number is already registered.");
                return;
            }
        }

        String name;
        do {
            System.out.print("Student name: ");
            if (!input.hasNextLine()) return;
            name = input.nextLine().trim();

            if (name.isEmpty()) {
                System.out.println("Name cannot be blank.");
            }
        } while (name.isEmpty());

        Integer marks = readNumber("Marks (0-100): ", 0, 100);
        if (marks == null) return;

        students.add(new Student(roll, name, marks));
        System.out.println("Added " + name + ".");
    }

    private static void showRegister() {
        if (students.isEmpty()) {
            System.out.println("No students yet. Choose 1 to add a student.");
            return;
        }

        long total = 0;
        System.out.printf("%n%-8s %-22s %s%n", "Roll", "Name", "Marks");

        for (Student student : students) {
            student.display();
            total += student.getMarks();
        }

        double average = (double) total / students.size();
        System.out.printf(Locale.ROOT, "Class average: %.2f/100%n", average);
    }

    private static void searchStudent() {
        Integer roll = readNumber("Enter roll number to search: ", 1, 99999);
        if (roll == null) return;

        for (Student student : students) {
            if (student.getRollNumber() == roll) {
                System.out.println("\nStudent found:");
                System.out.printf("%-8s %-22s %s%n", "Roll", "Name", "Marks");
                student.display();
                return;
            }
        }

        System.out.println("No student found with roll number " + roll + ".");
    }
}
