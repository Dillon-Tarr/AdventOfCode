package year2026;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;

class Day5 {
    static private final int DAY = 5;
    static private final File INPUT_FILE = new File("input-files/2026/"+DAY+".txt");
    static private String inputString;

    static void main() {
        long startTime = System.nanoTime();

        getInputData();
        solve();

        System.out.println("\nExecution time in ms: "+((double) (System.nanoTime()-startTime)/1000000));
    }

    private static void getInputData() {
        try (BufferedReader br = new BufferedReader(new FileReader(INPUT_FILE))) {
            inputString = br.readLine();
        } catch (IOException e) {throw new RuntimeException(e);}
    }

    private static void solve() {
        var buttonValues = inputString.substring(1).split("[\\[\\]\\s]+");
        var buttons = new Button[buttonValues.length];
        for (int i = 0; i < buttons.length; i++) buttons[i] = new Button(buttonValues[i]);
        int sum = 0, p = 0, currentTop = 1, nextTop = 0;
        int[] stackA = new int[10000], stackB = new int[10000], currentStack, nextStack;
        var seen = new boolean[10000]; seen[0] = true;
        while (true) {
            if ((p & 1) == 0) { currentStack = stackA; nextStack = stackB; }
            else { currentStack = stackB; nextStack = stackA; }
            while (currentTop > 0) {
                int startVal = currentStack[--currentTop];
                for (var button : buttons) {
                    int result = button.press(startVal);
                    if (result <= 9999 && !seen[result]) { seen[result] = true; sum += result; nextStack[nextTop++] = result; }
                }
            }
            if (nextTop == 0) break;
            currentTop = nextTop;
            nextTop = 0;
            if (++p == 3) System.out.println("\nSum of numbers that can be created with input buttons in 3 presses (part 1 answer): "+sum);
        }
        System.out.println("\nSum of 0-4 digit numbers that can be created with any number of presses (part 2 answer): "+sum);
    }

    private static class Button {
        TYPE type;
        int value = -1;
        int n1, n2;

        private enum TYPE { APPEND, MULTIPLY, DIVIDE, REPLACE, BACKSPACE, OCTALIZE }

        Button(String s) {
            switch (s.charAt(0)) {
                case '*' -> { type = TYPE.MULTIPLY; value = Integer.parseInt(s.substring(1)); }
                case '/' -> { type = TYPE.DIVIDE; value = Integer.parseInt(s.substring(1)); }
                case 'o' -> type = TYPE.OCTALIZE;
                case 'b' -> type = TYPE.BACKSPACE;
                default -> {
                    if (s.length() > 1) { type = TYPE.REPLACE; n1 = s.charAt(0)-'0'; n2 = s.charAt(3)-'0'; }
                    else { type = TYPE.APPEND; value = s.charAt(0)-'0'; }
                }
            }
        }

        private int press (int n) {
            return switch (type) {
                case APPEND -> (n*10)+value;
                case MULTIPLY -> n*value;
                case DIVIDE -> n/value;
                case REPLACE -> digitReplace(n, n1, n2);
                case BACKSPACE -> n/10;
                case OCTALIZE -> octalize(n);
            };
        }

        private static int digitReplace(int n, int digitToReplace, int newDigit) {
            if (n == 0) return digitToReplace == 0 ? newDigit : 0;
            int result = 0, place = 1;
            while (n > 0) {
                int digit = n % 10;
                result += place * (digit == digitToReplace ? newDigit : digit);
                n /= 10; place *= 10;
            }
            return result;
        }

        private static int octalize(int n) {
            int result = 0, place = 1;
            while (n > 0) {
                result += (n & 7) * place;
                n >>>= 3; place *= 10;
            }
            return result;
        }
    }

}
