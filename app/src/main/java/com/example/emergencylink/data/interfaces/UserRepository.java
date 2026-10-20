package com.example.emergencylink.data.interfaces;
import com.example.emergencylink.objects.User;
import java.util.ArrayList;
public interface UserRepository extends Repository<User> {
    User add(User user);
    User getById(int id);
    ArrayList<User> getAll();
    User updateUser(User user);
}
