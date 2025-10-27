package src;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * A program to generate all permutations of a string using both
 * recursive and non-recursive (iterative) algorithms.
 */
public class StringPermutations {

    /**
     * Main driver method to demonstrate the permutation functions.
     * @param args Command-line arguments (not used).
     */
    public static void main(String[] args) {
        String str1 = "ABC";
        String str2 = "AAB";

        System.out.println("--- Recursive Permutations for '" + str1 + "' ---");
        List<String> perms1 = generatePermutationsRecursive(str1, false); // uniqueOnly = false
        System.out.println("All (" + perms1.size() + "): " + perms1);

        System.out.println("\n--- Recursive Permutations for '" + str2 + "' ---");
        List<String> perms2All = generatePermutationsRecursive(str2, false); // uniqueOnly = false
        System.out.println("All (" + perms2All.size() + "): " + perms2All);

        List<String> perms2Unique = generatePermutationsRecursive(str2, true); // uniqueOnly = true
        System.out.println("Unique (" + perms2Unique.size() + "): " + perms2Unique);

        System.out.println("\n--- Iterative Permutations for '" + str2 + "' ---");
        List<String> permsIterAll = generatePermutationsIterative(str2, false);
        System.out.println("All (" + permsIterAll.size() + "): " + permsIterAll);

        List<String> permsIterUnique = generatePermutationsIterative(str2, true);
        System.out.println("Unique (" + permsIterUnique.size() + "): " + permsIterUnique);
    }

    /**
     * Public-facing method to generate permutations recursively.
     *
     * @param str        The input string.
     * @param uniqueOnly If true, only unique permutations are returned (handles
     * duplicate chars in input).
     * If false, all permutations are returned.
     * @return A list of permutation strings.
     */
    public static List<String> generatePermutationsRecursive(String str, boolean uniqueOnly) {
        // Error handling
        if (str == null) {
            return new ArrayList<>();
        }

        List<String> results = new ArrayList<>();
        if (str.isEmpty()) {
            results.add("");
            return results;
        }

        if (uniqueOnly) {
            // Use a helper that prunes the recursion tree to avoid duplicates
            recursiveHelperUnique(str.toCharArray(), 0, results);
        } else {
            // Use the standard helper that generates all permutations
            recursiveHelper(str.toCharArray(), 0, results);
        }
        return results;
    }

    /**
     * Standard recursive helper (backtracking with swap).
     * Generates all permutations, including duplicates if input chars are repeated.
     *
     * @param chars   The string as a character array (mutated).
     * @param l       The current "left" index (current recursion depth).
     * @param results The list to add results to.
     */
    private static void recursiveHelper(char[] chars, int l, List<String> results) {
        // Base Case: A permutation is complete
        if (l == chars.length - 1) {
            results.add(new String(chars));
            return;
        }

        // Recursive Step:
        for (int i = l; i < chars.length; i++) {
            swap(chars, l, i); // Swap
            recursiveHelper(chars, l + 1, results); // Recurse
            swap(chars, l, i); // Backtrack
        }
    }

    /**
     * Recursive helper that avoids generating duplicate permutations.
     *
     * @param chars   The string as a character array (mutated).
     * @param l       The current "left" index.
     * @param results The list to add results to.
     */
    private static void recursiveHelperUnique(char[] chars, int l, List<String> results) {
        // Base Case: A permutation is complete
        if (l == chars.length - 1) {
            results.add(new String(chars));
            return;
        }

        // Use a set to track characters used at this level of recursion
        Set<Character> used = new HashSet<>();
        for (int i = l; i < chars.length; i++) {
            // If this char hasn't been used at this position, proceed
            if (used.add(chars[i])) {
                swap(chars, l, i); // Swap
                recursiveHelperUnique(chars, l + 1, results); // Recurse
                swap(chars, l, i); // Backtrack
            }
        }
    }

    /**
     * Generates permutations using a non-recursive (iterative) algorithm.
     * Implements Heap's Algorithm.
     *
     * @param str        The input string.
     * @param uniqueOnly If true, filters the final list to return only unique permutations.
     * @return A list of permutation strings.
     */
    public static List<String> generatePermutationsIterative(String str, boolean uniqueOnly) {
        // Error handling
        if (str == null) {
            return new ArrayList<>();
        }

        List<String> results = new ArrayList<>();
        if (str.isEmpty()) {
            results.add("");
            return results;
        }

        char[] a = str.toCharArray();
        int n = a.length;
        int[] c = new int[n]; // Counter array for Heap's algorithm

        results.add(new String(a)); // Add the initial permutation

        int i = 0;
        while (i < n) {
            if (c[i] < i) {
                if (i % 2 == 0) {
                    // Even
                    swap(a, 0, i);
                } else {
                    // Odd
                    swap(a, c[i], i);
                }
                results.add(new String(a)); // Store new permutation
                c[i]++;
                i = 0;
            } else {
                c[i] = 0;
                i++;
            }
        }

        // If uniqueOnly is requested, filter the results
        if (uniqueOnly) {
            return new ArrayList<>(new HashSet<>(results));
        } else {
            return results;
        }
    }

    /**
     * Utility method to swap two characters in a char array.
     * @param chars The character array.
     * @param i     Index of first character.
     * @param j     Index of second character.
     */
    private static void swap(char[] chars, int i, int j) {
        char temp = chars[i];
        chars[i] = chars[j];
        chars[j] = temp;
    }
}
