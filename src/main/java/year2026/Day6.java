package year2026;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;

class Day6 {
    private static final int DAY = 6;
    private static final Path INPUT_FILE_PATH = Path.of("input-files/2026/" + DAY + ".txt");
    private static final ExtendedLightArray lightData = new ExtendedLightArray();
    private static Light corner1 = null;
    private static int sqrt;

    static void main() {
        long startTime = System.nanoTime();

        getAndProcessInputData();
        findFirstCorner();
        solvePart1();

        System.out.println("\nExecution time in ms: " + ((double) (System.nanoTime() - startTime) / 1000000));
    }

    private static void getAndProcessInputData() {
        byte[] data;
        try {
            data = Files.readAllBytes(INPUT_FILE_PATH);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        int i = 0, len = data.length;
        if (len == 0 || data[0] < '0') throw new RuntimeException("Invalid input");
        while (i < len) {
            while (i < len && data[i] < '0') i++;
            if (i >= len) break;
            int u = 0;
            while (i < len && data[i] >= '0' && data[i] <= '9') u = (u * 10) + (data[i++] - '0');
            var light = lightData.getOrCreate(u);
            while (i < len && data[i] > '\r') {
                while (i < len && data[i] < '0') i++;
                if (i >= len) break;
                int v = 0;
                while (i < len && data[i] >= '0' && data[i] <= '9') v = (v * 10) + (data[i++] - '0');
                lightData.getOrCreate(v).connect(light);
            }
        }
        sqrt = (int) Math.sqrt(lightData.allLights.size());
    }

    private static void findFirstCorner() {
        for (var light : lightData.allLights) {
            if (light.connectionCount == 2) {
                corner1 = light;
                return;
            }
        }
        throw new RuntimeException("No corner found.");
    }

    private static void solvePart1() {
        Light prev = corner1, a = prev.connections[0], b = prev.connections[1], next;
        int steps = 0;
        while (true) {
            next = findDiagonalNeighbor(prev, a, b);
            if (++steps == sqrt/2) break;
            Light nextA = null;
            for (int j = 0; j < next.connectionCount; j++) {
                Light cand = next.connections[j];
                if (cand == a || cand == b) continue;
                if (nextA == null) nextA = cand;
                else {
                    a = nextA;
                    b = cand;
                    prev = next;
                    break;
                }
            }
        }
        System.out.println("\nCenter light ID (part 1 answer): "+next.id);
    }

    private static Light findDiagonalNeighbor(Light prev, Light a, Light b) {
        for (int i = 0; i < a.connectionCount; i++) {
            Light n = a.connections[i];
            if (n == prev) continue;
            for (int j = 0; j < b.connectionCount; j++) {
                if (n == b.connections[j]) return n;
            }
        }
        throw new RuntimeException("Next not found.");
    }

    private static class Light {
        int id, connectionCount = 0;
        Light[] connections = new Light[4];

        Light(int id) { this.id = id; }

        void connect(Light o) {
            for (int i = 0; i < connectionCount; i++)
                if (connections[i] == o) return;
            if (connectionCount == 4) throw new RuntimeException("Bad input or bad logic!");
            connections[connectionCount++] = o;
            o.connections[o.connectionCount++] = this;
        }

    }

    private static class ExtendedLightArray {
        int baseLength = 2027;
        Light[] baseArray = new Light[baseLength];
        HashMap<Integer, Light> extendedMap = new HashMap<>();
        ArrayList<Light> allLights = new ArrayList<>(baseLength);

        Light getOrCreate(int id) {
            if (id < 0) throw new IllegalArgumentException("id must be >= zero");
            if (id < baseLength) {
                Light l = baseArray[id];
                if (l == null) {
                    l = new Light(id);
                    baseArray[id] = l;
                    allLights.add(l);
                }
                return l;
            }
            return extendedMap.computeIfAbsent(id, _ -> {
                Light l = new Light(id);
                allLights.add(l);
                return l;
            });
        }

    }

}
