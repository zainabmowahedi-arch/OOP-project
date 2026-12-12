package quiz.exception;

// Thrown when an answer is not allowed for a question,
// e.g. "E" for a multiple-choice question or "maybe" for true/false.
public class InvalidAnswerException extends Exception {
    private static final long serialVersionUID = 1L;

    public InvalidAnswerException(String message) {
        super(message);
    }
}