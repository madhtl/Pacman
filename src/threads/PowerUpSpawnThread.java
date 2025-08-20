package threads;

import model.GameBoard;
import model.PowerUp;
import model.PowerUpType;

import java.util.Random;

public class PowerUpSpawnThread extends Thread {
    private final GameBoard board;
    private final Random rand = new Random();
    private volatile boolean running = true;

    public PowerUpSpawnThread(GameBoard board) {
        this.board = board;
    }

    @Override
    public void run() {
        while (running) {
            try {
                Thread.sleep(5000); // wait 5 seconds
            } catch (InterruptedException e) {
                break;
            }

            if (rand.nextInt(100) < 25) { // 25% chance
                int row, col;

                // Try to find a random empty spot
                do {
                    row = rand.nextInt(board.getSize());
                    col = rand.nextInt(board.getWidth());
                } while (!board.isWalkable(row, col) || board.hasEntityAt(row, col));

                PowerUpType type = PowerUpType.values()[rand.nextInt(PowerUpType.values().length)];
                PowerUp powerUp = new PowerUp(row, col, type);
                board.addPowerUp(powerUp);
            }
        }
    }

    public void stopThread() {
        running = false;
        interrupt();
    }
}
