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
                return user.clone();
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
            copyRepo.add(User.clone());
        }

        return copyRepo;
    }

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
        if(query.getIncidentType()!=null){
            p= p.and(user->query.getIncidentType().equals((user).getIncidentType()));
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
        this.add(User.FirstResponder("Bobby","Hill","ThatsMyPurse",CallStatus.Available,IncidentType.FIRE));
        this.add(User.FirstResponder("Pan","Rogers","aUserName",CallStatus.Available,IncidentType.POLICE));
        this.add(User.FirstResponder("Lilly","Smith","lSmith2020",CallStatus.Available,IncidentType.EMT));

        //setting up a user that is being used in an incident.
        this.add(User.FirstResponder("Philip","Fry",CallStatus.Responding,IncidentType.EMT));
        User hank = User.FirstResponder("Hank", "Hill", CallStatus.Responding, IncidentType.EMT);
        hank.setUserName("ThePropaneMan");
        this.add(hank);
        this.add(User.Dispatcher("Peggy", "Hill", "ImDispatch")); //testing user list

        User temp = User.FirstResponder("test","test", CallStatus.Unavailable,IncidentType.FIRE);
        temp.setUserName("test");
        temp.setPassword("test");
        this.add(temp);
    }

}