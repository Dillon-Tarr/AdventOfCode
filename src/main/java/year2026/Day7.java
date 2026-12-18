package year2026;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

class Day7 {
    private static final int DAY = 7;
    private static final Path INPUT_FILE_PATH = Path.of("input-files/2026/" + DAY + ".txt");
    private static final LocationStore locationStore = new LocationStore();

    static void main() {
        long startTime = System.nanoTime();

        getAndProcessInputData();
        solve();

        System.out.println("\nExecution time in ms: " + ((double) (System.nanoTime() - startTime) / 1000000));
    }

    private static void getAndProcessInputData() {
        ArrayList<String> lines;
        try {
            lines = new ArrayList<>(Files.readAllLines(INPUT_FILE_PATH));
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        for (var line : lines) {
            locationStore.addFormula(new Formula(line));
        }
    }

    private static void solve() {
        var SHOVEL = locationStore.getLocation("SHOVEL");
        var unfoundList = new ArrayList<>(locationStore.list);
        mainLoop: while (true) {
            for (int i = 0; i < unfoundList.size(); i++) {
                var location = unfoundList.get(i);
                if (location.find()) {
                    unfoundList.remove(i--);
                    System.out.println("unfoundList size reduced to: "+unfoundList.size());
                    if (location == SHOVEL) break mainLoop;
                }
            }
        }
        System.out.println("\nShovel coordinates (part 1 answer): "+SHOVEL.y+","+SHOVEL.x);
        var X = locationStore.getLocation("X");
        mainLoop: while (true) { // gets stuck...
            for (int i = 0; i < unfoundList.size(); i++) {
                var location = unfoundList.get(i);
                if (location.find()) {
                    unfoundList.remove(i--);
                    System.out.println("unfoundList size reduced to: "+unfoundList.size());
                    if (location == X) break mainLoop;
                }
            }
        }
        System.out.println("\nX coordinates (part 2 answer): "+X.y+","+X.x);
    }

    private static class LocationStore {
        HashMap<String, Location> map = new HashMap<>(999);
        ArrayList<Location> list = new ArrayList<>(999);

        void addFormula(Formula f) {
            String n0 = f.n0, n1 = f.n1, n2 = f.n2;
            if (n0 == null) throw new RuntimeException("Invalid formula");
            var l0 = getLocation(n0);
            if (l0 == null) {
                l0 = new Location(f);
                addLocation(l0);
            } else {
                l0.addFormula(f);
            }
            if (n2 != null) { // type == BETWEEN
                var beyondFormulas = f.getBeyondFormulas();
                var l1 = getLocation(n1);
                if (l1 == null) {
                    l1 = new Location(beyondFormulas[0]);
                    addLocation(l1);
                } else {
                    l1.addFormula(beyondFormulas[0]);
                }
                var l2 = getLocation(n2);
                if (l2 == null) {
                    l2 = new Location(beyondFormulas[1]);
                    addLocation(l2);
                } else {
                    l2.addFormula(beyondFormulas[1]);
                }
            } else { // n2 == null
                if (n1 == null) return; // <-- TYPE == AT
                var l1 = getLocation(n1); // else TYPE == FROM
                var reversedFromFormula = new Formula(f);
                if (l1 == null) {
                    l1 = new Location(n1);
                    addLocation(l1);
                }
                l1.addFormula(reversedFromFormula);
            }
        }

        void addLocation(Location l) {
            if (map.containsKey(l.name)) throw new RuntimeException("Location already exists");
            map.put(l.name, l);
            list.add(l);
        }

        Location getLocation(String name) {
            return map.get(name);
        }

    }

    private static class Location {
        String name;
        ArrayList<Formula> formulas = new ArrayList<>();
        boolean found = false;
        int y = -1, x = -1;

        Location(Formula f) {
            name = f.n0;
            formulas.add(f);
        }

        Location(String n) {
            name = n;
        }

        boolean find() {
            if (found) return true;
            if (formulas.isEmpty()) throw new RuntimeException("Location has no formulas??");
            for (var f : formulas) {
                var result = f.execute();
                if (result != null) {
                    y = result[0];
                    x = result[1];
                    found = true;
                    return true;
                }
            }
            return false;
        }

        void addFormula(Formula f) {
            formulas.add(f);
        }

    }

    enum Type { AT, FROM, BETWEEN, BEYOND }

    private static class Formula {
        String n0, n1, n2;
        Type type;
        int y, x;

        Formula(String s) {
            var split = s.split("[ ,]");
            n0 = split[0];
            switch (split[2].charAt(0)) {
                case 'a' -> {
                    type = Type.AT;
                    y = Integer.parseInt(split[3]);
                    x = Integer.parseInt(split[4]);
                }
                case 'b' -> {
                    type = Type.BETWEEN;
                    n1 = split[3];
                    n2 = split[5];
                }
                default -> {
                    type = Type.FROM;
                    n1 = split[5];
                    y = Integer.parseInt(split[2]);
                    x = Integer.parseInt(split[3]);
                }
            }
        }

        Formula(String dest, String halfwayPoint, String start) {
            type = Type.BEYOND; // dest is beyond halfwayPoint from start
            n0 = dest;
            n1 = halfwayPoint;
            n2 = start;
        }

        /** For creating a reversed FROM formula */
        Formula(Formula f) {
            if (f.type != Type.FROM) throw new IllegalArgumentException("Invalid type for this constructor.");
            n0 = f.n1;
            type = Type.FROM;
            n1 = f.n0;
            n2 = null;
            y = -(f.y);
            x = -(f.x);
        }

        Formula[] getBeyondFormulas() {
            var f1 = new Formula(n1, n0, n2); // n1 is beyond n0 from n2
            var f2 = new Formula(n2, n0, n1); // n2 is beyond n0 from n1
            return new Formula[]{f1, f2};
        }

        int[] execute() {
            switch (type) {
                case AT -> { return new int[]{y, x}; }
                case FROM -> {
                    var l1 = locationStore.getLocation(n1);
                    if (!l1.found) return null;
                    return new int[]{y+l1.y, x+l1.x};
                }
                case BETWEEN -> {
                    var l1 = locationStore.getLocation(n1);
                    if (!l1.found) return null;
                    var l2 = locationStore.getLocation(n2);
                    if (!l2.found) return null;
                    int yMax, yMin, xMax, xMin;
                    if (l1.y > l2.y) { yMax = l1.y; yMin = l2.y; }
                    else { yMax = l2.y; yMin = l1.y; }
                    if (l1.x > l2.x) { xMax = l1.x; xMin = l2.x; }
                    else { xMax = l2.x; xMin = l1.x; }
                    return new int[]{yMin+((yMax-yMin)/2), xMin+((xMax-xMin)/2)};
                }
                case BEYOND -> {
                    var l1 = locationStore.getLocation(n1); // l0 is beyond l1 from l2
                    if (!l1.found) return null;
                    var l2 = locationStore.getLocation(n2);
                    if (!l2.found) return null;
                    return new int[]{l1.y+(l1.y-l2.y), l1.x+(l1.x-l2.x)};
                }
                default -> throw new IllegalArgumentException("Invalid type: "+type);
            }
        }

    }

}
