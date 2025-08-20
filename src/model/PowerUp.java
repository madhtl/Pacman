package model;

public class PowerUp extends Entity {
    private final PowerUpType type;

    public PowerUp(int row, int col, PowerUpType type) {
        super(row, col);
        this.type = type;
    }

    public PowerUpType getType() {
        return type;
    }
}
