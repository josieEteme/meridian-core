package com.meridian.core;
import java.util.*;

//VALIDATE RECORDS CLASS: This class validates one record at a time and returns a list of validation errors for that record
public class ValidateRecord {

    //HELPER METHODS
    public boolean isRequired(int i ){
        if(i >= 0 && i <= 7 || i >= 10 && i <= 12 || i == 14 ){
            return true;
        }
        return false;
    }

    public List<ValidationError> validateRec(List<String> record){

        Set<ValidationError> errors = new HashSet<>();

        //TRAILING AND LEADING WHITESPACE REMOVAL
        for(int i = 0; i < record.size(); i++){
            record.get(i).trim();
        }

        //ENSURE .2 DECIMAL FORMAT FOR PORTFOLIO VALUE
        if(!record.get(12).isEmpty() && !ClientRecord.PORTFOLIO_VALUE_PATTERN.matcher(record.get(12)).matches()){
            Constants.ERROR_COUNTS.merge("INVALID_PORTFOLIO_VALUE", 1, Integer::sum);
            errors.add(new ValidationError(ValidationError.ErrorType.INVALID_PORTFOLIO_VALUE));
        }
        else{
        
            //BUSINESSRULES
            for(BusinessRules rule : BusinessRules.rules){
                rule.validateRecord(record,errors);
            }

            //CHECK AGAINST REGEX PATTERNS: email, phone, relationship manager id (if RM exists) 

            if(record.get(4).isEmpty()){
                Constants.ERROR_COUNTS.merge("MISSING_ACCOUNT_STATUS", 1, Integer::sum);
                errors.add(new ValidationError(ValidationError.ErrorType.MISSING_ACCOUNT_STATUS));
            }

            if(record.get(7).isEmpty()){
                Constants.ERROR_COUNTS.merge("MISSING_EMAIL", 1, Integer::sum);
                errors.add(new ValidationError(ValidationError.ErrorType.MISSING_EMAIL));
            }

            if(record.get(1).isEmpty()){
                Constants.ERROR_COUNTS.merge("MISSING_CLIENT_NAME", 1, Integer::sum);
                errors.add(new ValidationError(ValidationError.ErrorType.MISSING_CLIENT_NAME));
            }

            if(!record.get(7).isEmpty() && !ClientRecord.EMAIL_PATTERN.matcher(record.get(7)).matches()){
            
                Constants.ERROR_COUNTS.merge("INVALID_EMAIL", 1, Integer::sum);
                errors.add(new ValidationError(ValidationError.ErrorType.INVALID_EMAIL));
            }
            if(!record.get(8).isEmpty() && !ClientRecord.PHONE_PATTERN.matcher(record.get(8)).matches()){

                Constants.ERROR_COUNTS.merge("INVALID_PHONE_NUMBER", 1, Integer::sum);
                errors.add(new ValidationError(ValidationError.ErrorType.INVALID_PHONE_NUMBER));
            }
            String rmId = record.get(13); 
            if(!rmId.isEmpty() && !Constants.RM_IDS.contains(rmId)){

                Constants.ERROR_COUNTS.merge("INVALID_RELATIONSHIP_MANAGER_ID", 1, Integer::sum);
                errors.add(new ValidationError(ValidationError.ErrorType.INVALID_RELATIONSHIP_MANAGER_ID));
            }    
           
    
        } 
         return new ArrayList<>(errors);
    }
}
