package model;

import java.awt.Image;

public class AnimatedEntity extends Entity {
    private SpriteAnimator animator;
    private SpriteAnimator frightenedAnimator;
    private SpriteAnimator eatenAnimator;
    private int currentDirRow = 0;
    private int currentDirCol = 1; // Default to facing right
    private boolean isFrightened = false;
    private boolean isEaten = false;
    

    public AnimatedEntity(int row, int col, char type, SpriteAnimator animator,  SpriteAnimator frightenedAnimator,  SpriteAnimator eatenAnimator) {
        super(row, col, type);
        this.animator = animator;
        this.frightenedAnimator = frightenedAnimator;
        this.eatenAnimator = eatenAnimator;
        // Initialize with default direction frames
        setCurrentDirection(currentDirRow, currentDirCol);
    }

    public Image getCurrentSprite() {
        if (isEaten) {
            return eatenAnimator.getCurrentFrame();
        } else if (isFrightened) {
            return frightenedAnimator.getCurrentFrame();
        }
        return animator.getCurrentFrame();
    }
    public void setEaten(boolean eaten) {
        this.isEaten = eaten;
        if (eaten) {
            this.isFrightened = false;
            updateEatenAnimation();
        }
    }
    public void setFrightened(boolean frightened) {
        if (frightenedAnimator == null) return; // Pacman can't be frightened
        this.isFrightened = frightened;
        if (frightened) {
            frightenedAnimator.setFrameRange(0, 1); // Use 2-frame animation for frightened state
        } else {
            setCurrentDirection(currentDirRow, currentDirCol); // Restore normal animation
        }
    }

    public void update() {
        animator.update();
    }

    public SpriteAnimator getAnimator() {
        return animator;
    }

    public void setCurrentDirection(int rowDir, int colDir) {
        this.currentDirRow = rowDir;
        this.currentDirCol = colDir;
        if (!isEaten && !isFrightened) {
            // Normal ghost animation
            if (colDir == 1) { // Right
                animator.setFrameRange(0, 3);
            } else if (colDir == -1) { // Left
                animator.setFrameRange(4, 7);
            } else if (rowDir == -1) { // Up
                animator.setFrameRange(8, 11);
            } else if (rowDir == 1) { // Down
                animator.setFrameRange(12, 15);
            }
        } else if (isEaten) {
            updateEatenAnimation();
        }
    }

    public int[] getCurrentDirection() {
        return new int[]{currentDirRow, currentDirCol};
    }
    public boolean isEaten() {
        return isEaten;
    }
    private void updateEatenAnimation() {
        if (currentDirRow == -1) { // Up
            eatenAnimator.setFrameRange(0, 0); // Eyes up
        } else if (currentDirRow == 1) { // Down
            eatenAnimator.setFrameRange(1, 1); // Eyes down
        } else if (currentDirCol == -1) { // Left
            eatenAnimator.setFrameRange(2, 2); // Eyes left
        } else { // Right
            eatenAnimator.setFrameRange(3, 3); // Eyes right
        }
    }
}