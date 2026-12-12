package quiz.model;

import java.io.Serializable;
import java.util.List;

// The contract: every kind of quiz must be able to do these things.
public interface Quiz extends Serializable {

    String getQuizId();

    String getTitle();

    void addQuestion(Question q);

    List<Question> getQuestions();

    int getTotalPoints();
}