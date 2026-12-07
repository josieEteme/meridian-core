package com.meridian.core;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class ValidateDataTest {

    private ValidateData validateData;

    private static final Path GOOD_DATA_CSV_PATH  = Path.of("src/test/java/com/meridian/core/resources/cleanData.csv");
    private static final Path BAD_DATA_CSV_PATH   = Path.of("src/test/java/com/meridian/core/resources/badData.csv");
    private static final Path MIXED_DATA_CSV_PATH = Path.of("src/test/java/com/meridian/core/resources/mixedData.csv");

    @BeforeEach
    void setUp() {
        validateData = new ValidateData();
        Constants.ERROR_COUNTS.replaceAll((type, count) -> 0);
        Constants.CLIENT_IDS.clear();
        ValidateData.cleanData.clear();
        
        System.out.println("CLIENT IDS AFTER CLEAR: " + Constants.CLIENT_IDS);
        System.out.println("CLIENT IDS SIZE: " + Constants.CLIENT_IDS.size());
    }

    private int errorCount(ValidationError.ErrorType type) {
        return Constants.ERROR_COUNTS.getOrDefault(type.name(), 0);
    }

    private int totalErrorCount() {
        return Constants.ERROR_COUNTS.values().parallelStream().mapToInt(Integer::intValue).sum();
    }

    private boolean cleanDataHasId(Map<Integer, String> cleanData, String clientId) {
        return cleanData.values().stream().anyMatch(line -> line.contains(clientId));
    }

    // @Test
    // void givenGoodData_whenValidate_thenAllTenRowsAreClean() throws IOException {

    //     validateData.validate(GOOD_DATA_CSV_PATH);

    //     assertEquals(10, validateData.getCleanData().size(),
    //         "Failed -> all 10 rows in goodData.csv should be clean");
    // }

    // @Test
    // void givenGoodData_whenValidate_thenNoErrorsAreCounted() throws IOException {
    //     validateData.validate(GOOD_DATA_CSV_PATH);

    //     assertEquals(0, totalErrorCount(), "Failed -> goodData.csv should produce no errors");
    // }

    // @Test
    // void givenGoodData_withQuotedCommaName_thenRowIsKept() throws IOException {
    //     validateData.validate(GOOD_DATA_CSV_PATH);

    //     assertTrue(cleanDataHasId(validateData.getCleanData(), "MCM-000009"),
    //         "Failed -> row with a quoted comma in the name should be parsed as one field and kept");
    // }



    @Test
    void givenBadData_whenValidate_thenCleanDataIsEmpty() throws IOException {
        validateData.validate(BAD_DATA_CSV_PATH);

        assertTrue(validateData.getCleanData().isEmpty(),
            "Failed -> no row in badData.csv should be clean");
    }

    @Test
    void givenBadData_whenValidate_thenErrorsAreCounted() throws IOException {
        validateData.validate(BAD_DATA_CSV_PATH);

        assertTrue(totalErrorCount() > 0, "Failed -> badData.csv should produce errors");
    }

    @Test
    void givenBadData_whenValidate_thenEachBusinessRuleIsCounted() throws IOException {
        validateData.validate(BAD_DATA_CSV_PATH);

        assertEquals(2, errorCount(ValidationError.ErrorType.COUNTRY_REGION_MISMATCH), "BR-01");
        assertEquals(1, errorCount(ValidationError.ErrorType.CLIENT_UNDER_18), "BR-02");
        assertEquals(2, errorCount(ValidationError.ErrorType.INCORRECT_ACCOUNT_TYPE_FOR_CLIENT_TYPE), "BR-03");
        assertEquals(1, errorCount(ValidationError.ErrorType.INCORRECT_RISK_PROFILE_FOR_ACCOUNT_TYPE), "BR-04");
        assertEquals(2, errorCount(ValidationError.ErrorType.KYC_REVIEW_DATE_NOT_WITHIN_ACCEPTED_RANGE), "BR-05");
    }

    @Test
    void givenBadData_whenValidate_thenMissingErrorsAreCounted() throws IOException {
        validateData.validate(BAD_DATA_CSV_PATH);

        assertTrue(errorCount(ValidationError.ErrorType.MISSING_CLIENT_ID) >= 1);
        assertTrue(errorCount(ValidationError.ErrorType.MISSING_CLIENT_NAME) >= 1);
        assertTrue(errorCount(ValidationError.ErrorType.MISSING_EMAIL) >= 1);
        assertTrue(errorCount(ValidationError.ErrorType.MISSING_DOB) >= 1);
        assertTrue(errorCount(ValidationError.ErrorType.MISSING_KYC_REVIEW_DATE) >= 1);
    }

    @Test
    void givenBadData_whenValidate_thenInvalidErrorsAreCounted() throws IOException {
        validateData.validate(BAD_DATA_CSV_PATH);

        assertEquals(1, errorCount(ValidationError.ErrorType.INVALID_CLIENT_ID));
        assertEquals(2, errorCount(ValidationError.ErrorType.INVALID_EMAIL));
        assertEquals(1, errorCount(ValidationError.ErrorType.INVALID_PHONE_NUMBER));
        assertEquals(1, errorCount(ValidationError.ErrorType.INVALID_ACCOUNT_TYPE));
        assertEquals(1, errorCount(ValidationError.ErrorType.INVALID_REGISTRATION_DATE));
        assertEquals(2, errorCount(ValidationError.ErrorType.INVALID_RELATIONSHIP_MANAGER_ID));
        assertEquals(2, errorCount(ValidationError.ErrorType.INVALID_PORTFOLIO_VALUE));
        assertEquals(1, errorCount(ValidationError.ErrorType.REGISTRATION_DATE_AFTER_SNAPSHOT));
    }

    @Test
    void givenBadData_withMalformedRow_thenValidatorDoesNotCrash() throws IOException {
        // the last row of badData.csv has only 5 fields; it must be logged and skipped
        validateData.validate(BAD_DATA_CSV_PATH);

        assertTrue(validateData.getCleanData().isEmpty());
    }


     @Test
    void givenMixedData_whenValidate_thenOnlySixRowsAreClean() throws IOException {
        validateData.validate(MIXED_DATA_CSV_PATH);

        assertEquals(6, validateData.getCleanData().size(),
            "Failed -> 6 of the 12 rows in mixedData.csv are valid");
    }

    @Test
    void givenMixedData_whenValidate_thenCleanDataHasTheValidRows() throws IOException {
        validateData.validate(MIXED_DATA_CSV_PATH);
        Map<Integer, String> clean = validateData.getCleanData();

        for (String id : new String[]{"MCM-000301", "MCM-000303", "MCM-000305",
                                      "MCM-000307", "MCM-000309", "MCM-000311"}) {
            assertTrue(cleanDataHasId(clean, id), "Failed -> " + id + " should be clean");
        }
    }

    @Test
    void givenMixedData_whenValidate_thenInvalidRowsAreExcluded() throws IOException {
        validateData.validate(MIXED_DATA_CSV_PATH);
        Map<Integer, String> clean = validateData.getCleanData();

        for (String id : new String[]{"MCM-000302", "MCM-000304", "MCM-000306",
                                      "MCM-000308", "MCM-000310"}) {
            assertFalse(cleanDataHasId(clean, id), "Failed -> " + id + " should be rejected");
        }
    }

    @Test
    void givenMixedData_withDuplicateClientId_thenFirstIsKeptAndSecondRejected() throws IOException {
        validateData.validate(MIXED_DATA_CSV_PATH);
        Map<Integer, String> clean = validateData.getCleanData();

        long copiesOfFirstId = clean.values().stream()
            .filter(line -> line.contains("MCM-000301"))
            .count();

        assertEquals(1, copiesOfFirstId, "Failed -> only the first MCM-000301 should be kept");
        assertFalse(clean.values().stream().anyMatch(line -> line.contains("Duplicate Of First")),
            "Failed -> the repeated MCM-000301 row should be rejected");
        assertEquals(1, errorCount(ValidationError.ErrorType.DUPLICATE_CLIENT_ID));
    }

    @Test
    void givenMixedData_whenValidate_thenErrorCountsMatchTheBadRows() throws IOException {
        validateData.validate(MIXED_DATA_CSV_PATH);

        assertEquals(1, errorCount(ValidationError.ErrorType.MISSING_DOB));
        assertEquals(1, errorCount(ValidationError.ErrorType.COUNTRY_REGION_MISMATCH));
        assertEquals(1, errorCount(ValidationError.ErrorType.INCORRECT_ACCOUNT_TYPE_FOR_CLIENT_TYPE));
        assertEquals(1, errorCount(ValidationError.ErrorType.INVALID_EMAIL));
        assertEquals(1, errorCount(ValidationError.ErrorType.INVALID_PHONE_NUMBER));
        assertEquals(1, errorCount(ValidationError.ErrorType.KYC_REVIEW_DATE_NOT_WITHIN_ACCEPTED_RANGE));
        assertEquals(1, errorCount(ValidationError.ErrorType.DUPLICATE_CLIENT_ID));
    }
}