package ru.yandex.practicum;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

class WordleTest {
    private WordleDictionaryLoader loader;
    private WordleDictionary dictionary;
    private PrintWriter testLog;

    @BeforeEach
    void setData() throws IOException {
        testLog = new PrintWriter(System.out, true);
        loader = new WordleDictionaryLoader(testLog);
        dictionary = loader.loadWordleDictionary("test_words_ru.txt");
    }

    @Test
    void dictionaryShouldReturn5wordsWithCorrectLetters() {
        List<String> words = dictionary.getWords();
        assertEquals(5, words.size());
        assertFalse(words.get(3).contains("ё"));
    }

    @Test
    void dictionaryShouldReturnRandomWord() {
        String word = dictionary.getRandomWord();
        assertTrue(dictionary.getWords().contains(word));
    }

    @Test
    void shouldReturnCorrectHint() {
        String answer = "туман";
        String userWord = "балон";
        WordleGame game = new WordleGame(answer, 6, dictionary, testLog, new HashMap<>(), 0, false);
        assertEquals("-^--+", game.makeHint(userWord));
    }

    @Test
    void shouldReturnCorrectHintWord() {
        String answer = "кутеж";
        String userWord = "молот";
        WordleGame game = new WordleGame(answer, 6, dictionary, testLog, new HashMap<>(), 0, false);
        game.makeHint(userWord);
        String hintWord = game.makeHintWord();
        assertEquals("кутеж", hintWord);
    }

    @Test
    void shouldReturnRandomWordIfNoHints() {
        List<String> words = dictionary.getWords();
        String answer = "кутеж";
        WordleGame game = new WordleGame(answer, 6, dictionary, testLog, new HashMap<>(), 0, false);
        String hintWord = game.makeHintWord();
        assertTrue(words.contains(hintWord));
    }

    @Test
    void shouldThrowExceptionForIncorrectLengthWord() throws WordNotFoundInDictionaryException, WordHasIncorrectLengthException {
        try {
            String userWord = "солома";
            WordleGame game = new WordleGame("топот", 6, dictionary, testLog,
                    new HashMap<>(), 0, false);
            game.isUserWordCorrect(userWord);
        } catch (WordHasIncorrectLengthException e) {
            assertEquals("Word has incorrect length", e.getMessage());
        }
    }

    @Test
    void shouldThrowExceptionForWordNotFromDictionary() throws WordNotFoundInDictionaryException, WordHasIncorrectLengthException {
        try {
            String userWord = "солмм";
            WordleGame game = new WordleGame("топот", 6, dictionary, testLog,
                    new HashMap<>(), 0, false);
            game.isUserWordCorrect(userWord);
        } catch (WordNotFoundInDictionaryException e) {
            assertEquals("Not found in dictionary", e.getMessage());
        }
    }

    @Test
    void shouldReturnUniqueHintWords() {
        WordleGame game = new WordleGame("топот", 6, dictionary, testLog,
                new HashMap<>(), 0, false);

        List<String> wordsList = new ArrayList<>();
        for (int i = 0; i < dictionary.getWords().size(); i++) {
            String hintWord = game.makeHintWord();
            wordsList.add(hintWord);
        }
        Set<String> wordsSet = new HashSet<>(wordsList);
        assertEquals(wordsList.size(), wordsSet.size());
        assertEquals("No hints left", game.makeHintWord());
    }
}
