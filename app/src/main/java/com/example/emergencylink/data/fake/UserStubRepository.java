package com.example.emergencylink.data.fake;
import com.example.emergencylink.data.interfaces.UserRepository;
import com.example.emergencylink.objects.User;
import java.util.ArrayList;


public class UserStubRepository implements UserRepository {
    private final ArrayList<User> users;

    private static UserStubRepository repo = null;

    private UserStubRepository(){
        this.users = new ArrayList<>();
    }

    /**Singleton factory method to return user repository instance
     * @return instance of user repository
     */
    //@Override
    public static UserStubRepository InitRepo(){
        if(repo == null) return (repo = new UserStubRepository());
        return repo;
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

    /**fetch and delete a user from the system with a given ID
     * @param id id of user to delete
     */
    @Override
    public void deleteById(int id) {
        this.users.removeIf(user -> user.getId() == id);
    }

}