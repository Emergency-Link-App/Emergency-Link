package com.example.emergencylink.persistence.interfaces;
import com.example.emergencylink.objects.User;
import java.util.ArrayList;
import java.util.List;

import com.example.emergencylink.persistence.query.UserQuery;

public interface UserRepository extends Repository<User, UserQuery> {
    User add(User user);
    User getById(int id);
    ArrayList<User> getAll();
    List<User> find(UserQuery query);
    User update(User user);
}
