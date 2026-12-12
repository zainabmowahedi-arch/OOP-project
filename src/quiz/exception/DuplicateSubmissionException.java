package quiz.exception;

// Thrown when a student tries to submit the same quiz a second time.
public class DuplicateSubmissionException extends Exception {
    private static final long serialVersionUID = 1L;

    public DuplicateSubmissionException(String message) {
        super(message);
    }
}