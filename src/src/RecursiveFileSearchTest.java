package src;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import src.RecursiveFileSearch;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.List;

// Import assertions from JUnit 4
import static org.junit.Assert.*;

/**
 * Unit tests for the RecursiveFileSearch class.
 * This version uses JUnit 4 and a TemporaryFolder Rule.
 */
public class RecursiveFileSearchTest {

    private RecursiveFileSearch searcher;

    // @Rule is the JUnit 4 way to create a temporary folder
    @Rule
    public TemporaryFolder tempFolder = new TemporaryFolder();

    private File rootDir;

    /**
     * Sets up a test directory structure before each test.
     * Replaces @BeforeEach with @Before
     */
    @Before
    public void setUp() throws IOException {
        searcher = new RecursiveFileSearch();
        
        // Get the root of the temporary folder
        rootDir = tempFolder.getRoot();

        // Create files in root
        Files.createFile(rootDir.toPath().resolve("file1.txt"));
        Files.createFile(rootDir.toPath().resolve("File1.txt")); // Case-variant

        // Create subDir1 and its file
        File subDir1 = new File(rootDir, "subDir1");
        assertTrue("Failed to create subDir1", subDir1.mkdir());
        Files.createFile(subDir1.toPath().resolve("file2.txt"));

        // Create subDir2 and nested structure
        File subDir2 = new File(rootDir, "subDir2");
        assertTrue("Failed to create subDir2", subDir2.mkdir());
        File emptySubDir = new File(subDir2, "emptySubDir");
        assertTrue("Failed to create emptySubDir", emptySubDir.mkdir());
        File nestedDir = new File(subDir2, "nestedDir");
        assertTrue("Failed to create nestedDir", nestedDir.mkdir());
        Files.createFile(nestedDir.toPath().resolve("file1.txt")); // Duplicate name
    }

    @Test
    public void testFileNotFounds() {
        List<File> results = searcher.search(rootDir, "nonexistent.txt", true);
        assertTrue("Should not find a file that doesn't exist", results.isEmpty());
    }

    @Test
    public void testFileFoundInSubdirectory() {
        List<File> results = searcher.search(rootDir, "file2.txt", true);
        assertEquals("Should find exactly one file", 1, results.size());
        assertEquals("file2.txt", results.get(0).getName());
    }

    @Test
    public void testFileFoundMultipleOccurrencesCaseSensitive() {
        // Should find "file1.txt" in root and in "nestedDir"
        List<File> results = searcher.search(rootDir, "file1.txt", true);
        assertEquals("Should find 2 occurrences of 'file1.txt'", 2, results.size());
    }

    @Test
    public void testFileFoundCaseInsensitive() {
        // Should find "file1.txt", "File1.txt", and the nested "file1.txt"
        List<File> results = searcher.search(rootDir, "file1.txt", false);
        assertEquals("Should find 3 occurrences of 'file1.txt' (case-insensitive)", 3, results.size());
    }

    @Test
    public void testFileFoundCaseSensitiveNoMatch() {
        // Search for "file2.txt" but using different case
        List<File> results = searcher.search(rootDir, "File2.txt", true);
        assertTrue("Should not find 'File2.txt' with case-sensitivity on", results.isEmpty());
    }

    @Test
    public void testFileFoundCaseInsensitiveWithDifferentCase() {
        // Search for "FILE2.TXT" (case-insensitive)
        List<File> results = searcher.search(rootDir, "FILE2.TXT", false);
        assertEquals("Should find 'file2.txt' with case-sensitivity off", 1, results.size());
        assertEquals("file2.txt", results.get(0).getName());
    }

    @Test
    public void testSearchInEmptyDirectory() {
        File emptyDir = new File(rootDir, "subDir2/emptySubDir");
        assertTrue("Test setup error: emptyDir not found", emptyDir.exists() && emptyDir.isDirectory());

        List<File> results = searcher.search(emptyDir, "file1.txt", true);
        assertTrue("Should find nothing in an empty directory", results.isEmpty());
    }

    @Test
    public void testSearchOnNonExistentDirectory() {
        File nonExistentDir = new File(rootDir, "this-does-not-exist");
        List<File> results = searcher.search(nonExistentDir, "file1.txt", true);
        assertTrue("Should return empty list for non-existent directory", results.isEmpty());
    }

    @Test
    public void testSearchOnAFile() {
        File file = new File(rootDir, "file1.txt");
        assertTrue("Test setup error: file not found", file.exists() && file.isFile());

        // The search method checks if the base is a directory
        List<File> results = searcher.search(file, "file1.txt", true);
        assertTrue("Should return empty list when searching a file path", results.isEmpty());
    }
}
