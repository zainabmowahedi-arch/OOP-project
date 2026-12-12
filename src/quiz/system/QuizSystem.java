package quiz.system;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import quiz.exception.DuplicateSubmissionException;
import quiz.model.Quiz;
import quiz.model.QuizAttempt;
import quiz.model.Student;
import quiz.model.User;

// The logic of the program. It keeps all the data in collections,
// but knows nothing about files (FileHandler) or screens (QuizApp).
public class QuizSystem implements Serializable {
    private static final long serialVersionUID = 1L;

    private Map<String, User> users = new HashMap<>();                    // key = userId
    private Map<String, Quiz> quizzes = new LinkedHashMap<>();            // key = quizId, keeps creation order
    private List<QuizAttempt> attempts = new ArrayList<>();               // every submitted attempt
    private Map<String, Set<String>> quizTakers = new HashMap<>();        // quizId -> IDs of students who took it
    private Map<String, List<QuizAttempt>> leaderboard = new HashMap<>(); // quizId -> all its attempts

    // ---------- Users ----------

    public void addUser(User u) {
        if (u == null) {
            throw new IllegalArgumentException("User cannot be empty.");
        }
        if (users.containsKey(u.getUserId())) {
            throw new IllegalArgumentException("A user with ID " + u.getUserId() + " already exists.");
        }
        users.put(u.getUserId(), u);
    }

    public User findUser(String userId) {
        return users.get(userId); // returns null if not found
    }

    // Returns the user only if the ID exists AND the password is right.
    public User login(String userId, String password) {
        User u = users.get(userId);
        if (u != null && u.checkPassword(password)) {
            return u;
        }
        return null;
    }

    // Polymorphism: one loop, and each user type shows its own information.
    public void showAllUsers() {
        for (User u : users.values()) {
            u.displayInfo();
        }
    }

    // ---------- Quizzes ----------

    public void addQuiz(Quiz q) {
        if (q == null) {
            throw new IllegalArgumentException("Quiz cannot be empty.");
        }
        if (quizzes.containsKey(q.getQuizId())) {
            throw new IllegalArgumentException("A quiz with ID " + q.getQuizId() + " already exists.");
        }
        quizzes.put(q.getQuizId(), q);
    }

    public Quiz getQuiz(String quizId) {
        return quizzes.get(quizId);
    }

    public List<Quiz> getAllQuizzes() {
        return new ArrayList<>(quizzes.values());
    }

    // Returns true if the quiz was found and deleted.
    public boolean deleteQuiz(String quizId) {
        if (quizzes.remove(quizId) == null) {
            return false;
        }
        leaderboard.remove(quizId);
        quizTakers.remove(quizId);
        return true;
    }

    // Finds the first quiz whose title contains the keyword (not case-sensitive).
    public Quiz searchQuiz(String title) {
        if (title == null || title.isBlank()) {
            return null;
        }
        String keyword = title.trim().toLowerCase();
        for (Quiz q : quizzes.values()) {
            if (q.getTitle().toLowerCase().contains(keyword)) {
                return q;
            }
        }
        return null;
    }

    // ---------- Attempts ----------

    // Saves a finished attempt. Retakes are allowed, but the SAME attempt
    // object can only be submitted once.
    public void submitAttempt(QuizAttempt a) throws DuplicateSubmissionException {
        if (a == null) {
            throw new IllegalArgumentException("Attempt cannot be empty.");
        }
        if (a.isSubmitted()) {
            throw new DuplicateSubmissionException("This attempt has already been submitted.");
        }
        a.submit(); // calculates the score
        attempts.add(a);

        String quizId = a.getQuiz().getQuizId();

        // The HashSet counts each student only once, even after many retakes.
        Set<String> takers = quizTakers.get(quizId);
        if (takers == null) {
            takers = new HashSet<>();
            quizTakers.put(quizId, takers);
        }
        takers.add(a.getStudent().getUserId());

        List<QuizAttempt> board = leaderboard.get(quizId);
        if (board == null) {
            board = new ArrayList<>();
            leaderboard.put(quizId, board);
        }
        board.add(a);
    }

    public boolean hasTaken(String studentId, String quizId) {
        Set<String> takers = quizTakers.get(quizId);
        return takers != null && takers.contains(studentId);
    }

    // How many different students took this quiz.
    public int getStudentCount(String quizId) {
        Set<String> takers = quizTakers.get(quizId);
        return (takers == null) ? 0 : takers.size();
    }

    // How many attempts this quiz has in total (overloaded method).
    public int getAttemptCount(String quizId) {
        List<QuizAttempt> board = leaderboard.get(quizId);
        return (board == null) ? 0 : board.size();
    }

    // How many attempts ONE student made at this quiz (overloaded method).
    public int getAttemptCount(Student s, String quizId) {
        int count = 0;
        for (QuizAttempt a : attempts) {
            if (a.getStudent().getUserId().equals(s.getUserId())
                    && a.getQuiz().getQuizId().equals(quizId)) {
                count++;
            }
        }
        return count;
    }

    // The best attempt of each student, highest score first.
    public List<QuizAttempt> getLeaderboard(String quizId) {
        List<QuizAttempt> all = leaderboard.get(quizId);
        if (all == null) {
            return Collections.emptyList();
        }
        Map<String, QuizAttempt> best = new HashMap<>();   // studentId -> best attempt
        for (QuizAttempt a : all) {
            String id = a.getStudent().getUserId();
            QuizAttempt current = best.get(id);
            if (current == null || a.getScore() > current.getScore()) {
                best.put(id, a);
            }
        }
        List<QuizAttempt> board = new ArrayList<>(best.values());
        board.sort(Comparator.comparingInt(QuizAttempt::getScore).reversed());
        return board;
    }

    // All attempts of one student, oldest first.
    public List<QuizAttempt> getAttemptsOf(Student s) {
        List<QuizAttempt> result = new ArrayList<>();
        for (QuizAttempt a : attempts) {
            if (a.getStudent().getUserId().equals(s.getUserId())) {
                result.add(a);
            }
        }
        return result;
    }

    // The most recent attempt of one student at one quiz, or null.
    public QuizAttempt getLatestAttempt(Student s, String quizId) {
        QuizAttempt latest = null;
        for (QuizAttempt a : attempts) {
            if (a.getStudent().getUserId().equals(s.getUserId())
                    && a.getQuiz().getQuizId().equals(quizId)) {
                latest = a;
            }
        }
        return latest;
    }
}