package quiz.storage;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;

import quiz.system.QuizSystem;

// The only class that reads and writes files.
// It saves the whole QuizSystem (users, quizzes, attempts, leaderboards) in one file.
public class FileHandler {

    private static final String FILE_NAME = "quizdata.dat";

    public void saveData(QuizSystem s) throws IOException {
        // try-with-resources closes the file automatically, even if an error happens.
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(FILE_NAME))) {
            out.writeObject(s);
        }
    }

    public QuizSystem loadData() throws IOException, ClassNotFoundException {
        File file = new File(FILE_NAME);
        // Edge case: first run, no saved file yet -> start with an empty system.
        if (!file.exists()) {
            return new QuizSystem();
        }
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(file))) {
            return (QuizSystem) in.readObject();
        }
    }
}