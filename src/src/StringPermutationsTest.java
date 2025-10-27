package src;

// Import JUnit 4's Test annotation
import org.junit.Test;

import src.StringPermutations;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

// Import assertions from JUnit 4
import static org.junit.Assert.*;

/**
 * Unit tests for the StringPermutations class.
 * This version uses JUnit 4.
 */
public class StringPermutationsTest {

    // Helper method to compare lists where order doesn't matter
    // but duplicate counts *do* matter.
    private void assertListsEqualIgnoringOrder(List<String> expected, List<String> actual) {
        assertNotNull(actual);
        assertEquals("Lists have different sizes", expected.size(), actual.size());
        
        // Sort both lists to compare them directly
        Collections.sort(expected);
        Collections.sort(actual);
        assertEquals("List contents do not match after sorting", expected, actual);
    }

    // Helper method to compare lists where only unique elements matter.
    private void assertListsHaveSameUniqueElements(List<String> expected, List<String> actual) {
        assertNotNull(actual);
        Set<String> expectedSet = new HashSet<>(expected);
        Set<String> actualSet = new HashSet<>(actual);
        assertEquals("Sets of unique elements do not match", expectedSet, actualSet);
    }

    @Test
    public void testNullString() {
        List<String> recursiveRes = StringPermutations.generatePermutationsRecursive(null, false);
        assertNotNull(recursiveRes);
        assertTrue("Recursive (null) should be empty", recursiveRes.isEmpty());
        
        List<String> iterativeRes = StringPermutations.generatePermutationsIterative(null, false);
        assertNotNull(iterativeRes);
        assertTrue("Iterative (null) should be empty", iterativeRes.isEmpty());
    }

    @Test
    public void testEmptyString() {
        List<String> expected = Arrays.asList("");
        
        List<String> recursiveRes = StringPermutations.generatePermutationsRecursive("", false);
        assertEquals("Recursive (empty) should be ['']", expected, recursiveRes);
        
        List<String> iterativeRes = StringPermutations.generatePermutationsIterative("", false);
        assertEquals("Iterative (empty) should be ['']", expected, iterativeRes);
    }

    @Test
    public void testSingleCharString() {
        List<String> expected = Arrays.asList("A");
        
        List<String> recursiveRes = StringPermutations.generatePermutationsRecursive("A", false);
        assertEquals("Recursive (A) should be ['A']", expected, recursiveRes);
        
        List<String> iterativeRes = StringPermutations.generatePermutationsIterative("A", false);
        assertEquals("Iterative (A) should be ['A']", expected, iterativeRes);
    }

    @Test
    public void testRecursiveSimpleNoDuplicates() {
        List<String> expected = Arrays.asList("AB", "BA");
        List<String> actual = StringPermutations.generatePermutationsRecursive("AB", false);
        assertListsEqualIgnoringOrder(expected, actual);
    }

    @Test
    public void testRecursiveWithDuplicates_IncludeAll() {
        // "AA" -> ["AA", "AA"]
        List<String> expected = Arrays.asList("AA", "AA");
        List<String> actual = StringPermutations.generatePermutationsRecursive("AA", false);
        assertListsEqualIgnoringOrder(expected, actual);
    }

    @Test
    public void testRecursiveWithDuplicates_UniqueOnly() {
        // "AAB" -> ["AAB", "ABA", "BAA"]
        List<String> expected = Arrays.asList("AAB", "ABA", "BAA");
        List<String> actual = StringPermutations.generatePermutationsRecursive("AAB", true);
        
        // Use set comparison since the unique helper guarantees uniqueness
        assertListsHaveSameUniqueElements(expected, actual);
        assertEquals("Should be exactly 3 unique permutations", 3, actual.size());
    }

    @Test
    public void testIterativeSimpleNoDuplicates() {
        List<String> expected = Arrays.asList("ABC", "ACB", "BAC", "BCA", "CAB", "CBA");
        List<String> actual = StringPermutations.generatePermutationsIterative("ABC", false);
        
        assertEquals(6, actual.size());
        assertListsHaveSameUniqueElements(expected, actual);
    }

    @Test
    public void testIterativeWithDuplicates_IncludeAll() {
        // "AAB" -> ["AAB", "ABA", "BAA", "AAB", "ABA", "BAA"]
        List<String> expected = Arrays.asList("AAB", "ABA", "BAA", "AAB", "ABA", "BAA");
        List<String> actual = StringPermutations.generatePermutationsIterative("AAB", false);
        assertListsEqualIgnoringOrder(expected, actual);
    }
    
    @Test
    public void testIterativeWithDuplicates_UniqueOnly() {
        // "AAB" -> ["AAB", "ABA", "BAA"]
        List<String> expected = Arrays.asList("AAB", "ABA", "BAA");
        List<String> actual = StringPermutations.generatePermutationsIterative("AAB", true);

        assertListsHaveSameUniqueElements(expected, actual);
        assertEquals("Should be exactly 3 unique permutations", 3, actual.size());
    }
}
