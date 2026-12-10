package com.example.emergencylink.presentation.viewModels;

import static androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.viewmodel.ViewModelInitializer;

import com.example.emergencylink.EmergencyLink;
import com.example.emergencylink.Exceptions.InvalidIdException;
import com.example.emergencylink.business.services.AddressService;
import com.example.emergencylink.business.services.IncidentService;
import com.example.emergencylink.objects.Coordinate;
import com.example.emergencylink.objects.Incident;
import com.example.emergencylink.presentation.components.MapMarker;

import java.util.ArrayList;
import java.util.List;

/**
 * Turns a list of incident ids into map markers.
 * Incidents that don't exist or whose location isn't a known address are skipped.
 */
public class MapViewModel extends ViewModel {
    private final IncidentService incidentService;
    private final AddressService addressService;
    private final MutableLiveData<List<MapMarker>> markers = new MutableLiveData<>(new ArrayList<>());

    public MapViewModel(IncidentService incidentService, AddressService addressService) {
        this.incidentService = incidentService;
        this.addressService = addressService;
    }

    public static final ViewModelInitializer<MapViewModel>
            initializer = new ViewModelInitializer<>(
                    MapViewModel.class,
            creationExtras -> {
                EmergencyLink app = (EmergencyLink) creationExtras.get(APPLICATION_KEY);

                if (app == null) {
                    throw new IllegalStateException("Application is not available");
                }

                return new MapViewModel(app.getIncidentService(), app.getAddressService());
            }
    );

    /**
     * @return markers to draw on the map
     */
    public LiveData<List<MapMarker>> getMarkers() { return markers; }


    /**
     * Looks up each incident and publishes a marker for every one that can be placed on the map.
     * @param incidentIds ids of the incidents to show; null shows nothing
     */
    public void loadMarkers(int[] incidentIds) {
        List<MapMarker> result = new ArrayList<>();
        if (incidentIds != null) {
            for (int id : incidentIds) {
                try {
                    addIfLocatable(result, incidentService.getById(id));
                } catch (InvalidIdException e) {
                    // skip invalid ids
                }
            }
        }
        markers.setValue(result);
    }

    /**
     * Adds a marker for the incident if it exists and its location resolves to a coordinate.
     */
    private void addIfLocatable(List<MapMarker> out, Incident incident) {
        if (incident == null) return;
        Coordinate c = addressService.findByAddress(incident.getLocation());
        if (c != null) out.add(new MapMarker(incident.getId(), c));
    }
}
