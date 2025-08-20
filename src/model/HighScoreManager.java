package model;

import java.io.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class HighScoreManager {
    private static final String HIGH_SCORE_FILE = "highscores.dat";
    private static final int MAX_SCORES = 10;

    public static void saveHighScore(int score) {
        try {
            List<Integer> scores = loadHighScores();
            scores.add(score);
            Collections.sort(scores, Collections.reverseOrder());
            
            // keep top scores and convert to a serializable ArrayList
            List<Integer> topScores = new ArrayList<>(
                scores.subList(0, Math.min(scores.size(), MAX_SCORES))
            );
            
            try (ObjectOutputStream oos = new ObjectOutputStream(
                new FileOutputStream(HIGH_SCORE_FILE))) {
                oos.writeObject(topScores);
            }
        } catch (IOException e) {
            System.err.println("Failed to save high scores: " + e.getMessage());
        }
    }

    public static List<Integer> loadHighScores() {
        File file = new File(HIGH_SCORE_FILE);
        if (!file.exists()) {
            return new ArrayList<>();
        }

        try (ObjectInputStream ois = new ObjectInputStream(
            new FileInputStream(HIGH_SCORE_FILE))) {
            return (List<Integer>) ois.readObject();
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("Failed to load high scores: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    public static int getHighestScore() {
        List<Integer> scores = loadHighScores();
        return scores.isEmpty() ? 0 : scores.get(0);
    }
}