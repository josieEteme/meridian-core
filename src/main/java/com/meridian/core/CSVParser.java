package com.meridian.core;

import java.util.ArrayList;

public class CSVParser {

    public static ArrayList<String> parseLine(String line){
        
        ArrayList<String> fields = new ArrayList<>(); 
        boolean inQuotes = false;
        StringBuilder str = new StringBuilder(); 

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

        fields.add(str.toString());

        //System.out.println("TOTAL FIELDS: " + fields.size());

        // for (int i = 0; i < fields.size(); i++) {
        //     System.out.println("INDEX " + i + ": [" + fields.get(i) + "]");
        // }

        return fields;
    }
}
