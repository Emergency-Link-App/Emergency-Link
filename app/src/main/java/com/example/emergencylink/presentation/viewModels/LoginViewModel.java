package com.example.emergencylink.presentation.viewModels;

import static androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY;

import android.app.Activity;
import android.content.Intent;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.viewmodel.ViewModelInitializer;

import com.example.emergencylink.EmergencyLink;
import com.example.emergencylink.Exceptions.InvalidCredentialException;
import com.example.emergencylink.Exceptions.InvalidLoginException;
import com.example.emergencylink.business.services.LoginService;
import com.example.emergencylink.objects.SessionToken;
import com.example.emergencylink.presentation.styles.ErrorMessageStyles;
import com.example.emergencylink.objects.UserType;

import java.util.function.Consumer;


/**
 * View model for the login page.
 * Interfaces with the login page and login services to sign users into their accounts
 * or create new accounts
 */
public class LoginViewModel extends ViewModel {

    private final MutableLiveData<String> errorMsg = new MutableLiveData<>();    // error message field
    private final MutableLiveData<Boolean> isValidUsername = new MutableLiveData<>(true);    // error state for the username field
    private final MutableLiveData<Boolean> isValidPassword = new MutableLiveData<>(true);    // error state for the password field
    private final LoginService loginService;    // logic layer service to handle user login
    private final Consumer<SessionToken> onTokenIssued;

    /**
     * constructor to init service
     *
     * onTokenIssued, consumer used to pass the session token after login is authenticated.
     */
    public LoginViewModel(LoginService loginService, Consumer<SessionToken> onTokenIssued){
        this.loginService = loginService;
        this.onTokenIssued = onTokenIssued;
    }


    /**
     * on click handler for the login button
     * signs a user in with the correct information
     * handles errors if error found
     * @param username input in the username field as at the click
     * @param password input in the password field as at the click
     * @param mainActivity intent to route t0 main activity for dispatchers
     * @param firstResponderActivity intent to route to first responder activity
     * @param curActivity the current activity
     */
    public void onLoginClick(String username, String password, Intent mainActivity, Intent firstResponderActivity, Activity curActivity){

        // validate user input and return a session token on success
        try{
            SessionToken token = this.loginService.authenticate(username,password);

            // handle a successful login attempt
            if (token != null) {

                //Issue session token to application for use elsewhere.
                onTokenIssued.accept(token);

                //route to next page depending on user type
                if(token.getUserType() == UserType.FirstResponder) curActivity.startActivity(firstResponderActivity);
                else curActivity.startActivity(mainActivity);
            }

        }catch(InvalidLoginException e){
            //set error message
            setErrorMsg(e.getMessage());

            //set error state for invalid field
            ErrorMessageStyles.StyleErrorMessageBool(e.toString(), "username", this.isValidUsername);
            ErrorMessageStyles.StyleErrorMessageBool(e.toString(), "password", this.isValidPassword);

        } catch (InvalidCredentialException e) {
            //set error message
            setErrorMsg(e.getMessage());
        }
    }

    /**
     * Initializer - defines how android creates the view model
     */
    public static final ViewModelInitializer<LoginViewModel>
            initializer = new ViewModelInitializer<>(
            LoginViewModel.class,

            // Getting the Application instance from creation extras.
            creationExtras -> {
                EmergencyLink app = (EmergencyLink) creationExtras.get(APPLICATION_KEY);

                if (app == null) {
                    throw new IllegalStateException("Application is not available");
                }

                return new LoginViewModel(app.getLoginService(), app::setSessionToken);
            }
    );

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

    /**
     * set the error message that is displayed
     * @param error message
     */
    private void setErrorMsg(String error){ this.errorMsg.setValue(error); }
}
