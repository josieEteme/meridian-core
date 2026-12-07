package com.meridian.core;
import java.io.*;
import java.nio.file.*;
import java.util.Map;
import java.util.logging.Logger;
public class WriteCleanOutput {

    private static final Logger logger = Logger.getLogger(WriteCleanOutput.class.getName());

        public static void writeData(Map<Integer, String> cleanData) {
            
            Path csvPath = Path.of("clean_output.csv");
            try (BufferedWriter bw = Files.newBufferedWriter(csvPath)) {
                bw.write(Constants.CSV_HEADER);
                bw.newLine();

                int numCleanRecords = 0;

                for (String line : cleanData.values()) {   // LinkedHashMap keeps file order
                    bw.write(line);
                    bw.newLine();
                    numCleanRecords++;
                }

                logger.info("Valid Records: " + numCleanRecords);
                
            } catch (IOException e) {
                logger.severe("Error writing to file: " + e.getMessage());
            }
        }
}
