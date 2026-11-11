package com.example.emergencylink.presentation.viewModels;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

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

        }catch(IllegalArgumentException e){
            //TODO finish this implementation
            this.errorMsg.setValue(e.getMessage());
        } catch (UserNotFoundException e) {
            //TODO finish this implementation
            this.errorMsg.setValue(e.getMessage());
            return;
        }

    }

    //TODO
    //oncClick handler for clicking the create account button
    public void onSignUpClick(){}

    //TODO
    //handle sign in errors
    private void onLoginError(){
    }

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

    //TODO
    //handle sign in success
    private void onLoginSuccess(){}
}
