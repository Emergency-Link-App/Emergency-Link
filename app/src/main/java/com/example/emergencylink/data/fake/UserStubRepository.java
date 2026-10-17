package com.example.emergencylink.data.fake;
import com.example.emergencylink.data.interfaces.UserRepository;
import com.example.emergencylink.objects.User;
import java.util.ArrayList;
import java.util.Optional;

public class UserStubRepository implements UserRepository {
    private ArrayList<User> users;
    public UserStubRepository(){
        this.users = new ArrayList<>();
    }

    public User add(User user){
        this.users.add(user);
        return user;
    }

    @Override
    public Optional<User> getById(int id) {
        for(User user : this.users){
            if(user.getId()==id){
                return Optional.of(user);
            }
        }
        return Optional.empty();
    }
}