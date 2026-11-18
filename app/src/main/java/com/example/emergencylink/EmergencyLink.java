package com.example.emergencylink;

import android.app.Application;

import com.example.emergencylink.business.services.DispatchService;
import com.example.emergencylink.business.services.HistoryService;
import com.example.emergencylink.business.services.IncidentService;
import com.example.emergencylink.business.services.LoginService;
import com.example.emergencylink.business.services.UnitService;
import com.example.emergencylink.business.util.FakeHasher;
import com.example.emergencylink.objects.SessionToken;
import com.example.emergencylink.objects.SessionToken;
import com.example.emergencylink.persistence.fake.StubCredentialRepository;
import com.example.emergencylink.persistence.fake.StubHistoryRepo;
import com.example.emergencylink.persistence.fake.StubUnitRepository;
import com.example.emergencylink.persistence.interfaces.CredentialRepository;
import com.example.emergencylink.persistence.interfaces.UnitRegistrationRepository;
import com.example.emergencylink.persistence.interfaces.IncidentRepository;
import com.example.emergencylink.business.services.UserService;
import com.example.emergencylink.persistence.fake.StubIncidentRepository;
import com.example.emergencylink.persistence.fake.StubUserRepository;
import com.example.emergencylink.persistence.interfaces.UserRepository;
import com.example.emergencylink.persistence.real.AppDatabaseHelper;
import com.example.emergencylink.persistence.real.DbContract;
import com.example.emergencylink.persistence.real.SQLIncidentRepository;

import java.security.SecureRandom;
import java.time.Clock;

public class EmergencyLink extends Application {
    private HistoryService historyService;
    private SessionToken sessionToken;
    private UserRepository userRepo;
    private UnitRegistrationRepository unitRepo;
    private UserService userService;
    private IncidentService incidentService;
    private IncidentRepository incidentRepo;
    private DispatchService dispatchService;
    private LoginService loginService;
    private UnitService unitService;
    private CredentialRepository credentialRepository;

    // DEV CONFIGS (for testing)
    public static final boolean CAN_RETURN_TO_LOGIN = true;    //true - can return to login page after login with device back button

    @Override
    public void onCreate() {
        super.onCreate();

        //Update this to true when deploying to production
        boolean production = false;


        //Instantiate Repositories
        if(production){
            AppDatabaseHelper dbHelper = AppDatabaseHelper.getInstance(this, DbContract.DATABASE_NAME);
            this.incidentRepo = new SQLIncidentRepository(dbHelper);
        }else{
            this.incidentRepo = new StubIncidentRepository();
            this.userRepo = new StubUserRepository();
            this.historyService = new HistoryService(new StubHistoryRepo());
            this.unitRepo = new StubUnitRepository();
            historyService = new HistoryService(new StubHistoryRepo());
            this.incidentService = new IncidentService(incidentRepo, Clock.systemUTC());
            this.credentialRepository = new StubCredentialRepository();
            this.loginService = new LoginService(userRepo, credentialRepository, new FakeHasher());
            this.userService = new UserService(userRepo, new FakeHasher(),credentialRepository);
            this.dispatchService = new DispatchService(incidentService, userService, historyService);
            this.unitService = new UnitService(unitRepo);
        }

    }

    public UserService getUserService(){
        return this.userService;
    }

    public IncidentService getIncidentService(){
        return this.incidentService;
    }
    public DispatchService getDispatchService(){return this.dispatchService;}
    public LoginService getLoginService(){return this.loginService;}
    public HistoryService getHistoryService(){return this.historyService;}
    public UnitService getUnitService(){return this.unitService;}
    public void setSessionToken(SessionToken sessionToken) {
        this.sessionToken = sessionToken;
    }
    public SessionToken getSessionToken(){
        return this.sessionToken;
    }
}
