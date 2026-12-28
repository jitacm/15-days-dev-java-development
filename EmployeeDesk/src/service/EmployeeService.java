package service;

import model.*;
import util.InputHelper;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;

/** Register staff and look up job titles or monthly pay. */
public class EmployeeService {
    private final InputHelper in;
    private final ArrayList<Employee> employees = new ArrayList<>();
    private int nextId = 1001;

    public EmployeeService(InputHelper in) {
        this.in = in;
        employees.add(new Employee(nextId++, "Mira Sen", "Design", "Designer",
                new BigDecimal("42000.00"), "0000000001", LocalDate.parse("2023-01-10")));
        employees.add(new Employee(nextId++, "Ravi Nath", "Sales", "Analyst",
                new BigDecimal("43500.00"), "0000000002", LocalDate.parse("2023-02-10")));
        employees.add(new Employee(nextId++, "Sam Roy", "IT", "Developer",
                new BigDecimal("45000.00"), "0000000003", LocalDate.parse("2023-03-10")));
        employees.add(new Employee(nextId++, "Tara Jain", "HR", "Recruiter",
                new BigDecimal("46500.00"), "0000000004", LocalDate.parse("2023-04-10")));
        employees.add(new Employee(nextId++, "Neel Patil", "Finance", "Accountant",
                new BigDecimal("48000.00"), "0000000005", LocalDate.parse("2023-05-10")));
        employees.add(new Employee(nextId++, "Kavya Desai", "Support", "Agent",
                new BigDecimal("49500.00"), "0000000006", LocalDate.parse("2023-06-10")));
        employees.add(new Employee(nextId++, "Anil Das", "Sales", "Associate",
                new BigDecimal("51000.00"), "0000000007", LocalDate.parse("2023-07-10")));
        employees.add(new Employee(nextId++, "Sara Rao", "IT", "Tester",
                new BigDecimal("52500.00"), "0000000008", LocalDate.parse("2023-08-10")));
        employees.add(new Employee(nextId++, "Dev Mehta", "Design", "Illustrator",
                new BigDecimal("54000.00"), "0000000009", LocalDate.parse("2023-09-10")));
        employees.add(new Employee(nextId++, "Ria Ali", "Support", "Coordinator",
                new BigDecimal("55500.00"), "0000000010", LocalDate.parse("2023-10-10")));

    }

    public void register() {
        String name = in.text("Full name");
        String team = in.text("Department");
        String role = in.text("Designation");
        BigDecimal salary = in.positive("Monthly salary (INR)", 2).setScale(2);
        String phone = in.digits("Contact", 10);
        LocalDate joined;
        while (true) {
            try {
                joined = LocalDate.parse(in.text("Joining date (YYYY-MM-DD)"));
                if (joined.getYear() > 0 && !joined.isAfter(LocalDate.now())) break;
            } catch (DateTimeParseException invalid) {
                // Retry dates that do not exist on the calendar.
            }
            System.out.println("Enter a valid date from year 1 through today.");
        }
        employees.add(new Employee(nextId++, name, team, role, salary, phone, joined));
        System.out.println("Registered employee " + (nextId - 1));
    }

    public void list() {
        System.out.printf("%-6s %-20s %-16s %s%n", "ID", "Name", "Department", "Designation");
        for (Employee e : employees) {
            System.out.printf("%-6d %-20s %-16s %s%n", e.getId(), clip(e.getName(), 20),
                    clip(e.getDepartment(), 16), clip(e.getDesignation(), 25));
        }
    }

    /** Shortens text wider than its column and marks the cut with three dots. */
    private static String clip(String value, int width) {
        if (value.codePointCount(0, value.length()) <= width) return value;
        return value.substring(0, value.offsetByCodePoints(0, width - 3)) + "...";
    }

    private Employee lookup() {
        int id = in.number("Employee ID", 1, Integer.MAX_VALUE);
        for (Employee e : employees) {
            if (e.getId() == id) return e;
        }
        System.out.println("Employee not found.");
        return null;
    }

    public void search() {
        Employee e = lookup();
        if (e != null) {
            System.out.printf("%d | %s | %s | %s%nContact: %s | Joined: %s%n",
                    e.getId(), e.getName(), e.getDepartment(), e.getDesignation(),
                    e.getContact(), e.getJoined());
        }
    }

    public void update() {
        Employee e = lookup();
        if (e == null) return;
        System.out.println("Current designation: " + e.getDesignation());
        String title = in.text("New designation");
        if (in.number("Save change? 1 Yes / 2 No", 1, 2) == 1) {
            e.setDesignation(title);
            System.out.println("Updated designation to " + title);
        } else {
            System.out.println("No changes.");
        }
    }

    public void salary() {
        Employee e = lookup();
        if (e != null) System.out.println(e.getName() + " | Monthly INR " + e.getSalary());
    }

    public void count() {
        System.out.println("Employees: " + employees.size());
    }
}
