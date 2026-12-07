package com.meridian.core;
import java.util.Optional;

public class ValidationError {

    public enum ErrorType {

        MISSING_CLIENT_ID("client_id" , "Client ID is missing"),
        MISSING_CLIENT_NAME("client_name" , "Client Name is missing"),
        MISSING_CLIENT_TYPE("client_type" , "Client Type is missing"),
        MISSING_ACCOUNT_TYPE("account_type" , "Account Type is missing"),
        MISSING_ACCOUNT_STATUS("account_status" , "Account Status is missing"),
        MISSING_PORTFOLIO_VALUE("portfolio_value", "Portfolio Value is missing"),
        MISSING_REGION("region" , "Region is missing"),
        MISSING_COUNTRY("country" , "Country is missing"),
        MISSING_EMAIL("email" , "Email is missing"),
        MISSING_REGISTRATION_DATE("registration_date" , "Registration Date is missing"),
        MISSING_RISK_PROFILE("risk_profile" , "Risk Profile is missing"),
        MISSING_PROFILE_VALUE("portfolio_value_usd" , "Portfolio Value is missing"),
        MISSING_KYC_STATUS("kyc_status" , "KYC Status is missing"),
        MISSING_KYC_REVIEW_DATE("kyc_review_date" , "KYC Review Date is missing"),
        MISSING_DOB("date_of_birth" , "Individual account is missing a Date of Birth "),
        INVALID_CLIENT_ID("client_id" , "Client ID is invalid"),
        ERROR_DETECTED_A_DOB("date_of_birth", "Account must not contain a Date Of Birth"),
        INVALID_ACCOUNT_TYPE("account_type" , "Account Type is invalid"),
        INVALID_ACCOUNT_STATUS("account_status" , "Account Status is invalid"),
        INVALID_REGION("region" , "Region is invalid"),
        INVALID_COUNTRY("country" , "Country is invalid"),
        INVALID_EMAIL("email" , "Email is invalid"),
        INVALID_DOB("date_of_birth" , "Date of Birth is invalid"),
        INVALID_PHONE_NUMBER("phone_number" , "Phone Number is invalid"),
        INVALID_REGISTRATION_DATE("registration_date" , "Registration Date is invalid"),
        INVALID_RISK_PROFILE("risk_profile" , "Risk Profile is invalid"),
        INVALID_PORTFOLIO_VALUE("portfolio_value_usd" , "Portfolio Value is invalid"),
        INVALID_RELATIONSHIP_MANAGER_ID("relationship_manager_id" , "Relationship Manager ID is invalid"),
        INVALID_KYC_STATUS("kyc_status" , "KYC Status is invalid"),
        INVALID_KYC_REVIEW_DATE("kyc_review_date" , "KYC Review Date is invalid"),
        COUNTRY_REGION_MISMATCH("country_region_mismatch" , "Country and Region do not match"),
        CLIENT_UNDER_18("client_under_18" , "Client is under 18 years old"),
        INCORRECT_ACCOUNT_TYPE_FOR_CLIENT_TYPE("incorrect account type for client_type" , "Incorrect account type for client type"),
        INCORRECT_PORTFOLIO_VALUE("inccorect porfolio_value" , "Incorrect portfolio value for kyc status: pending"),
        INCORRECT_RISK_PROFILE_FOR_ACCOUNT_TYPE("incorrect risk profile for account_type" , "Margin account maps to incorrect risk profile"),
        KYC_REVIEW_DATE_NOT_WITHIN_ACCEPTED_RANGE("kyc_review_date_not_within_accepted_range" , "KYC Review Date is not within accepted range"),
        DUPLICATE_CLIENT_ID("duplicate_client_id" , "Duplicate Client ID found"),
        REGISTRATION_DATE_AFTER_SNAPSHOT("registration_date_after_snapShot_date", "Registration Date must be before snapshot date");

        public final String label;
        public final String message;

        ErrorType(String label, String message) {
            this.label = label;
            this.message = message;
        }

        public String label() {
            return label;
        }
        public String message() {
            return message;
        }

        public static Optional<ErrorType> fromLabel(String text) {
            for (ErrorType t : values()) {
                if (t.label.equals(text)) {
                    return Optional.of(t);
                }
            }
            return Optional.empty();
        }
    }
    
    private final ErrorType type; 
    private final String field;
    private final String message; 


    public ValidationError(ErrorType type){

        this.type = type;
        this.field = type.label();
        this.message = type.message();
    }

    public String getField(){ return field;}
    public String getMessage(){ return message;}
    public ErrorType getType(){ return type;}

    @Override
    public String toString() {
        return "ValidationError[type=" + type + ", field=" + field + ", message=" + message + "]";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ValidationError other)) return false;
        return type == other.type;
    }

    @Override
    public int hashCode() {
        return type.hashCode();
    }

}
