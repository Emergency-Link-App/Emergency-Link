package com.example.emergencylink.persistence.seeders;

import com.example.emergencylink.business.util.PasswordHasher;
import com.example.emergencylink.objects.CallStatus;
import com.example.emergencylink.objects.Credential;
import com.example.emergencylink.objects.IncidentType;
import com.example.emergencylink.objects.User;
import com.example.emergencylink.persistence.interfaces.CredentialRepository;
import com.example.emergencylink.persistence.interfaces.UserRepository;
import com.example.emergencylink.persistence.query.UserQuery;

/**
 * this class is meant to be used to seed data in related to users, so User table and credentials.
 * This is for the sql repos.
 */
public class UserDemoDataSeeder {
    private final UserRepository userRepo;
    private final PasswordHasher hasher;
    private final CredentialRepository credsRepo;
    public UserDemoDataSeeder(UserRepository userRepo,PasswordHasher hasher, CredentialRepository credsRepo){
        this.userRepo = userRepo;
        this.hasher = hasher;
        this.credsRepo = credsRepo;
    }

    public void seedIfEmpty(){
        if(userRepo.find(UserQuery.builder().limit(1).build()).isEmpty()){
            userRepo.add(User.FirstResponder("Pan","Rogers","progers",CallStatus.Available,IncidentType.POLICE));
            userRepo.add(User.FirstResponder("Lilly","Smith","lsmith",CallStatus.Available,IncidentType.EMT));
            userRepo.add(User.FirstResponder("Bobby","Hill","bhill",CallStatus.Available,IncidentType.FIRE));
            userRepo.add(User.Dispatcher("Hank","Hill","test"));
            String salt = hasher.getNextSalt();
            String passwordHash = hasher.hash("test",salt);

            credsRepo.add(new Credential("test",passwordHash,salt));
        }
    }
}