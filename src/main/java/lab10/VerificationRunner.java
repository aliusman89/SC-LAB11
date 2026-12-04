package lab10;

import java.io.File;
import java.nio.file.Files;

/** Lightweight executable checks; the JUnit 5 equivalents are in src/test/java. */
public class VerificationRunner {
    private static int passed;
    private static void check(String name, boolean condition) {
        if (!condition) throw new AssertionError("FAILED: " + name);
        passed++;
        System.out.println("[PASS] " + name);
    }
    public static void main(String[] args) throws Exception {
        check("base-16 conversion", "FF".equals(RecursionLab.stringValue(255, 16)));
        check("negative conversion", "-3F".equals(RecursionLab.stringValue(-63, 16)));
        check("base-36 digit", "Z".equals(RecursionLab.stringValue(35, 36)));
        check("minimum integer conversion", "-2147483648".equals(RecursionLab.stringValue(Integer.MIN_VALUE, 10)));
        boolean invalid = false;
        try { RecursionLab.stringValue(10, 37); } catch (IllegalArgumentException ex) { invalid = true; }
        check("invalid base rejected", invalid);
        File root = Files.createTempDirectory("lab10-check").toFile();
        Files.write(new File(root, "keep.txt").toPath(), new byte[100]);
        Files.write(new File(root, "skip.log").toPath(), new byte[50]);
        check("directory recursion and extension exclusion", RecursionLab.getDirectorySize(root) == 100);
        check("zero even / not odd", RecursionLab.isEven(0) && !RecursionLab.isOdd(0));
        check("negative parity", RecursionLab.isEven(-4) && RecursionLab.isOdd(-7));
        check("integer boundary parity", RecursionLab.isOdd(Integer.MAX_VALUE) && RecursionLab.isEven(Integer.MIN_VALUE));
        check("recursive array sum", RecursionLab.sumArray(new int[]{1,2,3,4,5}, 0) == 15);
        check("empty array sum", RecursionLab.sumArray(new int[0], 0) == 0);
        System.out.println("RESULT: " + passed + " checks passed; 0 failed.");
    }
}
