package com.meridian;

import java.util.ArrayList;

public class CSVParser {

    public static boolean inQuotes = false;
    private static ArrayList<String> fields = new ArrayList<>(); 
    private static StringBuilder str = new StringBuilder(); 

    public static ArrayList<String> parseLine(String line){

        for(int i = 0; i < line.length(); i++){
            char cur = line.charAt(i);

            if( cur == '"'){
                inQuotes = !inQuotes; 
            } 
            else if (cur == ',' && !inQuotes){ 
                fields.add(str.toString());
                str.setLength(0);
            }
            else {
                str.append(cur);
            }
        }
        return fields;
    }
}
