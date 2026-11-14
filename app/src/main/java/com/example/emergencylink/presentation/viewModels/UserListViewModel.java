package com.example.emergencylink.presentation.viewModels;

import static androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.viewmodel.ViewModelInitializer;

import com.example.emergencylink.EmergencyLink;
import com.example.emergencylink.business.services.UserService;
import com.example.emergencylink.objects.User;

import java.util.ArrayList;
import java.util.List;

// ViewModel that provides the list of users to the UI.
public class UserListViewModel extends ViewModel {

    private final UserService userService;
    private final MutableLiveData<List<User>> users =
            new MutableLiveData<>(new ArrayList<>());

    public UserListViewModel(UserService userService) {
        this.userService = userService;
    }

    public LiveData<List<User>> getUsers() {
        return users;
    }

    // loading all users
    public void loadUsers() {
        users.setValue(userService.getAll());
    }

    // Defines how Android creates the ViewModel.
    public static final ViewModelInitializer<UserListViewModel>
            initializer = new ViewModelInitializer<>(
            UserListViewModel.class,
            creationExtras -> {
                EmergencyLink app =
                        (EmergencyLink) creationExtras.get(APPLICATION_KEY);

                if (app == null) {
                    throw new IllegalStateException(
                            "Application is not available");
                }

                return new UserListViewModel(app.getUserService());
            }
    );
}