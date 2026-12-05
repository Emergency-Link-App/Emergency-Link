package com.example.emergencylink.presentation.view;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.FragmentActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.emergencylink.R;
import com.example.emergencylink.objects.Coordinate;
import com.example.emergencylink.objects.SessionToken;
import com.example.emergencylink.presentation.components.MapMarker;
import com.example.emergencylink.presentation.fragments.FirstResponderPrevFragment;
import com.example.emergencylink.presentation.components.SystemBarInsets;
import com.example.emergencylink.presentation.viewModels.MapViewModel;

import org.mapsforge.map.android.graphics.AndroidGraphicFactory;

/**
 * Shows a map with a pin for each incident whose id was passed in the launching Intent.
 * Build the Intent with {@link #newIntent(Context, int...)}.
 */
public class MapActivity extends FragmentActivity {
    public static final String EXTRA_INCIDENT_IDS = "INCIDENT_IDS";
    private MapViewInitializer map;

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        AndroidGraphicFactory.createInstance(getApplication());   // MUST be before setContentView
        setContentView(R.layout.activity_map);
        SystemBarInsets.applyTo(findViewById(R.id.mapRoot));

        // Keep the map (and its zoom controls) clear of the status and navigation bars
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.mapRoot), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars()
                    | WindowInsetsCompat.Type.displayCutout());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return WindowInsetsCompat.CONSUMED;
        });

        map = new MapViewInitializer(this, findViewById(R.id.mapView));

        int[] incidentIds = getIntent().getIntArrayExtra(EXTRA_INCIDENT_IDS);
        if (incidentIds == null) incidentIds = new int[0];


        //Setup view model
        MapViewModel viewModel = new ViewModelProvider(this,
                ViewModelProvider.Factory.from(MapViewModel.initializer)).get(MapViewModel.class);

        //setup observer for map markers
        viewModel.getMarkers().observe(this, markers -> {
            for (MapMarker m : markers) addMarker(m.getCoordinate(), m.getIncidentId());
        });
        viewModel.loadMarkers(incidentIds);

        //Tapping a marker opens that incident's details over the map; back returns to the map
        map.setOnMarkerTapListener(this::showIncident);
        getSupportFragmentManager().addOnBackStackChangedListener(this::syncIncidentContainer);
        syncIncidentContainer();   // restores visibility if the details were open before a rotation
    }

    /**
     * Opens the read-only details page for an incident on top of the map.
     * @param incidentId id of the tapped marker's incident
     */
    private void showIncident(int incidentId) {
        Bundle args = new Bundle();
        args.putInt(SessionToken.KEY, incidentId);
        FirstResponderPrevFragment details = new FirstResponderPrevFragment();
        details.setArguments(args);

        getSupportFragmentManager().beginTransaction()
                .replace(R.id.mapIncidentContainer, details)
                .addToBackStack(null)
                .commit();
    }

    /**
     * Shows the details container only while a details page is on the back stack.
     */
    private void syncIncidentContainer() {
        boolean open = getSupportFragmentManager().getBackStackEntryCount() > 0;
        findViewById(R.id.mapIncidentContainer).setVisibility(open ? View.VISIBLE : View.GONE);
    }

    /**
     * Places a pin for one incident. Null coordinates are ignored.
     * @param coordinate location of the incident
     * @param incidentId id of the incident, used as the marker key
     */
    public void addMarker(Coordinate coordinate, int incidentId) {
        if (coordinate != null) map.addMarker(coordinate, incidentId);
    }

    @Override protected void onDestroy() {
        if (map != null) map.destroy();
        super.onDestroy();
    }

    /**
     * Builds an Intent that opens the map showing the given incidents.
     * @param context the calling activity or fragment context
     * @param incidentIds ids of the incidents to place markers for
     * @return Intent ready to pass to startActivity
     */
    public static Intent newIntent(Context context, int... incidentIds) {
        Intent intent = new Intent(context, MapActivity.class);
        intent.putExtra(EXTRA_INCIDENT_IDS, incidentIds);
        return intent;
    }
}
