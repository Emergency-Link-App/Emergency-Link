package com.example.emergencylink.presentation.viewModels;

import com.example.emergencylink.business.services.UserService;

/**
 * View model for the login page.
 * Interfaces with the login page and user services to sign users into their accounts
 * or create new accounts
 */
public class LoginViewModel {

    private String username;    // username field
    private String password;    // password field
    private final UserService userService;    // logic layer service to handle user info

    // constructor to init service
    public LoginViewModel(UserService userService){
        this.userService = userService;
    }

    // onClick handler for clicking the submit button
    public void onLoginClick(){}

    // oncClick handler for clicking the create account button
    public void onSignUpClick(){}

    // validate user input
    private void validateInput(){}

    //handle errors
    private void handleError(){}
}
