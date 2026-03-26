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

                if (gameOver || gameWon) return;

                char ch = Character.toUpperCase(e.getKeyChar());

                if (ch >= 'A' && ch <= 'Z' && !guessed.contains(ch)) {

                    guessed.add(ch);

                    if (!word.contains(String.valueOf(ch))) {
                        tries--;
                        animateHangman();
                    } else {
                        popAnimation.put(ch, 10);
                    }

                    checkGameState();
                    repaint();
                }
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
                    showButtons();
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

        // 🔥 reset animations
        hangmanAlpha = 1f;
        fadeAlpha = 0f;
        popAnimation.clear();

        loadWord();
        hintLabel.setText("Hints left: " + hintsLeft);

        restartBtn.setVisible(false);
        menuBtn.setVisible(false);

        if (gameTimer != null) gameTimer.stop();
        startTimer();

        requestFocusInWindow();
        repaint();
    }

    void goToMenu() {
        parentFrame.dispose();
        main(null);
    }

    void checkGameState() {

        if (tries <= 0) {
            gameOver = true;
            showButtons();
            animateGameOver();
            gameTimer.stop();
        }

        boolean won = true;
        for (char c : word.toCharArray()) {
            if (!guessed.contains(c)) {
                won = false;
                break;
            }
        }

        if (won) {
            gameWon = true;
            showButtons();
            animateGameOver();
            gameTimer.stop();
        }
    }

    void useHint() {

        if (gameOver || gameWon) return;

        if (hintsLeft == 0) {
            JOptionPane.showMessageDialog(this, "No hints left!");
            return;
        }

        String hintText = Word.hintsMap.get(word);

        if (hintText == null) {
            hintText = "Starts with: " + word.charAt(0) +
                    " | Ends with: " + word.charAt(word.length() - 1);
        }

        JOptionPane.showMessageDialog(this, "Hint: " + hintText);

        List<Character> hidden = new ArrayList<>();

        for (char c : word.toCharArray()) {
            if (!guessed.contains(c)) hidden.add(c);
        }

        if (!hidden.isEmpty()) {
            char reveal = hidden.get(new Random().nextInt(hidden.size()));
            guessed.add(reveal);
            popAnimation.put(reveal, 10);
        }

        hintsLeft--;
        tries--;

        animateHangman();
        hintLabel.setText("Hints left: " + hintsLeft);

        checkGameState();
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g;

        g2.setColor(new Color(255, 200, 150));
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
            display.append(guessed.contains(c) ? c + " " : "_ ");
        }

        g2.setFont(new Font("TimesRoman", Font.BOLD, 50));
        FontMetrics fm = g2.getFontMetrics();
        int textWidth = fm.stringWidth(display.toString());
        int startX = (width / 2) - (textWidth / 2) + 100;

        g2.drawString(display.toString(), startX, 250);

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
                gFade.drawString("MAN IS DEAD! YOU LOST!", 250, 220);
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

        JLabel hintLabel = new JLabel("Hints left: 1");
        JButton hintBtn = new JButton("HINT");
        hintBtn.setFocusable(false);

        HangmanGame game = new HangmanGame(category, hintLabel, frame);

        hintBtn.addActionListener(e -> game.useHint());

        JButton menuBtnTop = new JButton("⬅ MAIN MENU");
        menuBtnTop.setFocusable(false);
        menuBtnTop.addActionListener(e -> {
            frame.dispose();
            main(null);
        });

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(menuBtnTop, BorderLayout.WEST);

        JPanel hintPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        hintPanel.add(hintLabel);
        hintPanel.add(hintBtn);
        topPanel.add(hintPanel, BorderLayout.EAST);

        frame.add(topPanel, BorderLayout.NORTH);
        frame.add(game, BorderLayout.CENTER);

        frame.addWindowListener(new WindowAdapter() {
            public void windowOpened(WindowEvent e) {
                game.requestFocusInWindow();
            }
        });

        frame.setSize(1200, 750);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setVisible(true);
    }
}