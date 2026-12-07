package com.meridian.core;

import java.util.logging.Logger;
import java.util.logging.Level;
import java.util.logging.LogManager;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.io.*;

public class Main {

    private static final Logger logger = Logger.getLogger(ValidateData.class.getName());

    public static void main(String[] args) {

        try (InputStream in = Main.class.getResourceAsStream("/logging.properties")) {
            if (in != null) {
                LogManager.getLogManager().readConfiguration(in);
                System.out.println("Logging configuration loaded successfully!");
            } else {
                System.out.println("ERROR: logging.properties was NOT found!");
            }
        } catch (IOException e) {
            System.err.println("Could not load logging.properties: " + e.getMessage());
        }
            

        if (args.length != 2 || !args[0].equals("--validate")) {
            System.err.println("Usage: java -jar meridian-validator.jar --validate <file>");
            System.exit(1);
        }

        Path csvPath = Path.of(args[1]);
        if (!Files.exists(csvPath)) {
            System.err.println("File not found: " + csvPath);
            System.exit(1);
        }

        ValidateData v = new ValidateData();
        v.validate(csvPath);

        int totalErrors = 0;

        for(Map.Entry<String, Integer> entry : Constants.ERROR_COUNTS.entrySet()){

            String curError = entry.getKey(); 
            int numOfErrors = entry.getValue(); 

            totalErrors += numOfErrors; 

            if( numOfErrors > 0){
                logger.severe(curError + ": " + numOfErrors);
            }
        }

        logger.info("TOTAL ERRORS: " + totalErrors);
    }   
}
