package com.example.emergencylink.presentation.viewModels;

import static androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY;

import android.app.Activity;
import android.content.Intent;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.viewmodel.ViewModelInitializer;

import com.example.emergencylink.EmergencyLink;
import com.example.emergencylink.Exceptions.IdAlreadyExists;
import com.example.emergencylink.Exceptions.InvalidUserException;
import com.example.emergencylink.business.services.UserService;
import com.example.emergencylink.objects.SessionToken;
import com.example.emergencylink.objects.User;
import com.example.emergencylink.objects.UserType;
import com.example.emergencylink.presentation.Util.SessionHelper;


public class UserCreationViewModel extends ViewModel {
    private final UserService userService;

    public UserCreationViewModel(UserService userService){
        this.userService = userService;
    }

    //store error state
    private final MutableLiveData<Boolean> isValidUsername = new MutableLiveData<>(true);
    private final MutableLiveData<Boolean> isValidPassword = new MutableLiveData<>(true);
    private final MutableLiveData<Boolean> isValidFName = new MutableLiveData<>(true);
    private final MutableLiveData<Boolean> isValidLname = new MutableLiveData<>(true);
    private final MutableLiveData<Boolean> isValidUserType = new MutableLiveData<>(true);
    private final MutableLiveData<String> errorMsg = new MutableLiveData<>(); //TODO add error msg to UI

    /**
     * listener for the confirmation button click event
     * @param username username
     * @param password password
     * @param fname first name
     * @param lname last name
     * @param userType user type //TODO change to proper class
     * @param activity current activity
     */
    public void onSignUpClick(String username, String password, String fname, String lname, UserType userType, Intent intent, Activity activity){

        try{
            User user = User.FromUserCreation(username, password, fname, lname, userType);

            //add new user to repo
            user = userService.add(user);

            //create session token
            SessionToken token = userService.createSessionToken(user);

            // route to main activity with session token
            SessionHelper.RouteWithSessionTokenNoStack(activity, intent, token);

        } catch (InvalidUserException | IllegalArgumentException | IdAlreadyExists e) {
            this.errorMsg.setValue(e.getMessage());
        }
    }

    /**
     * initializer for the view model
     */
    public static final ViewModelInitializer<UserCreationViewModel> initializer = new ViewModelInitializer<>(

            // view model you want to construct
            UserCreationViewModel.class,

            // Getting the Application instance from creation extras.
            creationExtras -> {

                EmergencyLink app = (EmergencyLink) creationExtras.get(APPLICATION_KEY);

                if (app == null) {
                    throw new IllegalStateException("Application is not available");
                }

                // construct your view model here
                return new UserCreationViewModel(app.getUserService());
            }
    );


    //getters for immutable data
    public LiveData<Boolean> getIsValidUsername(){return this.isValidUsername;}
    public LiveData<Boolean> getIsValidPassword(){return this.isValidPassword;}
    public LiveData<Boolean> getIsValidFName(){return this.isValidFName;}
    public LiveData<Boolean> getIsValidLname(){return this.isValidLname;}
    public LiveData<Boolean> getIsValidUserType(){return this.isValidUserType;}
    public LiveData<String> getErrorMsg(){return this.errorMsg;}

}
