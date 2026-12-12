package quiz.app;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Base64;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import javafx.application.Application;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.PasswordField;
import javafx.scene.control.RadioButton;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Separator;
import javafx.scene.control.TextField;
import javafx.scene.control.Toggle;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import quiz.exception.DuplicateSubmissionException;
import quiz.exception.InvalidAnswerException;
import quiz.model.MultipleChoiceQuestion;
import quiz.model.Professor;
import quiz.model.Question;
import quiz.model.Quiz;
import quiz.model.QuizAttempt;
import quiz.model.Student;
import quiz.model.TrueFalseQuestion;
import quiz.model.User;
import quiz.storage.FileHandler;
import quiz.system.QuizSystem;

// The JavaFX window (View). It only shows screens and passes the user's
// actions to QuizSystem. Saving and loading are done by FileHandler.
// Colours and shapes are in the Theme class.
public class QuizApp extends Application {

    private QuizSystem system;
    private final FileHandler fileHandler = new FileHandler();
    private String startupMessage = "";
    private Stage stage;
    private Scene scene;

    // ---------- JavaFX life cycle ----------

    // Runs before the window opens: load the saved data.
    @Override
    public void init() {
        try {
            system = fileHandler.loadData();
        } catch (IOException | ClassNotFoundException e) {
            system = new QuizSystem();
            startupMessage = "Saved data could not be loaded, starting with empty data.";
        }
    }

    @Override
    public void start(Stage primaryStage) {
        stage = primaryStage;
        stage.setTitle("Online Quiz and Trivia Game");
        showLoginScreen(startupMessage);
        stage.show();
    }

    // Runs when the window is closed: save all data.
    @Override
    public void stop() {
        try {
            fileHandler.saveData(system);
            System.out.println("Data saved to quizdata.dat");
        } catch (IOException e) {
            System.out.println("Could not save data: " + e.getMessage());
        }
    }

    // ---------- Small helpers for building screens ----------

    // Puts the content in a white card in the middle of a soft blue page.
    private void setScreen(Region content, double maxWidth) {
        content.getStyleClass().add("card");
        content.setMaxWidth(maxWidth);
        VBox page = new VBox(content);
        page.setAlignment(Pos.TOP_CENTER);
        page.getStyleClass().add("page");
        ScrollPane scroll = new ScrollPane(page);
        scroll.setFitToWidth(true);
        scroll.getStyleClass().add("page-scroll");

        if (scene == null) {
            scene = new Scene(scroll, 1100, 740);
            // Load the design from the Theme class (always found, no file needed).
            String encoded = Base64.getEncoder().encodeToString(Theme.CSS.getBytes(StandardCharsets.UTF_8));
            scene.getStylesheets().add("data:text/css;base64," + encoded);
            stage.setScene(scene);
        } else {
            scene.setRoot(scroll);
        }
    }

    private Label label(String text, String styleClass) {
        Label l = new Label(text);
        l.getStyleClass().add(styleClass);
        l.setWrapText(true);
        return l;
    }

    private Button button(String text, String styleClass) {
        Button b = new Button(text);
        b.getStyleClass().add(styleClass);
        return b;
    }

    private TextField field(String prompt) {
        TextField f = new TextField();
        f.setPromptText(prompt);
        return f;
    }

    // Shows dots instead of the letters typed.
    private PasswordField passwordField(String prompt) {
        PasswordField f = new PasswordField();
        f.setPromptText(prompt);
        return f;
    }

    // A row of controls; text fields in the row share the free space.
    private HBox row(Node... nodes) {
        HBox h = new HBox(10, nodes);
        h.setAlignment(Pos.CENTER_LEFT);
        for (Node n : nodes) {
            if (n instanceof TextField) {
                HBox.setHgrow(n, Priority.ALWAYS);
            }
        }
        return h;
    }

    // Title + subtitle on the left, an optional button on the right.
    private HBox header(String title, String subtitle, Button right) {
        VBox texts = new VBox(2, label(title, "title"), label(subtitle, "subtitle"));
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox box = new HBox(12, texts, spacer);
        if (right != null) {
            box.getChildren().add(right);
        }
        box.setAlignment(Pos.CENTER_LEFT);
        return box;
    }

    // A message box that stays hidden until there is something to say.
    private Label newStatus() {
        Label l = new Label();
        l.getStyleClass().add("status");
        l.setWrapText(true);
        l.setMaxWidth(Double.MAX_VALUE);
        l.managedProperty().bind(l.visibleProperty());
        l.setVisible(false);
        return l;
    }

    private void showOk(Label status, String text) {
        showStatus(status, "✅  " + text, "status-ok");
    }

    private void showError(Label status, String text) {
        showStatus(status, "⚠  " + text, "status-error");
    }

    private void showStatus(Label status, String text, String styleClass) {
        status.setText(text);
        status.getStyleClass().removeAll("status-ok", "status-error");
        status.getStyleClass().add(styleClass);
        status.setVisible(true);
    }

    private String plural(int n, String word) {
        return n + " " + word + (n == 1 ? "" : "s");
    }

    private String describe(Quiz q) {
        int students = system.getStudentCount(q.getQuizId());
        return "📘  " + q.getQuizId() + "  ·  " + q.getTitle() + "     (" + plural(q.getQuestions().size(), "question")
                + " · " + q.getTotalPoints() + " points · 👥 " + plural(students, "student") + ")";
    }

    private ListView<String> quizListView(double height) {
        ListView<String> list = new ListView<>();
        list.setPrefHeight(height);
        list.setPlaceholder(new Label("No quizzes yet"));
        refreshQuizList(list);
        return list;
    }

    private void refreshQuizList(ListView<String> list) {
        list.getItems().clear();
        for (Quiz q : system.getAllQuizzes()) {
            list.getItems().add(describe(q));
        }
    }

    private Quiz selectedQuiz(ListView<String> list) {
        int index = list.getSelectionModel().getSelectedIndex();
        if (index < 0) {
            return null;
        }
        return system.getAllQuizzes().get(index);
    }

    // Which attempt number this was for the student (1, 2, 3 ...).
    private int attemptNumber(Student student, QuizAttempt attempt) {
        int n = 0;
        for (QuizAttempt a : system.getAttemptsOf(student)) {
            if (a.getQuiz().getQuizId().equals(attempt.getQuiz().getQuizId())) {
                n++;
                if (a == attempt) {
                    return n;
                }
            }
        }
        return n;
    }

    // ---------- Login and registration ----------

    private void showLoginScreen(String message) {
        Label status = newStatus();
        if (message != null && !message.isEmpty()) {
            showError(status, message);
        }

        VBox top = new VBox(4,
                label("🎓", "logo"),
                label("Online Quiz & Trivia Game", "title"),
                label("Practice, play and track your progress", "subtitle"));
        top.setAlignment(Pos.CENTER);

        TextField loginId = field("Your user ID, e.g. S1");
        PasswordField loginPw = passwordField("Password");
        Button loginButton = button("Log in  ➜", "primary");
        loginButton.setMaxWidth(Double.MAX_VALUE);
        loginButton.setOnAction(e -> {
            String id = loginId.getText().trim();
            User u = system.login(id, loginPw.getText());
            if (u == null) {
                if (system.findUser(id) == null) {
                    showError(status, "No user with this ID. Please register first.");
                } else {
                    showError(status, "Wrong password. Please try again.");
                }
                loginPw.clear();
            } else if (u instanceof Professor p) {
                showProfessorScreen(p);
            } else if (u instanceof Student s) {
                showStudentScreen(s);
            }
        });
        loginId.setOnAction(e -> loginPw.requestFocus());   // Enter moves to the password
        loginPw.setOnAction(e -> loginButton.fire());       // Enter logs in

        TextField regId = field("New user ID, e.g. S3");
        TextField regName = field("Full name");
        PasswordField regPw = passwordField("Password (at least 4 characters)");
        PasswordField regPw2 = passwordField("Type the password again");
        ComboBox<String> role = new ComboBox<>();
        role.getItems().addAll("Student", "Professor");
        role.setValue("Student");
        role.setMaxWidth(Double.MAX_VALUE);
        Button registerButton = button("Create account", "secondary");
        registerButton.setMaxWidth(Double.MAX_VALUE);
        registerButton.setOnAction(e -> {
            if (!regPw.getText().equals(regPw2.getText())) {
                showError(status, "The two passwords do not match.");
                return;
            }
            try {
                String id = regId.getText().trim();
                String name = regName.getText().trim();
                User u = role.getValue().equals("Professor")
                        ? new Professor(id, name, regPw.getText())
                        : new Student(id, name, regPw.getText());
                system.addUser(u);
                showOk(status, "Registered " + u.getName() + ". You can log in now with your ID and password.");
                regId.clear();
                regName.clear();
                regPw.clear();
                regPw2.clear();
            } catch (IllegalArgumentException ex) {
                showError(status, ex.getMessage());
            }
        });

        VBox root = new VBox(14,
                top,
                status,
                new Separator(),
                label("👤  Log in", "section-title"), loginId, loginPw, loginButton,
                new Separator(),
                label("✨  New here? Create an account", "section-title"),
                regId, regName, regPw, regPw2, role, registerButton);
        setScreen(root, 480);
    }
    
    // ---------- Professor ----------

    private void showProfessorScreen(Professor prof) {
        Label status = newStatus();
        Button logout = button("Log out", "secondary");
        logout.setOnAction(e -> showLoginScreen(""));

        ListView<String> quizList = quizListView(230);

        ComboBox<String> type = new ComboBox<>();
        type.getItems().addAll("Multiple choice", "True / false");
        type.setValue("Multiple choice");
        TextField qId = field("Question ID (number)");
        TextField qPoints = field("Points (number)");
        TextField qText = field("Question text");
        TextField optA = field("Option A");
        TextField optB = field("Option B");
        TextField optC = field("Option C (optional)");
        TextField optD = field("Option D (optional)");
        TextField correct = field("Correct answer: A-D, or true / false");

        // The questions already in the selected quiz
        Label questionsTitle = label("📋  Questions in the selected quiz", "section-title");
        ListView<String> questionList = new ListView<>();
        questionList.setPrefHeight(170);
        questionList.setPlaceholder(new Label("Select a quiz on the left to see its questions"));

        Runnable showQuestions = () -> {
            questionList.getItems().clear();
            Quiz q = selectedQuiz(quizList);
            if (q == null) {
                questionsTitle.setText("📋  Questions in the selected quiz");
                return;
            }
            int maxId = 0;
            for (Question qn : q.getQuestions()) {
                String kind = (qn instanceof MultipleChoiceQuestion) ? "multiple choice" : "true / false";
                questionList.getItems().add("Q" + qn.getQuestionId() + ".  " + qn.getText()
                        + "     (" + kind + " · " + plural(qn.getPoints(), "point") + ")");
                maxId = Math.max(maxId, qn.getQuestionId());
            }
            questionsTitle.setText("📋  Questions in \"" + q.getTitle() + "\"  (" + q.getQuestions().size() + ")");
            qId.setText(String.valueOf(maxId + 1));   // suggest the next free question ID
        };
        quizList.getSelectionModel().selectedIndexProperty().addListener((obs, oldIndex, newIndex) -> showQuestions.run());

        TextField searchField = field("🔍  Search a quiz by title");
        Button searchButton = button("Search", "secondary");
        searchButton.setOnAction(e -> {
            Quiz found = system.searchQuiz(searchField.getText());
            if (found == null) {
                showError(status, "No quiz found.");
            } else {
                quizList.getSelectionModel().select(system.getAllQuizzes().indexOf(found));
                showOk(status, "Found: " + found.getTitle() + "  ·  "
                        + plural(system.getStudentCount(found.getQuizId()), "student") + " took it.");
            }
        });
        searchField.setOnAction(e -> searchButton.fire());

        Button deleteButton = button("🗑  Delete quiz", "danger");
        deleteButton.setOnAction(e -> {
            Quiz q = selectedQuiz(quizList);
            if (q == null) {
                showError(status, "Select a quiz first.");
            } else {
                system.deleteQuiz(q.getQuizId());
                refreshQuizList(quizList);
                showQuestions.run();
                showOk(status, "Quiz \"" + q.getTitle() + "\" deleted.");
            }
        });

        Button resultsButton = button("📊  Results", "secondary");
        resultsButton.setOnAction(e -> {
            Quiz q = selectedQuiz(quizList);
            if (q == null) {
                showError(status, "Select a quiz first.");
            } else {
                showQuizResults(prof, q);
            }
        });

        Button boardButton = button("🏆  Leaderboard", "secondary");
        boardButton.setOnAction(e -> {
            Quiz q = selectedQuiz(quizList);
            if (q == null) {
                showError(status, "Select a quiz first.");
            } else {
                showLeaderboard(q, () -> showProfessorScreen(prof));
            }
        });

        TextField quizId = field("Quiz ID, e.g. Q2");
        TextField quizTitle = field("Quiz title");
        Button createButton = button("➕  Create quiz", "primary");
        createButton.setOnAction(e -> {
            try {
                Quiz q = prof.createQuiz(quizId.getText().trim(), quizTitle.getText().trim());
                system.addQuiz(q);
                refreshQuizList(quizList);
                quizList.getSelectionModel().selectLast();   // select the new quiz, ready for questions
                showOk(status, "Quiz \"" + q.getTitle() + "\" created. Now add as many questions as you like.");
                quizId.clear();
                quizTitle.clear();
            } catch (IllegalArgumentException ex) {
                showError(status, ex.getMessage());
            }
        });

        Button addQuestionButton = button("❓  Add question", "primary");
        addQuestionButton.setMaxWidth(Double.MAX_VALUE);
        addQuestionButton.setOnAction(e -> {
            Quiz q = selectedQuiz(quizList);
            if (q == null) {
                showError(status, "Select a quiz in the list first.");
                return;
            }
            int selectedIndex = quizList.getSelectionModel().getSelectedIndex();
            try {
                int id = Integer.parseInt(qId.getText().trim());
                int points = Integer.parseInt(qPoints.getText().trim());
                Question question;
                if (type.getValue().equals("Multiple choice")) {
                    List<String> options = new ArrayList<>();
                    for (TextField f : List.of(optA, optB, optC, optD)) {
                        if (!f.getText().isBlank()) {
                            options.add(f.getText().trim());
                        }
                    }
                    String c = correct.getText().trim();
                    if (c.length() != 1) {
                        throw new IllegalArgumentException("Correct answer must be one letter, e.g. B.");
                    }
                    question = new MultipleChoiceQuestion(id, qText.getText(), points, options, c.charAt(0));
                } else {
                    String c = correct.getText().trim().toLowerCase();
                    if (!c.equals("true") && !c.equals("false")) {
                        throw new IllegalArgumentException("Correct answer must be true or false.");
                    }
                    question = new TrueFalseQuestion(id, qText.getText(), points, Boolean.parseBoolean(c));
                }
                prof.addQuestion(q, question);
                refreshQuizList(quizList);
                quizList.getSelectionModel().select(selectedIndex);
                for (TextField f : List.of(qId, qPoints, qText, optA, optB, optC, optD, correct)) {
                    f.clear();
                }
                showQuestions.run();   // update the list and suggest the next ID
                showOk(status, "Question " + id + " added to \"" + q.getTitle() + "\". "
                        + "It now has " + plural(q.getQuestions().size(), "question") + ". Add another one if you like.");
            } catch (NumberFormatException ex) {
                // Must come before IllegalArgumentException, because it is a subclass of it.
                showError(status, "Question ID and points must be whole numbers.");
            } catch (IllegalArgumentException ex) {
                showError(status, ex.getMessage());
            }
        });

        VBox left = new VBox(12,
                label("📚  Your quizzes", "section-title"),
                quizList,
                row(searchField, searchButton),
                row(deleteButton, resultsButton, boardButton),
                new Separator(),
                label("➕  Create a new quiz", "section-title"),
                quizId, quizTitle, createButton);
        VBox right = new VBox(12,
                questionsTitle,
                questionList,
                new Separator(),
                label("❓  Add a question", "section-title"),
                label("Add as many questions as you want, one after another.", "hint"),
                row(type, qId, qPoints),
                qText,
                row(optA, optB),
                row(optC, optD),
                correct,
                addQuestionButton);
        left.setPrefWidth(480);
        right.setPrefWidth(520);
        HBox columns = new HBox(28, left, right);
        HBox.setHgrow(left, Priority.ALWAYS);
        HBox.setHgrow(right, Priority.ALWAYS);

        VBox root = new VBox(16,
                header("👋  Welcome, " + prof.getName(), "Professor dashboard · create and manage quizzes", logout),
                status,
                columns);
        setScreen(root, 1150);
    }

    // ---------- Professor: who took the quiz ----------

    private void showQuizResults(Professor prof, Quiz quiz) {
        Button back = button("⬅  Back", "secondary");
        back.setOnAction(e -> showProfessorScreen(prof));

        String quizId = quiz.getQuizId();
        int students = system.getStudentCount(quizId);
        int attemptsTotal = system.getAttemptCount(quizId);

        VBox banner = new VBox(4,
                label("👥  Students who took this quiz", "score-text"),
                label(String.valueOf(students), "score-big"),
                label(plural(attemptsTotal, "attempt") + " in total", "score-text"));
        banner.setAlignment(Pos.CENTER);
        banner.getStyleClass().add("score-banner");

        TextField search = field("🔍  Search a student by name or ID");
        VBox rows = new VBox(8);
        List<QuizAttempt> best = system.getLeaderboard(quizId);

        Runnable fill = () -> {
            rows.getChildren().clear();
            String key = search.getText().trim().toLowerCase();
            int shown = 0;
            for (QuizAttempt a : best) {
                Student s = a.getStudent();
                boolean matches = key.isEmpty()
                        || s.getName().toLowerCase().contains(key)
                        || s.getUserId().toLowerCase().contains(key);
                if (!matches) {
                    continue;
                }
                int tries = system.getAttemptCount(s, quizId);
                Region spacer = new Region();
                HBox.setHgrow(spacer, Priority.ALWAYS);
                HBox r = new HBox(14,
                        label(s.getName(), "leader-name"),
                        label("ID " + s.getUserId(), "hint"),
                        spacer,
                        label(plural(tries, "attempt"), "hint"),
                        label("best " + a.getScore() + " / " + quiz.getTotalPoints(), "leader-score"));
                r.setAlignment(Pos.CENTER_LEFT);
                r.getStyleClass().add("leader-row");
                rows.getChildren().add(r);
                shown++;
            }
            if (shown == 0) {
                rows.getChildren().add(label(best.isEmpty()
                        ? "No student has taken this quiz yet."
                        : "No student matches your search.", "hint"));
            }
        };
        fill.run();
        search.textProperty().addListener((obs, oldText, newText) -> fill.run());

        VBox root = new VBox(16,
                header("📊  Results: " + quiz.getTitle(), "Who took this quiz and their best scores", back),
                banner,
                search,
                rows);
        setScreen(root, 800);
    }
    
    // ---------- Student ----------

    private void showStudentScreen(Student student) {
        Label status = newStatus();
        Button logout = button("Log out", "secondary");
        logout.setOnAction(e -> showLoginScreen(""));

        ListView<String> quizList = quizListView(230);

        VBox scoresBox = new VBox(6);
        scoresBox.getStyleClass().add("info-box");
        scoresBox.managedProperty().bind(scoresBox.visibleProperty());
        scoresBox.setVisible(false);

        Button startButton = button("▶  Start quiz", "primary");
        startButton.setOnAction(e -> {
            Quiz q = selectedQuiz(quizList);
            if (q == null) {
                showError(status, "Select a quiz first.");
            } else if (q.getQuestions().isEmpty()) {
                showError(status, "This quiz has no questions yet.");
            } else {
                showQuizScreen(student, q);
            }
        });

        Button scoresButton = button("📊  My scores", "secondary");
        scoresButton.setOnAction(e -> {
            scoresBox.getChildren().setAll(label("📊  My scores", "section-title"));
            List<QuizAttempt> mine = system.getAttemptsOf(student);
            if (mine.isEmpty()) {
                scoresBox.getChildren().add(label("You have not taken any quiz yet.", "hint"));
            } else {
                Map<String, Integer> counter = new HashMap<>();
                for (QuizAttempt a : mine) {
                    String qid = a.getQuiz().getQuizId();
                    int n = counter.getOrDefault(qid, 0) + 1;
                    counter.put(qid, n);
                    scoresBox.getChildren().add(new Label("•  " + a.getQuiz().getTitle() + "  (attempt " + n + "):  "
                            + a.getScore() + " / " + a.getQuiz().getTotalPoints()));
                }
            }
            scoresBox.setVisible(true);
        });

        Button boardButton = button("🏆  Leaderboard", "secondary");
        boardButton.setOnAction(e -> {
            Quiz q = selectedQuiz(quizList);
            if (q == null) {
                showError(status, "Select a quiz first.");
            } else {
                showLeaderboard(q, () -> showStudentScreen(student));
            }
        });

        Button reviewButton = button("📝  Review answers", "secondary");
        reviewButton.setOnAction(e -> {
            Quiz q = selectedQuiz(quizList);
            if (q == null) {
                showError(status, "Select a quiz first.");
                return;
            }
            QuizAttempt latest = system.getLatestAttempt(student, q.getQuizId());
            if (latest == null) {
                showError(status, "You have not taken \"" + q.getTitle() + "\" yet.");
            } else {
                showResultScreen(student, latest);
            }
        });

        VBox root = new VBox(14,
                header("👋  Welcome, " + student.getName(), "Pick a quiz and test your knowledge", logout),
                status,
                label("📚  Available quizzes", "section-title"),
                quizList,
                row(startButton, scoresButton, boardButton, reviewButton),
                scoresBox);
        setScreen(root, 900);
    }

    // ---------- Taking a quiz: click the answers ----------

    private void showQuizScreen(Student student, Quiz quiz) {
        QuizAttempt attempt = student.attemptQuiz(quiz);
        int attemptNo = system.getAttemptCount(student, quiz.getQuizId()) + 1;
        Label status = newStatus();
        VBox form = new VBox(14);
        Map<Integer, ToggleGroup> groups = new LinkedHashMap<>();

        for (Question question : quiz.getQuestions()) {
            VBox card = new VBox(6);
            card.getStyleClass().add("question-card");
            card.getChildren().add(label("Q" + question.getQuestionId() + ".  " + question.getText(),
                    "question-text"));
            card.getChildren().add(label("⭐  " + plural(question.getPoints(), "point"), "hint"));

            ToggleGroup group = new ToggleGroup();
            if (question instanceof MultipleChoiceQuestion mcq) {
                List<String> options = mcq.getOptions();
                for (int i = 0; i < options.size(); i++) {
                    String letter = String.valueOf((char) ('A' + i));
                    RadioButton rb = new RadioButton(letter + ")   " + options.get(i));
                    rb.setUserData(letter);
                    rb.setToggleGroup(group);
                    rb.setWrapText(true);
                    card.getChildren().add(rb);
                }
            } else {
                for (String value : List.of("true", "false")) {
                    RadioButton rb = new RadioButton(value.equals("true") ? "True" : "False");
                    rb.setUserData(value);
                    rb.setToggleGroup(group);
                    card.getChildren().add(rb);
                }
            }
            form.getChildren().add(card);
            groups.put(question.getQuestionId(), group);
        }

        Button cancelButton = button("Cancel", "secondary");
        cancelButton.setOnAction(e -> showStudentScreen(student));

        Button submitButton = button("Submit answers  ✔", "primary");
        submitButton.setOnAction(e -> {
            for (Map.Entry<Integer, ToggleGroup> entry : groups.entrySet()) {
                if (entry.getValue().getSelectedToggle() == null) {
                    showError(status, "Please answer every question before submitting. Question "
                            + entry.getKey() + " has no answer yet.");
                    return;
                }
            }
            try {
                for (Map.Entry<Integer, ToggleGroup> entry : groups.entrySet()) {
                    Toggle chosen = entry.getValue().getSelectedToggle();
                    attempt.answer(entry.getKey(), (String) chosen.getUserData());
                }
                system.submitAttempt(attempt);
                showResultScreen(student, attempt);
            } catch (InvalidAnswerException ex) {
                showError(status, ex.getMessage());
            } catch (DuplicateSubmissionException ex) {
                showError(status, ex.getMessage());
            }
        });

        VBox root = new VBox(16,
                header("📝  " + quiz.getTitle(),
                        "Attempt " + attemptNo + " · " + plural(quiz.getQuestions().size(), "question")
                                + " · " + quiz.getTotalPoints() + " points",
                        cancelButton),
                form,
                status,
                submitButton);
        setScreen(root, 900);
    }

    // ---------- Result: green = correct, red = wrong ----------

    private void showResultScreen(Student student, QuizAttempt attempt) {
        Quiz quiz = attempt.getQuiz();
        int total = quiz.getTotalPoints();
        int correctCount = 0;
        VBox rows = new VBox(12);

        for (Question q : quiz.getQuestions()) {
            String given = attempt.getAnswer(q.getQuestionId());
            int earned = q.calculateScore(given);
            boolean right = earned > 0;
            if (right) {
                correctCount++;
            }

            VBox box = new VBox(6);
            box.getStyleClass().add(right ? "answer-correct" : "answer-wrong");
            box.getChildren().add(label("Q" + q.getQuestionId() + ".  " + q.getText(), "question-text"));

            List<String> values = new ArrayList<>();
            List<String> texts = new ArrayList<>();
            if (q instanceof MultipleChoiceQuestion mcq) {
                List<String> options = mcq.getOptions();
                for (int i = 0; i < options.size(); i++) {
                    String letter = String.valueOf((char) ('A' + i));
                    values.add(letter);
                    texts.add(letter + ")   " + options.get(i));
                }
            } else {
                values.add("true");
                texts.add("True");
                values.add("false");
                texts.add("False");
            }

            for (int i = 0; i < values.size(); i++) {
                String v = values.get(i);
                boolean isCorrect = q.calculateScore(v) > 0;
                boolean chosen = given != null && v.equalsIgnoreCase(given.trim());
                Label option;
                if (isCorrect) {
                    option = label("✔   " + texts.get(i) + (chosen ? "      — your answer" : "      — correct answer"),
                            "opt-correct");
                } else if (chosen) {
                    option = label("✘   " + texts.get(i) + "      — your answer", "opt-wrong");
                } else {
                    option = label("      " + texts.get(i), "opt-neutral");
                }
                option.setMaxWidth(Double.MAX_VALUE);
                box.getChildren().add(option);
            }

            box.getChildren().add(right
                    ? label("✅  Correct  (+" + plural(earned, "point") + ")", "correct-text")
                    : label("❌  Wrong  (0 points)", "wrong-text"));
            rows.getChildren().add(box);
        }

        int percent = (total == 0) ? 0 : attempt.getScore() * 100 / total;
        String message;
        if (percent == 100) {
            message = "🎉  Excellent work!";
        } else if (percent >= 50) {
            message = "👍  Good job!";
        } else {
            message = "💪  Keep practicing!";
        }

        VBox banner = new VBox(4,
                label(message, "score-text"),
                label(attempt.getScore() + " / " + total, "score-big"),
                label(percent + "%  ·  " + correctCount + " of " + quiz.getQuestions().size()
                        + " questions correct", "score-text"));
        banner.setAlignment(Pos.CENTER);
        banner.getStyleClass().add("score-banner");

        Button back = button("⬅  Back to my quizzes", "primary");
        back.setOnAction(e -> showStudentScreen(student));

        VBox root = new VBox(16,
                header("📋  Result: " + quiz.getTitle(),
                        student.getName() + "  ·  attempt " + attemptNumber(student, attempt), null),
                banner,
                rows,
                back);
        setScreen(root, 900);
    }

    // ---------- Leaderboard: best score of each student ----------

    private void showLeaderboard(Quiz quiz, Runnable back) {
        Button backButton = button("⬅  Back", "secondary");
        backButton.setOnAction(e -> back.run());

        VBox rows = new VBox(8);
        List<QuizAttempt> board = system.getLeaderboard(quiz.getQuizId());
        if (board.isEmpty()) {
            rows.getChildren().add(label("No attempts yet. Be the first! 🚀", "hint"));
        } else {
            int rank = 1;
            for (QuizAttempt a : board) {
                String medal;
                if (rank == 1) {
                    medal = "🥇";
                } else if (rank == 2) {
                    medal = "🥈";
                } else if (rank == 3) {
                    medal = "🥉";
                } else {
                    medal = rank + ".";
                }
                Region spacer = new Region();
                HBox.setHgrow(spacer, Priority.ALWAYS);
                HBox r = new HBox(12,
                        label(medal, "medal"),
                        label(a.getStudent().getName(), "leader-name"),
                        spacer,
                        label(a.getScore() + " / " + quiz.getTotalPoints(), "leader-score"));
                r.setAlignment(Pos.CENTER_LEFT);
                r.getStyleClass().add("leader-row");
                if (rank <= 3) {
                    r.getStyleClass().add("leader-top");
                }
                rows.getChildren().add(r);
                rank++;
            }
        }

        VBox root = new VBox(16,
                header("🏆  Leaderboard", quiz.getTitle() + "  ·  best score of each student", backButton),
                rows);
        setScreen(root, 700);
    }

    public static void main(String[] args) {
        launch(args);
    }
}