package year2026;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;

class Day3 {
    static private final int DAY = 3;
    static private final File INPUT_FILE = new File("input-files/2026/"+DAY+".txt");
    static private boolean[][] treeGrid;
    static private int height, width;

    static void main() {
        long startTime = System.nanoTime();

        getInputData();
        solve();

        System.out.println("\nExecution time in ms: "+((double) (System.nanoTime()-startTime)/1000000));
    }

    private static void getInputData() {
        var rows = new ArrayList<String>();
        try (BufferedReader br = new BufferedReader(new FileReader(INPUT_FILE))) {
            String s = br.readLine();
            while (s != null) {
                rows.add(s);
                s = br.readLine();
            }
        } catch (IOException e) {throw new RuntimeException(e);}
        height = rows.size();
        width = rows.getLast().length();
        treeGrid = new boolean[height][width];
        for (int y = 0; y < height; y++) {
            var row = rows.get(y);
            for (int x = 0; x < width; x++) if (row.charAt(x) == '#') treeGrid[y][x] = true;
        }
    }

    private static void solve() {
        int count = 0;
        for (int y1 = 0; y1 < height-1; y1++) {
            var row1 = treeGrid[y1];
            for (int x1 = 0; x1 < width-1; x1++) {
                if (row1[x1]) { // meaning found top-left corner of a potential square with y1, x1 coordinates
                    int y2 = y1+1, x2 = x1+1;
                    while (y2 < height && x2 < width) {
                        if (row1[x2]) {
                            var row2 = treeGrid[y2];
                            if (row2[x1] && row2[x2]) count++;
                        }
                        y2++; x2++;
                    }
                }
            }
        }
        System.out.println("\nCount of grid-aligned squares (part 1 answer): "+count);
        // Now we need to add non-grid-aligned squares.
        // The points of all non-grid-aligned squares can be defined like this:
        // p1 - least y value point (highest point of the square on the printed grid)
        // p2 - greatest x value point (rightmost point of the square); necessarily at least one unit right of and below p1
        // p3 - greatest y value point (lowest point of the square on the printed grid); necessarily at least 2 rows below p1
        // p4 - least x value point (leftmost point of the square); necessarily at least one unit left of and below p1
        //                  p1--(at y1, x1)
        //                ╱    ╲                  yDiff1 == y2-y1 == x1-x4 == y3-y4 == x2-x3;
        // (at y4, x4)--p4      p2--(at y2, x2)   xDiff1 == x2-x1 == y4-y1 == x3-x4 == y3-y2;
        //                ╲    ╱
        //                  p3--(at y3, x3)
        // First, p1 can be picked freely; then p2 can be picked at any point right of and below p1.
        // The positions of p3 and p4 can then be calculated.
        // If yDiff1 (functions also as xDiff2) represents the (absolute value of the) y-distance between p1 and p2,
        // and xDiff1 (functions also as yDiff2) represents the (absolute value of the) x-distance between p1 and p2,
        //  then: { y4 = y1+xDiff1; x4 = x1-yDiff1; y3 = y2+xDiff1; x3 = x2-yDiff1; }
        for (int y1 = 0; y1 < height-2; y1++) { // p3 must be at least 2 rows below p1
            var row1 = treeGrid[y1];
            for (int x1 = 1; x1 < width-1; x1++) { // p4 must be at least one column left of p1
                if (!row1[x1]) continue; // continue until a tree-endowed p1 point is found
                for (int y2 = y1+1; y2 < height-1; y2++) { // p2 must be at least 1 row above p3
                    int yDiff1 = y2-y1; int x4 = x1-yDiff1;
                    if (x4 < 0) break; // break entire y2 loop because x4 decreases as y2 increases
                    for (int x2 = x1+1; x2 < width; x2++) {
                        if (!treeGrid[y2][x2]) continue; // continue until a tree-endowed p2 point is found
                        int xDiff1 = x2-x1; int y3 = y2+xDiff1;
                        if (y3 >= height) break; // break entire x2 loop because y3 increases as x2 increases. This check also...
                        if (treeGrid[y3][x2-yDiff1] && treeGrid[y1+xDiff1][x4]) count++;// ... ensures y4 (y1+xDiff) is in bounds.
                    }
                }
            }
        }
        System.out.println("\nCount including non-grid-aligned squares (part 2 answer): "+count);
    }

}
