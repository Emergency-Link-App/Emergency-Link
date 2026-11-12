package com.example.emergencylink.persistence.fake;
import com.example.emergencylink.objects.CallStatus;
import com.example.emergencylink.objects.FirstResponder;
import com.example.emergencylink.objects.IncidentType;
import com.example.emergencylink.objects.UserType;
import com.example.emergencylink.persistence.interfaces.UserRepository;
import com.example.emergencylink.objects.User;
import com.example.emergencylink.persistence.query.UserQuery;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.Stream;


public class StubUserRepository implements UserRepository {
    private final ArrayList<User> users;
    private int lastId;

    public StubUserRepository(){
        this.lastId=0;
        this.users = new ArrayList<>();

        setupFakeData();

    }


    /**Adds user to persistence (arraylist)
     * @param user user to add to persistence
     * @return user that was added
     */
    public User add(User user){
        user.setId(++lastId);
        this.users.add(user);
        return user;
    }

    /**Retrieves a user by the provided id.
     * returns null if no users exists with the id.
     * @param id id of user to fetch
     * @return user or null if user does not exist
     */
    @Override
    public User getById(int id) {
        for(User user : this.users){
            if(user.getId()==id){
                return user.cloneUser();
            }
        }
        return null;
    }

    /**Fetch a list of all users in the system
     * @return a list of all users
     */
    @Override
    public ArrayList<User> getAll(){
        //arraylist to copy current users in persistence to
        ArrayList<User> copyRepo = new ArrayList<>();

        //loop through all users, cloning each one
        for(User User : this.users){
            copyRepo.add(User.cloneUser());
        }

        return copyRepo;
    }

    @Override
    public List<User> find(UserQuery query) {
        Predicate<User> p = user -> true;
        if(query.getId() != null){
            p= p.and(user-> query.getId() == user.getId());
        }
        if(query.getfName()!=null){
            p = p.and(user-> query.getfName().equals(user.getFName()));
        }
        if(query.getlName()!=null){
            p= p.and(user->query.getUserType().equals(user.getUserType()));
        }
        if(query.getIncidentType()!=null){
            p= p.and(user->query.getIncidentType().equals(((FirstResponder)user).getType()));
        }
        if(query.getUserType()!= null){
            p = p.and(user->query.getUserType().equals(user.getUserType()));
        }
        if(query.getStatus()!=null){
            p = p.and(user->query.getStatus().equals(((FirstResponder)user).getStatus()));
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

    /**Update user in persistence
     * @param user user to be updated
     * @return the user that was updated
     */
    public User update(User user) {

        //loop through all users, swap instance when found
        for(int i = 0; i < this.users.size(); i++){
            if(this.users.get(i).getId() == user.getId()){
                this.users.remove(i);
                this.users.add(i, user);
                break;
            }
        }

        return user;
    }

    private void setupFakeData(){
        this.add(new FirstResponder("Bobby","Hill", IncidentType.FIRE));
        this.add(new FirstResponder("Pan","Rogers", IncidentType.POLICE));
        this.add(new FirstResponder("Lilly","Smith", IncidentType.EMT));

        //setting up a user that is being used in an incident.
        FirstResponder fry = new FirstResponder("Philip", "Fry", IncidentType.FIRE);
        fry.setStatus(CallStatus.Responding);
        this.add(fry);

        this.add(new FirstResponder("HankHill","Ladybird123!"));
        this.add(new FirstResponder("test","test"));
    }

}