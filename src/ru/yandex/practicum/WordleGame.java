package ru.yandex.practicum;

import java.io.PrintWriter;
import java.util.*;

public class WordleGame {

    private String answer;
    private int steps;
    private WordleDictionary dictionary;
    private PrintWriter log;

    Random random = new Random();

    public WordleGame(String answer, int steps, WordleDictionary dictionary, PrintWriter log) {
        this.answer = answer;
        this.steps = steps;
        this.dictionary = dictionary;
        this.log = log;
    }

    public String makeHint(String userWord) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 5; i++) {
            String userWordChar = userWord.substring(i, i + 1);
            String answerChar = answer.substring(i, i + 1);
            if (userWordChar.equals(answerChar)) {
                sb.append("+");
            } else if (answer.contains(userWordChar)) {
                sb.append("^");
            } else {
                sb.append("-");
            }
        }

        String hint = sb.toString();
        log.printf("For user word %s hint generated: %s%n", userWord, hint);
        return hint;
    }

    public String makeHintWord(Map<String, String> wordsAndHints) {
        if (wordsAndHints.isEmpty()) {
            return dictionary.getRandomWord();
        }

        Set<String> possibleWords = new HashSet<>(dictionary.getWords());

        for (Map.Entry<String, String> entry : wordsAndHints.entrySet()) {
            String hint = entry.getValue();
            String userWord = entry.getKey();

            Iterator<String> iterator = possibleWords.iterator();
            while (iterator.hasNext()) {
                String word = iterator.next();
                for (int i = 0; i < 5; i++) {
                    char hintChar = hint.charAt(i);
                    char userWordChar = userWord.charAt(i);
                    char wordChar = word.charAt(i);

                    if (hintChar == '+') {
                        if (wordChar != userWordChar) {
                            iterator.remove();
                            break;
                        }
                    } else if (hintChar == '^') {
                        if (wordChar == userWordChar || !word.contains(String.valueOf(userWordChar))) {
                            iterator.remove();
                            break;
                        }
                    } else if (hintChar == '-') {
                        if (word.contains(String.valueOf(userWordChar))) {
                            boolean hasMatch = false;
                            for (int j = 0; j < 5; j++) {
                                if (hint.charAt(j) == '+' && userWord.charAt(j) == userWordChar) {
                                    hasMatch = true;
                                    break;
                                }
                            }
                            if (!hasMatch) {
                                iterator.remove();
                                break;
                            }
                        }
                    }
                }
            }
        }

        List<String> matchingWords = new ArrayList<>(possibleWords);
        String result = matchingWords.get(random.nextInt(matchingWords.size()));
        log.printf("Hint word generated: %s", result);
        return result;
    }

    public boolean isUserWordCorrect(String userWord) throws WordNotFoundInDictionary, WordHasIncorrectLength {
        if (userWord.length() != 5) {
            throw new WordHasIncorrectLength("Word has incorrect length");
        }
        if (!dictionary.getWords().contains(userWord)) {
            throw new WordNotFoundInDictionary("Not found in dictionary");
        }
        return true;
    }

    public String getAnswer() {
        return answer;
    }

    public int getSteps() {
        return steps;
    }
}
