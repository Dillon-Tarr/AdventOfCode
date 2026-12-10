package year2026;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;

class Day6 {
    static private final int DAY = 6;
    static private final Path INPUT_FILE_PATH = Path.of("input-files/2026/"+DAY+".txt");
    static private final ArrayList<String> inputRows = new ArrayList<>();

    static void main() {
        long startTime = System.nanoTime();

        getInputData();
        solve();

        System.out.println("\nExecution time in ms: "+((double) (System.nanoTime()-startTime)/1000000));
    }

    private static void getInputData() {
        try { inputRows.addAll(Files.readAllLines(INPUT_FILE_PATH)); }
        catch (IOException e) {throw new RuntimeException(e);}
    }

    private static void solve() {
        var lightData = new HashMap<Integer, Light>(inputRows.size());
        for (var row : inputRows)  {
            var numStrings = row.split("[-,]");
            var light = lightData.computeIfAbsent(Integer.parseInt(numStrings[0]), Light::new);
            for (int i = 1; i < numStrings.length; i++) {
                var otherLight = lightData.computeIfAbsent(Integer.parseInt(numStrings[i]), Light::new);
                light.addConnection(otherLight);
                otherLight.addConnection(light);
            }
        }
        var corners = new Light[4]; int cornersFound = 0; // for orienting for part 2 later
        var currentWave = new ArrayList<Light>();
        for (var light : lightData.values()) {
            light.activeDegree = light.connectionCount;
            if (light.activeDegree < 4) {
                currentWave.add(light);
                if (light.activeDegree == 2) corners[cornersFound++] = light;
            }
        }
        int remaining = lightData.size();
        while (remaining > 1) {
            var nextWave = new ArrayList<Light>();
            for (var light : currentWave) {
                remaining--;
                for (int i = 0; i < light.connectionCount; i++) {
                    var otherLight = light.connections[i];
                    if (otherLight != null && --otherLight.activeDegree == 3) nextWave.add(otherLight);
                }
            }
            currentWave = nextWave;
        }
        System.out.println("\nCenter light ID (part 1 answer): "+currentWave.removeLast().id);
    }

    private static class Light {
        int id, connectionCount = 0, activeDegree = -1;
        Light[] connections = new Light[4];

        Light(int id) { this.id = id; }

        private void addConnection(Light light) {
            for (int i = 0; i < connectionCount; i++) if (connections[i] == light) return;
            connections[connectionCount++] = light;
            if (connectionCount > 4) throw new RuntimeException("Bad input or bad logic!");
        }

    }

}
