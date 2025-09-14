/*
 * Troy Nelson
 * September 14 2025
 * Wordle Assignment 
 */

package WordleClone;

import java.io.*;
import java.util.*;

public class Main {

    public enum TileColor { GREEN, YELLOW, GREY }

    public static class LetterResult {
        char letter;
        TileColor color;

        public LetterResult(char letter, TileColor color) {
            this.letter = letter;
            this.color = color;
        }
    }

    // Game logic
    public static class WordleGame {
        private String answer;
        private List<String> guesses;

        public WordleGame(List<String> answers, List<String> guesses) {
            Random rand = new Random();
            this.answer = answers.get(rand.nextInt(answers.size())).toLowerCase();
            this.guesses = guesses;
        }

        public List<LetterResult> checkGuess(String guess) {
            guess = guess.toLowerCase();
            List<LetterResult> result = new ArrayList<>();
            boolean[] answerUsed = new boolean[5];

            // Check for correct letters
            for (int i = 0; i < 5; i++) {
                if (guess.charAt(i) == answer.charAt(i)) {
                    result.add(new LetterResult(guess.charAt(i), TileColor.GREEN));
                    answerUsed[i] = true;
                } else {
                    result.add(null); 
                }
            }

            // Check misplaced and wrong letters 
            for (int i = 0; i < 5; i++) {
                if (result.get(i) != null) continue; 

                char c = guess.charAt(i);
                boolean found = false;
                for (int j = 0; j < 5; j++) {
                    if (!answerUsed[j] && answer.charAt(j) == c) {
                        found = true;
                        answerUsed[j] = true;
                        break;
                    }
                }
                if (found) {
                    result.set(i, new LetterResult(c, TileColor.YELLOW));
                } else {
                    result.set(i, new LetterResult(c, TileColor.GREY));
                }
            }
            return result;
        }

        public boolean isValidWord(String guess) {
            return guesses.contains(guess.toLowerCase());
        }

        public boolean isCorrectGuess(String guess) {
            return guess.equalsIgnoreCase(answer);
        }

        public String getAnswer() {
            return answer;
        }
    }

    public static List<String> loadWordList(String filename) {
        List<String> list = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(filename))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.trim().length() == 5)
                    list.add(line.trim().toLowerCase());
            }
        } catch (IOException e) {
            System.out.println("Error loading word list: " + filename);
        }
        return list;
    }

    public static void main(String[] args) {
        List<String> guesses = loadWordList("guesses.txt");
        List<String> answers = loadWordList("answers.txt");

        if (guesses.isEmpty() || answers.isEmpty()) {
            System.out.println("Word lists cannot be empty.");
            return;
        }

        Scanner scanner = new Scanner(System.in);
        WordleGame game = new WordleGame(answers, guesses);
        int attempts = 6;

        System.out.println("Welcome to Wordle!");
        System.out.println();
        System.out.println("How to Play:");
        System.out.println("You have " + attempts + " attempts to guess the 5-letter word.");
        System.out.println();
        System.out.println("  [A] = Correct letter in the correct position (Green)");
        System.out.println("  (A) = Correct letter in the wrong position (Yellow)");
        System.out.println("   A  = Letter not in the word (Grey)");
        System.out.println();

        for (int attempt = 1; attempt <= attempts; attempt++) {
            System.out.print("Enter guess #" + attempt + ": ");
            String guess = scanner.nextLine().trim().toLowerCase();

            if (guess.length() != 5) {
                System.out.println("Please enter a 5-letter word.");
                attempt--; // don’t count invalid attempt
                continue;
            }
            if (!game.isValidWord(guess)) {
                System.out.println("Word not in list.");
                attempt--; // don’t count invalid attempt
                continue;
            }

            List<LetterResult> results = game.checkGuess(guess);

            // Print feedback
            for (LetterResult r : results) {
                switch (r.color) {
                    case GREEN -> System.out.print("[" + Character.toUpperCase(r.letter) + "]");
                    case YELLOW -> System.out.print("(" + Character.toUpperCase(r.letter) + ")");
                    case GREY -> System.out.print(" " + Character.toUpperCase(r.letter) + " ");
                }
            }
            System.out.println();

            if (game.isCorrectGuess(guess)) {
                System.out.println("Congratulations! You guessed the word!");
                return;
            }
        }

        System.out.println("Game over! The word was: " + game.getAnswer().toUpperCase());
    }
}
