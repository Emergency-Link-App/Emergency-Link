package com.example.emergencylink;

import android.app.Application;

import com.example.emergencylink.business.services.AddressService;
import com.example.emergencylink.business.services.DispatchService;
import com.example.emergencylink.business.services.HistoryService;
import com.example.emergencylink.business.services.IncidentQueueService;
import com.example.emergencylink.business.services.UnitService;
import com.example.emergencylink.business.util.AddressDataSeeder;
import com.example.emergencylink.business.util.IncidentDataSeeder;
import com.example.emergencylink.business.services.IncidentService;
import com.example.emergencylink.business.services.LoginService;
import com.example.emergencylink.business.util.FakeHasher;
import com.example.emergencylink.business.util.RealPasswordHasher;
import com.example.emergencylink.business.util.ResponseTimeEstimator;
import com.example.emergencylink.business.util.UnitDataSeeder;
import com.example.emergencylink.business.util.UserDataSeeder;
import com.example.emergencylink.objects.SessionToken;
import com.example.emergencylink.persistence.fake.StubAddressRepository;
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
import com.example.emergencylink.persistence.real.SQLAddressRepository;
import com.example.emergencylink.persistence.real.SQLCredentialRepository;
import com.example.emergencylink.persistence.real.SQLHistoryRepo;
import com.example.emergencylink.persistence.real.SQLIncidentRepository;
import com.example.emergencylink.persistence.real.SQLUnitRegistrationRepository;
import com.example.emergencylink.persistence.real.SQLUserRepository;

import java.security.SecureRandom;
import java.time.Clock;
import java.util.concurrent.CompletableFuture;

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
    private AddressService addressService;
    private IncidentQueueService incidentQueueService;

    // DEV CONFIGS (for testing)
    public static final boolean CAN_RETURN_TO_LOGIN = true;    //true - can return to login page after login with device back button

    @Override
    public void onCreate() {
        super.onCreate();

        //Update this to true when deploying to production
        boolean production = true;


        //Instantiate Repositories
        if(production){
            AppDatabaseHelper dbHelper = AppDatabaseHelper.getInstance(this, getDatabaseName());

            this.incidentRepo = new SQLIncidentRepository(dbHelper);
            this.userRepo = new SQLUserRepository(dbHelper);
            this.historyService = new HistoryService(new SQLHistoryRepo(dbHelper));
            this.incidentService = new IncidentService(incidentRepo, Clock.systemUTC());
            RealPasswordHasher passwordHasher = new RealPasswordHasher(new SecureRandom());
            this.credentialRepository = new SQLCredentialRepository(dbHelper);
            this.loginService = new LoginService(userRepo, credentialRepository,passwordHasher);
            this.userService = new UserService(userRepo, passwordHasher, credentialRepository);
            this.unitService = new UnitService(new SQLUnitRegistrationRepository(dbHelper));
            incidentQueueService= new IncidentQueueService(incidentService,unitService, new ResponseTimeEstimator());
            this.dispatchService = new DispatchService(incidentService, userService, unitService, historyService,incidentQueueService);
            this.addressService = new AddressService(new SQLAddressRepository(dbHelper));

            UserDataSeeder.seedIfEmpty(userService);
            IncidentDataSeeder.seedIfEmpty(incidentService,dispatchService,userService);
            UnitDataSeeder.seedIfEmpty(unitService, userService);

            /*
            *  Loading addresses takes a while, run as background process so app launches smoothly on
            *  first launch
            */
            CompletableFuture.runAsync(()->{
                AddressDataSeeder.seedIfEmpty(addressService, this);
            });


        }else{
            this.incidentRepo = new StubIncidentRepository();
            this.userRepo = new StubUserRepository();
            this.historyService = new HistoryService(new StubHistoryRepo());
            this.unitRepo = new StubUnitRepository();
            this.incidentService = new IncidentService(incidentRepo, Clock.systemUTC());
            this.credentialRepository = new StubCredentialRepository();
            this.loginService = new LoginService(userRepo, credentialRepository, new FakeHasher());
            this.userService = new UserService(userRepo, new FakeHasher(),credentialRepository);
            this.unitService = new UnitService(unitRepo);
            this.incidentQueueService = new IncidentQueueService(incidentService,unitService, new ResponseTimeEstimator());
            this.dispatchService = new DispatchService(incidentService, userService, unitService, historyService,incidentQueueService);
            this.addressService = new AddressService(new StubAddressRepository());
        }
        incidentQueueService.start();
    }

    /**
     * The name of the database to open. Instrumented tests override this to use an
     * in-memory database so they never touch the on-device one.
     */
    protected String getDatabaseName() {
        return DbContract.DATABASE_NAME;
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

    //Use this as a consumer: Consumer<SessionToken>
    public void setSessionToken(SessionToken sessionToken) {
        this.sessionToken = sessionToken;
    }

    //Pass this along as a supplier ex: Supplier<SessionToken>
    public SessionToken getSessionToken(){
        return this.sessionToken;
    }
    public IncidentQueueService getIncidentQueueService(){return this.incidentQueueService;}
    public AddressService getAddressService() {return this.addressService;}

}
