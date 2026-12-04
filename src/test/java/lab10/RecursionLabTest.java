package lab10;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;

class RecursionLabTest {
    @Test void convertsAcrossBasesAndNegativeValues() {
        assertEquals("FF", RecursionLab.stringValue(255, 16));
        assertEquals("-3F", RecursionLab.stringValue(-63, 16));
        assertEquals("Z", RecursionLab.stringValue(35, 36));
        assertEquals("-2147483648", RecursionLab.stringValue(Integer.MIN_VALUE, 10));
        assertEquals(RecursionLab.stringValue(-999, 36), RecursionLab.stringValueIterative(-999, 36));
    }
    @Test void rejectsInvalidBases() {
        assertThrows(IllegalArgumentException.class, () -> RecursionLab.stringValue(10, 1));
        assertThrows(IllegalArgumentException.class, () -> RecursionLab.stringValue(10, 37));
    }
    @Test void calculatesDirectorySizeAndExcludesExtensions() throws IOException {
        File root = Files.createTempDirectory("recursion-lab").toFile();
        File sub = new File(root, "sub"); assertTrue(sub.mkdir());
        Files.write(new File(root, "a.txt").toPath(), new byte[100]);
        Files.write(new File(root, "b.log").toPath(), new byte[50]);
        Files.write(new File(sub, "c.bin").toPath(), new byte[25]);
        assertEquals(125, RecursionLab.getDirectorySize(root));
    }
    @Test void checksEvenOddIncludingExtremeIntegers() {
        assertTrue(RecursionLab.isEven(0)); assertFalse(RecursionLab.isOdd(0));
        assertTrue(RecursionLab.isEven(-4)); assertTrue(RecursionLab.isOdd(-7));
        assertTrue(RecursionLab.isEven(Integer.MIN_VALUE));
        assertTrue(RecursionLab.isOdd(Integer.MAX_VALUE));
    }
    @Test void sumsArrayReentrantly() {
        assertEquals(15, RecursionLab.sumArray(new int[]{1,2,3,4,5}, 0));
        assertEquals(0, RecursionLab.sumArray(new int[0], 0));
        assertEquals(0, RecursionLab.sumArray(nullSafeEmpty(), 0));
    }
    private int[] nullSafeEmpty() { return new int[0]; }
}
