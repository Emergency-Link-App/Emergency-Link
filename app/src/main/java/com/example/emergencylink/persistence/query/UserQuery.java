package com.example.emergencylink.persistence.query;

import com.example.emergencylink.objects.CallStatus;
import com.example.emergencylink.objects.IncidentType;
import com.example.emergencylink.objects.UserType;
import com.example.emergencylink.Exceptions.InvalidQueryException;
import java.util.ArrayList;
import java.util.List;

/**
 * Stores the criteria used to search for users.
 * Only fields with values are used as filters.
 */
public class UserQuery implements Query {
    private final Integer id;
    private final String firstName;
    private final String lastName;
    private final String userName;
    private final UserType userType;
    private final IncidentType incidentType;
    private final CallStatus status;
    private final Integer limit;

    /**
     * Creates a query using the values provided by the builder.
     *
     * @param b the builder containing the query criteria
     */
    private UserQuery(Builder b){
        this.id = b.id;
        this.firstName = b.firstName;
        this.lastName = b.lastName;
        this.userType = b.userType;
        this.incidentType =b.incidentType;
        this.status = b.status;
        this.limit = b.limit;
        this.userName = b.userName;
    }

    // Getters for the user search criteria.
    public Integer getId(){return this.id;}
    public String getFirstName(){return this.firstName;}
    public String getLastName(){return this.lastName;}
    public String getUserName(){return this.userName;}
    public UserType getUserType(){return this.userType;}
    public IncidentType getIncidentType(){return this.incidentType;}
    public CallStatus getStatus(){return this.status;}
    public Integer getLimit(){return this.limit;}


    /**
     * Creates a new builder for configuring a user query.
     *
     * @return a new UserQuery builder
     */
    public static Builder builder(){
        return new Builder();
    }

    /**
     * Builds a UserQuery by collecting and validating search criteria.
     */
    public static final class Builder{
        private Integer id;
        private String firstName;
        private String lastName;
        private UserType userType;
        private IncidentType incidentType;
        private CallStatus status;
        private Integer limit;
        private String userName;

        private Builder(){}

        public Builder id(Integer id){
            this.id = id;
            return this;
        }

        public Builder firstName(String firstName){
            this.firstName = firstName;
            return this;
        }

        public Builder lastName(String lastName){
            this.lastName = lastName;
            return this;
        }

        public Builder userName(String userName){
            this.userName = userName;
            return this;
        }

        public Builder userType(UserType userType){
            this.userType = userType;
            return this;
        }

        public Builder status(CallStatus status){
            this.status =  status;
            return this;
        }

        public Builder incidentType(IncidentType incidentType){
            this.incidentType = incidentType;
            return this;
        }

        public Builder limit(Integer limit){
            this.limit = limit;
            return this;
        }

        /**
         * Validates the configured criteria and creates the user query.
         *
         * @return the constructed UserQuery
         * @throws InvalidQueryException if any query criteria are invalid
         */
        public UserQuery build(){
            List<String> errors = validate();
            if(!errors.isEmpty()){
                throw new InvalidQueryException(errors);
            }
            return new UserQuery(this);
        }

        /**
         * Checks the query criteria for invalid values or combinations.
         *
         * @return a list of validation error messages; empty if valid
         */
        public List<String> validate(){
            List<String> errors = new ArrayList<>();
            if(this.id !=null && this.id<1){
                errors.add("Provided User ID:" + id
                        + "Is invalid, please provide and ID greater than or equal to 1");
            }
            if(status != null && userType != null && userType != UserType.FirstResponder){
                errors.add("Status is only available to first responders.\"");
            }
            if(incidentType != null && userType != null && userType != UserType.FirstResponder){
                errors.add("IncidentType is only available to first responders.");
            }
            if(limit!=null && limit<1){
                errors.add("provided Limit must be greater than 0");
            }
            return errors;
        }


    }
}