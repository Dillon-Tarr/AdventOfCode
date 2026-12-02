package year2026;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;

class Day1 {
    static private final int DAY = 1;
    static private final File INPUT_FILE = new File("input-files/2026/"+DAY+".txt");
    static private final ArrayList<Integer> ids = new ArrayList<>();

    static void main() {
        long startTime = System.nanoTime();

        getInputData();
        solve();

        System.out.println("\nExecution time in ms: "+((double) (System.nanoTime()-startTime)/1000000));
    }

    private static void getInputData() {
        try (BufferedReader br = new BufferedReader(new FileReader(INPUT_FILE))) {
            String s = br.readLine();
            while (s != null) {
                ids.add(Integer.valueOf(s));
                s = br.readLine();
            }
        } catch (IOException e) {throw new RuntimeException(e);}
    }

    private static void solve() {
        var idToCountMap = new HashMap<Integer, Integer>();
        for (var id : ids) {
            int count = idToCountMap.getOrDefault(id, 0);
            idToCountMap.put(id, count+1);
        }
        int[] relevantIds = new int[3];
        int relevantCount, relevantId;
        for (int i = 0; i < 3; i++) {
            relevantCount = -1; relevantId = -1;
            var entrySet = idToCountMap.entrySet();
            if (entrySet.isEmpty()) throw new RuntimeException("Oops!");
            for (var entry : entrySet) {
                int count = entry.getValue();
                if (count > relevantCount) {
                    relevantCount = count;
                    relevantId = entry.getKey();
                }
            }
            relevantIds[i] = relevantId;
            idToCountMap.remove(relevantId);
        }
        int product = relevantIds[0] * relevantIds[1] * relevantIds[2];
        System.out.println("\nProduct of 3 most common IDs (part 1 answer): "+product);
        for (int i = 0; i < 3; i++) {
            relevantCount = Integer.MAX_VALUE; relevantId = -1;
            var entrySet = idToCountMap.entrySet();
            if (entrySet.isEmpty()) throw new RuntimeException("Oops!");
            for (var entry : entrySet) {
                int count = entry.getValue();
                if (count < relevantCount) {
                    relevantCount = count;
                    relevantId = entry.getKey();
                }
            }
            relevantIds[i] = relevantId;
            idToCountMap.remove(relevantId);
        }
        product = relevantIds[0] * relevantIds[1] * relevantIds[2];
        System.out.println("\nProduct of 3 least common IDs (part 2 answer): "+product);
    }

}
