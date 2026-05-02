package ru.yandex.practicum;

import java.io.PrintWriter;
import java.util.*;

public class WordleGame {

    private String answer;
    private int steps;
    private WordleDictionary dictionary;
    private PrintWriter log;
    private Map<String, String> wordsAndHints;
    private int currentAttempt;
    private boolean isWon;
    private List<String> hints;

    Random random = new Random();

    public WordleGame(String answer, int steps, WordleDictionary dictionary, PrintWriter log,
                      Map<String, String> wordsAndHints, int currentAttempt, boolean isWon) {
        this.answer = answer;
        this.steps = steps;
        this.dictionary = dictionary;
        this.log = log;
        this.wordsAndHints = wordsAndHints;
        this.currentAttempt = currentAttempt;
        this.isWon = isWon;
        this.hints = new ArrayList<>();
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
        wordsAndHints.put(userWord, hint);
        log.printf("For user word %s hint generated: %s%n", userWord, hint);
        return hint;
    }

    public String makeHintWord() {

        Set<String> possibleWords = new HashSet<>(dictionary.getWords());

        if (!hints.isEmpty()) {
            possibleWords.removeAll(hints);
            log.println("Used hints has been removed from possible words");
        }

        if (wordsAndHints.isEmpty()) {
            if (possibleWords.isEmpty()) {
                log.println("User got all hints");
                return "No hints left";
            }

            List<String> possibleWordsList = new ArrayList<>(possibleWords);
            String result = possibleWordsList.get(random.nextInt(possibleWordsList.size()));
            hints.add(result);
            return result;
        }

        for (Map.Entry<String, String> entry : wordsAndHints.entrySet()) {
            String hint = entry.getValue();
            String userWord = entry.getKey();

            Iterator<String> iterator = possibleWords.iterator();
            while (iterator.hasNext()) {
                String word = iterator.next();
                if (!isWordMatchesHint(word, userWord, hint)) {
                    iterator.remove();
                }
            }
        }

        if (possibleWords.isEmpty()) {
            log.println("User got all hints");
            return "No hints left";
        }

        List<String> matchingWords = new ArrayList<>(possibleWords);
        String result = matchingWords.get(random.nextInt(matchingWords.size()));
        hints.add(result);
        log.printf("Hint word generated: %s", result);
        return result;
    }

    private boolean isWordMatchesHint(String word, String userWord, String hint) {
        for (int i = 0; i < 5; i++) {
            char hintChar = hint.charAt(i);
            char userWordChar = userWord.charAt(i);
            char wordChar = word.charAt(i);

            if (hintChar == '+') {
                if (wordChar != userWordChar) {
                    return false;
                }
            } else if (hintChar == '^') {
                if (wordChar == userWordChar || !word.contains(String.valueOf(userWordChar))) {
                    return false;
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
                        return false;
                    }
                }
            }
        }
        return true;
    }

    public boolean isUserWordCorrect(String userWord) throws WordNotFoundInDictionaryException, WordHasIncorrectLengthException {
        if (userWord.length() != 5) {
            throw new WordHasIncorrectLengthException("Word has incorrect length");
        }
        if (!dictionary.getWords().contains(userWord)) {
            throw new WordNotFoundInDictionaryException("Not found in dictionary");
        }
        return true;
    }

    public String getAnswer() {
        return answer;
    }

    public int getSteps() {
        return steps;
    }

    public int getCurrentAttempt() {
        return currentAttempt;
    }

    public boolean isWon() {
        return isWon;
    }

    public void setCurrentAttempt(int currentAttempt) {
        this.currentAttempt = currentAttempt;
    }

    public void setWon(boolean won) {
        isWon = won;
    }
}
