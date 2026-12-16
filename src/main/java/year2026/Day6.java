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
    private static int sqrt;
    private static Light[][] grid;

    static void main() {
        long startTime = System.nanoTime();

        getAndProcessInputData();
        fillGridAndSolvePart1();
        solvePart2();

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
        grid = new Light[sqrt][sqrt];
    }

    private static void fillGridAndSolvePart1() {
        var row = grid[0];
        Light corner = null;
        for (var light : lightData.allLights) {
            if (light.connectionCount == 2) {
                corner = row[0] = light;
                break;
            }
        }
        if (corner == null) throw new RuntimeException("No corner found.");
        Light l = corner, u = corner, r = corner.connections[0], d = corner.connections[1];
        row[1] = r;
        grid[1][0] = d;
        for (int i = 2; i < sqrt; i++) {
            var nextR = findNextBorderLight(r, l);
            l = r;
            r = nextR;
            row[i] = r;
            var nextD = findNextBorderLight(d, u);
            u = d;
            d = nextD;
            grid[i][0] = d;
        }
        for (int y = 1; y < sqrt; y++) {
            var aboveRow = row;
            row = grid[y];
            for (int x = 1; x < sqrt; x++) {
                row[x] = findDiagonalNeighbor(aboveRow[x-1], aboveRow[x], row[x-1]);
            }
        }
        int center = sqrt/2;
        System.out.println("\nCenter light ID (part 1 answer): "+grid[center][center].id);
    }

    private static Light findNextBorderLight(Light curr, Light prev) {
        for (int i = 0; i < curr.connectionCount; i++) {
            var o = curr.connections[i];
            if (o != prev && o.connectionCount < 4) return o;
        }
        throw new RuntimeException("Next border light not found.");
    }

    private static Light findDiagonalNeighbor(Light prev, Light a, Light b) {
        for (int i = 0; i < a.connectionCount; i++) {
            Light n = a.connections[i];
            if (n == prev) continue;
            for (int j = 0; j < b.connectionCount; j++) {
                if (n == b.connections[j]) return n;
            }
        }
        throw new RuntimeException("Diagonal neighbor not found.");
    }

    private static void solvePart2() {
        int q1 = 0, r1 = 0, q2 = 0, r2 = 0, q2026 = 0, r2026 = 0, found = 0;
        qLoop: for (int q = 0; q < sqrt; q++) {
            var row = grid[q];
            for (int r = 0; r < sqrt; r++) {
                switch (row[r].id) {
                    case 1 -> { q1 = q; r1 = r; } // 47,30 (q,r) <-- The relation between these two "true" coordinates is what we use
                    case 2 -> { q2 = q; r2 = r; } // 29,59 (q,r) <-- to calculate the "true" coordinates of the Light with ID 2026.
                    case 2026 -> { q2026 = q; r2026 = r; }
                    default -> { continue; }
                }
                if (++found == 3) break qLoop;
            }
        }
        if (found < 3) throw new RuntimeException("Invalid input");
        int q1LessQ2 = q1 - q2, r1LessR2 = r1 - r2;
        boolean trueFirstCoordIsQ = Math.abs(q1LessQ2) == 18;
        if ((trueFirstCoordIsQ && Math.abs(r1LessR2) != 29) || (!trueFirstCoordIsQ && (Math.abs(q1LessQ2) != 29 || Math.abs(r1LessR2) != 18))) {
            throw new RuntimeException("I've misunderstood this problem...");
        }
        boolean qIsInverted = trueFirstCoordIsQ ? q1LessQ2 == -18 : q1LessQ2 == 29;
        boolean rIsInverted = trueFirstCoordIsQ ? r1LessR2 == 29 : r1LessR2 == -18;
        int q2026LessQ1 = qIsInverted ? -(q2026 - q1) : q2026 - q1;
        int r2026LessR1 = rIsInverted ? -(r2026 - r1) : r2026 - r1;
        int trueQ = 47 + (trueFirstCoordIsQ ? q2026LessQ1 : r2026LessR1);
        int trueR = 30 + (trueFirstCoordIsQ ? r2026LessR1 : q2026LessQ1);
        System.out.println("\nTrue coordinates of light with ID 2026 (part 2 answer): "+trueQ+","+trueR);
    }

    private static class Light {
        int id, connectionCount = 0;
        Light[] connections = new Light[4];

        Light(int id) { this.id = id; }

        void connect(Light o) {
            for (int i = 0; i < connectionCount; i++) {
                if (connections[i] == o) return;
            }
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
