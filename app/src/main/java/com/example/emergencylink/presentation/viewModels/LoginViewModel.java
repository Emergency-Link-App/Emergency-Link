package com.example.emergencylink.presentation.viewModels;

import static androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY;

import android.util.Log;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.viewmodel.ViewModelInitializer;

import com.example.emergencylink.EmergencyLink;
import com.example.emergencylink.Exceptions.UserNotFoundException;
import com.example.emergencylink.business.services.LoginService;
import com.example.emergencylink.objects.SessionToken;


/**
 * View model for the login page.
 * Interfaces with the login page and login services to sign users into their accounts
 * or create new accounts
 */
public class LoginViewModel extends ViewModel {

    private final MutableLiveData<String> username = new MutableLiveData<>();    // username field
    private final MutableLiveData<String> password = new MutableLiveData<>();    // password field
    private final MutableLiveData<String> errorMsg = new MutableLiveData<>();    // error message field
    private final MutableLiveData<Boolean> isValidUsername = new MutableLiveData<>(true);    // error state for the username field
    private final MutableLiveData<Boolean> isValidPassword = new MutableLiveData<>(true);    // error state for the password field
    private final LoginService loginService;    // logic layer service to handle user login

    // constructor to init service
    public LoginViewModel(LoginService loginService){
        this.loginService = loginService;
    }


    /**
     * on click handler for the login button
     * signs a user in with the correct information
     * handles errors if error found
     */
    public void onLoginClick(){

        // retrieve username and password
        String username = this.username.getValue();
        String password = this.password.getValue();

        // validate user input and return a session token on success
        try{
            SessionToken token = this.loginService.authenticate(username,password);

            // handle a successful login attempt
            if (token != null) onLoginSuccess();

        //TODO add toast for user awareness
        }catch(IllegalArgumentException e){
            //set error message
            this.errorMsg.setValue(e.getMessage());

            //set error state for invalid field
            if(e.toString().toLowerCase().contains("username")) this.isValidUsername.setValue(false);
            else this.isValidPassword.setValue(false);

            //log errors to console
            Log.d("login-error", e.toString());

        } catch (UserNotFoundException e) {
            //TODO clean up code repetition (inheritance for exceptions)
            //set error message
            this.errorMsg.setValue(e.getMessage());

            //log errors to console
            Log.d("login-error", e.toString());
        }

    }

    //TODO
    //oncClick handler for clicking the create account button
    public void onSignUpClick(){}


    /**
     * Initializer - defines how android creates the view model
     */
    public static final ViewModelInitializer<LoginViewModel>
            initializer = new ViewModelInitializer<>(
            LoginViewModel.class,

            // Getting the Application instance from creation extras.
            creationExtras -> {
                EmergencyLink app =
                        (EmergencyLink) creationExtras.get(APPLICATION_KEY);

                if (app == null) {
                    throw new IllegalStateException(
                            "Application is not available");
                }

                return new LoginViewModel(
                        app.getLoginService());
            }
    );

    /**
     * immutable LiveData for the Activity/Fragment to observe
     * this holds data for the username field
     * @return username
     */
    public LiveData<String> getUserName() {
        return this.username;
    }

    /**
     * immutable LiveData for the Activity/Fragment to observe
     * this holds data for the password field
     * @return password
     */
    public LiveData<String> getPassword() {
        return this.password;
    }

    /**
     * immutable LiveData for the Activity/Fragment to observe
     * this holds data for the errorMsg state
     * @return password
     */
    public LiveData<String> getErrorMsg() {
        return this.errorMsg;
    }

    /**
     * immutable LiveData for the Activity/Fragment to observe
     * this holds data for the isValidUsername state
     * @return password
     */
    public LiveData<Boolean> getIsValidUserName() {
        return this.isValidUsername;
    }

    /**
     * immutable LiveData for the Activity/Fragment to observe
     * this holds data for the isValidPassword state
     * @return password
     */
    public LiveData<Boolean> getIsValidPassword() {
        return this.isValidPassword;
    }

    //TODO
    //handle sign in success
    private void onLoginSuccess(){}
}
