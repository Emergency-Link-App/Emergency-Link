package com.example.emergencylink.presentation.viewModels;

import static androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.viewmodel.ViewModelInitializer;

import com.example.emergencylink.EmergencyLink;
import com.example.emergencylink.business.services.UserService;
import com.example.emergencylink.objects.User;
import com.example.emergencylink.objects.UserType;

import java.util.ArrayList;
import java.util.List;

// ViewModel that provides the list of first responders to the UI.
public class FirstResponderListViewModel extends ViewModel {

    private final UserService userService;
    private final MutableLiveData<List<User>> responders =
            new MutableLiveData<>(new ArrayList<>());

    public FirstResponderListViewModel(UserService userService) {
        this.userService = userService;
    }

    public LiveData<List<User>> getResponders() {
        return responders;
    }

    // Keeping only first responders, since only they have type and status.
    public void loadResponders() {
        List<User> result = new ArrayList<>();

        for (User user : userService.getAll()) {
            if (user.getUserType() == UserType.FirstResponder) {
                result.add(user);
            }
        }

        responders.setValue(result);
    }

    // Defines how Android creates the ViewModel.
    public static final ViewModelInitializer<FirstResponderListViewModel>
            initializer = new ViewModelInitializer<>(
            FirstResponderListViewModel.class,
            creationExtras -> {
                EmergencyLink app =
                        (EmergencyLink) creationExtras.get(APPLICATION_KEY);

                if (app == null) {
                    throw new IllegalStateException(
                            "Application is not available");
                }

                return new FirstResponderListViewModel(app.getUserService());
            }
    );
}