package view;

import model.GameBoard;
import model.AnimatedEntity;
import model.Entity;
import model.BoardTableModel;
import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.awt.event.*;
import controller.ThreadManager;

public class GameView {
    private JFrame frame;
    private GameBoard board;
    private BoardTableModel model;
    private ThreadManager threadManager;
    private JLabel scoreLabel;
    private JButton pauseButton; 

    public GameView(GameBoard board) {
        this.board = board;
        initialize();
    }

    public void repaint() {
        frame.repaint();
    }

    private void initialize() {
        frame = new JFrame("Pac-Man");
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        int rows = board.getSize();
        int cols = board.getWidth();
        
        // Calculate optimal cell size based on screen resolution
        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        int maxWidth = screenSize.width - 100;  // Leave some margin
        int maxHeight = screenSize.height - 150; // Leave space for score display and window chrome
        
        // Calculate maximum possible cell size that fits the screen
        int cellSize = Math.min(
            Math.min(32, maxWidth / cols),  
            maxHeight / rows
        );
        
        // Ensure minimum cell size for visibility
        cellSize = Math.max(10, cellSize); 
        
        frame.setSize(cols * cellSize, rows * cellSize + 40);
        
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(Color.BLACK);

        // Create table model and table
        this.model = new BoardTableModel(board);
        JTable table = new JTable(this.model);
        table.setRowHeight(cellSize);
        table.setBackground(Color.black);
        table.setTableHeader(null);
        table.setShowGrid(false);
        
        table.setRowHeight(cellSize);
        
        // Set column widths
        for (int i = 0; i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(cellSize);
        }
        
        // Configure table behavior
        table.setFocusable(false);
        table.setRowSelectionAllowed(false);
        table.setColumnSelectionAllowed(false);
        table.setCellSelectionEnabled(false);
        // Create pause button
        pauseButton = new JButton("Pause");
        pauseButton.setFocusable(false); 
        pauseButton.setBackground(Color.YELLOW);
        pauseButton.setForeground(Color.BLACK);
        pauseButton.setFont(new Font("Arial", Font.BOLD, 16));
        pauseButton.addActionListener(e -> board.togglePause());

        // Create button panel
        JPanel buttonPanel = new JPanel();
        buttonPanel.setBackground(Color.BLACK);
        buttonPanel.add(pauseButton);
        
        // Score display
        scoreLabel = new JLabel("Score: 0  High Score: 0");
        scoreLabel.setForeground(Color.WHITE);
        scoreLabel.setHorizontalAlignment(SwingConstants.CENTER);
        scoreLabel.setFont(new Font("Arial", Font.BOLD, 16));

        // Create south panel for score and button
        JPanel southPanel = new JPanel(new BorderLayout());
        southPanel.setBackground(Color.BLACK);
        southPanel.add(scoreLabel, BorderLayout.CENTER);
        southPanel.add(buttonPanel, BorderLayout.SOUTH);

        // Add components to main panel
        mainPanel.add(table, BorderLayout.CENTER);
        mainPanel.add(southPanel, BorderLayout.SOUTH);

        frame.add(mainPanel);


        frame.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                
                switch (e.getKeyCode()) {
                    case KeyEvent.VK_UP:
                        board.setPacmanDirection(-1, 0);
                        break;
                    case KeyEvent.VK_DOWN:
                        board.setPacmanDirection(1, 0);
                        break;
                    case KeyEvent.VK_LEFT:
                        board.setPacmanDirection(0, -1);
                        break;
                    case KeyEvent.VK_RIGHT:
                        board.setPacmanDirection(0, 1);
                        break;
                    default: return;
                }
                
            }
        });
        frame.getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(
        	    KeyStroke.getKeyStroke(KeyEvent.VK_P, 0), "pauseGame");
        	frame.getRootPane().getActionMap().put("pauseGame", new AbstractAction() {
        	    @Override
        	    public void actionPerformed(ActionEvent e) {
        	        board.togglePause();
        	        if (board.getGameState() == GameBoard.GameState.PAUSED) {
        	            showPauseScreen();
        	        } else {
        	            hidePauseScreen();
        	        }
        	    }
        	});
        

        // Custom cell renderer
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                
                Component c = super.getTableCellRendererComponent(
                    table, value, isSelected, hasFocus, row, column);

                int cellValue = (int) value;
                setHorizontalAlignment(CENTER);
                c.setBackground(Color.BLACK);
                setText("");
                setHorizontalAlignment(CENTER);

                // Check for Pac-Man
                Entity pacman = board.getPacman();
                if (pacman.getRow() == row && pacman.getCol() == column) {
                    if (pacman instanceof AnimatedEntity) {
                        ImageIcon pacmanIcon = new ImageIcon(((AnimatedEntity)pacman).getCurrentSprite());
                        JLabel label = new JLabel(pacmanIcon);
                        label.setOpaque(true);
                        label.setBackground(Color.BLACK);
                        return label;
                    }
                    return c;
                }

                // Check for ghosts
                for (Entity entity : board.getEntities()) {
                    if (entity instanceof AnimatedEntity && entity != pacman) {
                        AnimatedEntity ghost = (AnimatedEntity) entity;
                        if (ghost.getRow() == row && ghost.getCol() == column) {
                            ImageIcon icon = new ImageIcon(ghost.getCurrentSprite());
                            JLabel label = new JLabel(icon);
                            label.setOpaque(true);
                            label.setBackground(Color.BLACK);
                            return label;
                        }
                    }
                }

                // Render tiles
                switch (cellValue) {
                    case 1: // wall
                        c.setBackground(new Color(0, 0, 139)); // Dark blue
                        break;
                    case 2: // food
                        setForeground(Color.WHITE);
                        setText("•"); // Small dot
                        break;
                    case 3: // portal
                        c.setBackground(Color.MAGENTA);
                        break;
                    case 4: // power pellet
                        setForeground(Color.PINK);
                        setText("●"); // Large dot
                        break;
                }

                return c;
            }
        });
        
        // Start game threads
        threadManager = new ThreadManager(board, this);
        threadManager.startAllThreads();
        
        frame.setVisible(true);
        frame.requestFocus();
        SwingUtilities.invokeLater(() -> frame.requestFocusInWindow());
    }

    public void updateAnimations() {
        for (Entity entity : board.getEntities()) {
            if (entity instanceof AnimatedEntity) {
                ((AnimatedEntity) entity).update();
            }
        }
        SwingUtilities.invokeLater(() -> frame.repaint());
    }

    public void updateScoreDisplay(int score, int highScore) {
        SwingUtilities.invokeLater(() -> {
            scoreLabel.setText("Score: " + score + "  High Score: " + highScore);
        });
    }
    public void showGameOver() {
        SwingUtilities.invokeLater(() -> {
            for (KeyListener kl : frame.getKeyListeners()) {
                frame.removeKeyListener(kl);
            }

            JPanel overlay = new JPanel() {
                @Override
                protected void paintComponent(Graphics g) {
                    super.paintComponent(g);
                    g.setColor(new Color(0, 0, 0, 200));
                    g.fillRect(0, 0, getWidth(), getHeight());

                    g.setColor(Color.RED);
                    g.setFont(new Font("Arial", Font.BOLD, 48));
                    String text = "GAME OVER";
                    int x = (getWidth() - g.getFontMetrics().stringWidth(text)) / 2;
                    int y = getHeight() / 2 - 50;
                    g.drawString(text, x, y);

                    g.setColor(Color.WHITE);
                    g.setFont(new Font("Arial", Font.PLAIN, 24));
                    text = "Press ENTER to return to Main Menu";
                    x = (getWidth() - g.getFontMetrics().stringWidth(text)) / 2;
                    y = getHeight() / 2 + 20;
                    g.drawString(text, x, y);
                }
            };

            overlay.setOpaque(false);
            overlay.setLayout(new BorderLayout());
            overlay.setBounds(0, 0, frame.getWidth(), frame.getHeight());

            InputMap im = overlay.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
            ActionMap am = overlay.getActionMap();

            im.put(KeyStroke.getKeyStroke("pressed ENTER"), "returnToMenu");
      

            am.put("returnToMenu", new AbstractAction() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    returnToMainMenu();
                }
            });

            frame.getLayeredPane().add(overlay, JLayeredPane.POPUP_LAYER);
            overlay.requestFocusInWindow();
            frame.revalidate();
            frame.repaint();
        });
    }

    private void returnToMainMenu() {
        // Stop all threads
        if (threadManager != null) {
            threadManager.stopAllThreads();
        }
        
        // Remove all listeners
        for (KeyListener kl : frame.getKeyListeners()) {
            frame.removeKeyListener(kl);
        }
        
        // Dispose current frame
        frame.dispose();
        
        // Create new main menu on EDT
        SwingUtilities.invokeLater(() -> {
            try {
                new MainMenu();
            } catch (Exception e) {
                e.printStackTrace();
                // Fallback to system exit if menu fails
                System.exit(0);
            }
        });
    }

    public void showLevelComplete() {
        SwingUtilities.invokeLater(() -> {
            int option = JOptionPane.showConfirmDialog(frame, 
                "Level Complete! Score: " + board.getScore() + "\nPlay again?", 
                "Congratulations", 
                JOptionPane.YES_NO_OPTION);
            
            if (option == JOptionPane.YES_OPTION) {
                frame.dispose();
                new MainMenu();
            } else {
                System.exit(0);
            }
        });
    }
    private void showPauseScreen() {
        SwingUtilities.invokeLater(() -> {
            JPanel pausePanel = new JPanel() {
                @Override
                protected void paintComponent(Graphics g) {
                    g.setColor(new Color(0, 0, 0, 180));
                    g.fillRect(0, 0, getWidth(), getHeight());
                    g.setColor(Color.YELLOW);
                    g.setFont(new Font("Arial", Font.BOLD, 48));
                    String text = "PAUSED";
                    int x = (getWidth() - g.getFontMetrics().stringWidth(text)) / 2;
                    int y = getHeight() / 2;
                    g.drawString(text, x, y);
                }
            };
            pausePanel.setOpaque(false);
            frame.getLayeredPane().add(pausePanel, JLayeredPane.POPUP_LAYER);
            pausePanel.setBounds(0, 0, frame.getWidth(), frame.getHeight());
            frame.repaint();
        });
    }

    private void hidePauseScreen() {
        SwingUtilities.invokeLater(() -> {
            Component[] components = frame.getLayeredPane().getComponentsInLayer(JLayeredPane.POPUP_LAYER);
            for (Component c : components) {
                if (c instanceof JPanel) {
                    frame.getLayeredPane().remove(c);
                }
            }
            frame.repaint();
        });
    }
    
}