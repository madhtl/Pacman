package model;

public class Player {
    private int row;
    private int col;
    private int lives;
    private int score;
    private double speedMultiplier;

    public Player(int startRow, int startCol) {
        this.row = startRow;
        this.col = startCol;
        this.lives = 3;
        this.score = 0;
        this.speedMultiplier = 1.0;
    }

    public int getRow() {
        return row;
    }

    public int getCol() {
        return col;
    }

    public void moveTo(int row, int col) {
        this.row = row;
        this.col = col;
    }

    public int getLives() {
        return lives;
    }

    public void loseLife() {
        lives--;
    }

    public int getScore() {
        return score;
    }

    public void addScore(int points) {
        score += points;
    }

    public double getSpeedMultiplier() {
        return speedMultiplier;
    }

    public void setSpeedMultiplier(double speedMultiplier) {
        this.speedMultiplier = speedMultiplier;
    }
}
