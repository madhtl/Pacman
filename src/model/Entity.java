package model;

public class Entity {
    private int row;
    private int col;
    private char type; // 'P' = Pac-Man, 'r' = red ghost etc

    public Entity(int row, int col, char type) {
        this.row = row;
        this.col = col;
        this.type = type;
    }

    public int getRow() { return row; }
    public int getCol() { return col; }
    public char getType() { return type; }

    public void setPosition(int row, int col) {
        this.row = row;
        this.col = col;
    }
}
