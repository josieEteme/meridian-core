



VALIDATION RULES: 



//Check Missing: 



**Always required**: 

client\_id 

client\_name

client\_type

account\_type

account\_status

region

country

email

registration\_date

risk\_profile

portfolio\_value\_usd

kyc\_status



//Check against business rules **x**

&#x20;  //Country must map to correct region **x**

&#x20;  //Individual clients must be at least 18 years old on registration\_date **x**

&#x20;  //Retirement accounts may only be held by Individual clients **x**

&#x20;  //Margin accounts require risk\_profile Moderate or Aggressive **x**

&#x20;  //kyc\_status Verified requires kyc\_review\_date within 1095 days of as\_of\_date **x**

&#x20;  //client\_id must be unique across the file **x**



//Check against regex patterns: 

&#x09;//email

&#x09;//phone

&#x09;//relationship manager id (if RM exists)

&#x09;//ClientID **x**

//Check to make sure dateOfBirth is empty for all other client types EXCEPT Individual account types

//Check that the registration date is not after the snapshot date



//Portfolio\_Value: 

&#x20;    //Check that for Pending value is "0.00" also make sure its %.2 



//Check that if RM is present that it exists in the Relationship managers file

//Check is KYC Status == pending -> kyc review date can be blank **x**



