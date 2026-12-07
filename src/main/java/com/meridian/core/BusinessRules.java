package com.meridian.core;
import java.time.LocalDate;
import java.time.Period;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.math.BigDecimal;

import com.meridian.core.ClientRecord.*;

//RULES CLASS: Contains All Business Rules for Validating Client Records
public interface BusinessRules {
    public void validateRecord(List<String> record, Set<ValidationError> errors);
    List<BusinessRules> rules = Arrays.asList(new BusinessRules.BR01(), new BusinessRules.BR02(), new BusinessRules.BR03(), new BusinessRules.BR04(), new BusinessRules.BR05(), new BusinessRules.BR06());
    
    //BUSINESS RULES
    public class BR01 implements BusinessRules {
        @Override
        public void validateRecord(List<String> record, Set<ValidationError> errors) {
            String region = record.get(5); 
            String country = record.get(6);

            Optional<ClientRecord.Region> regionEnum = ClientRecord.Region.fromLabel(region);
            Optional<ClientRecord.Country> countryEnum = ClientRecord.Country.fromLabel(country);

            // REGION: missing, or present but not a real region
            if(region.isEmpty()){
                Constants.ERROR_COUNTS.merge("MISSING_REGION", 1, Integer::sum);
                errors.add(new ValidationError(ValidationError.ErrorType.MISSING_REGION));
            }
            else if(regionEnum.isEmpty()){
                Constants.ERROR_COUNTS.merge("INVALID_REGION", 1, Integer::sum);
                errors.add(new ValidationError(ValidationError.ErrorType.INVALID_REGION));
            }

            // COUNTRY: missing, or present but not a real country
            if(country.isEmpty()){
                Constants.ERROR_COUNTS.merge("MISSING_COUNTRY", 1, Integer::sum);
                errors.add(new ValidationError(ValidationError.ErrorType.MISSING_COUNTRY));
            }
            else if(countryEnum.isEmpty()){
                Constants.ERROR_COUNTS.merge("INVALID_COUNTRY", 1, Integer::sum);
                errors.add(new ValidationError(ValidationError.ErrorType.INVALID_COUNTRY));
            }

            // MISMATCH: only when both values are valid
            if(regionEnum.isPresent() && countryEnum.isPresent()
                    && ClientRecord.Country.fromLabelAndRegion(country, region).isEmpty()){
                Constants.ERROR_COUNTS.merge("COUNTRY_REGION_MISMATCH", 1, Integer::sum);
                errors.add(new ValidationError(ValidationError.ErrorType.COUNTRY_REGION_MISMATCH));
            }
        }
    }

    public class BR02 implements BusinessRules {
        @Override
        public void validateRecord(List<String> record, Set<ValidationError> errors) {
            
            String registrationDate = record.get(10);
            String dateOfBirth = record.get(9);
            String clientType = record.get(2);

            //Missing Date of Birth or Registration Date Check
            Optional<ClientType> clientTypeEnum = ClientRecord.ClientType.fromLabel(clientType);
            // System.out.println("IS INDIVIDUAL? " + clientTypeEnum.get().label());
            //  System.out.println("DATE OF BIRTH:  " + dateOfBirth);
            if(clientTypeEnum.isPresent() && clientTypeEnum.get().label().equals("Individual")){    
                if(registrationDate.isEmpty()){
                    Constants.ERROR_COUNTS.merge("MISSING_REGISTRATION_DATE", 1, Integer::sum);
                    errors.add(new ValidationError(ValidationError.ErrorType.MISSING_REGISTRATION_DATE));
                }
                else{

                    LocalDate regDate = null;
                    LocalDate dob = null;

                    if(dateOfBirth.isEmpty()){
                        Constants.ERROR_COUNTS.merge("MISSING_DOB", 1, Integer::sum);
                        errors.add(new ValidationError(ValidationError.ErrorType.MISSING_DOB));  
                    }
                    else {
                    
                        try {
                            // System.out.println("RAW DOB: [" + dateOfBirth + "]");
                            dob = LocalDate.parse(dateOfBirth);
                            // System.out.println("DOBBB: " + dob);
                        } catch (DateTimeParseException e) {
                            // System.out.println("dob: " + dob);
                            // System.out.println("HELLO IN HERE----------------");
                            Constants.ERROR_COUNTS.merge("INVALID_DOB", 1, Integer::sum);
                            errors.add(new ValidationError(ValidationError.ErrorType.INVALID_DOB));
                            System.out.println(e.getMessage());
                        }

                        try {
                            regDate = LocalDate.parse(registrationDate);
                        } catch (DateTimeParseException e) {
                            Constants.ERROR_COUNTS.merge("INVALID_REGISTRATION_DATE", 1, Integer::sum);
                            errors.add(new ValidationError(ValidationError.ErrorType.INVALID_REGISTRATION_DATE));
                        }


                        if(regDate != null && regDate.isAfter(Constants.SNAPSHOT_DATE)){
                            Constants.ERROR_COUNTS.merge("REGISTRATION_DATE_AFTER_SNAPSHOT", 1, Integer::sum);
                            errors.add(new ValidationError(ValidationError.ErrorType.REGISTRATION_DATE_AFTER_SNAPSHOT));
                        }
                        else if (regDate != null && dob != null) {
                            if (Period.between(dob, regDate).getYears() < 18) {
                                Constants.ERROR_COUNTS.merge("CLIENT_UNDER_18", 1, Integer::sum);
                                errors.add(new ValidationError(ValidationError.ErrorType.CLIENT_UNDER_18));
                            }
                        }
                    }
                }
            }
            else if(!dateOfBirth.isEmpty()){
                Constants.ERROR_COUNTS.merge("ERROR_DETECTED_A_DOB", 1, Integer::sum);
                errors.add(new ValidationError(ValidationError.ErrorType.ERROR_DETECTED_A_DOB));
            }
        }
    }

    public class BR03 implements BusinessRules {
    
        @Override
        public void validateRecord(List<String> record, Set<ValidationError> errors) {
            
            String clientType = record.get(2); 
            String accountType = record.get(3);

            //MISSING CLIENT TYPE OR ACCOUNT TYPE CHECK
            if(clientType.isEmpty()){
                Constants.ERROR_COUNTS.merge("MISSING_CLIENT_TYPE", 1, Integer::sum);
                errors.add(new ValidationError(ValidationError.ErrorType.MISSING_CLIENT_TYPE));
            }
            if(accountType.isEmpty()){
                Constants.ERROR_COUNTS.merge("MISSING_ACCOUNT_TYPE", 1, Integer::sum);
                errors.add(new ValidationError(ValidationError.ErrorType.MISSING_ACCOUNT_TYPE));
            }
            else{

                Optional<AccountType> accountTypeEnum = AccountType.fromLabel(accountType);
                Optional<ClientType> clientTypeEnum = ClientType.fromLabel(clientType);

                if(accountTypeEnum.isPresent() && clientTypeEnum.isPresent()){
                    if(accountTypeEnum.get().label().equals("Retirement") && !clientTypeEnum.get().label().equals("Individual")){
                        Constants.ERROR_COUNTS.merge("INCORRECT_ACCOUNT_TYPE_FOR_CLIENT_TYPE", 1, Integer::sum);
                        errors.add(new ValidationError(ValidationError.ErrorType.INCORRECT_ACCOUNT_TYPE_FOR_CLIENT_TYPE));
                    }
                }
            }
        }
    }

    public class BR04 implements BusinessRules {
        @Override
        public void validateRecord(List<String> record, Set<ValidationError> errors) {
            
            String accountType = record.get(3);
            String riskProfile = record.get(11);

            // System.out.println("accountType: " + accountType);
            // System.out.println("riskProfile: " + riskProfile);

            //MISSING ACCOUNT TYPE OR RISK PROFILE CHECK
            if(accountType.isEmpty()){
                Constants.ERROR_COUNTS.merge("MISSING_ACCOUNT_TYPE", 1, Integer::sum);
                errors.add(new ValidationError(ValidationError.ErrorType.MISSING_ACCOUNT_TYPE));
            }
            if(riskProfile.isEmpty()){
                Constants.ERROR_COUNTS.merge("MISSING_RISK_PROFILE", 1, Integer::sum);
                errors.add(new ValidationError(ValidationError.ErrorType.MISSING_RISK_PROFILE));
            }
            else{
    
                Optional<RiskProfile> riskProfEnum = ClientRecord.RiskProfile.fromLabel(riskProfile); 
                Optional<AccountType> accountTypeEnum = ClientRecord.AccountType.fromLabel(accountType);

                if(!accountTypeEnum.isPresent()){
                    Constants.ERROR_COUNTS.merge("INVALID_ACCOUNT_TYPE", 1, Integer::sum);
                    errors.add(new ValidationError(ValidationError.ErrorType.INVALID_ACCOUNT_TYPE));
                }
                else{
                    if(!riskProfEnum.isPresent()){
                        Constants.ERROR_COUNTS.merge("INVALID_RISK_PROFILE", 1, Integer::sum);
                        errors.add(new ValidationError(ValidationError.ErrorType.INVALID_RISK_PROFILE));
                    }
                    else {
                        // System.out.println("RISK PROFILE  IS PRESENT --------------- : " + riskProfEnum.isPresent());
                        // System.out.println("Account PROFILE  IS PRESENT --------------- : " + accountTypeEnum.isPresent());
                        if(accountTypeEnum.get().label().equals("Margin") && (!riskProfEnum.get().label().equals("Moderate") && !riskProfEnum.get().label().equals("Aggressive"))){
                            Constants.ERROR_COUNTS.merge("INCORRECT_RISK_PROFILE_FOR_ACCOUNT_TYPE", 1, Integer::sum);
                            errors.add(new ValidationError(ValidationError.ErrorType.INCORRECT_RISK_PROFILE_FOR_ACCOUNT_TYPE));
                        } 
                    }
                }
            }
        }
    }

    public class BR05 implements BusinessRules {
        @Override
        public void validateRecord(List<String> record, Set<ValidationError> errors) {

            String kycStatus = record.get(14);
            String kycReviewDate = record.get(15); 
            String portfolioValue = record.get(12);

            if(portfolioValue.isEmpty()){
                Constants.ERROR_COUNTS.merge("MISSING_PORTFOLIO_VALUE", 1, Integer::sum);
                errors.add(new ValidationError(ValidationError.ErrorType.MISSING_PORTFOLIO_VALUE));
            }

            else{
                BigDecimal portfolioVal = new BigDecimal(record.get(12));

                Optional<KycStatus> kycStatusEnum = ClientRecord.KycStatus.fromLabel(kycStatus);

                if(!kycStatusEnum.isPresent()){
                    Constants.ERROR_COUNTS.merge("MISSING_KYC_STATUS", 1, Integer::sum);
                    errors.add(new ValidationError(ValidationError.ErrorType.MISSING_KYC_STATUS));
                } 
                else if(kycStatusEnum.get().label().equals("Pending")){
                    BigDecimal zero = new BigDecimal("0.00");
                    if( !portfolioVal.equals(zero) ){
                        Constants.ERROR_COUNTS.merge("INCORRECT_PORTFOLIO_VALUE", 1, Integer::sum);
                        errors.add(new ValidationError(ValidationError.ErrorType.INCORRECT_PORTFOLIO_VALUE));
                    }
                }
                else if(kycReviewDate.isEmpty()){
                    Constants.ERROR_COUNTS.merge("MISSING_KYC_REVIEW_DATE", 1, Integer::sum);
                    errors.add(new ValidationError(ValidationError.ErrorType.MISSING_KYC_REVIEW_DATE));
                }  
                else if(kycStatusEnum.get().label().equals("Verified")){

                    try{
                        LocalDate kycRevDate = LocalDate.parse(kycReviewDate);

                        // only runs if the parse succeeded, so kycRevDate can never be null here
                        if(ChronoUnit.DAYS.between(kycRevDate, Constants.SNAPSHOT_DATE) > 1095){
                            Constants.ERROR_COUNTS.merge("KYC_REVIEW_DATE_NOT_WITHIN_ACCEPTED_RANGE", 1, Integer::sum);
                            errors.add(new ValidationError(ValidationError.ErrorType.KYC_REVIEW_DATE_NOT_WITHIN_ACCEPTED_RANGE));
                        }
                    }catch(DateTimeParseException e){
                        Constants.ERROR_COUNTS.merge("INVALID_KYC_REVIEW_DATE", 1, Integer::sum);
                        errors.add(new ValidationError(ValidationError.ErrorType.INVALID_KYC_REVIEW_DATE));
                    } 
                }   
            }
        }
    }

    public class BR06 implements BusinessRules {

        @Override
        public void validateRecord(List<String> record, Set<ValidationError> errors) {

            String clientId = record.get(0); 

            // System.out.println("CLIENT IDS BEFORE CHECK: " + Constants.CLIENT_IDS);
            // System.out.println("CHECKING ID: " + clientId);

            if(clientId.isEmpty()){
               
                Constants.ERROR_COUNTS.merge("MISSING_CLIENT_ID", 1, Integer::sum);
                errors.add(new ValidationError(ValidationError.ErrorType.MISSING_CLIENT_ID));
            
            }

            else if(Constants.CLIENT_IDS.containsKey(clientId)){
                Constants.ERROR_COUNTS.merge("DUPLICATE_CLIENT_ID", 1, Integer::sum);
                errors.add(new ValidationError(ValidationError.ErrorType.DUPLICATE_CLIENT_ID));
            }
            else if(!ClientRecord.CLIENT_ID_PATTERN.matcher(clientId).matches()){
                Constants.ERROR_COUNTS.merge("INVALID_CLIENT_ID", 1, Integer::sum);
                errors.add(new ValidationError(ValidationError.ErrorType.INVALID_CLIENT_ID));
            }
            else{
                Constants.CLIENT_IDS.putIfAbsent(clientId, record.get(0));
            }
        }
    }

}