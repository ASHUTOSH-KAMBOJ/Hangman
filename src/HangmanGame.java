import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;
import javax.imageio.ImageIO;
import javax.swing.Timer;
import java.io.File;
import java.io.IOException;
import java.util.List;

public class HangmanGame extends JPanel {

    int width = 1200, height = 700;

    String word;
    Set<Character> guessed = new HashSet<>();
    int tries = 7;
    int hintsLeft = 1;

    boolean gameOver = false;
    boolean gameWon = false;

    int timeLeft = 60;
    Timer gameTimer;

    java.util.List<Image> images = new ArrayList<>();

    String category;
    JLabel hintLabel;
    JButton restartBtn, menuBtn;
    JButton hintBtn;
    JPanel keyboardPanel;
    Map<Character, JButton> keyboardButtons = new LinkedHashMap<>();
    String message = "Pick a letter to begin.";
    JFrame parentFrame;

    // Animations
    float hangmanAlpha = 1f;
    float fadeAlpha = 0f;
    Map<Character, Integer> popAnimation = new HashMap<>();

    public HangmanGame(String category, JLabel hintLabel, JFrame frame) {
        this.category = category;
        this.hintLabel = hintLabel;
        this.parentFrame = frame;

        setPreferredSize(new Dimension(width, height));
        setLayout(null);
        setFocusable(true);

        loadWord();
        loadImages();
        addButtons();
        startTimer();

        addKeyListener(new KeyAdapter() {
            public void keyTyped(KeyEvent e) {
                char ch = Character.toUpperCase(e.getKeyChar());
                guessLetter(ch);
            }
        });

        addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                requestFocusInWindow();
            }
        });

        SwingUtilities.invokeLater(this::requestFocusInWindow);
    }

    void startTimer() {
        gameTimer = new Timer(1000, e -> {
            if (!gameOver && !gameWon) {
                timeLeft--;

                if (timeLeft <= 0) {
                    timeLeft = 0;
                    gameOver = true;
                    message = "Time is up. The word was " + word + ".";
                    showButtons();
                    updateKeyboard();
                    animateGameOver();
                    gameTimer.stop();
                }

                repaint();
            }
        });
        gameTimer.start();
    }

    void animateHangman() {
        hangmanAlpha = 0f;

        new Timer(40, e -> {
            hangmanAlpha += 0.1f;
            if (hangmanAlpha >= 1f) {
                hangmanAlpha = 1f;
                ((Timer) e.getSource()).stop();
            }
            repaint();
        }).start();
    }

    void animateGameOver() {
        fadeAlpha = 0f;

        new Timer(50, e -> {
            fadeAlpha += 0.05f;
            if (fadeAlpha >= 1f) {
                fadeAlpha = 1f;
                ((Timer) e.getSource()).stop();
            }
            repaint();
        }).start();
    }

    void loadWord() {
        List<String> list = switch (category) {
            case "fruits" -> Word.fruitList;
            case "vegetables" -> Word.vegList;
            case "cars" -> Word.carList;
            default -> Word.cricketList;
        };

        word = list.get(new Random().nextInt(list.size()));
    }

    void loadImages() {
        try {
            for (int i = 0; i <= 7; i++) {
                images.add(ImageIO.read(new File("images/hm" + i + ".png")));
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    void addButtons() {
        restartBtn = new JButton("RESTART");
        restartBtn.setBounds(420, 420, 180, 50);
        restartBtn.setVisible(false);
        restartBtn.setFocusable(false);
        restartBtn.addActionListener(e -> restartGame());
        add(restartBtn);

        menuBtn = new JButton("MAIN MENU");
        menuBtn.setBounds(620, 420, 180, 50);
        menuBtn.setVisible(false);
        menuBtn.setFocusable(false);
        menuBtn.addActionListener(e -> goToMenu());
        add(menuBtn);
    }

    JPanel createKeyboardPanel() {
        keyboardPanel = new JPanel(new GridLayout(4, 1, 0, 2));
        keyboardPanel.setBorder(BorderFactory.createEmptyBorder(8, 90, 12, 90));
        keyboardPanel.setBackground(new Color(255, 250, 242));

        String[] rows = {"ABCDEFG", "HIJKLMN", "OPQRSTU", "VWXYZ"};
        for (String row : rows) {
            JPanel keyRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 3));
            keyRow.setOpaque(false);
            for (char letter : row.toCharArray()) {
                JButton key = new JButton(String.valueOf(letter));
                key.setPreferredSize(new Dimension(44, 40));
                key.setFocusable(false);
                key.setFont(new Font("Arial", Font.BOLD, 16));
                key.setBackground(Color.WHITE);
                key.setForeground(new Color(55, 75, 60));
                key.setBorder(BorderFactory.createLineBorder(new Color(220, 222, 213)));
                key.addActionListener(e -> guessLetter(letter));
                keyboardButtons.put(letter, key);
                keyRow.add(key);
            }
            keyboardPanel.add(keyRow);
        }
        return keyboardPanel;
    }

    void updateKeyboard() {
        for (Map.Entry<Character, JButton> entry : keyboardButtons.entrySet()) {
            char letter = entry.getKey();
            JButton key = entry.getValue();
            key.setEnabled(!gameOver && !gameWon && !guessed.contains(letter));
            if (guessed.contains(letter) && !word.contains(String.valueOf(letter))) {
                key.setBackground(new Color(249, 233, 224));
                key.setForeground(new Color(180, 105, 76));
            } else if (guessed.contains(letter)) {
                key.setBackground(new Color(232, 239, 229));
                key.setForeground(new Color(68, 103, 75));
            } else {
                key.setBackground(Color.WHITE);
                key.setForeground(new Color(55, 75, 60));
            }
        }
    }

    void guessLetter(char letter) {
        char ch = Character.toUpperCase(letter);
        if (gameOver || gameWon || ch < 'A' || ch > 'Z' || !guessed.add(ch)) return;

        if (!word.contains(String.valueOf(ch))) {
            tries--;
            message = "That letter is not in the word. Keep going.";
            animateHangman();
        } else {
            message = "Good guess. Keep it going!";
            popAnimation.put(ch, 10);
        }

        checkGameState();
        updateKeyboard();
        repaint();
    }

    void showButtons() {
        restartBtn.setVisible(true);
        menuBtn.setVisible(true);
    }

    void restartGame() {
        guessed.clear();
        tries = 7;
        hintsLeft = 1;
        gameOver = false;
        gameWon = false;
        timeLeft = 60;
        message = "Pick a letter to begin.";

        // 🔥 reset animations
        hangmanAlpha = 1f;
        fadeAlpha = 0f;
        popAnimation.clear();

        loadWord();
        hintLabel.setText("Hint: 1 left · costs 5s");
        hintBtn.setText("USE A HINT");
        hintBtn.setEnabled(true);

        restartBtn.setVisible(false);
        menuBtn.setVisible(false);

        if (gameTimer != null) gameTimer.stop();
        startTimer();

        updateKeyboard();
        requestFocusInWindow();
        repaint();
    }

    void goToMenu() {
        if (!gameOver && !gameWon) {
            int leave = JOptionPane.showConfirmDialog(this,
                    "Return to categories? Your current round will be lost.",
                    "Leave this round?", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
            if (leave != JOptionPane.YES_OPTION) return;
        }
        if (gameTimer != null) gameTimer.stop();
        parentFrame.dispose();
        main(null);
    }

    void checkGameState() {
        if (tries <= 0) {
            gameOver = true;
            message = "Out of chances. The word was " + word + ".";
            showButtons();
            animateGameOver();
            gameTimer.stop();
            return;
        }

        if (Word.isSolved(word, guessed)) {
            gameWon = true;
            message = "You found every letter. Nice work!";
            showButtons();
            animateGameOver();
            gameTimer.stop();
        }
        updateKeyboard();
    }

    void useHint() {
        if (gameOver || gameWon) return;

        if (hintsLeft == 0) {
            return;
        }

        String hintText = Word.hintsMap.get(word);

        if (hintText == null) {
            hintText = "Starts with: " + word.charAt(0) +
                    " | Ends with: " + word.charAt(word.length() - 1);
        }

        hintsLeft--;
        timeLeft = Math.max(0, timeLeft - 5);
        hintLabel.setText("Hint used · 5 seconds deducted");
        hintBtn.setText("HINT USED");
        hintBtn.setEnabled(false);
        if (timeLeft == 0) {
            gameOver = true;
            message = "Time is up. The hint penalty used your last seconds.";
            showButtons();
            updateKeyboard();
            gameTimer.stop();
            animateGameOver();
        } else {
            message = "Hint: " + hintText + " (5 seconds used)";
        }
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g;

        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(new Color(248, 245, 239));
        g2.fillRect(0, 0, getWidth(), getHeight());

        // Title
        g2.setColor(Color.BLACK);
        g2.setFont(new Font("Arial", Font.BOLD, 40));
        g2.drawString("HANGMAN GAME", 400, 50);

        // Category
        g2.setFont(new Font("Arial", Font.BOLD, 25));
        g2.drawString("Guess The " + category.toUpperCase(), 520, 500);

        // Centered Word
        StringBuilder display = new StringBuilder();
        for (char c : word.toCharArray()) {
            display.append(!Character.isLetter(c) || guessed.contains(c) ? c + " " : "_ ");
        }

        g2.setFont(new Font("TimesRoman", Font.BOLD, 50));
        FontMetrics fm = g2.getFontMetrics();
        int textWidth = fm.stringWidth(display.toString());
        int startX = (width / 2) - (textWidth / 2) + 100;

        g2.drawString(display.toString(), startX, 250);

        g2.setColor(new Color(75, 91, 76));
        g2.setFont(new Font("Arial", Font.BOLD, 19));
        FontMetrics messageMetrics = g2.getFontMetrics();
        int messageX = width / 2 + 100 - messageMetrics.stringWidth(message) / 2;
        g2.drawString(message, messageX, 310);

        g2.setFont(new Font("Arial", Font.PLAIN, 25));
        g2.drawString("Word has " + word.length() + " letters", 550, 200);

        // Timer
        g2.setFont(new Font("Arial", Font.BOLD, 30));
        g2.setColor(timeLeft <= 10 && timeLeft % 2 == 0 ? Color.RED : Color.BLACK);
        g2.drawString("Time: " + timeLeft + "s", 950, 200);

        // Hangman
        int index = 7 - tries;
        if (!images.isEmpty() && index >= 0 && index < images.size()) {
            Graphics2D gFade = (Graphics2D) g2.create();
            gFade.setComposite(AlphaComposite.getInstance(
                    AlphaComposite.SRC_OVER, hangmanAlpha));
            gFade.drawImage(images.get(index), 50, 150, 350, 350, null);
            gFade.dispose();
        }

        // End screen
        if (gameOver || gameWon) {

            Graphics2D gFade = (Graphics2D) g2.create();
            gFade.setComposite(AlphaComposite.getInstance(
                    AlphaComposite.SRC_OVER, fadeAlpha));

            gFade.setColor(Color.BLACK);
            gFade.fillRect(0, 0, width, height);

            gFade.setColor(gameWon ? Color.GREEN : Color.RED);
            gFade.setFont(new Font("Arial", Font.BOLD, 50));

            if (gameWon) {
                gFade.drawString("YOU WON!", 450, 220);
            } else if (timeLeft == 0) {
                gFade.drawString("TIME'S UP! YOU LOST!", 250, 220);
            } else {
                gFade.drawString("OUT OF CHANCES!", 340, 220);
            }

            gFade.setFont(new Font("Arial", Font.PLAIN, 35));
            gFade.drawString("Correct Word: " + word, 350, 300);

            gFade.dispose();
        }
    }

    public static void main(String[] args) {

        String[] options = {"Fruits", "Vegetables", "Cars", "Cricket"};

        int choice = JOptionPane.showOptionDialog(null,
                "Choose Category",
                "HANGMAN",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.INFORMATION_MESSAGE,
                null,
                options,
                options[0]);

        if (choice == -1) {
            System.exit(0);
        }

        String category = "fruits";
        if (choice == 1) category = "vegetables";
        else if (choice == 2) category = "cars";
        else if (choice == 3) category = "cricket";

        JFrame frame = new JFrame("HANGMAN GAME");
        frame.setLayout(new BorderLayout());

        JLabel hintLabel = new JLabel("Hint: 1 left · costs 5s");
        HangmanGame game = new HangmanGame(category, hintLabel, frame);

        game.hintBtn = new JButton("USE A HINT");
        game.hintBtn.setFocusable(false);
        game.hintBtn.addActionListener(e -> game.useHint());

        JButton menuBtnTop = new JButton("⬅ MAIN MENU");
        menuBtnTop.setFocusable(false);
        menuBtnTop.addActionListener(e -> game.goToMenu());

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(menuBtnTop, BorderLayout.WEST);

        JPanel hintPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        hintPanel.add(hintLabel);
        hintPanel.add(game.hintBtn);
        topPanel.add(hintPanel, BorderLayout.EAST);

        frame.add(topPanel, BorderLayout.NORTH);
        JPanel playArea = new JPanel(new BorderLayout());
        playArea.add(game, BorderLayout.CENTER);
        playArea.add(game.createKeyboardPanel(), BorderLayout.SOUTH);
        frame.add(playArea, BorderLayout.CENTER);

        frame.addWindowListener(new WindowAdapter() {
            public void windowOpened(WindowEvent e) {
                game.requestFocusInWindow();
            }

            public void windowClosing(WindowEvent e) {
                if (game.gameOver || game.gameWon) {
                    frame.dispose();
                    return;
                }
                int leave = JOptionPane.showConfirmDialog(frame,
                        "Exit this round and close Hangman?",
                        "Exit game?", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
                if (leave == JOptionPane.YES_OPTION) {
                    game.gameTimer.stop();
                    frame.dispose();
                }
            }
        });

        frame.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        frame.pack();
        frame.setMinimumSize(new Dimension(1050, 820));
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }
}
