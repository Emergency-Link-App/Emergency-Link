package com.example.emergencylink;

import android.app.Application;

import com.example.emergencylink.business.services.DispatchService;
import com.example.emergencylink.business.services.IncidentService;
import com.example.emergencylink.persistence.interfaces.IncidentRepository;
import com.example.emergencylink.business.services.UserService;
import com.example.emergencylink.persistence.fake.StubIncidentRepository;
import com.example.emergencylink.persistence.fake.StubUserRepository;
import com.example.emergencylink.persistence.interfaces.UserRepository;

public class EmergencyLink extends Application {

    private UserRepository userRepo;
    private UserService userService;
    private IncidentService incidentService;
    private IncidentRepository incidentRepo;
    private DispatchService dispatchService;
    @Override
    public void onCreate() {
        super.onCreate();
        this.userRepo = new StubUserRepository();
        this.userService = new UserService(userRepo);
        this.incidentRepo = new StubIncidentRepository();
        this.incidentService = new IncidentService(incidentRepo);
        this.dispatchService = new DispatchService(incidentService, userService);

    }

    public UserService getUserService(){
        return this.userService;
    }

    public IncidentService getIncidentService(){
        return this.incidentService;
    }
    public DispatchService getDispatchService(){return this.dispatchService;}
}
