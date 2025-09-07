package game;
import java.util.*;

public class GuessTheNumberGame {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        Random rand = new Random();

        int rounds = 3; // total number of rounds
        int totalScore = 0;

        System.out.println("🎮 Welcome to the Guess the Number Game!");
        System.out.println("I will think of a number between 1 and 100.");
        System.out.println("You need to guess it in limited attempts.\n");

        for (int round = 1; round <= rounds; round++) {
            int numberToGuess = rand.nextInt(100) + 1;
            int maxAttempts = 7;
            int attempts = 0;
            boolean guessed = false;

            System.out.println("🔹 Round " + round + " begins! (You have " + maxAttempts + " attempts)");

            while (attempts < maxAttempts) {
                System.out.print("Enter your guess (1–100): ");
                int guess = scanner.nextInt();
                attempts++;

                if (guess == numberToGuess) {
                    System.out.println("✅ Correct! You guessed it in " + attempts + " attempts.");
                    int points = (maxAttempts - attempts + 1) * 10; // more points if guessed quickly
                    totalScore += points;
                    System.out.println("You earned " + points + " points!\n");
                    guessed = true;
                    break;
                } else if (guess < numberToGuess) {
                    System.out.println("⬆️ Too low! Try again.");
                } else {
                    System.out.println("⬇️ Too high! Try again.");
                }
            }

            if (!guessed) {
                System.out.println("❌ Out of attempts! The number was " + numberToGuess + ".\n");
            }
        }

        System.out.println("🏆 Game Over! Your Total Score: " + totalScore);
        if (totalScore >= 150) {
            System.out.println("🔥 Excellent guessing skills!");
        } else if (totalScore >= 80) {
            System.out.println("👍 Good job, keep practicing!");
        } else {
            System.out.println("😅 Better luck next time!");
        }

        scanner.close();
    }
}
