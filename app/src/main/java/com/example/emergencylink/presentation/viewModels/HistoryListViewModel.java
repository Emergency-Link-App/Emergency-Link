package com.example.emergencylink.presentation.viewModels;

import static androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.viewmodel.ViewModelInitializer;

import com.example.emergencylink.EmergencyLink;
import com.example.emergencylink.business.services.HistoryService;
import com.example.emergencylink.business.services.UserService;
import com.example.emergencylink.objects.HistoryItem;
import com.example.emergencylink.objects.User;

import java.util.ArrayList;
import java.util.List;

// ViewModel that combines history items with the user info for display.
public class HistoryListViewModel extends ViewModel {
    private final HistoryService historyService;
    private final UserService userService;
    private final MutableLiveData<List<HistoryListItem>> history = new MutableLiveData<>(new ArrayList<>());
    private final MutableLiveData<String> error = new MutableLiveData<>(null);

    public HistoryListViewModel(HistoryService historyService, UserService userService){
        this.historyService = historyService;
        this.userService = userService;
    }

    public LiveData<List<HistoryListItem>> getHistory(){
        return history;
    }

    public LiveData<String> getError(){
        return error;
    }

    // Loads all history items for an incident and looks up the user for each one.
    public void loadHistory(int incidentId){
        List<HistoryItem> items;
        try {
            items = historyService.getAllByID(incidentId);
        } catch (IllegalArgumentException e) {
            error.setValue(e.getMessage());
            history.setValue(new ArrayList<>());
            return;
        }

        List<HistoryListItem> listItems = new ArrayList<>();
        for (HistoryItem item : items) {
            listItems.add(new HistoryListItem(item, getUserName(item.getUserId())));
        }

        error.setValue(null);
        history.setValue(listItems);
    }

    private String getUserName(int userId){
        try {
            User user = userService.getById(userId);
            return user != null ? user.getFullName() : "Unknown user";
        } catch (IllegalArgumentException e) {
            return "Unknown user";
        }
    }

    public static final ViewModelInitializer<HistoryListViewModel>
            initializer = new ViewModelInitializer<>(
            HistoryListViewModel.class,

            // Getting the Application instance from creation extras.
            creationExtras -> {
                EmergencyLink app =
                        (EmergencyLink) creationExtras.get(APPLICATION_KEY);

                if (app == null) {
                    throw new IllegalStateException(
                            "Application is not available");
                }

                return new HistoryListViewModel(
                         app.getHistoryService(), app.getUserService());
            }
    );
}
