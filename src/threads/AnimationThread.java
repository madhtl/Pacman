package threads;

import view.GameView;

public class AnimationThread extends Thread {
    private volatile boolean running = true;
    private final GameView view;
    private static final long ANIMATION_INTERVAL = 100; // 10 FPS for animations
    private volatile boolean paused = false;
    private final Object pauseLock = new Object();

    public AnimationThread(GameView view) {
        this.view = view;
        this.setName("AnimationThread");
    }

    @Override
    public void run() {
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

            view.updateAnimations();
            
            try {
                Thread.sleep(ANIMATION_INTERVAL);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
    }

    public void stopAnimation() {
        running = false;
    }
    public void pauseAnimation() {
        paused = true;
    }

    public void resumeAnimation() {
        synchronized (pauseLock) {
            paused = false;
            pauseLock.notifyAll();
        }
    }

}