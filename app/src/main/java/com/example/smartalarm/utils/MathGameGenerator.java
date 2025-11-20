package com.example.smartalarm.utils;
import java.util.Random;

public class MathGameGenerator {

    private static final Random random = new Random();
    private int num1;
    private int num2;
    private int operation; // 0: +, 1: -, 2: *, 3: /
    private int correctAnswer;

    public void generateProblem() {
        operation = random.nextInt(4);

        switch (operation) {
            case 0: // Addition
                num1 = random.nextInt(50) + 1;
                num2 = random.nextInt(50) + 1;
                correctAnswer = num1 + num2;
                break;
            case 1: // Subtraction
                num1 = random.nextInt(50) + 25;
                num2 = random.nextInt(25) + 1;
                correctAnswer = num1 - num2;
                break;
            case 2: // Multiplication
                num1 = random.nextInt(12) + 1;
                num2 = random.nextInt(12) + 1;
                correctAnswer = num1 * num2;
                break;
            case 3: // Division
                correctAnswer = random.nextInt(12) + 1;
                num2 = random.nextInt(12) + 1;
                num1 = correctAnswer * num2;
                break;
        }
    }

    public String getProblemText() {
        String operator;
        switch (operation) {
            case 0: operator = " + "; break;
            case 1: operator = " - "; break;
            case 2: operator = " × "; break;
            case 3: operator = " ÷ "; break;
            default: operator = " + ";
        }
        return num1 + operator + num2 + " = ?";
    }

    public boolean checkAnswer(int userAnswer) {
        return userAnswer == correctAnswer;
    }

    public int getCorrectAnswer() {
        return correctAnswer;
    }

    public String[] getMultipleChoiceOptions() {
        String[] options = new String[4];
        options[0] = String.valueOf(correctAnswer);

        // Tạo 3 đáp án sai
        for (int i = 1; i < 4; i++) {
            int wrongAnswer;
            do {
                int variation = random.nextInt(10) - 5; // -5 đến +5
                wrongAnswer = correctAnswer + variation;
            } while (wrongAnswer == correctAnswer || wrongAnswer < 0);
            options[i] = String.valueOf(wrongAnswer);
        }

        // Trộn các đáp án
        for (int i = options.length - 1; i > 0; i--) {
            int j = random.nextInt(i + 1);
            String temp = options[i];
            options[i] = options[j];
            options[j] = temp;
        }

        return options;
    }
}
