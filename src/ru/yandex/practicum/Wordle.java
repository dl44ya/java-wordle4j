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
            WordleGame game = new WordleGame(answer, 6, dictionary, log, new HashMap<>(), 0, false);
            log.printf("Wordle game created. Answer: %s. Steps: %s%n", answer, game.getSteps());

            while (game.getCurrentAttempt() < game.getSteps() && !game.isWon()) {
                System.out.printf("Enter word. Attempts left: %d%n", game.getSteps() - game.getCurrentAttempt());
                String userWord = loader.normalize(scanner.nextLine());
                log.printf("User input: %s. Attempt: %s%n", userWord, (game.getCurrentAttempt() + 1));

                try {
                    if (userWord.isBlank()) {
                        String hintWord = game.makeHintWord();
                        System.out.println("Hint: " + hintWord);
                    } else if (game.isUserWordCorrect(userWord)) {
                        game.setCurrentAttempt(game.getCurrentAttempt() + 1);
                        if (userWord.equals(game.getAnswer())) {
                            game.setWon(true);
                            System.out.println("You win");
                            break;
                        } else {
                            String hint = game.makeHint(userWord);
                            System.out.println(hint);
                        }
                    }
                } catch (WordHasIncorrectLengthException | WordNotFoundInDictionaryException e) {
                    System.out.println(e.getMessage());
                    log.println(e.getMessage());
                }
            }
            if (!game.isWon()) {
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
