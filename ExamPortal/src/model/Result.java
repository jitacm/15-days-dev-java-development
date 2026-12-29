package model;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Submitted answers for one learner, with marks worked out from them. */
public class Result {
    /** Marks for one subject. */
    public record SubjectScore(int correct, int total) {
    }

    private final String studentId;
    private final Exam exam;
    private final List<String> answers;

    public Result(String studentId, Exam exam, List<String> answers) {
        if (answers.size() != exam.maximum()) {
            throw new IllegalArgumentException("Expected " + exam.maximum() + " answers");
        }
        for (String answer : answers) {
            if (answer == null || !answer.matches("[A-D]")) {
                throw new IllegalArgumentException("Answers must be A, B, C or D");
            }
        }
        this.studentId = studentId;
        this.exam = exam;
        this.answers = List.copyOf(answers);
    }

    public String getStudentId() {
        return studentId;
    }

    public Exam getExam() {
        return exam;
    }

    public String getAnswer(int index) {
        return answers.get(index);
    }

    public boolean isCorrect(int index) {
        return exam.question(index).getAnswer().equals(answers.get(index));
    }

    public int getTotal() {
        return answers.size();
    }

    public int getCorrect() {
        int correct = 0;
        for (int i = 0; i < answers.size(); i++) {
            if (isCorrect(i)) correct++;
        }
        return correct;
    }

    public int incorrect() {
        return getTotal() - getCorrect();
    }

    public double percentage() {
        return getCorrect() * 100.0 / getTotal();
    }

    /** Marks per subject, in the order the subjects first appear in the paper. */
    public Map<String, SubjectScore> bySubject() {
        Map<String, SubjectScore> scores = new LinkedHashMap<>();
        for (int i = 0; i < answers.size(); i++) {
            SubjectScore mark = new SubjectScore(isCorrect(i) ? 1 : 0, 1);
            scores.merge(exam.question(i).getSubject(), mark, (a, b) ->
                    new SubjectScore(a.correct() + b.correct(), a.total() + b.total()));
        }
        return scores;
    }
}
