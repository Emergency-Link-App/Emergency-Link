package com.example.emergencylink.persistence.query;

import com.example.emergencylink.objects.CallStatus;
import com.example.emergencylink.objects.IncidentType;
import com.example.emergencylink.objects.UserType;
import com.example.emergencylink.Exceptions.InvalidQueryException;
import java.util.ArrayList;
import java.util.List;

public class UserQuery implements Query {
    private final Integer id;
    private final String firstName;
    private final String lastName;
    private final String userName;
    private final UserType userType;
    private final IncidentType incidentType;
    private final CallStatus status;
    private final Integer limit;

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

    public Integer getId(){return this.id;}
    public String getFirstName(){return this.firstName;}
    public String getLastName(){return this.lastName;}
    public String getUserName(){return this.userName;}
    public UserType getUserType(){return this.userType;}
    public IncidentType getIncidentType(){return this.incidentType;}
    public CallStatus getStatus(){return this.status;}
    public Integer getLimit(){return this.limit;}


    public static Builder builder(){
        return new Builder();
    }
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
        public UserQuery build(){
            List<String> errors = validate();
            if(!errors.isEmpty()){
                throw new InvalidQueryException(errors);
            }
            return new UserQuery(this);
        }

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
