package quiz.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class MultipleChoiceQuestion extends Question {
    private static final long serialVersionUID = 1L;

    private List<String> options;
    private char correctOption;

    public MultipleChoiceQuestion(int questionId, String text, int points,
                                  List<String> options, char correctOption) {
        super(questionId, text, points);
        if (options == null || options.size() < 2 || options.size() > 4) {
            throw new IllegalArgumentException("A multiple-choice question needs 2 to 4 options.");
        }
        this.options = new ArrayList<>(options);

        char correct = Character.toUpperCase(correctOption);
        if (correct < 'A' || correct >= 'A' + options.size()) {
            throw new IllegalArgumentException("The correct option must be one of the listed options.");
        }
        this.correctOption = correct;
    }
    
    // Read-only list, so the screen can show the options but not change them.
    public List<String> getOptions() {
        return Collections.unmodifiableList(options);
    }

    // Valid answers: one letter within the options, e.g. A-D for 4 options.
    @Override
    public boolean isValidAnswer(String answer) {
        if (answer == null) {
            return false;
        }
        String a = answer.trim().toUpperCase();
        if (a.length() != 1) {
            return false;
        }
        char c = a.charAt(0);
        return c >= 'A' && c < 'A' + options.size();
    }

    @Override
    public int calculateScore(String answer) {
        if (!isValidAnswer(answer)) {
            return 0;
        }
        char c = answer.trim().toUpperCase().charAt(0);
        return (c == correctOption) ? getPoints() : 0;
    }
    
    @Override
    public String getCorrectAnswerText() {
        return correctOption + ") " + options.get(correctOption - 'A');
    }

    @Override
    public void display() {
        super.display();
        for (int i = 0; i < options.size(); i++) {
            System.out.println("   " + (char) ('A' + i) + ") " + options.get(i));
        }
    }
}