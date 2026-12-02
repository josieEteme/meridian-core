package com.meridian.rules;
import com.meridian.ClientRecord;
import java.util.Optional;
import java.util.List;
import com.meridian.ClientRecord.Country;

public class BR01 implements Rules {
    @Override
    public Optional<String> validateRecord(List<String> record) {
        
        String region = record.get(5); 
        String country = record.get(6);

        Optional<Country> countryValidation = Country.fromLabelAndRegion(country, ClientRecord.Region.fromLabel(region).orElse(null));

        if(!countryValidation.isPresent()){
            return Optional.of("Mismatch: Country does not belong to the specified region: " + country + " - " + region);
        }
        return Optional.empty();
    }
    
}
