package quiz.model;

import java.io.Serializable;

// General question. Every question type must say how it
// checks an answer and how many points it gives.
public abstract class Question implements Serializable {
    private static final long serialVersionUID = 1L;

    private int questionId;
    private String text;
    private int points;

    public Question(int questionId, String text, int points) {
        if (text == null || text.isBlank()) {
            throw new IllegalArgumentException("Question text cannot be empty.");
        }
        this.questionId = questionId;
        this.text = text;
        setPoints(points); // uses the guarded setter below
    }

    public int getQuestionId() {
        return questionId;
    }
    
    public String getText() {
        return text;
    }

    public int getPoints() {
        return points;
    }

    // Encapsulation: points can never be zero or negative.
    public void setPoints(int points) {
        if (points <= 0) {
            throw new IllegalArgumentException("Points must be greater than 0.");
        }
        this.points = points;
    }

    // Each question type checks and scores answers in its own way.
    public abstract boolean isValidAnswer(String answer);

    public abstract int calculateScore(String answer);

    // Each question type describes its correct answer in its own way.
    public abstract String getCorrectAnswerText();

    public void display() {
        System.out.println("Q" + questionId + ". " + text + " (" + points + " points)");
    }
}