package src;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

/**
 * A utility to recursively search for one or more files within a directory
 * and its subdirectories.
 *
 * This program implements all mandatory enhancements:
 * 1. Search for multiple files.
 * 2. Count occurrences of each file.
 * 3. Support case-sensitive and case-insensitive searches.
 *
 */
public class RecursiveFileSearch {

    /**
     * Main entry point for the application.
     * Parses command-line arguments and initiates the search.
     *
     * @param args Command-line arguments.
     */
    public static void main(String[] args) {
        // 1. Argument Validation
        if (args.length < 3) {
            System.err.println("Usage: java RecursiveFileSearch <directory_path> <-cs | -ci> <file1> [file2] ...");
            return;
        }

        // 2. Parse Arguments
        String directoryPath = args[0];
        String caseFlag = args[1];
        List<String> filesToSearch = new ArrayList<>();
        for (int i = 2; i < args.length; i++) {
            filesToSearch.add(args[i]);
        }

        // 3. Validate Directory
        File directory = new File(directoryPath);
        if (!directory.exists()) {
            System.err.println("Error: Directory does not exist: " + directoryPath);
            return;
        }
        if (!directory.isDirectory()) {
            System.err.println("Error: Provided path is not a directory: " + directoryPath);
            return;
        }

        // 4. Validate Case-Sensitivity Flag
        boolean caseSensitive;
        if (caseFlag.equalsIgnoreCase("-cs")) {
            caseSensitive = true;
        } else if (caseFlag.equalsIgnoreCase("-ci")) {
            caseSensitive = false;
        } else {
            System.err.println("Error: Invalid case flag. Use -cs (case-sensitive) or -ci (case-insensitive).");
            return;
        }

        // 5. Perform Search for Each File
        RecursiveFileSearch searcher = new RecursiveFileSearch();
        System.out.println("Starting search in: " + directory.getAbsolutePath());
        System.out.println("Search mode: " + (caseSensitive ? "Case-Sensitive" : "Case-Insensitive"));
        System.out.println("-------------------------------------------------");

        boolean allFilesFound = true;
        for (String fileName : filesToSearch) {
            try {
                List<File> results = searcher.search(directory, fileName, caseSensitive);

                // 6. Report Results
                if (results.isEmpty()) {
                    System.out.println("File NOT FOUND: '" + fileName + "'\n");
                    allFilesFound = false;
                } else {
                    System.out.println("Found '" + fileName + "' " + results.size() + " time(s):");
                    for (File file : results) {
                        System.out.println("  -> " + file.getAbsolutePath());
                    }
                    System.out.println(); // Add a blank line for readability
                }
            } catch (SecurityException se) {
                System.err.println("Error: Permission denied while searching for '" + fileName + "'. " + se.getMessage());
            } catch (Exception e) {
                System.err.println("An unexpected error occurred for '" + fileName + "': " + e.getMessage());
            }
        }

        if (allFilesFound && filesToSearch.size() > 0) {
            System.out.println("All specified files were found.");
        }
    }

    /**
     * Public-facing search method to initiate the recursive search.
     *
     * @param directory     The directory to start the search from.
     * @param fileName      The name of the file to find.
     * @param caseSensitive True for a case-sensitive match, false for case-insensitive.
     * @return A List of File objects that match the criteria.
     */
    public List<File> search(File directory, String fileName, boolean caseSensitive) {
        List<File> results = new ArrayList<>();
        // Check if the directory is valid before starting
        if (directory == null || !directory.isDirectory()) {
            return results; // Return empty list
        }
        recursiveSearch(directory, fileName, caseSensitive, results);
        return results;
    }

    /**
     * Private helper method that performs the recursive search.
     *
     * @param currentDirectory The directory currently being searched.
     * @param fileName         The name of the file to search for.
     * @param caseSensitive    True for case-sensitive, false for case-insensitive.
     * @param results          A list to accumulate the found files (modified by reference).
     * @throws SecurityException if a directory or file cannot be read due to permissions.
     */
    private void recursiveSearch(File currentDirectory, String fileName, boolean caseSensitive, List<File> results) {
        // List all files and directories in the current directory
        File[] entries = currentDirectory.listFiles();

        // Handle cases where directory is unreadable (permission issue) or empty
        if (entries == null) {
            return;
        }

        for (File entry : entries) {
            try {
                if (entry.isDirectory()) {
                    // Recursive Step: If it's a directory, dive into it
                    recursiveSearch(entry, fileName, caseSensitive, results);
                } else if (entry.isFile()) {
                    // Base Case: If it's a file, check for a match
                    String entryName = entry.getName();
                    boolean match;

                    if (caseSensitive) {
                        match = entryName.equals(fileName);
                    } else {
                        match = entryName.equalsIgnoreCase(fileName);
                    }

                    if (match) {
                        results.add(entry);
                    }
                }
            } catch (SecurityException se) {
                // Log and skip unreadable directories/files
                System.err.println("Skipping (permission denied): " + entry.getAbsolutePath());
            }
        }
    }
}
