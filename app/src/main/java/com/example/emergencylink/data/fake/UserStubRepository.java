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
                return user;
            }
        }
        return null;
    }

    /**Fetch a list of all users in the system
     * @return a list of all users
     */
    @Override
    public ArrayList<User> getAll(){
        //Not implemented Yet
        //TODO
        return this.users;
    }

    /**fetch and delete a user from the system with a given ID
     * @param id id of user to delete
     */
    @Override
    public void deleteById(int id) {

        //loop through all the users
        for(int i = 0; i < this.users.size(); i++){

            User user = this.users.get(i);

            //if there is a match delete the user and stop the loop
            if(user.getId() == id){
                this.users.remove(i);
                break;
            }
        }

    }

}