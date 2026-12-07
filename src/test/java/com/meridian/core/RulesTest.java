package com.meridian.core;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import static org.junit.jupiter.api.Assertions.assertEquals;

//TEST FOR ALL VALIDATION RULES AND VALIDATIERECORD CLASS
public class RulesTest {

    private ValidateRecord validateRecord;

    //I am running the methods in isolation because the Client ID hashmap is static so using the same base row will return the duplicate id error. 
    private List<String> baseRow() {
        return new ArrayList<>(Arrays.asList(
            "MCM-000200", "Jordan Avery", "Individual", "Brokerage", "Active",
            "North America", "United States", "jordan.avery@example.com", "+1-410-555-0200",
            "1985-04-12", "2024-01-27", "Moderate", "15000.00", "", "Verified", "2026-08-17"
        ));
    }

    private void assertErrors(List<String> row, ValidationError.ErrorType... expectedTypes) {
        List<ValidationError> expected = new ArrayList<>();
        for (ValidationError.ErrorType t : expectedTypes) {
            expected.add(new ValidationError(t));
        }
        List<ValidationError> actual = new ArrayList<>(validateRecord.validateRec(row));

        Comparator<ValidationError> byType = Comparator.comparing(ValidationError::getType);
        expected.sort(byType);
        actual.sort(byType);

    assertEquals(expected, actual, "Failed -> expected does not equal actual");
}

    @BeforeEach
    void setUp(){
        validateRecord = new ValidateRecord();
        Constants.CLIENT_IDS.clear();  
    }

        @Test
    void givenRecord_whenValidateBR01_thenReturnCountryBelongsRegion() {
        List<String> row = baseRow();
        row.set(5, "LATAM");
        row.set(6, "France");
        assertErrors(row, ValidationError.ErrorType.COUNTRY_REGION_MISMATCH);
    }

    @Test
    void givenRecord_whenValidateBR02_thenReturnClientIs18OrOlders() {
        List<String> row = baseRow();
        row.set(9, "2010-06-15");   // age 13 on registration 2024-01-27
        assertErrors(row, ValidationError.ErrorType.CLIENT_UNDER_18);
    }

    @Test
    void givenRecord_whenValidateBR03_thenRetirementMapsToIndiv() {
        List<String> row = baseRow();
        row.set(1, "Harbor Family Trust");
        row.set(2, "Trust");
        row.set(3, "Retirement");
        row.set(9, "");             // Trusts must not have a DOB
        assertErrors(row, ValidationError.ErrorType.INCORRECT_ACCOUNT_TYPE_FOR_CLIENT_TYPE);
    }

    @Test
    void givenRecord_whenValidateBR04_thenReturnMarginMapsToCorrectRiskProf() {
        List<String> row = baseRow();
        row.set(3, "Margin");
        row.set(11, "Conservative");
        assertErrors(row, ValidationError.ErrorType.INCORRECT_RISK_PROFILE_FOR_ACCOUNT_TYPE);
    }

    @Test
    void givenRecord_whenValidateBR05_thenReturnKYCIsWithin3Years() {
        List<String> row = baseRow();
        row.set(15, "2022-01-10");  // Verified, but more than 1095 days before 2026-11-30
        assertErrors(row, ValidationError.ErrorType.KYC_REVIEW_DATE_NOT_WITHIN_ACCEPTED_RANGE);
    }

    @Test
    void givenRecord_whenValidateBR06_thenReturnClientIdIsUnique() {
        List<String> row = baseRow();
        assertErrors(row);   // first sighting: clean
        assertErrors(row, ValidationError.ErrorType.DUPLICATE_CLIENT_ID);   // second sighting
    }

        @Test
    void givenIndividual_exactly18OnRegistration_thenReturnNoErrors() {
        List<String> row = baseRow();
        row.set(9, "2006-01-27");   // turns 18 on 2024-01-27
        assertErrors(row);
    }

    @Test
    void givenIndividual_oneDayShortOf18_thenReturnUnder18() {
        List<String> row = baseRow();
        row.set(9, "2006-01-28");
        assertErrors(row, ValidationError.ErrorType.CLIENT_UNDER_18);
    }

    @Test
    void givenVerifiedKyc_exactly1095DaysOld_thenReturnNoErrors() {
        List<String> row = baseRow();
        row.set(15, "2023-12-01");  // 1095 days before 2026-11-30
        assertErrors(row);
    }

    @Test
    void givenVerifiedKyc_1096DaysOld_thenReturnOutOfRange() {
        List<String> row = baseRow();
        row.set(15, "2023-11-29"); //One day over the 3 years mark
        assertErrors(row, ValidationError.ErrorType.KYC_REVIEW_DATE_NOT_WITHIN_ACCEPTED_RANGE);
    }

    @Test
    void givenRecord_registeredOnSnapshotDate_thenReturnNoErrors() {
        List<String> row = baseRow();
        row.set(10, "2026-11-30");
        assertErrors(row);
    }
    
}
