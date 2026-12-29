
package service;

import model.*;
import util.InputHelper;
import java.util.*;
import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/** Register for a ten-question computer science practice paper. */
public class ExamService {
    private final InputHelper in;
    private Exam exam;
    private final HashMap<String, Student> students = new HashMap<>();
    private final HashMap<String, Result> results = new HashMap<>();
    private Student current;
    private int passingPercentage = 60;

    public ExamService(InputHelper in) {
        this.in = in;
    }

    /** Validate the whole bank before offering the fixed practice paper. */
    public void load() throws IOException {
        ArrayList<Question> bank = new ArrayList<>();
        HashSet<String> ids = new HashSet<>();

        try (BufferedReader reader = Files.newBufferedReader(Path.of("data/sample_data.csv"))) {
            if (!"id,subject,prompt,A,B,C,D,answer".equals(reader.readLine())) {
                throw new IOException("Invalid header");
            }

            String row;
            while ((row = reader.readLine()) != null) {
                String[] fields = row.split(",", -1);
                boolean valid = fields.length == 8;

                for (int i = 0; i < fields.length; i++) {
                    fields[i] = fields[i].strip();
                    if (fields[i].isEmpty()) valid = false;
                }

                if (!valid || !fields[7].matches("[A-D]") || !ids.add(fields[0])) {
                    throw new IOException("Invalid question at line " + (bank.size() + 2));
                }

                bank.add(new Question(fields[0], fields[1], fields[2],
                        Arrays.copyOfRange(fields, 3, 7), fields[7]));
            }
        }

        if (bank.size() < 10) throw new IOException("Need at least 10 questions");

        exam = new Exam("CS1", "CS practice", new ArrayList<>(bank.subList(0, 10)));
        System.out.println("Questions loaded: " + bank.size());
    }

    public void register() {
        String id = in.text("Student ID").toUpperCase(Locale.ROOT);

        if (students.containsKey(id)) {
            current = students.get(id);
            System.out.println("Selected existing student " + id);
            return;
        }

        current = new Student(id, in.text("Name"), in.text("Department"));
        students.put(id, current);
        System.out.println("Registered " + id);
    }

    private boolean ready() {
        if (current != null) return true;
        System.out.println("Register a student first.");
        return false;
    }

    public void details() {
        if (ready()) {
            System.out.println(current.getId() + " | " + current.getName()
                    + " | " + current.getDepartment());
        }
    }

    public void instructions() {
        System.out.println(exam.getId() + " | " + exam.getTitle());
        System.out.println("10 questions. Enter A, B, C or D. Answers are final.");
        System.out.println("Correct +1, incorrect 0. One attempt per student ID per session.");
        System.out.println("Passing percentage: " + passingPercentage + "%");
    }

    public void setPassingPercentage() {
        int newPercentage = in.number("Passing percentage (0-100)", 0, 100);
        passingPercentage = newPercentage;
        System.out.println("Passing percentage updated to " + passingPercentage + "%");
    }

    public void start() {
        if (!ready()) return;

        if (results.containsKey(current.getId())) {
            System.out.println("Attempt already recorded.");
            return;
        }

        instructions();
        int correct = 0;

        for (int i = 0; i < exam.maximum(); i++) {
            Question q = exam.question(i);
            System.out.printf("%n%d. [%s] %s%n", i + 1, q.getSubject(), q.getPrompt());

            for (int j = 0; j < 4; j++) {
                System.out.println("ABCD".charAt(j) + ". " + q.getOptions()[j]);
            }

            String answer = in.text("Answer").toUpperCase(Locale.ROOT);

            while (!answer.matches("[A-D]")) {
                answer = in.text("Use A, B, C or D").toUpperCase(Locale.ROOT);
            }

            if (q.getAnswer().equals(answer)) correct++;
        }

        results.put(current.getId(), new Result(current.getId(), exam.maximum(), correct));
        result();
    }

    public void result() {
        if (!ready()) return;

        Result r = results.get(current.getId());

        if (r == null) {
            System.out.println("No result yet.");
            return;
        }

        double percentage = r.percentage();
        String status = percentage >= passingPercentage ? "PASS" : "FAIL";

        System.out.printf(Locale.ROOT,
                "Student %s | Correct %d | Incorrect %d%nMarks %d/%d | %.2f%%%n",
                r.getStudentId(), r.getCorrect(), r.incorrect(),
                r.getCorrect(), r.getTotal(), percentage);

        System.out.println("Passing criteria: " + passingPercentage + "%");
        System.out.println("Status: " + status);
    }
}
