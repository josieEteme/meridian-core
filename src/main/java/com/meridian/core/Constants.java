package com.meridian.core;
import java.time.LocalDate;
import java.util.*;
public class Constants {

    public static final LocalDate SNAPSHOT_DATE = LocalDate.of(2026, 11, 30);
    public static HashMap<String, String> CLIENT_IDS = new HashMap<>(); 
    public static final int EXPECTED_FIELD_COUNT = 16; 

    public static final String CSV_HEADER =
        "client_id,client_name,client_type,account_type,account_status,region,country,email,phone,"
    + "date_of_birth,registration_date,risk_profile,portfolio_value_usd,relationship_manager_id,"
    + "kyc_status,kyc_review_date";

    
    public static final Set<String> RM_IDS = Set.of(
    "RM-001", "RM-002", "RM-003", "RM-004", "RM-005", "RM-006", "RM-007", "RM-008",
    "RM-009", "RM-010", "RM-011", "RM-012", "RM-013", "RM-014", "RM-015", "RM-016",
    "RM-017", "RM-018", "RM-019", "RM-020", "RM-021", "RM-022", "RM-023", "RM-024",
    "RM-025", "RM-026", "RM-027", "RM-028", "RM-029", "RM-030", "RM-031", "RM-032",
    "RM-033"
    ); 

    public static final Map<String, Integer> ERROR_COUNTS = new HashMap<>();
    static {
        for (ValidationError.ErrorType type : ValidationError.ErrorType.values()) {
            ERROR_COUNTS.putIfAbsent(type.label(), 0);
        }
    }

}

//NOTE: ALL INDICES OF FIELDS: 
//     Index	Field
// 0	client_id
// 1	client_name
// 2	client_type
// 3	account_type
// 4	account_status
// 5	region
// 6	country
// 7	email
// 8	phone
// 9	date_of_birth
// 10	registration_date
// 11	risk_profile
// 12	portfolio_value_usd
// 13	relationship_manager_id
// 14	kyc_status
// 15	kyc_review_date

