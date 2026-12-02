package year2026;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;

class Day2 {
    static private final int DAY = 2;
    static private final File INPUT_FILE = new File("input-files/2026/"+DAY+".txt");
    static private char[] instructions;

    static void main() {
        long startTime = System.nanoTime();

        getInputData();
        solve();

        System.out.println("\nExecution time in ms: "+((double) (System.nanoTime()-startTime)/1000000));
    }

    private static void getInputData() {
        try (BufferedReader br = new BufferedReader(new FileReader(INPUT_FILE))) {
            instructions = br.readLine().toCharArray();
        } catch (IOException e) {throw new RuntimeException(e);}
    }

    private static void solve() {
        int steps = 0, color = 0;
        boolean o = false, y = false, g = false, b = false, v = false;
        for (int i = 0; i < instructions.length; i++) {
            int nextColor;
            switch(instructions[i]) {
                case 'r' -> nextColor = 0;
                case 'o' -> { o = true;  nextColor = 1; }
                case 'y' -> { y = true; nextColor = 2; }
                case 'g' -> { g = true; nextColor = 3; }
                case 'b' -> { b = true; nextColor = 4; }
                case 'v' -> { v = true; nextColor = 5; }
                default -> throw new IllegalArgumentException("Illegal color character");
            }
            steps += nextColor-color;
            if (nextColor <= color) steps += 6;
            color = nextColor;
        }
        System.out.println("\nDistance travelled by the robot (part 1 answer): "+steps);
        steps = (instructions.length*6)-5; // -5 accounts for 1 less step (than 6) going from r->v->b->g->y->o;
        if (!o) { steps++; // if no o at end of trip, undo accounting for it, AND:
            if (!y) { steps++; // if no y, do the same, working back through the necessary order of letters:
                if (!g) { steps++; if (!b) { steps++; if (!v) steps++; } }
            } // no need to check for absence of r, since we start at r (and don't have to move to it from another color)
        }
        System.out.println("\nDistance travelled by the robot with modified instructions (part 2 answer): "+steps);
    }

}
