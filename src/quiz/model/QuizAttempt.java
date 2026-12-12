package quiz.model;

import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;

import quiz.exception.DuplicateSubmissionException;
import quiz.exception.InvalidAnswerException;

// One student's attempt at one quiz: their answers and their score.
public class QuizAttempt implements Serializable {
    private static final long serialVersionUID = 1L;

    private Student student;
    private Quiz quiz;
    private Map<Integer, String> answers; // key = questionId, value = the student's answer
    private int score;
    private boolean submitted;

    public QuizAttempt(Student student, Quiz quiz) {
        if (student == null || quiz == null) {
            throw new IllegalArgumentException("Student and quiz cannot be empty.");
        }
        this.student = student;
        this.quiz = quiz;
        this.answers = new HashMap<>();
        this.score = 0;
        this.submitted = false;
    }

    // Saves one answer. If the student answers the same question again,
    // the HashMap replaces the old answer with the new one.
    public void answer(int questionId, String answer) throws InvalidAnswerException {
        if (submitted) {
            throw new IllegalStateException("This attempt is already submitted.");
        }
        Question question = findQuestion(questionId);
        if (question == null) {
            throw new InvalidAnswerException("Question " + questionId + " is not in this quiz.");
        }
        if (!question.isValidAnswer(answer)) {
            throw new InvalidAnswerException("\"" + answer + "\" is not a valid answer for question "
                    + questionId + ".");
        }
        answers.put(questionId, answer.trim());
    }

    // Marks the whole attempt. Can only happen once.
    public int submit() throws DuplicateSubmissionException {
        if (submitted) {
            throw new DuplicateSubmissionException("This attempt has already been submitted.");
        }
        int total = 0;
        // Polymorphism: each question type calculates its own score.
        // An unanswered question gives null, which scores 0.
        for (Question q : quiz.getQuestions()) {
            total += q.calculateScore(answers.get(q.getQuestionId()));
        }
        score = total;
        submitted = true;
        return score;
    }

    private Question findQuestion(int questionId) {
        for (Question q : quiz.getQuestions()) {
            if (q.getQuestionId() == questionId) {
                return q;
            }
        }
        return null;
    }
    
    // The student's answer to one question, or null if it was not answered.
    public String getAnswer(int questionId) {
        return answers.get(questionId);
    }

    public int getScore() {
        return score;
    }

    public boolean isSubmitted() {
        return submitted;
    }

    public Student getStudent() {
        return student;
    }

    public Quiz getQuiz() {
        return quiz;
    }
}