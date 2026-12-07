package com.meridian.core;

import java.util.regex.Pattern;
import java.util.Optional;
import java.time.LocalDate;
import java.math.BigDecimal;

//RECORD CLIENT RECORD --> Record over class because this will represent a valid record and should be immutable. And because this is just data no state changes or real behavior to understand
public record ClientRecord ( 

    LocalDate kycReviewDate,
    LocalDate DateOfBirth,
    BigDecimal PortfolioValue,
    String ClientName,
    String RegistrationDate,
    Region region,
    Country country,
    AccountType accountType,
    ClientType clientType,
    AccountStatus accountStatus, 
    RiskProfile riskprofile,
    KycStatus kycStatus,
    String phone, 
    String email,
    String relationshipManagerId
){

    //ENUMS
    public enum AccountType {

        BROKERAGE("Brokerage"),
        MANAGED_PORTFOLIO("Managed Portfolio"),
        RETIREMENT("Retirement"),
        MARGIN("Margin"),
        CUSTODY("Custody");

        private final String label;                  

        AccountType(String label) {                  
            this.label = label;
        }

        public String label() { return label; }

        public static Optional<AccountType> fromLabel(String text) {
            for (AccountType t : values()) {     
                if (t.label.equals(text)) {       
                    return Optional.of(t);       
                }
            }
            return Optional.empty();            
        }

    }

    public enum ClientType {
        INDIVIDUAL("Individual"),
        CORPORATE("Corporate"),
        INSTITUTIONAL("Institutional"),
        TRUST("Trust");

        private final String label;

        ClientType(String label) { this.label = label; }

        public String label() { return label; }

        public static Optional<ClientType> fromLabel(String text) {
            for (ClientType t : values()) {
                if (t.label.equals(text)) return Optional.of(t);
            }
            return Optional.empty();
        }
    }

    public enum AccountStatus {
        ACTIVE("Active"),
        INACTIVE("Inactive"),
        PENDING("Pending"),
        SUSPENDED("Suspended");

        private final String label;

        AccountStatus(String label) { this.label = label; }

        public String label() { return label; }

        public static Optional<AccountStatus> fromLabel(String text) {
            for (AccountStatus s : values()) {
                if (s.label.equals(text)) return Optional.of(s);
            }
            return Optional.empty();
        }
    }

    public enum Region {
        NORTH_AMERICA("North America"),
        EMEA("EMEA"),
        APAC("APAC"),
        LATAM("LATAM");

        private final String label;

        Region(String label) { this.label = label; }

        public String label() { return label; }

        public static Optional<Region> fromLabel(String text) {
            for (Region r : values()) {
                if (r.label.equals(text)) return Optional.of(r);
            }
            return Optional.empty();
        }
    }

    public enum Country {
        ARGENTINA("Argentina", Region.LATAM),
        AUSTRALIA("Australia", Region.APAC),
        BRAZIL("Brazil", Region.LATAM),
        CANADA("Canada", Region.NORTH_AMERICA),
        CHILE("Chile", Region.LATAM),
        COLOMBIA("Colombia", Region.LATAM),
        FRANCE("France", Region.EMEA),
        GERMANY("Germany", Region.EMEA),
        HONG_KONG("Hong Kong", Region.APAC),
        INDIA("India", Region.APAC),
        JAPAN("Japan", Region.APAC),
        MEXICO("Mexico", Region.NORTH_AMERICA),
        SINGAPORE("Singapore", Region.APAC),
        SOUTH_AFRICA("South Africa", Region.EMEA),
        SWITZERLAND("Switzerland", Region.EMEA),
        UNITED_ARAB_EMIRATES("United Arab Emirates", Region.EMEA),
        UNITED_KINGDOM("United Kingdom", Region.EMEA),
        UNITED_STATES("United States", Region.NORTH_AMERICA);

        private final String label;
        private final Region region;

        Country(String label, Region region) {
            this.label = label;
            this.region = region;
        }
        
        public String label() { return label; }

        public Region region() { return region; }

        public static Optional<Country> fromLabel(String text) {
            for (Country c : values()) {
                if (c.label.equals(text)) return Optional.of(c);
            }
            return Optional.empty();
        }

        public static Optional<Country> fromLabelAndRegion(String text, String region) {
            for (Country c : values()) {
                if (c.label.equals(text) && c.region.label().equals(region)) return Optional.of(c);
            }
            return Optional.empty();
        }

    }

    public enum RiskProfile {
        CONSERVATIVE("Conservative"),
        MODERATE("Moderate"),
        AGGRESSIVE("Aggressive");

        private final String label;

        RiskProfile(String label) { this.label = label; }

        public String label() { return label; }

        public static Optional<RiskProfile> fromLabel(String text) {
            for (RiskProfile r : values()) {
                if (r.label.equals(text)) return Optional.of(r);
            }
            return Optional.empty();
        }
    }   

    public enum KycStatus {
        VERIFIED("Verified"),
        PENDING("Pending"),
        EXPIRED("Expired"),
        REJECTED("Rejected");

        private final String label;

        KycStatus(String label) { this.label = label; }

        public String label() { return label; }

        public static Optional<KycStatus> fromLabel(String text) {
            for (KycStatus k : values()) {
                if (k.label.equals(text)) return Optional.of(k);
            }
            return Optional.empty();
        }
    }
    
    //REGEX PATTERN 
    public static final Pattern EMAIL_PATTERN = Pattern.compile("^^[^@\\s]+@[^@\\s]+\\.[A-Za-z]{2,}$");
    public static final Pattern PHONE_PATTERN = Pattern.compile("^\\+\\d{1,3}-\\d{3}-\\d{3}-\\d{4}$");
    public static final Pattern RELATIONSHIP_MANAGER_ID_PATTERB = Pattern.compile("^RM-\\d{3}$");
    public static final Pattern CLIENT_ID_PATTERN = Pattern.compile( "^MCM-\\d{6}$");
    public static final Pattern PORTFOLIO_VALUE_PATTERN = Pattern.compile("^\\d+\\.\\d{2}$");
}