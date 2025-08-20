package view;

import java.awt.*;
import javax.swing.*;
import java.awt.event.ActionEvent;
import model.GameBoard;
import model.HighScoreManager;
import java.util.List;

public class MainMenu {
    private JFrame view;
    
    public MainMenu() {
        // Ensure UI is created on the Event Dispatch Thread
        SwingUtilities.invokeLater(this::initialize);
    }
    
    private void initialize() {
        view = new JFrame("Pac-Man Main Menu");  // More descriptive title
        view.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);  // Changed to EXIT_ON_CLOSE for proper application termination
        view.setSize(500, 400);
        view.setLocationRelativeTo(null);
        view.setResizable(false);
        
        // Main panel with better layout and padding
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        mainPanel.setBackground(Color.BLACK);
        
        // Title label
        JLabel titleLabel = new JLabel("PAC-MAN", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 36));
        titleLabel.setForeground(Color.YELLOW);
        mainPanel.add(titleLabel, BorderLayout.NORTH);
        
        // Button panel
        JPanel buttonPanel = new JPanel(new GridLayout(3, 1, 10, 10));
        buttonPanel.setOpaque(false);
        
        // Buttons with consistent styling
        JButton newGameBtn = createMenuButton("New Game");
        JButton highScoresBtn = createMenuButton("High Scores");
        JButton exitBtn = createMenuButton("Exit");
        
        buttonPanel.add(newGameBtn);
        buttonPanel.add(highScoresBtn);
        buttonPanel.add(exitBtn);
        
        mainPanel.add(buttonPanel, BorderLayout.CENTER);
        
        // Add action listeners
        newGameBtn.addActionListener((ActionEvent e) -> {
            view.dispose();
            startNewGame();
        });
        
        highScoresBtn.addActionListener((ActionEvent e) -> {
            showHighScores();
        });
        
        exitBtn.addActionListener((ActionEvent e) -> {
            System.exit(0);
        });
        
        view.add(mainPanel);
        view.setVisible(true);
    }
    
    private JButton createMenuButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font("Arial", Font.BOLD, 18));
        button.setBackground(Color.BLUE);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createLineBorder(Color.YELLOW, 2));
        button.setPreferredSize(new Dimension(200, 60));
        return button;
    }
    
    private void startNewGame() {
        // Ask for board size
        JPanel sizePanel = new JPanel(new GridLayout(2, 2, 5, 5));
        sizePanel.add(new JLabel("Rows (10-100):"));
        JSpinner rowsSpinner = new JSpinner(new SpinnerNumberModel(21, 10, 100, 1));
        sizePanel.add(rowsSpinner);
        sizePanel.add(new JLabel("Columns (10-100):"));
        JSpinner colsSpinner = new JSpinner(new SpinnerNumberModel(19, 10, 100, 1));
        sizePanel.add(colsSpinner);

        int result = JOptionPane.showConfirmDialog(
            view, 
            sizePanel, 
            "Select Board Size", 
            JOptionPane.OK_CANCEL_OPTION,
            JOptionPane.QUESTION_MESSAGE
        );

        if (result == JOptionPane.OK_OPTION) {
            int rows = (int) rowsSpinner.getValue();
            int cols = (int) colsSpinner.getValue();
            view.dispose();
            GameBoard gameBoard = new GameBoard(rows, cols);
            gameBoard.startGame();
            new GameView(gameBoard);
        }
    }
    
    private void showHighScores() {
        List<Integer> scores = HighScoreManager.loadHighScores();
        
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.BLACK);
        
        JLabel title = new JLabel("Top 10 High Scores", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 18));
        title.setForeground(Color.YELLOW);
        panel.add(title, BorderLayout.NORTH);
        
        DefaultListModel<String> model = new DefaultListModel<>();
        if (scores.isEmpty()) {
            model.addElement("No high scores yet!");
        } else {
            for (int i = 0; i < Math.min(scores.size(), 10); i++) {
                model.addElement(String.format("%2d. %6d", i+1, scores.get(i)));
            }
        }
        
        JList<String> scoreList = new JList<>(model);
        scoreList.setFont(new Font("Monospaced", Font.BOLD, 16));
        scoreList.setForeground(Color.WHITE);
        scoreList.setBackground(Color.BLACK);
        scoreList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        
        JScrollPane scrollPane = new JScrollPane(scoreList);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        panel.add(scrollPane, BorderLayout.CENTER);
        
        JOptionPane.showMessageDialog(
            view, 
            panel, 
            "High Scores", 
            JOptionPane.PLAIN_MESSAGE,
            new ImageIcon()  // You could add a Pac-Man icon here
        );
    }
}