package year2026;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;

class Day4 {
    static private final int DAY = 4;
    static private final File INPUT_FILE = new File("input-files/2026/"+DAY+".txt");
    static private final ArrayList<String> barcodes = new ArrayList<>();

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
                barcodes.add(s);
                s = br.readLine();
            }
        } catch (IOException e) {throw new RuntimeException(e);}
    }

    private static void solve() {
        int total = 0;
        for (var barcode : barcodes) total += getMinInstructionLength(barcode);
        System.out.println("\nFewest instructions needed to print all barcodes (part 1 answer): "+total);
        var sb = new StringBuilder(); for (var barcode : barcodes) sb.append(barcode);
        System.out.println("\nFewest instructions needed to print the full, real barcode (part 2 answer): "+getMinInstructionLength(sb.toString()));
    }

    private static int getMinInstructionLength(String barcode) {
        int codeLen = barcode.length();
        newLengthLoop: for (int instrLen = 1; instrLen < codeLen; instrLen++) { // try possible lengths, starting with 1
            var instruction = barcode.substring(0, instrLen);
            for (int ii = 0; ii < instrLen; ii++) { // iterate through instruction characters by instruction index (ii)
                char instructionChar = instruction.charAt(ii);
                for (int ci = instrLen + ii; ci < codeLen; ci += instrLen) { // check all appropriate barcode indices
                    char codeChar = barcode.charAt(ci);
                    if (codeChar == '?') continue; // nothing to check if code has '?' at ci
                    if (instructionChar == '?') instructionChar = codeChar; // otherwise if instruction is a wildcard, hardcode instruction
                    else if (instructionChar != codeChar) continue newLengthLoop; // otherwise ensure matches; if not, try a longer length
                }
            }
            return instrLen; // if we reach this point, the last-tried length was successful
        }
        return codeLen; // if all lengths shorter than the entire barcode failed
    }

}
