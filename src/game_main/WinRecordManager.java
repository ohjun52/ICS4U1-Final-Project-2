package game_main;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

/**
 * Manages the reading and writing of the win count record.
 * Handles file I/O operations to persist data between game sessions.
 */
public class WinRecordManager {

    // The name of the file where the record is saved.
    private static final String FILE_NAME = "win_record.txt";
    
    // The win count stored in memory.
    private int winCount = 0;

    /**
     * Constructor.
     * Automatically loads the data from the file upon instantiation.
     */
    public WinRecordManager() {
        load();
    }

    /**
     * Gets the current win count.
     * @return The total number of wins.
     */
    public int getWinCount() {
        return winCount;
    }

    /**
     * Increments the win count by 1 and immediately saves it to the file.
     */
    public void addWin() {
        this.winCount++;
        save();
    }

    // ============================
    // Private I/O Methods
    // ============================

    /**
     * Loads the win count from the file.
     * If the file does not exist or the data is invalid, it defaults to 0.
     */
    private void load() {
        File file = new File(FILE_NAME);
        
        // If the file doesn't exist, start fresh at 0.
        if (!file.exists()) {
            winCount = 0;
            return;
        }

        // Use try-with-resources to ensure the reader closes automatically.
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line = br.readLine();
            
            if (line != null && !line.isEmpty()) {
                // Trim whitespace and parse the integer.
                winCount = Integer.parseInt(line.trim());
            }
        } catch (IOException | NumberFormatException e) {
            System.err.println("Failed to load record or invalid format. Resetting to 0: " + e.getMessage());
            winCount = 0;
        }
    }

    /**
     * Saves the current win count to the file.
     */
    private void save() {
        File file = new File(FILE_NAME);

        // Use try-with-resources to ensure the writer closes automatically.
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(file))) {
            bw.write(String.valueOf(winCount));
            bw.flush(); // Ensure data is written to the disk.
            System.out.println("Record saved successfully! Current wins: " + winCount);
        } catch (IOException e) {
            System.err.println("Failed to save record: " + e.getMessage());
        }
    }
}