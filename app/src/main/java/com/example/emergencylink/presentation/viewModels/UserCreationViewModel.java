package com.example.emergencylink.presentation.viewModels;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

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
    private final MutableLiveData<String> errorMsg = new MutableLiveData<>();

    //TODO implement this
    public void onSignUpClick(String username, String password, String fname, String lname, String userType, Runnable callBack){

        try{

            //TODO cant do anything until the user class is cleaned up
            //calling the user service class right now is not clean
            //kevin's refactor solves this

        } catch (Exception e) {
            this.errorMsg.setValue(e.getMessage());
        }
    }

    //getters for immutable data
    public LiveData<Boolean> getIsValidUsername(){return this.isValidUsername;}
    public LiveData<Boolean> getIsValidPassword(){return this.isValidPassword;}
    public LiveData<Boolean> getIsValidFName(){return this.isValidFName;}
    public LiveData<Boolean> getIsValidLname(){return this.isValidLname;}
    public LiveData<Boolean> getIsValidUserType(){return this.isValidUserType;}

}
