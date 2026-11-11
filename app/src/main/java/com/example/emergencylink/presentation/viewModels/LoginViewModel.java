package com.example.emergencylink.presentation.viewModels;

import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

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

        // authenticate the user details
        SessionToken token = this.loginService.authenticate(username,password);
        boolean validToken = token != null;

        if(validToken){
            onLoginSuccess();
        }else{
            onLoginError();
        }
    }

    //TODO
    //oncClick handler for clicking the create account button
    public void onSignUpClick(){}

    //TODO
    //handle sign in errors
    private void onLoginError(){}

    //TODO
    //handle sign in success
    private void onLoginSuccess(){}
}
