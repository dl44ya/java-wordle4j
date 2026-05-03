package ru.yandex.practicum;

import java.io.PrintWriter;
import java.util.List;
import java.util.Random;

public class WordleDictionary {

    private final List<String> words;
    private final PrintWriter log;

    public WordleDictionary(List<String> words, PrintWriter log) {
        this.words = words;
        this.log = log;
    }

    public String getRandomWord() {
        Random random = new Random();
        String word = words.get(random.nextInt(words.size()));
        log.println("Random word selected: " + word);
        return word;
    }

    public List<String> getWords() {
        return words;
    }
}
