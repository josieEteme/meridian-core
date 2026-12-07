package com.meridian.core;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*; 
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.logging.Logger;
import java.util.logging.Level;

public class ValidateData {
    
    //TO-DO:
    private static final Logger logger = Logger.getLogger(ValidateData.class.getName());
    public  static LinkedHashMap<Integer,String> cleanData = new LinkedHashMap<>();


    public LinkedHashMap<Integer, String> getCleanData(){
            return cleanData;
    }

    public void validate(Path csvPath) {

        try (BufferedReader br = new BufferedReader(new FileReader(csvPath.toFile()))) {

            
            ValidateRecord validateRecord = new ValidateRecord();
            int i = 0;

            br.readLine();//Skipping header
            String line;

            while ((line = br.readLine()) != null) {

                

                //System.out.println("CURRENT LINE: " + line);

                List<String> parsedRow = CSVParser.parseLine(line);

                if(parsedRow.size() < 16){
                System.out.println("FIELD_COUNT: " + parsedRow.size());
                }
                if (parsedRow.size() != Constants.EXPECTED_FIELD_COUNT) {
                    logger.warning("Malformed row " + i + ": expected " + Constants.EXPECTED_FIELD_COUNT
                        + " fields but found " + parsedRow.size() + " -> " + line);
                    continue; 
                }

                List<ValidationError> validationErrors = validateRecord.validateRec(parsedRow);

                // System.out.println("BAD DATA:");
                // for (ValidationError v : validationErrors) {
                //     System.out.println("Type: " + v.getType() + "MESSAGE: " + v.getField() );
                // }

                if (validationErrors.isEmpty()) {
                    cleanData.put(i, line);
                }

                i++;
            }

        } catch (IOException e) {
            logger.log(Level.SEVERE, "Error reading CSV file: " + e.getMessage(), e);
        }

        WriteCleanOutput.writeData(cleanData);
    }
}
