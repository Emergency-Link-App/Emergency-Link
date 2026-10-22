package com.example.emergencylink.persistence.query;

import com.example.emergencylink.Exceptions.InvalidIncidentException;
import com.example.emergencylink.objects.IncidentPriority;
import com.example.emergencylink.objects.IncidentStatus;
import com.example.emergencylink.objects.IncidentType;

import java.util.ArrayList;
import java.util.List;

public class IncidentQuery implements Query{
    private final Integer id;
    private final String title;
    private final String description;
    private final String location;
    private final IncidentStatus status;
    private final IncidentType type;
    private final IncidentPriority priority;
    private final Integer limit;

    public Integer getId(){ return this.id;}
    public String getTitle(){return this.title;}
    public String getDescription(){return this.description;}
    public String getLocation(){return this.location;}
    public IncidentStatus getStatus(){return this.status;}
    public IncidentType getType(){return this.type;}
    public IncidentPriority getPriority(){return this.priority;}
    public Integer getLimit(){return this.limit;}

    private IncidentQuery(Builder b){
        this.id = b.id;
        this.type = b.type;
        this.priority = b.priority;
        this.limit = b.limit;
        this.description = b.description;
        this.title = b.title;
        this.location = b.location;
        this.status = b.status;
    }

    public static Builder builder(){
        return new Builder();
    }

    private static final class Builder{
        public Integer id;
        public String title;
        public String description;
        public String location;
        public IncidentStatus status;
        public IncidentType type;
        public IncidentPriority priority;
        public Integer limit;

        private Builder(){};
        public Builder id(Integer id){
            this.id = id;
            return this;
        }

        public Builder title(String title){
            this.title = title;
            return this;
        }
        public Builder description(String description){
            this.description = description;
            return this;
        }
        public Builder location(String location){
            this.location = location;
            return this;
        }

        public Builder status(IncidentType type){
            this.type = type;
            return this;
        }
        public Builder priority(IncidentPriority priority){
            this.priority = priority;
            return this;
        }

        public IncidentQuery build(){
            List<String> errors = validate();
            if(!errors.isEmpty()) {
                throw new InvalidIncidentException(errors);
            }
            return new IncidentQuery(this);
        }

        public List<String> validate(){
            List<String> errors = new ArrayList<>();
            if(this.id != null && this.id<1){
                errors.add("Provided Incident ID:" + id
                        + "Is invalid, please provide and ID greater than or equal to 1");
            }
            if(limit<1){
                errors.add("provided Limit must be greater than 0");
            }
            return errors;
        }

    }



}
