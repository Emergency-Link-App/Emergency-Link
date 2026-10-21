package com.example.emergencylink.persistence.fake;
import com.example.emergencylink.persistence.interfaces.UserRepository;
import com.example.emergencylink.objects.User;
import com.example.emergencylink.persistence.query.UserQuery;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;


public class StubUserRepository implements UserRepository {
    private final ArrayList<User> users;

    public StubUserRepository(){
        this.users = new ArrayList<>();
    }


    /**Adds user to persistence (arraylist)
     * @param user user to add to persistence
     * @return user that was added
     */
    public User add(User user){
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
        return Collections.emptyList();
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

    /**fetch and delete a user from the system with a given ID
     * @param id id of user to delete
     */
    @Override
    public void deleteById(int id) {
        this.users.removeIf(user -> user.getId() == id);
    }

}