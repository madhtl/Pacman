package model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

import controller.ThreadManager;
import view.GameView;

public class GameBoard {
    // Game constants
    private static final long PACMAN_MOVE_INTERVAL = 150;
    private static final long GHOST_MOVE_INTERVAL = 400;
    private static final long FRIGHTENED_GHOST_INTERVAL = 600;
    private static final long SCATTER_DURATION = 7000;
    private static final long CHASE_DURATION = 20000;
    private static final long FRIGHTENED_DURATION = 10000;
    
    // Game state enums
    public enum GameState { READY, PLAYING, PAUSED, GAME_OVER, LEVEL_COMPLETE }
    public enum GhostMode { CHASE, SCATTER, FRIGHTENED }
    
    // Game board and entities
    private int[][] board;
    public List<AnimatedEntity> entities = new ArrayList<>();
    private Entity pacman;
    private ThreadManager threadmanager;
    private GameView view;
    
    // Game state
    private GameState gameState = GameState.READY;
    private GhostMode currentGhostMode = GhostMode.SCATTER;
    private int lives = 3;
    private int score = 0;
    private int highScore = 0;
    
    // Movement and timing
    private int pacmanDirRow = 0;
    private int pacmanDirCol = 1; // Start facing right
    private int queuedDirRow = 0;
    private int queuedDirCol = 1;
    private long modeTimer = 0;
    private long frightenedEndTime = 0;
    private long lastPacmanMoveTime = 0;
    private long lastGhostMoveTime = 0;
    
    // Ghost home positions
    private final int ghostStartRow = 9;
    private final int ghostStartCol = 9;

    // Tile map
    private final String[] tileMap = {
        "XXXXXXXXXXXXXXXXXXX",
        "X4       X       4X",
        "X XX XXX X XXX XX X",
        "X                 X",
        "X XX X XXXXX X XX X",
        "X    X       X    X",
        "XXXX XXXX XXXX XXXX",
        "XXXX X       X XXXX",
        "XXXX X XXrXX X XXXX",
        "O       bpo       O",
        "XXXX X XXXXX X XXXX",
        "XXXX X       X XXXX",
        "XXXX X XXXXX X XXXX",
        "X        X        X",
        "X XX XXX X XXX XX X",
        "X  X     P     X  X",
        "XX X X XXXXX X X XX",
        "X    X   X   X    X",
        "X XXXXXX X XXXXXX X",
        "X4               4X",
        "XXXXXXXXXXXXXXXXXXX" 
    };

    public GameBoard(int rows, int cols) {
        this.board = new int[rows][cols];
        generateMap(rows, cols);
        highScore = HighScoreManager.getHighestScore();
    }

    private void generateMap(int rows, int cols) {
        // Clear any existing entities
        entities.clear();
        
        // Initialize empty board
        for (int y = 0; y < rows; y++) {
            for (int x = 0; x < cols; x++) {
                // Borders are walls
                if (y == 0 || y == rows-1 || x == 0 || x == cols-1) {
                    board[y][x] = 1; // Wall
                } else {
                    board[y][x] = 2; // Food by default
                }
            }
        }
        
        // Add some maze walls (simplified pattern)
        Random rand = new Random();
        for (int y = 2; y < rows-2; y += 4) {
            for (int x = 2; x < cols-2; x += 4) {
                if (rand.nextBoolean()) {
                    // Vertical wall
                    for (int i = 0; i < 3 && y+i < rows-1; i++) {
                        board[y+i][x] = 1;
                    }
                } else {
                    // Horizontal wall
                    for (int i = 0; i < 3 && x+i < cols-1; i++) {
                        board[y][x+i] = 1;
                    }
                }
            }
        }
        
        // Add portals (one on each side)
        int midRow = rows / 2;
        int midCol = cols / 2;
        board[midRow][0] = 3; // Left portal
        board[midRow][cols-1] = 3; // Right portal
        
        // Add power pellets in corners
        board[1][1] = 4;
        board[1][cols-2] = 4;
        board[rows-2][1] = 4;
        board[rows-2][cols-2] = 4;
        
        // Place Pac-Man near center
        int pacmanRow = Math.min(Math.max(midRow, 1), rows-2);
        int pacmanCol = Math.min(Math.max(midCol, 1), cols-2);
        createPacman(pacmanRow, pacmanCol);
        
        // Place ghosts near center
        createGhost(pacmanRow-1, pacmanCol-1, 'r'); // Red
        createGhost(pacmanRow-1, pacmanCol+1, 'p'); // Pink
        createGhost(pacmanRow+1, pacmanCol-1, 'b'); // Blue
        createGhost(pacmanRow+1, pacmanCol+1, 'o'); // Orange
        
        // Ensure Pac-Man starting position is clear
        board[pacmanRow][pacmanCol] = 0;
    }


    private void loadMap() {
        for (int y = 0; y < tileMap.length; y++) {
            String line = tileMap[y];
            for (int x = 0; x < line.length(); x++) {
                char ch = line.charAt(x);
                switch (ch) {
                    case 'X': board[y][x] = 1; break; // wall
                    case ' ': board[y][x] = 2; break; // food
                    case 'O': board[y][x] = 3; break; // portal
                    case 'P': createPacman(y, x); break;
                    case '4': board[y][x] = 4; break; // power pellet
                    case 'r': case 'b': case 'p': case 'o': createGhost(y, x, ch); break;
                    default: board[y][x] = 0; break;
                }
            }
        }
    }

    private void createPacman(int y, int x) {
        board[y][x] = 0;
        SpriteAnimator pacmanAnimator = new SpriteAnimator("/resources/pacman.png", 32, 32, 16, 150);
        AnimatedEntity pacmanEntity = new AnimatedEntity(y, x, 'P', pacmanAnimator, null, null);
        entities.add(pacmanEntity);
        pacman = pacmanEntity;
    }

    private void createGhost(int y, int x, char type) {
        board[y][x] = 0;
        String path;
        String frightenedPath = "/resources/ghost_frightened.png";
        String eatenPath = "/resources/ghost_eaten.png";
        int[] initialDir = {0, 1};

        switch (type) {
            case 'r': path = "/resources/blinky.png"; break;
            case 'p': path = "/resources/pinky.png"; break;
            case 'b': path = "/resources/inky.png"; break;
            case 'o': path = "/resources/clyde.png"; break;
            default: throw new IllegalArgumentException("Invalid ghost type: " + type);
        }

        SpriteAnimator normalAnimator = new SpriteAnimator(path, 32, 32, 8, 150);
        SpriteAnimator frightenedAnimator = new SpriteAnimator(frightenedPath, 32, 32, 2, 150);
        SpriteAnimator eatenAnimator = new SpriteAnimator(eatenPath, 32, 32, 4, 150); // 4 frames for eyes moving
        
        AnimatedEntity ghost = new AnimatedEntity(y, x, type, normalAnimator, frightenedAnimator, eatenAnimator);
        ghost.setCurrentDirection(initialDir[0], initialDir[1]);
        entities.add(ghost);
    }
    // Game state management
    public GameState getGameState() { return gameState; }
    public void startGame() { 
        gameState = GameState.PLAYING; 
        if (threadmanager != null) {
            threadmanager.resumeAllThreads();
        }
    }
    public void pauseGame() { gameState = GameState.PAUSED; }
    public void resumeGame() { gameState = GameState.PLAYING; }
    public int getLives() { return lives; }

    private void loseLife() {
        lives--;
        if (lives <= 0) {
            gameState = GameState.GAME_OVER;
            pacmanDirRow = 0;
            pacmanDirCol = 0;
            queuedDirRow = 0;
            queuedDirCol = 0;
        } else {
            resetPositions();
            gameState = GameState.PLAYING;
        }
    }

    private void resetPositions() {
        pacman.setPosition(15, 9);
        for (AnimatedEntity entity : entities) {
            if (entity != pacman) {
                entity.setPosition(ghostStartRow, ghostStartCol);
            }
        }
    }
    public void setGameState(GameState state) {
        this.gameState = state;
    }

    private void setFrightenedMode() {
        currentGhostMode = GhostMode.FRIGHTENED;
        modeTimer = 0;
        
        for (AnimatedEntity ghost : entities) {
            if (ghost != pacman) {
                ((AnimatedEntity) ghost).setFrightened(true);
            }
        }
    }

    private void exitFrightenedMode() {
        for (AnimatedEntity ghost : entities) {
            if (ghost != pacman) {
                ghost.setFrightened(false);
            }
        }
        currentGhostMode = GhostMode.CHASE;
        modeTimer = 0;
    }

    private void updateGhostMode(long deltaTime) {
        long remaining = frightenedEndTime - System.currentTimeMillis();
        boolean shouldFlash = remaining < 3000 && remaining % 500 < 250;
        
        for (AnimatedEntity ghost : entities) {
            if (ghost != pacman && currentGhostMode == GhostMode.FRIGHTENED) {
                ghost.setFrightened(!shouldFlash);
            }
        }
        
        modeTimer += deltaTime;
        switch (currentGhostMode) {
            case SCATTER:
                if (modeTimer >= SCATTER_DURATION) {
                    currentGhostMode = GhostMode.CHASE;
                    modeTimer = 0;
                }
                break;
            case CHASE:
                if (modeTimer >= CHASE_DURATION) {
                    currentGhostMode = GhostMode.SCATTER;
                    modeTimer = 0;
                }
                break;
            case FRIGHTENED:
                if (System.currentTimeMillis() >= frightenedEndTime) {
                    exitFrightenedMode();
                }
                break;
        }
    }

    private void moveGhosts() {
        for (AnimatedEntity ghost : entities) {
            if (ghost == pacman) continue;
            
            if (ghost.isEaten()) {
                // Special movement when eaten - go directly home
                int[] direction = getDirectionTowards(
                    ghost.getRow(), ghost.getCol(),
                    ghostStartRow, ghostStartCol
                );
                tryMoveGhost(ghost, direction);
            } else {
                int[] direction = getGhostDirection(ghost);
                tryMoveGhost(ghost, direction);
            }
        }
    }

    private int[] getGhostDirection(AnimatedEntity ghost) {
        switch (currentGhostMode) {
            case CHASE:
                return getChaseDirection(ghost);
            case FRIGHTENED:
                return getRandomDirection();
            case SCATTER:
            default:
                return getScatterDirection(ghost.getType());
        }
    }

    private void tryMoveGhost(AnimatedEntity ghost, int[] direction) {
        int newRow = ghost.getRow() + direction[0];
        int newCol = ghost.getCol() + direction[1];
        
        if (isValidMove(newRow, newCol)) {
            ghost.setPosition(newRow, newCol);
            ghost.setCurrentDirection(direction[0], direction[1]);
        } else {
            // If can't move, try random valid direction
            tryMoveGhost(ghost, getRandomValidDirection(ghost));
        }
    }

    private int[] getRandomValidDirection(AnimatedEntity ghost) {
        List<int[]> validDirections = new ArrayList<>();
        int[] currentDir = ghost.getCurrentDirection();
        
        for (int[] dir : new int[][]{{-1,0}, {1,0}, {0,-1}, {0,1}}) {
            // Don't allow immediate 180-degree turns
            if (!(dir[0] == -currentDir[0] && dir[1] == -currentDir[1])) {
                int newRow = ghost.getRow() + dir[0];
                int newCol = ghost.getCol() + dir[1];
                if (isValidMove(newRow, newCol)) {
                    validDirections.add(dir);
                }
            }
        }
        
        if (!validDirections.isEmpty()) {
            return validDirections.get((int)(Math.random() * validDirections.size()));
        }
        
        // If completely stuck, reverse direction
        return new int[]{-currentDir[0], -currentDir[1]};
    }

    private int[] getChaseDirection(AnimatedEntity ghost) {
        int[] target = getGhostTarget(ghost);
        return getDirectionTowards(ghost.getRow(), ghost.getCol(), target[0], target[1]);
    }

    private int[] getGhostTarget(AnimatedEntity ghost) {
        switch (ghost.getType()) {
            case 'r': // Blinky - direct chase
                return new int[]{pacman.getRow(), pacman.getCol()};
            case 'p': // Pinky - 4 tiles ahead
                int targetRow = pacman.getRow() + pacmanDirRow * 4;
                int targetCol = pacman.getCol() + pacmanDirCol * 4;
                if (pacmanDirRow == -1) targetCol -= 4; // Original game bug
                return new int[]{targetRow, targetCol};
            case 'b': // Inky - uses Blinky as reference
                return getInkyTarget(ghost);
            case 'o': // Clyde - runs away when close
                return getClydeTarget(ghost);
            default:
                return new int[]{0, 0};
        }
    }

    private int[] getInkyTarget(AnimatedEntity ghost) {
        AnimatedEntity blinky = getGhostByType('r');
        if (blinky == null) return new int[]{0, 0};
        
        int pivotRow = pacman.getRow() + pacmanDirRow * 2;
        int pivotCol = pacman.getCol() + pacmanDirCol * 2;
        
        return new int[]{
            pivotRow + (pivotRow - blinky.getRow()),
            pivotCol + (pivotCol - blinky.getCol())
        };
    }

    private int[] getClydeTarget(AnimatedEntity ghost) {
        double distance = Math.sqrt(
            Math.pow(ghost.getRow() - pacman.getRow(), 2) +
            Math.pow(ghost.getCol() - pacman.getCol(), 2));
        
        if (distance < 8) {
            return getScatterDirection('o'); // Run to corner
        }
        return new int[]{pacman.getRow(), pacman.getCol()};
    }

    private int[] getScatterDirection(char ghostType) {
        switch (ghostType) {
            case 'r': return new int[]{0, 18};  // Top-right
            case 'p': return new int[]{0, 0};    // Top-left
            case 'b': return new int[]{20, 18};  // Bottom-right
            case 'o': return new int[]{20, 0};   // Bottom-left
            default: return new int[]{0, 0};
        }
    }

    private int[] getDirectionTowards(int startRow, int startCol, int targetRow, int targetCol) {
        int rowDiff = targetRow - startRow;
        int colDiff = targetCol - startCol;
        
        if (Math.abs(rowDiff) > Math.abs(colDiff)) {
            return new int[]{Integer.signum(rowDiff), 0};
        } else if (colDiff != 0) {
            return new int[]{0, Integer.signum(colDiff)};
        }
        return new int[]{0, 0};
    }
    public void togglePause() {
        if (gameState == GameState.PLAYING) {
            gameState = GameState.PAUSED;
        } else if (gameState == GameState.PAUSED) {
            gameState = GameState.PLAYING;
        }
    }

    private int[] getRandomDirection() {
        List<int[]> directions = Arrays.asList(
            new int[]{-1, 0}, new int[]{1, 0}, 
            new int[]{0, -1}, new int[]{0, 1}
        );
        Collections.shuffle(directions);
        return directions.get(0);
    }

    // Pac-Man movement
    public void movePacman() {
        int row = pacman.getRow();
        int col = pacman.getCol();
        
        // Try queued direction first if it's valid
        if (isValidMove(row + queuedDirRow, col + queuedDirCol)) {
            pacmanDirRow = queuedDirRow;
            pacmanDirCol = queuedDirCol;
        }
        
        // Try moving in current direction
        int newRow = row + pacmanDirRow;
        int newCol = col + pacmanDirCol;
        
        if (isValidMove(newRow, newCol)) {
            ((AnimatedEntity)pacman).setPosition(newRow, newCol);
            eatFood(newRow, newCol);
        }
    }

    public void setPacmanDirection(int rowDir, int colDir) {
        queuedDirRow = rowDir;
        queuedDirCol = colDir;
        
        // Update animation
        SpriteAnimator animator = ((AnimatedEntity)pacman).getAnimator();
        if (colDir == 1) animator.setFrameRange(0, 3);       // Right
        else if (colDir == -1) animator.setFrameRange(4, 7); // Left
        else if (rowDir == -1) animator.setFrameRange(8, 12);// Up
        else if (rowDir == 1) animator.setFrameRange(12, 15);// Down
    }

    // Game mechanics
    private void eatFood(int row, int col) {
        int cell = board[row][col];
        switch (cell) {
            case 2: // Regular food
                addScore(10);
                setCell(row, col, 0);
                break;
            case 4: // Power pellet
                addScore(50);
                setCell(row, col, 0);
                startFrightenedMode();
                break;
            case 3: 
                handlePortal(row, col);
                break;
        }
    }

    private void handlePortal(int row, int col) {
        // Find the other portal and teleport Pac-Man there
        for (int y = 0; y < board.length; y++) {
            for (int x = 0; x < board[0].length; x++) {
                if (board[y][x] == 3 && (y != row || x != col)) {
                    ((AnimatedEntity)pacman).setPosition(y, x);
                    return;
                }
            }
        }
    }

    private void startFrightenedMode() {
        if (currentGhostMode != GhostMode.FRIGHTENED) {
            currentGhostMode = GhostMode.FRIGHTENED;
            frightenedEndTime = System.currentTimeMillis() + FRIGHTENED_DURATION;
        } else {
            // Extend frightened time if another pellet is eaten
            frightenedEndTime += FRIGHTENED_DURATION / 2; // Add half duration
        }
        
        for (AnimatedEntity ghost : entities) {
            if (ghost != pacman) {
                ghost.setFrightened(true);
            }
        }
    }

    private void checkCollisions() {
        for (AnimatedEntity ghost : entities) {
            if (ghost == pacman) continue;
            
            if (ghost.getRow() == pacman.getRow() && 
                ghost.getCol() == pacman.getCol()) {
                
                if (currentGhostMode == GhostMode.FRIGHTENED && !ghost.isEaten()) {
                    eatGhost(ghost);
                } else if (!ghost.isEaten()) {
                    loseLife();
                }
            }
        }
    }
    private void eatGhost(AnimatedEntity ghost) {
        ghost.setEaten(true);
        addScore(500);
        
        // Ghost will stay as eyes permanently
        // No timer or return to home logic
    }

    private void checkLevelComplete() {
        for (int[] row : board) {
            for (int cell : row) {
                if (cell == 2) return; // Food remaining
            }
        }
        gameState = GameState.LEVEL_COMPLETE;
        HighScoreManager.saveHighScore(score);
    }

    // Game loop updates
    public void updateGame(long deltaTime) {
        if (gameState != GameState.PLAYING) return;
        
        long currentTime = System.currentTimeMillis();
        
        // Update Pac-Man
        if (currentTime - lastPacmanMoveTime >= PACMAN_MOVE_INTERVAL) {
            movePacman();
            lastPacmanMoveTime = currentTime;
        }
        
        // Update ghosts
        updateGhosts(deltaTime);
        
        // Check game state
        checkCollisions();
        checkLevelComplete();
    }

    private void updateGhosts(long deltaTime) {
        long currentTime = System.currentTimeMillis();
        long interval = (currentGhostMode == GhostMode.FRIGHTENED) 
            ? FRIGHTENED_GHOST_INTERVAL 
            : GHOST_MOVE_INTERVAL;
        
        if (currentTime - lastGhostMoveTime >= interval) {
            moveGhosts();
            updateGhostMode(deltaTime);
            lastGhostMoveTime = currentTime;
        }
    }

    // Utility methods
    private boolean isValidMove(int row, int col) {
        if (row < 0 || row >= board.length || col < 0 || col >= board[0].length) {
            // Handle portal wrapping - assuming 'O' represents portals
            if (board[Math.max(0, Math.min(row, board.length-1))][Math.max(0, Math.min(col, board[0].length-1))] == 3) {
                return true;
            }
            return false;
        }
        return board[row][col] != 1; // 1 represents walls
    }

    private AnimatedEntity getGhostByType(char type) {
        for (AnimatedEntity ghost : entities) {
            if (ghost.getType() == type) return ghost;
        }
        return null;
    }

    // Getters
    public int getSize() { return board.length; }
    public int getWidth() { return board[0].length; }
    public int getCell(int row, int col) { return board[row][col]; }
    public void setCell(int row, int col, int value) { board[row][col] = value; }
    public Entity getPacman() { return pacman; }
    public List<AnimatedEntity> getEntities() { return entities; }
    public int getScore() { return score; }
    public int getHighScore() { return highScore; }
    public int getQueuedDirRow() { return queuedDirRow; }
    public int getQueuedDirCol() { return queuedDirCol; }

    private void addScore(int points) {
        score += points;
        if (score > highScore) {
            highScore = score;
            HighScoreManager.saveHighScore(highScore);
        }
    }
    public boolean isWalkable(int row, int col) {
        if (row < 0 || row >= board.length || col < 0 || col >= board[0].length) {
            return false;
        }
        return board[row][col] != 1; // 1 represents walls
    }

    public boolean hasEntityAt(int row, int col) {
        for (Entity entity : entities) {
            if (entity.getRow() == row && entity.getCol() == col) {
                return true;
            }
        }
        return false;
    }
   
    private void checkGameOver() {
        if (lives <= 0) {
            gameState = GameState.GAME_OVER;
            HighScoreManager.saveHighScore(score);
            if (view != null) {
                view.showGameOver();
            }
        }
    }
    private List<PowerUp> powerUps = new ArrayList<>();

    public List<PowerUp> getPowerUps() {
        return powerUps;
    }

    public synchronized void addPowerUp(PowerUp powerUp) {
        powerUps.add(powerUp);
    }

    public synchronized void removePowerUp(PowerUp powerUp) {
        powerUps.remove(powerUp);
    }

    


}