package quiz.model;

// A student attempts quizzes and gets a score.
public class Student extends User {
    private static final long serialVersionUID = 1L;

    public Student(String userId, String name, String password) {
        super(userId, name, password);
    }

    // Starts a new attempt at a quiz (a student may attempt a quiz many times).
    public QuizAttempt attemptQuiz(Quiz q) {
        return new QuizAttempt(this, q);
    }

    @Override
    public void displayInfo() {
        System.out.println("Student: " + getName() + " (ID: " + getUserId() + ")");
    }
}