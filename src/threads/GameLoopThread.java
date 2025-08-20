package threads;
import javax.swing.SwingUtilities;

import model.*;
import view.GameView;
import view.*;

public class GameLoopThread extends Thread {
    private volatile boolean running = true;
    private final GameBoard board;
    private final GameView view;
    private long lastTime;
    private volatile boolean paused = false;
    private final Object pauseLock = new Object();

    public GameLoopThread(GameBoard board, GameView view) {
        this.board = board;
        this.view = view;
        this.lastTime = System.currentTimeMillis();
    }

    @Override
    public void run() {
        long lastTime = System.nanoTime();
        double nsPerUpdate = 1000000000.0 / 60.0;
        
        while (running) {
            synchronized (pauseLock) {
                if (paused) {
                    try {
                        pauseLock.wait();
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        break;
                    }
                }
            }

            long now = System.nanoTime();
            long deltaTime = now - lastTime;
            
            if (board.getGameState() == GameBoard.GameState.PLAYING) {
                board.updateGame(deltaTime / 1000000);
                view.updateScoreDisplay(board.getScore(), board.getHighScore());
                
                if (board.getGameState() == GameBoard.GameState.GAME_OVER) {
                    view.showGameOver();
                    break;
                }
                
                if (board.getGameState() == GameBoard.GameState.LEVEL_COMPLETE) {
                    view.showLevelComplete();
                    break;
                }
            }
            
            lastTime = now;
            
            try {
                Thread.sleep(2);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
    }
    public void stopLoop() {
        running = false;
    }
    public void pauseLoop() {
        paused = true;
    }

    public void resumeLoop() {
        synchronized (pauseLock) {
            paused = false;
            pauseLock.notifyAll();
        }
    }
}