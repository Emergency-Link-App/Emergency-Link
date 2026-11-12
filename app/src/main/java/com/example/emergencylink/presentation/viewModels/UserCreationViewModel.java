package com.example.emergencylink.presentation.viewModels;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

public class UserCreationViewModel extends ViewModel {

    //store error state
    private final MutableLiveData<Boolean> isValidUsername = new MutableLiveData<>(true);
    private final MutableLiveData<Boolean> isValidPassword = new MutableLiveData<>(true);
    private final MutableLiveData<Boolean> isValidFName = new MutableLiveData<>(true);
    private final MutableLiveData<Boolean> isValidLname = new MutableLiveData<>(true);
    private final MutableLiveData<Boolean> isValidUserType = new MutableLiveData<>(true);

    //TODO implement this
    public void onSignUpClick(String username, String password, String fname, String lname, String usreType, Runnable callBack){
        //do something
    }

    //getters for immutable data
    public LiveData<Boolean> getIsValidUsername(){return this.isValidUsername;}
    public LiveData<Boolean> getIsValidPassword(){return this.isValidPassword;}
    public LiveData<Boolean> getIsValidFName(){return this.isValidFName;}
    public LiveData<Boolean> getIsValidLname(){return this.isValidLname;}
    public LiveData<Boolean> getIsValidUserType(){return this.isValidUserType;}

}
