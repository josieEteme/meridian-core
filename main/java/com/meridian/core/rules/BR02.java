package com.meridian.rules;

import com.meridian.ClientRecord;
import java.util.Optional;
import java.time.Period;
import java.time.LocalDate;
import java.util.List;

public class BR02 implements Rules {
    @Override
    public Optional<String> validateRecord(List<String> record) {
        
        String registrationDate = record.get(10);
        String dateOfBirth = record.get(9);
        if (registrationDate == null || registrationDate.trim().isEmpty()) {
            return Optional.of("BR-02: Registration date is empty or null");
        }
        else if (dateOfBirth == null || dateOfBirth.trim().isEmpty()) {
            return Optional.of("BR-02: Date of birth is empty or null");
        }
        else {
            try {
                LocalDate regDate = LocalDate.parse(registrationDate);
                LocalDate dob = LocalDate.parse(dateOfBirth);
                Period period = Period.between(dob, regDate);
                if (period.getYears() < 18) {
                    return Optional.of("BR-02: Client is under 18 years old at the time of registration");
                }
            } catch (Exception e) {
                return Optional.of("BR-02: Invalid date format for registration date or date of birth");
            }
        }
        return Optional.empty();
    }  
}
