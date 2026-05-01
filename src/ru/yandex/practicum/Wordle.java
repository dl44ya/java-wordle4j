package ru.yandex.practicum;

import java.io.*;
import java.util.*;

public class Wordle {

    public static void main(String[] args) {

        try (Scanner scanner = new Scanner(System.in);
             PrintWriter log = new PrintWriter(new FileOutputStream("log.txt"), true)) {

            WordleDictionaryLoader loader = new WordleDictionaryLoader(log);
            log.println("WordleDictionaryLoader created");
            WordleDictionary dictionary = loader.loadWordleDictionary("words_ru.txt");
            log.println("Wordle dictionary created");
            String answer = dictionary.getRandomWord();
            WordleGame game = new WordleGame(answer, 6, dictionary, log);
            log.printf("Wordle game created. Answer: %s. Steps: %s%n", answer, game.getSteps());

            Map<String, String> wordsAndHints = new HashMap<>();
            int currentAttempt = 0;
            boolean isWon = false;

            while (currentAttempt < game.getSteps() && !isWon) {
                System.out.printf("Enter word. Attempts left: %d%n", game.getSteps() - currentAttempt);
                String userWord = scanner.nextLine().trim().toLowerCase();
                log.printf("User input: %s. Attempt: %s%n", userWord, (currentAttempt + 1));

                try {
                    if (userWord.isBlank()) {
                        String hintWord = game.makeHintWord(wordsAndHints);
                        System.out.println("Hint: " + hintWord);
                    } else if (game.isUserWordCorrect(userWord)) {
                        currentAttempt++;
                        if (userWord.equals(game.getAnswer())) {
                            isWon = true;
                            System.out.println("You win");
                            break;
                        } else {
                            String hint = game.makeHint(userWord);
                            wordsAndHints.put(userWord, hint);
                            System.out.println(hint);
                        }
                    }
                } catch (WordHasIncorrectLength | WordNotFoundInDictionary e) {
                    System.out.println(e.getMessage());
                    log.println(e.getMessage());
                }
            }
            if (!isWon) {
                System.out.println("You lost. Answer: " + answer);
                log.println("Game over");
            }
        } catch (IOException e) {
            System.out.println("Error");
            try (PrintWriter errorLog = new PrintWriter(new FileOutputStream("error_log.txt"), true)) {
                errorLog.println("Error " + e.getMessage());
                e.printStackTrace(errorLog);
            } catch (FileNotFoundException ex) {
                System.out.println("Couldn't write error log " + ex.getMessage());
            }
        }
    }
}
