package com.example.emergencylink.data.fake;
import com.example.emergencylink.data.interfaces.UserRepository;
import com.example.emergencylink.objects.User;
import java.util.ArrayList;

import kotlin.NotImplementedError;

public class UserStubRepository implements UserRepository {
    private final ArrayList<User> users;
    public UserStubRepository(){
        this.users = new ArrayList<>();
    }

    public User add(User user){
        this.users.add(user);
        return user;
    }

    /**
     * returns retrieves a user by the provided id. returns null if no users exists with the Id.
     * @param id
     * @return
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

    /**Update user in persistence
     * @param user user to be updated
     * @return the user that was updated
     */
    @Override
    public User updateUser(User user) {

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

    @Override
    public void deleteById(int id) {
        throw new NotImplementedError("Not Implemented");
    }

}