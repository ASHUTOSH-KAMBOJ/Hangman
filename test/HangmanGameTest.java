import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.MockedConstruction;
import org.mockito.MockedStatic;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.WindowListener;
import java.awt.image.BufferedImage;
import java.util.Set;
import java.util.concurrent.Callable;
import java.util.concurrent.FutureTask;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class HangmanGameTest {
    private static <T> T onEdt(Callable<T> action) throws Exception {
        FutureTask<T> task = new FutureTask<>(action);
        SwingUtilities.invokeAndWait(task);
        return task.get();
    }

    private static HangmanGame game(String category) {
        HangmanGame game = new HangmanGame(category, new JLabel(), null);
        game.gameTimer.stop();
        return game;
    }

    @Test
    void selectsWordsAndBuildsKeyboardForEveryCategory() throws Exception {
        onEdt(() -> {
            String[] categories = {"fruits", "vegetables", "cars", "cricket"};
            var lists = java.util.List.of(Word.fruitList, Word.vegList, Word.carList, Word.cricketList);
            for (int i = 0; i < categories.length; i++) {
                HangmanGame game = game(categories[i]);
                assertTrue(lists.get(i).contains(game.word));
                assertEquals(4, game.createKeyboardPanel().getComponentCount());
                assertEquals(26, game.keyboardButtons.size());
                game.keyboardButtons.get('A').doClick();
                assertTrue(game.guessed.contains('A'));
            }
            return null;
        });
    }

    @Test
    void handlesCorrectWrongDuplicateAndInvalidGuessesAndWins() throws Exception {
        onEdt(() -> {
            HangmanGame game = game("fruits");
            game.createKeyboardPanel();
            game.word = "APPLE";
            game.guessLetter('a');
            assertEquals(7, game.tries);
            assertFalse(game.keyboardButtons.get('A').isEnabled());
            game.guessLetter('Z');
            assertEquals(6, game.tries);
            game.guessLetter('Z');
            game.guessLetter('1');
            assertEquals(6, game.tries);
            for (char letter : new char[]{'P', 'L', 'E'}) game.guessLetter(letter);
            assertTrue(game.gameWon);
            assertTrue(game.restartBtn.isVisible());
            game.guessLetter('B');
            assertFalse(game.guessed.contains('B'));
            return null;
        });
    }

    @Test
    void losesAfterAllChancesAndRestarts() throws Exception {
        onEdt(() -> {
            HangmanGame game = game("cars");
            game.createKeyboardPanel();
            game.word = "APPLE";
            for (char letter : "BCDFGHI".toCharArray()) game.guessLetter(letter);
            assertTrue(game.gameOver);
            assertEquals(0, game.tries);
            game.restartGame();
            game.gameTimer.stop();
            assertFalse(game.gameOver);
            assertFalse(game.gameWon);
            assertEquals(7, game.tries);
            assertEquals(60, game.timeLeft);
            assertTrue(game.guessed.isEmpty());
            assertFalse(game.restartBtn.isVisible());
            return null;
        });
    }

    @Test
    void hintCostsTimeOnlyOnceAndHandlesMissingClueAndTimeout() throws Exception {
        onEdt(() -> {
            HangmanGame game = game("fruits");
            game.word = "APPLE";
            game.useHint();
            assertEquals(55, game.timeLeft);
            assertTrue(game.message.contains(Word.hintsMap.get("APPLE")));
            assertFalse(game.hintBtn.isEnabled());
            game.useHint();
            assertEquals(55, game.timeLeft);
            game.restartGame();
            game.gameTimer.stop();
            game.word = "UNKNOWN";
            game.timeLeft = 3;
            game.useHint();
            assertTrue(game.gameOver);
            assertEquals(0, game.timeLeft);
            game.useHint();
            assertEquals(0, game.timeLeft);
            return null;
        });
    }

    @Test
    void timerEndsRoundAtZero() throws Exception {
        onEdt(() -> {
            HangmanGame game = game("vegetables");
            game.timeLeft = 1;
            for (var listener : game.gameTimer.getActionListeners()) {
                listener.actionPerformed(new ActionEvent(game.gameTimer, 0, "tick"));
            }
            assertTrue(game.gameOver);
            assertEquals(0, game.timeLeft);
            assertTrue(game.message.contains("Time is up"));
            return null;
        });
    }

    @Test
    void paintsActiveWonAndLostRounds() throws Exception {
        onEdt(() -> {
            HangmanGame game = game("cricket");
            game.setSize(1200, 700);
            game.word = "KOHLI";
            game.guessed.addAll(Set.of('K', 'O'));
            BufferedImage image = new BufferedImage(1200, 700, BufferedImage.TYPE_INT_ARGB);
            Graphics2D graphics = image.createGraphics();
            try {
                game.paintComponent(graphics);
                game.gameWon = true;
                game.paintComponent(graphics);
                game.gameWon = false;
                game.gameOver = true;
                game.timeLeft = 0;
                game.paintComponent(graphics);
                game.timeLeft = 10;
                game.tries = 0;
                game.paintComponent(graphics);
            } finally {
                graphics.dispose();
            }
            return null;
        });
    }

    @Test
    void menuAndWindowClosingRespectConfirmation() throws Exception {
        onEdt(() -> {
            try (MockedStatic<JOptionPane> dialogs = mockStatic(JOptionPane.class);
                 MockedConstruction<JFrame> frames = mockConstruction(JFrame.class)) {
                dialogs.when(() -> JOptionPane.showOptionDialog(any(), any(), anyString(), anyInt(),
                        anyInt(), any(), any(), any())).thenReturn(0, -1);
                dialogs.when(() -> JOptionPane.showConfirmDialog(any(), any(), anyString(), anyInt(), anyInt()))
                        .thenReturn(JOptionPane.NO_OPTION, JOptionPane.YES_OPTION);
                HangmanGame.main(null);
                JFrame frame = frames.constructed().getFirst();
                ArgumentCaptor<WindowListener> listeners = ArgumentCaptor.forClass(WindowListener.class);
                verify(frame).addWindowListener(listeners.capture());
                WindowListener listener = listeners.getValue();
                listener.windowOpened(null);
                listener.windowClosing(null);
                verify(frame, never()).dispose();
                listener.windowClosing(null);
                verify(frame).dispose();
                HangmanGame.main(null);
            }
            return null;
        });
    }
}
