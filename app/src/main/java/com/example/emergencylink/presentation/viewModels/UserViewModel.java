package com.example.emergencylink.presentation.viewModels;

import static androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY;

import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.viewmodel.ViewModelInitializer;

import com.example.emergencylink.EmergencyLink;
import com.example.emergencylink.business.services.UserService;
import com.example.emergencylink.objects.CallStatus;
import com.example.emergencylink.objects.IncidentType;
import com.example.emergencylink.objects.SessionToken;
import com.example.emergencylink.objects.User;
import com.example.emergencylink.objects.UserType;

public class UserViewModel extends ViewModel {

    private final MutableLiveData<String> username = new MutableLiveData<>(null);
    private final MutableLiveData<String> password = new MutableLiveData<>(null);
    private final MutableLiveData<String> fName = new MutableLiveData<>(null);
    private final MutableLiveData<String> lName = new MutableLiveData<>(null);
    private final MutableLiveData<UserType> userType = new MutableLiveData<>(null);
    private final MutableLiveData<CallStatus> callStatus = new MutableLiveData<>(null);
    private final MutableLiveData<IncidentType> incidentType = new MutableLiveData<>(null);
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

    /**
     * Feed user data to page views
     * @param user user data
     */
    public void inflateData(User user){

        if (user != null){
            username.setValue(user.getUserName());
            password.setValue(user.getPassword());
            fName.setValue(user.getFirstName());
            lName.setValue(user.getLastName());
            userType.setValue(user.getUserType());
            callStatus.setValue(user.getCallStatus());
            incidentType.setValue(user.getIncidentType());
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
    public MutableLiveData<String> getUsername() { return username;}
    public MutableLiveData<String> getPassword() { return password;}
    public MutableLiveData<String> getFName() { return fName;}
    public MutableLiveData<String> getLName() { return lName;}
    public MutableLiveData<UserType> getUserType() { return userType;}
    public MutableLiveData<CallStatus> getCallStatus() { return callStatus;}
    public MutableLiveData<IncidentType> getIncidentType() { return incidentType;}
    public MutableLiveData<String> getErrorMsg() { return errorMsg;}
}
