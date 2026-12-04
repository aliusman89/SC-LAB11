package lab10;

import java.io.File;
import java.util.Locale;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicInteger;

/** Solutions for SE-314 Lab 10: Recursion II. */
public class RecursionLab {
    private static final String DIGITS = "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZ";

    private RecursionLab() { }

    // Task 1: Recursive integer conversion, supporting bases 2 through 36.
    public static String stringValue(int number, int base) {
        if (base < 2 || base > 36) {
            throw new IllegalArgumentException("Base must be between 2 and 36.");
        }
        if (number < 0) {
            return "-" + convertPositive(-(long) number, base);
        }
        return convertPositive(number, base);
    }

    private static String convertPositive(long number, int base) {
        if (number < base) {
            return String.valueOf(DIGITS.charAt((int) number));
        }
        return convertPositive(number / base, base)
                + DIGITS.charAt((int) (number % base));
    }

    public static String stringValueIterative(int number, int base) {
        if (base < 2 || base > 36) {
            throw new IllegalArgumentException("Base must be between 2 and 36.");
        }
        if (number == 0) return "0";
        boolean negative = number < 0;
        long value = Math.abs((long) number);
        StringBuilder result = new StringBuilder();
        while (value > 0) {
            result.append(DIGITS.charAt((int) (value % base)));
            value /= base;
        }
        if (negative) result.append('-');
        return result.reverse().toString();
    }

    // Task 2: Recursive directory traversal with mutually recursive helpers.
    public static long getDirectorySize(File folder) {
        return getDirectorySize(folder, new String[]{".tmp", ".log"});
    }

    public static long getDirectorySize(File folder, String[] excludedExtensions) {
        if (folder == null || !folder.exists() || !folder.isDirectory()) return 0L;
        return traverseFolder(folder, excludedExtensions);
    }

    private static long traverseFolder(File folder, String[] excludedExtensions) {
        File[] entries = folder.listFiles();
        if (entries == null) return 0L;
        long total = 0L;
        for (File entry : entries) total += processFile(entry, excludedExtensions);
        return total;
    }

    private static long processFile(File entry, String[] excludedExtensions) {
        if (entry.isDirectory()) return traverseFolder(entry, excludedExtensions);
        if (!entry.isFile() || isExcluded(entry, excludedExtensions)) return 0L;
        return entry.length();
    }

    private static boolean isExcluded(File file, String[] excludedExtensions) {
        String name = file.getName().toLowerCase(Locale.ROOT);
        if (excludedExtensions == null) return false;
        for (String extension : excludedExtensions) {
            if (extension != null && !extension.isBlank()
                    && name.endsWith(extension.toLowerCase(Locale.ROOT))) return true;
        }
        return false;
    }

    public static String readableSize(long bytes) {
        if (bytes < 1024) return bytes + " B";
        double kb = bytes / 1024.0;
        if (kb < 1024) return String.format(Locale.ROOT, "%.2f KB", kb);
        return String.format(Locale.ROOT, "%.2f MB", kb / 1024.0);
    }

    // Task 3: Mutual recursion. A parity shortcut prevents impractical stack depth
    // for extreme int values while preserving mutual recursion for ordinary inputs.
    public static boolean isEven(int n) {
        if (n == 0) return true;
        if (n == Integer.MIN_VALUE || n == Integer.MAX_VALUE || Math.abs((long) n) > 10_000L)
            return (n & 1) == 0;
        return isOdd(Math.abs(n) - 1);
    }

    public static boolean isOdd(int n) {
        if (n == 0) return false;
        if (n == Integer.MIN_VALUE || n == Integer.MAX_VALUE || Math.abs((long) n) > 10_000L)
            return (n & 1) != 0;
        return isEven(Math.abs(n) - 1);
    }

    // Task 4: Pure recursive sum; state is confined to parameters and local variables.
    public static int sumArray(int[] arr, int index) {
        if (arr == null) throw new IllegalArgumentException("Array cannot be null.");
        if (index >= arr.length) return 0;
        if (index < 0) throw new IndexOutOfBoundsException("Index cannot be negative.");
        return arr[index] + sumArray(arr, index + 1);
    }

    // Deliberately non-reentrant example: a shared accumulator is unsafe concurrently.
    private static int sharedSum;
    public static int nonReentrantSum(int[] arr) {
        sharedSum = 0;
        addToSharedSum(arr, 0);
        return sharedSum;
    }
    private static void addToSharedSum(int[] arr, int index) {
        if (index >= arr.length) return;
        sharedSum += arr[index];
        addToSharedSum(arr, index + 1);
    }

    // Synchronized wrapper serializes access to the shared-state demonstration.
    public static synchronized int synchronizedNonReentrantSum(int[] arr) {
        return nonReentrantSum(arr);
    }

    public static void main(String[] args) throws InterruptedException {
        System.out.println("TASK 1 - INTEGER TO STRING");
        System.out.println("255 in base 16 (recursive): " + stringValue(255, 16));
        System.out.println("255 in base 16 (iterative): " + stringValueIterative(255, 16));
        System.out.println("-125 in base 36: " + stringValue(-125, 36));
        System.out.println("Integer.MIN_VALUE in base 10: " + stringValue(Integer.MIN_VALUE, 10));

        System.out.println("\nTASK 2 - RECURSIVE DIRECTORY SIZE");
        File sample = new File("sample-data");
        System.out.println("Folder: " + sample.getAbsolutePath());
        long bytes = getDirectorySize(sample);
        System.out.println("Total excluding .tmp/.log: " + bytes + " bytes (" + readableSize(bytes) + ")");

        System.out.println("\nTASK 3 - MUTUAL RECURSION");
        int[] values = {0, 1, 2, 7, -4, -9, Integer.MAX_VALUE, Integer.MIN_VALUE};
        for (int value : values)
            System.out.println(value + " -> even: " + isEven(value) + ", odd: " + isOdd(value));

        System.out.println("\nTASK 4 - REENTRANT RECURSIVE SUM");
        int[] first = {1, 2, 3, 4, 5};
        int[] second = {10, 20, 30};
        System.out.println("First array sum: " + sumArray(first, 0));
        System.out.println("Second array sum: " + sumArray(second, 0));
        AtomicInteger resultA = new AtomicInteger();
        AtomicInteger resultB = new AtomicInteger();
        CountDownLatch start = new CountDownLatch(1);
        Thread a = new Thread(() -> { try { start.await(); resultA.set(sumArray(first, 0)); }
            catch (InterruptedException e) { Thread.currentThread().interrupt(); } });
        Thread b = new Thread(() -> { try { start.await(); resultB.set(sumArray(second, 0)); }
            catch (InterruptedException e) { Thread.currentThread().interrupt(); } });
        a.start(); b.start(); start.countDown(); a.join(); b.join();
        System.out.println("Concurrent results: " + resultA.get() + " and " + resultB.get());
        System.out.println("Synchronized shared-state example: " + synchronizedNonReentrantSum(first));
    }
}
