package model;

import java.awt.Image;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import javax.swing.ImageIcon;
import java.io.IOException;

public class SpriteAnimator {
    private BufferedImage[] frames;
    private int currentFrame = 0;
    private int startFrame = 0;
    private int endFrame = 0;
    private long lastUpdateTime;
    private long frameInterval;

    public SpriteAnimator(String spriteSheetPath, int frameWidth, int frameHeight, 
                         int frameCount, long frameInterval) {
        this.frameInterval = frameInterval;
        this.lastUpdateTime = System.currentTimeMillis();
        
        try {
            // Load the sprite sheet as BufferedImage
            BufferedImage spriteSheet = ImageIO.read(getClass().getResource(spriteSheetPath));
            frames = new BufferedImage[frameCount];
            
            // Split the sprite sheet into individual frames
            for (int i = 0; i < frameCount; i++) {
                frames[i] = spriteSheet.getSubimage(
                    i * frameWidth, 0, frameWidth, frameHeight);
            }
            
            // Default to first frame range
            setFrameRange(0, 3);
        } catch (IOException e) {
            System.err.println("Error loading sprite sheet: " + e.getMessage());
            frames = new BufferedImage[1]; // Fallback empty frame
            frames[0] = new BufferedImage(frameWidth, frameHeight, BufferedImage.TYPE_INT_ARGB);
        }
    }

    public void setFrameRange(int start, int end) {
        // Ensure the range is valid
        if (start >= 0 && end < frames.length && start <= end) {
            this.startFrame = start;
            this.endFrame = end;
            this.currentFrame = start;
        } else {
            // Fallback to safe range
            this.startFrame = 0;
            this.endFrame = Math.min(3, frames.length-1);
            this.currentFrame = startFrame;
            System.err.println("Invalid frame range: " + start + "-" + end + 
                             ". Using default range: " + startFrame + "-" + endFrame);
        }
    }

    public Image getCurrentFrame() {
        return frames[currentFrame];
    }

    public void update() {
        long currentTime = System.currentTimeMillis();
        if (currentTime - lastUpdateTime > frameInterval) {
            currentFrame++;
            if (currentFrame > endFrame) {
                currentFrame = startFrame;
            }
            lastUpdateTime = currentTime;
        }
    }

    public int getFrameCount() {
        return frames.length;
    }
}