package com.example.emergencylink.presentation.viewModels;

import static androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.viewmodel.ViewModelInitializer;

import com.example.emergencylink.EmergencyLink;
import com.example.emergencylink.business.services.UserService;
public class UserCreationViewModel extends ViewModel {

    public UserCreationViewModel(UserService userService){
        // service to handle user creation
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
     * @param userType user type
     * @param callBack function to call on successful user creation
     */
    public void onSignUpClick(String username, String password, String fname, String lname, String userType, Runnable callBack){

        try{

            //TODO cant do anything until the user class is cleaned up
            //calling the user service class right now is not clean
            //kevin's refactor solves this

        } catch (Exception e) {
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
