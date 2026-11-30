package com.example.emergencylink.presentation.view;

import android.os.Bundle;

import androidx.activity.ComponentActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.emergencylink.R;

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
    }
    @Override protected void onDestroy() { map.destroy(); super.onDestroy(); }
}
