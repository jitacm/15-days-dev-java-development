import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Scanner;
import model.Exam;
import model.Result;
import service.ExamService;
import util.InputHelper;

/** Dependency-free checks. Run from the ExamPortal folder so the question bank is found. */
public class ReviewTest {
    private static final String KEY = "BADCACBDBA";
    private static int checks;

    private static void check(boolean passed, String name) {
        checks++;
        if (!passed) throw new AssertionError(name);
    }

    /** Drive the service with scripted input and return everything it printed. */
    private static String run(String input, Script script) throws Exception {
        PrintStream console = System.out;
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        System.setOut(new PrintStream(output, true, StandardCharsets.UTF_8));
        try {
            byte[] bytes = input.getBytes(StandardCharsets.UTF_8);
            ExamService service = new ExamService(new InputHelper(
                    new Scanner(new ByteArrayInputStream(bytes), StandardCharsets.UTF_8)));
            service.load();
            script.run(service);
        } finally {
            System.setOut(console);
        }
        return output.toString(StandardCharsets.UTF_8).replace("\r\n", "\n");
    }

    private interface Script {
        void run(ExamService service) throws Exception;
    }

    private static String student(String id, String answers) {
        return id + "\nIra\nCSE\n" + String.join("\n", answers.split("")) + "\n";
    }

    private static String review(String output) {
        return output.substring(output.indexOf("Answer review"));
    }

    public static void main(String[] args) throws Exception {
        String allA = review(run(student("S1", "AAAAAAAAAA"), service -> {
            service.register();
            service.start();
            service.review();
        }));
        List<String> rows = allA.lines().filter(line -> line.matches("\\d+\\. \\[.*")).toList();
        check(rows.size() == 10, "review lists ten questions");
        for (int i = 0; i < 10; i++) {
            check(rows.get(i).startsWith((i + 1) + ". ["), "paper order at " + (i + 1));
        }
        check(allA.contains("Your answer A. new | Wrong\n   Correct answer B. class"), "wrong answer shows key");
        check(allA.contains("Your answer A. DNS | Correct\n"), "right answer is marked");
        check(allA.contains("Java 0/2\nNetworks 1/2\nOS 0/2\nDBMS 0/2\nStructures 2/2\nTotal 3/10"),
                "subject marks and total");

        String full = review(run(student("S1", KEY), service -> {
            service.register();
            service.start();
            service.review();
            service.review();
        }));
        check(!full.contains("Wrong") && full.contains("Total 10/10"), "full marks");
        int second = full.lastIndexOf("Answer review");
        check(full.substring(0, second).equals(full.substring(second)), "repeated review is identical");

        check(run("", ExamService::review).endsWith("Register a student first.\n"), "needs a student");
        check(run("S1\nIra\nCSE\n", service -> {
            service.register();
            service.review();
        }).endsWith("No result yet.\n"), "needs an attempt");

        String pair = run(student("S1", KEY) + student("S2", "AAAAAAAAAA") + "S1\n", service -> {
            for (int i = 0; i < 2; i++) {
                service.register();
                service.start();
            }
            service.register();
            service.review();
        });
        check(review(pair).contains("Student S1") && pair.endsWith("Total 10/10\n"), "students stay separate");

        Exam empty = new Exam("E", "Empty", new java.util.ArrayList<>());
        try {
            new Result("S1", empty, List.of("A"));
            check(false, "answer count must match the paper");
        } catch (IllegalArgumentException expected) {
            check(true, "answer count must match the paper");
        }
        System.out.println("Passed " + checks + " checks.");
    }
}
