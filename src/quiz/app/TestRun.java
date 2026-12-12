package quiz.app;

import java.io.IOException;
import java.util.List;

import quiz.exception.DuplicateSubmissionException;
import quiz.exception.InvalidAnswerException;
import quiz.model.MultipleChoiceQuestion;
import quiz.model.Professor;
import quiz.model.Question;
import quiz.model.Quiz;
import quiz.model.QuizAttempt;
import quiz.model.Student;
import quiz.model.TrueFalseQuestion;
import quiz.storage.FileHandler;
import quiz.system.QuizSystem;

// Console test of all classes. It also creates the sample data.
public class TestRun {

    public static void main(String[] args) {
        FileHandler fileHandler = new FileHandler();
        QuizSystem system;

        // 1. Load saved data (or start empty if there is no file yet)
        try {
            system = fileHandler.loadData();
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("Could not load saved data, starting empty: " + e.getMessage());
            system = new QuizSystem();
        }

        // 2. Create sample data only on the first run
        if (system.findUser("P1") == null) {
            System.out.println("First run: creating sample data.");
            Professor prof = new Professor("P1", "Dr. Rahman", "prof123");
            system.addUser(prof);
            system.addUser(new Student("S1", "Amina", "amina123"));
            system.addUser(new Student("S2", "Sara", "sara123"));

            Quiz quiz = prof.createQuiz("Q1", "Java Basics");
            prof.addQuestion(quiz, new MultipleChoiceQuestion(1,
                    "Which keyword creates a subclass?", 2,
                    List.of("implements", "extends", "super", "this"), 'B'));
            prof.addQuestion(quiz, new TrueFalseQuestion(2,
                    "An interface can have a constructor.", 1, false));
            system.addQuiz(quiz);
        } else {
            System.out.println("Loaded saved data from file.");
        }

        // 3. Polymorphism: each user type prints itself differently
        System.out.println("\n--- Users ---");
        system.showAllUsers();

        // 4. Passwords
        System.out.println("\n--- Login ---");
        System.out.println("S1 with a wrong password: "
                + (system.login("S1", "wrong") == null ? "rejected" : "accepted"));
        System.out.println("S1 with the right password: "
                + (system.login("S1", "amina123") == null ? "rejected" : "accepted"));

        // 5. Show the quiz
        Quiz q = system.getQuiz("Q1");
        System.out.println("\n--- Quiz: " + q.getTitle() + " (" + q.getTotalPoints() + " points) ---");
        for (Question question : q.getQuestions()) {
            question.display();
        }

        System.out.println("\n--- Attempts ---");
        Student amina = (Student) system.findUser("S1");
        Student sara = (Student) system.findUser("S2");

        // 6. Amina: one invalid answer, then correct answers
        QuizAttempt a1 = amina.attemptQuiz(q);
        try {
            a1.answer(1, "E"); // invalid: only A-D are allowed
        } catch (InvalidAnswerException e) {
            System.out.println("Error caught: " + e.getMessage());
        }
        try {
            a1.answer(1, "B");
            a1.answer(2, "false");
            system.submitAttempt(a1);
            System.out.println("Amina scored " + a1.getScore() + "/" + q.getTotalPoints());
        } catch (InvalidAnswerException | DuplicateSubmissionException e) {
            System.out.println("Error caught: " + e.getMessage());
        }

        // 7. Sara: wrong answers
        QuizAttempt a2 = sara.attemptQuiz(q);
        try {
            a2.answer(1, "A");
            a2.answer(2, "true");
            system.submitAttempt(a2);
            System.out.println("Sara scored " + a2.getScore() + "/" + q.getTotalPoints());
        } catch (InvalidAnswerException | DuplicateSubmissionException e) {
            System.out.println("Error caught: " + e.getMessage());
        }

        // 8. Sara retakes the quiz: allowed now
        QuizAttempt a3 = sara.attemptQuiz(q);
        try {
            a3.answer(1, "B");
            a3.answer(2, "true");
            system.submitAttempt(a3);
            System.out.println("Sara retook the quiz and scored " + a3.getScore() + "/" + q.getTotalPoints());
        } catch (InvalidAnswerException | DuplicateSubmissionException e) {
            System.out.println("Error caught: " + e.getMessage());
        }

        // 9. The SAME attempt cannot be submitted twice
        try {
            system.submitAttempt(a3);
        } catch (DuplicateSubmissionException e) {
            System.out.println("Error caught: " + e.getMessage());
        }

        // 10. Statistics for the professor
        System.out.println("\n--- Results of " + q.getTitle() + " ---");
        System.out.println("Students who took it: " + system.getStudentCount("Q1"));
        System.out.println("Attempts in total: " + system.getAttemptCount("Q1"));

        // 11. Leaderboard: best score of each student
        System.out.println("\n--- Leaderboard ---");
        int rank = 1;
        for (QuizAttempt a : system.getLeaderboard("Q1")) {
            System.out.println(rank + ". " + a.getStudent().getName() + " - " + a.getScore());
            rank++;
        }

        // 12. Save everything
        try {
            fileHandler.saveData(system);
            System.out.println("\nData saved to quizdata.dat");
        } catch (IOException e) {
            System.out.println("Could not save data: " + e.getMessage());
        }
    }
}