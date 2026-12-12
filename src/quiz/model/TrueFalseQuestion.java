package quiz.model;

public class TrueFalseQuestion extends Question {
    private static final long serialVersionUID = 1L;

    private boolean correctAnswer;

    public TrueFalseQuestion(int questionId, String text, int points, boolean correctAnswer) {
        super(questionId, text, points);
        this.correctAnswer = correctAnswer;
    }

    // Valid answers: only "true" or "false" (any capital letters).
    @Override
    public boolean isValidAnswer(String answer) {
        if (answer == null) {
            return false;
        }
        String a = answer.trim().toLowerCase();
        return a.equals("true") || a.equals("false");
    }

    @Override
    public int calculateScore(String answer) {
        if (!isValidAnswer(answer)) {
            return 0;
        }
        boolean given = Boolean.parseBoolean(answer.trim().toLowerCase());
        return (given == correctAnswer) ? getPoints() : 0;
    }
    
    @Override
    public String getCorrectAnswerText() {
        return String.valueOf(correctAnswer);
    }

    @Override
    public void display() {
        super.display();
        System.out.println("   (true / false)");
    }
}