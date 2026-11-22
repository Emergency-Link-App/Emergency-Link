package com.example.emergencylink.persistence.fake;
import com.example.emergencylink.objects.CallStatus;
import com.example.emergencylink.objects.IncidentType;
import com.example.emergencylink.persistence.interfaces.UserRepository;
import com.example.emergencylink.objects.User;
import com.example.emergencylink.persistence.query.UserQuery;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.Stream;


/**
 * Stub implementation of UserRepository.
 * Stores users in memory and provides sample data for testing and development.
 */
public class StubUserRepository implements UserRepository {
    private final ArrayList<User> users;
    private int lastId;

    /**
     * Initializes the repository and populates it with sample users.
     */
    public StubUserRepository(){
        this.lastId=0;
        this.users = new ArrayList<>();

        setupFakeData();

    }


    /**
     * Adds a user to the repository and assigns the next available ID.
     *
     * @param user the user to add
     * @return the user after assigning its ID
     */
    public User add(User user){
        user.setId(++lastId);
        this.users.add(user);
        return user;
    }

    /**
     * Retrieves a user using their ID.
     *
     * @param id the ID of the user to retrieve
     * @return a copy of the user, or null if no matching user exists
     */
    @Override
    public User getById(int id) {
        for(User user : this.users){
            if(user.getId()==id){
                return user.clone();
            }
        }
        return null;
    }

    /**
     * Retrieves all users stored in the repository.
     *
     * @return a list containing copies of all users
     */
    @Override
    public ArrayList<User> getAll(){
        // ArrayList to copy current users in persistence to
        ArrayList<User> copyRepo = new ArrayList<>();

        // Loop through all users, cloning each one
        for(User User : this.users){
            copyRepo.add(User.clone());
        }

        return copyRepo;
    }

    /**
     * Finds users matching the criteria provided in a UserQuery.
     * Only query fields that are not null are used as filters.
     *
     * @param query the query containing the user search criteria
     * @return a list of users matching the query
     */
    @Override
    public List<User> find(UserQuery query) {
        Predicate<User> p = user -> true;
        if(query.getId() != null){
            p= p.and(user-> query.getId() == user.getId());
        }
        if(query.getFirstName()!=null){
            p = p.and(user-> query.getFirstName().equals(user.getFirstName()));
        }
        if(query.getLastName()!=null){
            p= p.and(user->query.getLastName().equals(user.getLastName()));
        }
        if(query.getIncidentType()!=null){
            p= p.and(user->query.getIncidentType().equals((user).getIncidentType()));
        }
        if(query.getUserType()!= null){
            p = p.and(user->query.getUserType().equals(user.getUserType()));
        }
        if(query.getStatus()!=null){
            p = p.and(user->query.getStatus().equals((user).getCallStatus()));
        }
        if(query.getUserName()!=null){
            p=p.and(user->query.getUserName().equals(user.getUserName()));
        }

        Stream<User> result = users.stream().filter(p);
        if(query.getLimit()!=null)
        {
            result = result.limit(query.getLimit());
        }
        return result.collect(Collectors.toList());
    }

    /**
     * Updates an existing user in the repository by replacing the matching ID.
     *
     * @param user the user containing the updated information
     * @return the user that was provided for the update
     */
    public User update(User user) {

        // Loop through all users and replace the matching instance
        for(int i = 0; i < this.users.size(); i++){
            if(this.users.get(i).getId() == user.getId()){
                this.users.remove(i);
                this.users.add(i, user);
                break;
            }
        }

        return user;
    }

    // Adds sample first responders and dispatchers for testing.
    private void setupFakeData(){
        this.add(User.FirstResponder("Bobby","Hill", "Bhill",CallStatus.Available,IncidentType.FIRE));
        this.add(User.FirstResponder("Pan","Rogers", "Progers",CallStatus.Available,IncidentType.POLICE));
        this.add(User.FirstResponder("Lilly","Smith", "LSmith", CallStatus.Available,IncidentType.EMT));

        // Setting up users that are already assigned to an incident.
        this.add(User.FirstResponder("Philip","Fry","Pfry",CallStatus.Responding,IncidentType.EMT));
        User hank = User.FirstResponder("Hank", "Hill", "Hhill",CallStatus.Responding, IncidentType.EMT);
        hank.setUserName("ThePropaneMan");
        this.add(hank);
        this.add(User.Dispatcher("Peggy", "Hill", "ImDispatch")); //testing user list

        // Test accounts for switching between user roles.
        this.add(User.FirstResponder("test","test", "test", CallStatus.Available,IncidentType.FIRE));
        this.add(User.Dispatcher("test1", "test1","test1"));
    }

}