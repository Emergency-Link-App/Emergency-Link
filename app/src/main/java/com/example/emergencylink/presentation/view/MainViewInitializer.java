
package com.example.emergencylink.presentation.view;

import android.app.Activity;
import android.widget.Button;

import com.example.emergencylink.R;

public class MainViewInitializer {

    // Dashboard buttons.
    private final Button incidentsButton;
    private final Button usersButton;
    private final Button unitsButton;
    private final Button historyButton;

    // Initialize dashboard views.
    public MainViewInitializer(Activity activity) {

        incidentsButton = activity.findViewById(R.id.btnDashboardIncidents);
        usersButton = activity.findViewById(R.id.btnDashboardUsers);
        unitsButton = activity.findViewById(R.id.btnDashboardUnits);
        historyButton = activity.findViewById(R.id.btnDashboardHistory);
    }

    // Return the Incidents button.
    public Button getIncidentsButton() {
        return incidentsButton;
    }

    // Return the Users button.
    public Button getUsersButton() {
        return usersButton;
    }

    // Return the Units button.
    public Button getUnitsButton() {
        return unitsButton;
    }

    // Return the History button.
    public Button getHistoryButton() {
        return historyButton;
    }
}
