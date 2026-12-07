package com.meridian.core;

import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class CsvParserTest {

    @Test 
    void givenTrades_withCsvParser_thenReturnListOfFields(){

        //GIVEN 
        String row = "MCM-000973,Oakmont Legacy Trust,Trust,Custody,Active,LATAM,Brazil,finance@oakmontlegacy.com,+55-347-617-2880,,2024-01-27,Conservative,2694275.96,RM-020,Verified,2026-08-17";

        //CREATING EXPECTED RESULT
            List<String> expected = List.of(
            "MCM-000973",
            "Oakmont Legacy Trust",
            "Trust",
            "Custody",
            "Active",
            "LATAM",
            "Brazil",
            "finance@oakmontlegacy.com",
            "+55-347-617-2880",
            "",
            "2024-01-27",
            "Conservative",
            "2694275.96",
            "RM-020",
            "Verified",
            "2026-08-17"
        );
      
        //WITH
        List<String> actual = CSVParser.parseLine(row);

        //THEN
        assertEquals(expected,actual, "Failed -> actual does not equal expected");
    }

    // @Test
    // void givenDoubleQuoteTrades_withCsvParser_thenReturnListOfFields(){

    //     String row = "MCM-000973,\"Oakmont Legacy Trust\",Trust,Custody,Active,LATAM,\"Brazil\",finance@oakmontlegacy.com,+55-347-617-2880,,2024-01-27,Conservative,2694275.96,RM-020,Verified,2026-08-17";

    //     //CREATING EXPECTED RESULT
    //         List<String> expected = List.of(
    //         "MCM-000973",
    //         "Oakmont Legacy Trust",
    //         "Trust",
    //         "Custody",
    //         "Active",
    //         "LATAM",
    //         "Brazil",
    //         "finance@oakmontlegacy.com",
    //         "+55-347-617-2880",
    //         "",
    //         "2024-01-27",
    //         "Conservative",
    //         "2694275.96",
    //         "RM-020",
    //         "Verified",
    //         "2026-08-17"
    //     );
      
    //     //WITH
    //     List<String> actual = CSVParser.parseLine(row);

    //     //THEN
    //     assertEquals(expected,actual, "Failed -> actual does not equal expected");

    // }

    // @Test 
    // void givenSingleQuoteTrades_withCSVParser_thenReturnListOfFields(){

    //     String row = "MCM-000973,\'Oakmont Legacy Trust\',Trust,Custody,Active,LATAM,\'Brazil\',finance@oakmontlegacy.com,+55-347-617-2880,,2024-01-27,Conservative,2694275.96,RM-020,Verified,2026-08-17";

    //     //CREATING EXPECTED RESULT
    //         List<String> expected = List.of(
    //         "MCM-000973",
    //         "Oakmont Legacy Trust",
    //         "Trust",
    //         "Custody",
    //         "Active",
    //         "LATAM",
    //         "Brazil",
    //         "finance@oakmontlegacy.com",
    //         "+55-347-617-2880",
    //         "",
    //         "2024-01-27",
    //         "Conservative",
    //         "2694275.96",
    //         "RM-020",
    //         "Verified",
    //         "2026-08-17"
    //     );
      
    //     //WITH
    //     List<String> actual = CSVParser.parseLine(row);

    //     //THEN
    //     assertEquals(expected,actual, "Failed -> actual does not equal expected");
    // }

    
}
