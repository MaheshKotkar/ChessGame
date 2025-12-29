import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class StartMenu {
    private JFrame startFrame;

    public StartMenu() {
        startFrame = new JFrame("Chess Master");
        startFrame.setSize(700, 700); 
        startFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        startFrame.setLayout(new BorderLayout());

        String imageUrl = "Board.jpeg"; 
        ImageIcon backgroundIcon = new ImageIcon(imageUrl);
        Image backgroundImage = backgroundIcon.getImage().getScaledInstance(700, 700, Image.SCALE_SMOOTH);
        ImageIcon resizedBackgroundIcon = new ImageIcon(backgroundImage);

        JLabel backgroundLabel = new JLabel(resizedBackgroundIcon);
        backgroundLabel.setLayout(new BorderLayout());

        JLabel headingLabel = new JLabel("Chess Master", SwingConstants.CENTER);
        headingLabel.setFont(new Font("Serif", Font.BOLD, 60));
        headingLabel.setForeground(new Color(255, 223, 0));
        headingLabel.setBorder(BorderFactory.createEmptyBorder(100, 0, 0, 0)); 

        backgroundLabel.add(headingLabel, BorderLayout.NORTH);

        JPanel buttonPanel = new JPanel(new GridLayout(2, 1, 20, 20));
        buttonPanel.setOpaque(false); 
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(200, 150, 200, 150)); 

        JButton startButton = createAwesomeButton("Start Game");
        startButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                showThemeSelection();
            }
        });

        JButton rulesButton = createAwesomeButton("Rules of Chess");
        rulesButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                showRules();
            }
        });

        buttonPanel.add(startButton);
        buttonPanel.add(rulesButton);

        backgroundLabel.add(headingLabel, BorderLayout.NORTH);
        backgroundLabel.add(buttonPanel, BorderLayout.CENTER);

        startFrame.add(backgroundLabel);

        startFrame.setLocationRelativeTo(null);
        startFrame.setVisible(true);
    }

    private JButton createAwesomeButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font("Serif", Font.BOLD, 30));
        button.setForeground(Color.WHITE);
        button.setBackground(new Color(0, 153, 76)); 
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(15, 30, 15, 30)); 
        button.setCursor(new Cursor(Cursor.HAND_CURSOR)); 

        // Add hover effect
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(new Color(0, 102, 51)); 
            }

            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(new Color(0, 153, 76)); 
            }
        });

        return button;
    }

    private void showRules() {
        JFrame rulesFrame = new JFrame("Rules of Chess");
        rulesFrame.setSize(600, 500);
        rulesFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        rulesFrame.setLayout(new BorderLayout());

        JTextArea rulesTextArea = new JTextArea();
        rulesTextArea.setFont(new Font("Serif", Font.PLAIN, 18));
        rulesTextArea.setEditable(false);
        rulesTextArea.setLineWrap(true);
        rulesTextArea.setWrapStyleWord(true);

        String rules = """
                Chess Rules:
                1. The game is played on an 8x8 board.
                2. Each player starts with 16 pieces: 1 king, 1 queen, 2 rooks, 2 knights, 2 bishops, and 8 pawns.
                3. The objective is to checkmate the opponent's king.
                4. Pawns move forward but capture diagonally.
                5. Knights move in an L-shape.
                6. Bishops move diagonally.
                7. Rooks move in straight lines.
                8. The queen can move in any direction.
                9. The king moves one square in any direction.
                10. Castling is a special move involving the king and a rook.
                11. En passant is a special pawn capture.
                12. Promotion occurs when a pawn reaches the opposite side of the board.
                """;
        rulesTextArea.setText(rules);

        JScrollPane scrollPane = new JScrollPane(rulesTextArea);

        JButton backButton = createAwesomeButton("Back");
        backButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                rulesFrame.dispose(); 
                startFrame.setVisible(true); 
            }
        });

        rulesFrame.add(scrollPane, BorderLayout.CENTER);
        rulesFrame.add(backButton, BorderLayout.SOUTH);

        rulesFrame.setLocationRelativeTo(null);
        rulesFrame.setVisible(true);

        startFrame.setVisible(false);
    }

    private void showThemeSelection() {
        startFrame.getContentPane().removeAll(); 

        JLabel headingLabel = new JLabel("Choose a Theme", SwingConstants.CENTER);
        headingLabel.setFont(new Font("Serif", Font.BOLD, 60));
        headingLabel.setForeground(new Color(255, 223, 0));
        headingLabel.setBorder(BorderFactory.createEmptyBorder(100, 0, 0, 0)); 

        JPanel themePanel = new JPanel(new GridLayout(2, 2, 20, 20));
        themePanel.setOpaque(false); 
        themePanel.setBorder(BorderFactory.createEmptyBorder(100, 150, 100, 150)); 

        JButton classicThemeButton = createAwesomeButton("Classic Theme");
        classicThemeButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                startFrame.dispose(); 
                new ChessGame("Classic"); // Pass the selected theme
            }
        });

        JButton modernThemeButton = createAwesomeButton("Modern Theme");
        modernThemeButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                startFrame.dispose(); 
                new ChessGame("Modern"); // Pass the selected theme
            }
        });

        JButton darkThemeButton = createAwesomeButton("Dark Theme");
        darkThemeButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                startFrame.dispose(); 
                new ChessGame("Dark"); // Pass the selected theme
            }
        });

        JButton backButton = createAwesomeButton("Back");
        backButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                startFrame.dispose(); 
                new StartMenu(); // Return to the main menu
            }
        });

        themePanel.add(classicThemeButton);
        themePanel.add(modernThemeButton);
        themePanel.add(darkThemeButton);
        themePanel.add(backButton);

        startFrame.add(headingLabel, BorderLayout.NORTH);
        startFrame.add(themePanel, BorderLayout.CENTER);

        startFrame.revalidate(); 
        startFrame.repaint(); 
    }

    public static void main(String[] args) {
        showPoster();

        Timer timer = new Timer(5000, e -> new StartMenu());
        timer.setRepeats(false); 
        timer.start();
    }

    private static void showPoster() {
        JFrame posterFrame = new JFrame("Chess Master Poster");
        posterFrame.setSize(700, 700);
        posterFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        posterFrame.setLayout(new BorderLayout());

        String imageUrl = "Chess.jpeg"; 
        ImageIcon imageIcon = new ImageIcon(imageUrl);
        Image image = imageIcon.getImage();

        Image resizedImage = image.getScaledInstance(posterFrame.getWidth(), posterFrame.getHeight(), Image.SCALE_SMOOTH);
        ImageIcon resizedIcon = new ImageIcon(resizedImage);

        JLabel posterLabel = new JLabel(resizedIcon);
        posterLabel.setHorizontalAlignment(SwingConstants.CENTER);
        posterLabel.setVerticalAlignment(SwingConstants.CENTER);

        posterFrame.add(posterLabel, BorderLayout.CENTER);

        posterFrame.setLocationRelativeTo(null);
        posterFrame.setVisible(true);

        Timer timer = new Timer(5000, e -> posterFrame.dispose());
        timer.setRepeats(false);
        timer.start();
    }
}