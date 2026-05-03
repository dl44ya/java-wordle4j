package ru.yandex.practicum;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class WordleDictionaryLoader {

    private PrintWriter log;

    public WordleDictionaryLoader(PrintWriter log) {
        this.log = log;
    }

    public WordleDictionary loadWordleDictionary(String file) throws IOException {
        List<String> words = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8))) {
            log.println("Loading dictionary from file: " + file);
            while (br.ready()) {
                String line = normalize(br.readLine());
                if (line.length() == 5) {
                    words.add(line);
                }
            }
            log.println("Words with incorrect length have been removed. Replaced 'ё' with 'e'");
            return new WordleDictionary(words, log);
        }
    }

    public String normalize(String word) {
        String result = word.trim().toLowerCase();
        if (result.contains("ё")) {
            result = result.replace("ё", "е");
        }
        return result;
    }
}
