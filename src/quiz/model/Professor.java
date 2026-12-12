package quiz.model;

// A professor creates quizzes and adds questions to them.
public class Professor extends User {
    private static final long serialVersionUID = 1L;

    public Professor(String userId, String name, String password) {
        super(userId, name, password);
    }

    // Creates a new quiz. The return type is the interface Quiz.
    public Quiz createQuiz(String quizId, String title) {
        return new StandardQuiz(quizId, title);
    }

    public void addQuestion(Quiz q, Question qn) {
        if (q == null) {
            throw new IllegalArgumentException("Quiz cannot be empty.");
        }
        q.addQuestion(qn);
    }

    @Override
    public void displayInfo() {
        System.out.println("Professor: " + getName() + " (ID: " + getUserId() + ")");
    }
}