package com.example.emergencylink.presentation.viewModels;

import static androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY;

import android.content.ContentUris;

import androidx.lifecycle.ViewModel;
import androidx.lifecycle.viewmodel.ViewModelInitializer;

import com.example.emergencylink.EmergencyLink;
import com.example.emergencylink.objects.SessionToken;

import java.util.function.Consumer;

/**
 * Controls interaction with the business layer not used yet.
 */
public class MapViewModel extends ViewModel {
    private Consumer<SessionToken> onTokenIssued;
    public MapViewModel(Consumer<SessionToken> onTokenIssued){
        this.onTokenIssued = onTokenIssued;
    }


    public static final ViewModelInitializer<MapViewModel>
            initializer = new ViewModelInitializer<>(
                    MapViewModel.class,
            creationExtras -> {
                EmergencyLink app = (EmergencyLink) creationExtras.get(APPLICATION_KEY);

                if (app == null) {
                    throw new IllegalStateException("Application is not available");
                }

                return new MapViewModel(app::setSessionToken);
            }
    );

}
