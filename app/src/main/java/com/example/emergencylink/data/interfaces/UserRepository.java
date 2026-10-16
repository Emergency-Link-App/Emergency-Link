package com.example.emergencylink.data.interfaces;
import com.example.emergencylink.objects.User;
public interface UserRepository extends Repository<User> {
    User add(User user);
}
