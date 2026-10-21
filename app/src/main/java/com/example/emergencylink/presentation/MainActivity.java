package com.example.emergencylink.Presentation;

import android.os.Bundle;
import android.app.Activity;

import com.example.emergencylink.R;

//Android calls onCreate() automatically when it launches MainActivity
public class MainActivity extends Activity{
    //calls the parent Activity implementation so Android can initialize the Activity properly.
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        //tells Android to display the UI defined in activity_incident_view.xml
        setContentView(R.layout.activity_main_view);
    }
}
