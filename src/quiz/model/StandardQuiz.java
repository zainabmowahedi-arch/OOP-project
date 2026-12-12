package quiz.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

// A real quiz: keeps the promises of the Quiz interface and stores the data.
public class StandardQuiz implements Quiz {
    private static final long serialVersionUID = 1L;

    private String quizId;
    private String title;
    private List<Question> questions;

    public StandardQuiz(String quizId, String title) {
        if (quizId == null || quizId.isBlank()) {
            throw new IllegalArgumentException("Quiz ID cannot be empty.");
        }
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Quiz title cannot be empty.");
        }
        this.quizId = quizId;
        this.title = title;
        this.questions = new ArrayList<>(); // ArrayList keeps the questions in order
    }

    @Override
    public String getQuizId() {
        return quizId;
    }

    @Override
    public String getTitle() {
        return title;
    }

    // Two questions in the same quiz cannot have the same ID.
    @Override
    public void addQuestion(Question q) {
        if (q == null) {
            throw new IllegalArgumentException("Question cannot be empty.");
        }
        for (Question existing : questions) {
            if (existing.getQuestionId() == q.getQuestionId()) {
                throw new IllegalArgumentException(
                        "A question with ID " + q.getQuestionId() + " already exists in this quiz.");
            }
        }
        questions.add(q);
    }

    // Read-only copy: other classes can look at the questions but cannot change the list.
    @Override
    public List<Question> getQuestions() {
        return Collections.unmodifiableList(questions);
    }

    // Polymorphism: getPoints() works for every question type.
    @Override
    public int getTotalPoints() {
        int total = 0;
        for (Question q : questions) {
            total += q.getPoints();
        }
        return total;
    }
}