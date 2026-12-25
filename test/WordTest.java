import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class WordTest {
    @Test
    void allWordsHaveAClueForTheHintButton() {
        Stream.of(Word.fruitList, Word.vegList, Word.carList, Word.cricketList)
                .flatMap(List::stream)
                .forEach(answer -> assertTrue(Word.hintsMap.containsKey(answer),
                        "Missing clue for " + answer));
    }

    @Test
    void digitsAreAlreadySolvedCharacters() {
        assertTrue(Word.isSolved("XUV500", Set.of('X', 'U', 'V')));
    }

    @Test
    void answerStaysUnsolvedWhileLettersAreMissing() {
        assertFalse(Word.isSolved("SWIFT", Set.of('S', 'W', 'I')));
    }
}
