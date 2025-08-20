package controller;

import model.GameBoard;
import view.GameView;
import threads.*;

public class ThreadManager {
    private final GameLoopThread gameLoopThread;
    private final AnimationThread animationThread;
    private PowerUpSpawnThread powerUpSpawnThread;
    private GameBoard board;
    private boolean running = false;

    public ThreadManager(GameBoard board, GameView view) {
        this.gameLoopThread = new GameLoopThread(board, view);
        this.animationThread = new AnimationThread(view);
    }

    public synchronized void startAllThreads() {
        if (running) return;
        
        running = true;
        gameLoopThread.start();
        animationThread.start();
        powerUpSpawnThread = new PowerUpSpawnThread(board);
        powerUpSpawnThread.start();

    }

    public synchronized void stopAllThreads() {
        if (!running) return;
        
        running = false;
        gameLoopThread.stopLoop();
        animationThread.stopAnimation();
        if (powerUpSpawnThread != null) powerUpSpawnThread.stopThread();

        
        try {
            gameLoopThread.join(100);
            animationThread.join(100);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
    public synchronized void pauseAllThreads() {
        if (gameLoopThread != null) {
            gameLoopThread.pauseLoop();
        }
        if (animationThread != null) {
            animationThread.pauseAnimation();
        }
    }

    public synchronized void resumeAllThreads() {
        if (gameLoopThread != null) {
            gameLoopThread.resumeLoop();
        }
        if (animationThread != null) {
            animationThread.resumeAnimation();
        }
    }

}