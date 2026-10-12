package com.example.emergencylink.data;
import com.example.emergencylink.objects.User;
import java.util.ArrayList;
public class UserStubRepository implements UserRepository {
    private ArrayList<User> users;
    public UserStubRepository(){
        this.users = new ArrayList<>();
    }

    public void add(User user){
        this.users.add(user);
    }
}
