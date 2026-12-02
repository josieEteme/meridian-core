package com.meridian.rules;

import com.meridian.ClientRecord;
import java.util.Optional;
import java.util.List;
import com.meridian.ClientRecord.AccountType;

public class BR03 implements Rules {
    
    @Override
    public Optional<String> validateRecord(List<String> record) {
        
        String clientType = record.get(2); 
        String accountType = record.get(3);

        Optional<AccountType> accountTypeEnum = AccountType.fromLabel(accountType);

        if(accountTypeEnum.isPresent()){
            if(accountTypeEnum.get().label().equals("Retirement") && !clientType.equals("Individual")){
                return Optional.of("Mismatch: Retirement account type is only valid for Individual client type.");
            }
        }
        return Optional.empty();
    }

}