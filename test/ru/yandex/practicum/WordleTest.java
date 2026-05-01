package ru.yandex.practicum;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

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
        WordleGame game = new WordleGame(answer, 6, dictionary, testLog);
        assertEquals("-^--+", game.makeHint(userWord));
    }

    @Test
    void shouldReturnCorrectHintWord() {
        String answer = "кутеж";
        String userWord = "молот";
        WordleGame game = new WordleGame(answer, 6, dictionary, testLog);
        Map<String, String> wordsAndHints = new HashMap<>();
        wordsAndHints.put(userWord, game.makeHint(userWord));
        String hintWord = game.makeHintWord(wordsAndHints);
        assertEquals("кутеж", hintWord);
    }

    @Test
    void shouldReturnRandomWordIfNoHints() {
        List<String> words = dictionary.getWords();
        String answer = "кутеж";
        WordleGame game = new WordleGame(answer, 6, dictionary, testLog);
        Map<String, String> wordsAndHints = new HashMap<>();
        String hintWord = game.makeHintWord(wordsAndHints);
        assertTrue(words.contains(hintWord));
    }

    @Test
    void shouldThrowExceptionForIncorrectLengthWord() throws WordNotFoundInDictionary, WordHasIncorrectLength {
        try {
            String userWord = "солома";
            WordleGame game = new WordleGame("туман", 6, dictionary, testLog);
            game.isUserWordCorrect(userWord);
        } catch (WordHasIncorrectLength e) {
            assertEquals("Word has incorrect length", e.getMessage());
        }
    }

    @Test
    void shouldThrowExceptionForWordNotFromDictionary() throws WordNotFoundInDictionary, WordHasIncorrectLength {
        try {
            String userWord = "солмм";
            WordleGame game = new WordleGame("туман", 6, dictionary, testLog);
            game.isUserWordCorrect(userWord);
        } catch (WordNotFoundInDictionary e) {
            assertEquals("Not found in dictionary", e.getMessage());
        }
    }
}
