package com.example.emergencylink.presentation.view;

import android.os.Bundle;

import androidx.activity.ComponentActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.emergencylink.EmergencyLink;
import com.example.emergencylink.R;
import com.example.emergencylink.business.services.AddressService;
import com.example.emergencylink.objects.Coordinate;
import com.example.emergencylink.objects.Incident;
import com.example.emergencylink.objects.IncidentStatus;

import org.mapsforge.map.android.graphics.AndroidGraphicFactory;

public class MapActivity extends ComponentActivity {
    private MapViewInitializer map;

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        AndroidGraphicFactory.createInstance(getApplication());   // MUST be before setContentView
        setContentView(R.layout.activity_map);

        // Keep the map (and its zoom controls) clear of the status and navigation bars
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.mapRoot), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars()
                    | WindowInsetsCompat.Type.displayCutout());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return WindowInsetsCompat.CONSUMED;
        });

        map = new MapViewInitializer(this, findViewById(R.id.mapView));

        //ToDo: Change this so it checks user type and swtich between dispatch logic and first Responder logic.
        showIncidentMarkers();
    }

    /**
     * Drops a pin for every open (not resolved) incident whose location matches a known address.
     * Incidents with unknown locations are skipped.
     */
    private void showIncidentMarkers() {
        EmergencyLink app = (EmergencyLink) getApplication();
        AddressService addresses = app.getAddressService();
        for (Incident incident : app.getIncidentService().find(null, null, null, null)) {
            if (incident.getStatus() == IncidentStatus.RESOLVED) continue; //skipping resolved incidents
            Coordinate c = addresses.findByAddress(incident.getLocation());
            if (c != null) map.addMarker(c, incident.getId());
        }
    }

    @Override protected void onDestroy() { map.destroy(); super.onDestroy(); }
}
