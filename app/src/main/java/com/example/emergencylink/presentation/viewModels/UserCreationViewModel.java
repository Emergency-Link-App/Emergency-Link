package com.example.emergencylink.presentation.viewModels;

import static androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.viewmodel.ViewModelInitializer;

import com.example.emergencylink.EmergencyLink;
import com.example.emergencylink.Exceptions.IdAlreadyExists;
import com.example.emergencylink.Exceptions.InvalidUserException;
import com.example.emergencylink.business.services.UserService;
import com.example.emergencylink.objects.IncidentType;
import com.example.emergencylink.objects.User;
import com.example.emergencylink.objects.UserType;
import com.example.emergencylink.presentation.styles.ErrorMessageStyles;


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
    private final MutableLiveData<Boolean> isValidIncidentType = new MutableLiveData<>(true);
    private final MutableLiveData<String> errorMsg = new MutableLiveData<>();

    /**
     * listener for the confirmation button click event
     * @param username username
     * @param password password
     * @param fname first name
     * @param lname last name
     * @param userType user type
     * @param callBack function to call on successful user creation
     */
    public void onSignUpClick(String username, String password, String fname, String lname, UserType userType, IncidentType incidentType, Runnable callBack){

        try{
            User user = User.FromUserCreation(username, password, fname, lname, userType, incidentType);

            //add new user to repo
            userService.add(user);

            //if successful perform callback
            callBack.run();

        } catch (InvalidUserException | IllegalArgumentException| IdAlreadyExists e) {
            this.errorMsg.setValue(e.getMessage());

            //trigger observer, update fields based on error state
            ErrorMessageStyles.StyleErrorMessageBool(e.toString(),"username", this.isValidUsername);
            ErrorMessageStyles.StyleErrorMessageBool(e.toString(),"password", this.isValidPassword);
            ErrorMessageStyles.StyleErrorMessageBool(e.toString(),"first", this.isValidFName);
            ErrorMessageStyles.StyleErrorMessageBool(e.toString(),"last", this.isValidLname);
            ErrorMessageStyles.StyleErrorMessageBool(e.toString(),"user type", this.isValidUserType);
            ErrorMessageStyles.StyleErrorMessageBool(e.toString(),"incident", this.isValidIncidentType);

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
    public MutableLiveData<Boolean> getIsValidIncidentType() { return isValidIncidentType;}
}
