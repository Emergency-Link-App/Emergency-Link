package com.example.emergencylink.presentation.viewModels;

import static androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY;

import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.viewmodel.ViewModelInitializer;

import com.example.emergencylink.EmergencyLink;
import com.example.emergencylink.Exceptions.UserDoesNotExistException;
import com.example.emergencylink.Exceptions.ValidationException;
import com.example.emergencylink.business.services.UserService;
import com.example.emergencylink.objects.CallStatus;
import com.example.emergencylink.objects.IncidentType;
import com.example.emergencylink.objects.SessionToken;
import com.example.emergencylink.objects.User;
import com.example.emergencylink.objects.UserType;
import com.example.emergencylink.presentation.styles.ErrorMessageStyles;

public class UserViewModel extends ViewModel {

    private final MutableLiveData<Boolean> username = new MutableLiveData<>(null);
    private final MutableLiveData<Boolean> password = new MutableLiveData<>(null);
    private final MutableLiveData<Boolean> fName = new MutableLiveData<>(null);
    private final MutableLiveData<Boolean> lName = new MutableLiveData<>(null);
    private final MutableLiveData<Boolean> userType = new MutableLiveData<>(null);
    private final MutableLiveData<Boolean> callStatus = new MutableLiveData<>(null);
    private final MutableLiveData<Boolean> incidentType = new MutableLiveData<>(null);
    private final MutableLiveData<String> errorMsg = new MutableLiveData<>(null);
    private final UserService userService;
    private final SessionToken token;

    public UserViewModel(UserService userService, SessionToken token){
        this.userService = userService;
        this.token = token;
    }


    /**
     * fetch the incident that was clicked from persistence
     * @return the latest incident assigned to a first responder or null if there are none assigned
     */
    public User fetchUser(){
        User user = null;

        try{
            //fetch user data
            user = userService.getById(token.getUserId());

            //reset error message
            errorMsg.setValue(null);

        }catch (IllegalArgumentException e) {

            //set the error message
            errorMsg.setValue(e.getMessage());
        }

        return user;
    }

    public void onSubmit(String username, String password, String fName, String lName, UserType userType, CallStatus callStatus, IncidentType respType, Runnable callback){

        try{
            User user = User.FromRecord(token.getUserId(), fName, lName, username, password, userType, callStatus, respType);

            //edit the user
            userService.updateUser(user);

            //run call back
            callback.run();
        }catch (ValidationException | UserDoesNotExistException e){
            //set the error message
            this.errorMsg.setValue(e.getMessage());

            //trigger observers
            ErrorMessageStyles.StyleErrorMessageBool(e.toString(),"username", this.username);
            ErrorMessageStyles.StyleErrorMessageBool(e.toString(),"password", this.password);
            ErrorMessageStyles.StyleErrorMessageBool(e.toString(),"first", this.fName);
            ErrorMessageStyles.StyleErrorMessageBool(e.toString(),"last", this.lName);
            ErrorMessageStyles.StyleErrorMessageBool(e.toString(),"user type", this.userType);
            ErrorMessageStyles.StyleErrorMessageBool(e.toString(),"call", this.callStatus);
            ErrorMessageStyles.StyleErrorMessageBool(e.toString(),"incident", this.incidentType);

        }
    }

    //view model initializer
    public static final ViewModelInitializer<UserViewModel> initializer = new ViewModelInitializer<>( UserViewModel.class

            // Getting the Application instance from creation extras.
            , creationExtras -> {
                EmergencyLink app = (EmergencyLink) creationExtras.get(APPLICATION_KEY);

                if (app == null) {
                    throw new IllegalStateException("Application is not available");
                }

                return new UserViewModel(app.getUserService(), app.getSessionToken());
            }
    );

    //getters
    public MutableLiveData<Boolean> getUsername() { return username;}
    public MutableLiveData<Boolean> getPassword() { return password;}
    public MutableLiveData<Boolean> getFName() { return fName;}
    public MutableLiveData<Boolean> getLName() { return lName;}
    public MutableLiveData<Boolean> getUserType() { return userType;}
    public MutableLiveData<Boolean> getCallStatus() { return callStatus;}
    public MutableLiveData<Boolean> getIncidentType() { return incidentType;}
    public MutableLiveData<String> getErrorMsg() { return errorMsg;}
}
