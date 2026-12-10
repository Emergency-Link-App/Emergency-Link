package com.example.emergencylink.presentation.viewModels;

import static androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY;

import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.viewmodel.ViewModelInitializer;

import com.example.emergencylink.EmergencyLink;
import com.example.emergencylink.Exceptions.UserAlreadyExistsException;
import com.example.emergencylink.Exceptions.UserDoesNotExistException;
import com.example.emergencylink.Exceptions.ValidationException;
import com.example.emergencylink.business.services.LoginService;
import com.example.emergencylink.business.services.UserService;
import com.example.emergencylink.business.util.Strings;
import com.example.emergencylink.objects.CallStatus;
import com.example.emergencylink.objects.IncidentType;
import com.example.emergencylink.objects.SessionToken;
import com.example.emergencylink.objects.User;
import com.example.emergencylink.objects.UserType;
import com.example.emergencylink.presentation.styles.ErrorMessageStyles;

import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * view model for the user preview and user edit fragment (user activity)
 */
public class UserViewModel extends ViewModel {

    private final MutableLiveData<Boolean> username = new MutableLiveData<>(null);
    private final MutableLiveData<Boolean> password = new MutableLiveData<>(null);
    private final MutableLiveData<Boolean> fName = new MutableLiveData<>(null);
    private final MutableLiveData<Boolean> lName = new MutableLiveData<>(null);
    private final MutableLiveData<Boolean> userType = new MutableLiveData<>(null);
    private final MutableLiveData<Boolean> callStatus = new MutableLiveData<>(null);
    private final MutableLiveData<Boolean> incidentType = new MutableLiveData<>(null);
    private final MutableLiveData<String> errorMsg = new MutableLiveData<>(null);
    private final MutableLiveData<User> user = new MutableLiveData<>(null);
    private final UserService userService;
    private final Supplier<SessionToken> tokenSupplier;
    private final Consumer<SessionToken> tokenConsumer;
    private final LoginService loginService;

    public UserViewModel(UserService userService, Supplier<SessionToken> tokenSupplier,
                         Consumer<SessionToken> tokenConsumer, LoginService loginService){
        this.userService = userService;
        this.tokenSupplier = tokenSupplier;
        this.tokenConsumer = tokenConsumer;
        this.loginService = loginService;
    }


    /**
     * Fetches the logged-in user and publishes it so the pages can show or hide their prompt.
     * @return the logged-in user, or null if there is none
     */
    public User fetchUser(){
        User found = null;

        try{
            //fetch user data
            found = userService.getById(tokenSupplier.get().getUserId());

            //reset error message
            errorMsg.setValue(null);

        }catch (IllegalArgumentException e) {

            //set the error message
            errorMsg.setValue(e.getMessage());
        }
        user.setValue(found);

        return found;
    }

    /**
     * handles the submitting of a user edit form
     * @param username of user
     * @param password of user
     * @param fName of user
     * @param lName of user
     * @param userType of user
     * @param callStatus of user
     * @param respType of user
     * @param isEditMode true to update the logged-in user, false to register a new one
     * @param callback of user
     */
    public void onUpdate(String username
            , String password
            , String fName
            , String lName
            , UserType userType
            , CallStatus callStatus
            , IncidentType respType
            , boolean isEditMode
            , Runnable callback){

        //set call status depending on edit mode
        CallStatus defCallStatus = CallStatus.Available;
        if(isEditMode) defCallStatus = callStatus;

        try{

            User user;
            if(isEditMode){
                user = User.FromRecord(tokenSupplier.get().getUserId(), fName, lName, username, password, userType, defCallStatus, respType);

                //update user
                userService.updateUser(user);

                //update password
                if(!Strings.isBlank(password)) userService.updatePassword(username, password);
            }else{
                user = User.FromUserCreation(username, password, fName, lName, userType, respType);

                //add to persistence
                userService.add(user);
                //Get SessionToken
                SessionToken token = loginService.authenticate(username,password);

                tokenConsumer.accept(token);

            }


            //run call back
            callback.run();
        }catch (ValidationException | UserDoesNotExistException | UserAlreadyExistsException e){
            //set the error message
            this.errorMsg.setValue(e.getMessage());

            //trigger observers
            ErrorMessageStyles.StyleErrorMessage(e.toString(),"username", this.username);
            ErrorMessageStyles.StyleErrorMessage(e.toString(),"password", this.password);
            ErrorMessageStyles.StyleErrorMessage(e.toString(),"first", this.fName);
            ErrorMessageStyles.StyleErrorMessage(e.toString(),"last", this.lName);
            ErrorMessageStyles.StyleErrorMessage(e.toString(),"user type", this.userType);
            if(isEditMode) ErrorMessageStyles.StyleErrorMessage(e.toString(),"call", this.callStatus);
            ErrorMessageStyles.StyleErrorMessage(e.toString(),"incident", this.incidentType);

        } catch (IllegalStateException | IllegalArgumentException e) {
            // e.g. the user could not be saved, or no credential exists to change the password of
            this.errorMsg.setValue(e.getMessage());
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

                return new UserViewModel(app.getUserService(),
                        app::getSessionToken,
                        app::setSessionToken,
                        app.getLoginService()
                        );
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
    public MutableLiveData<User> getUser() { return user;}
}
