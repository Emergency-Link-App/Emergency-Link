package com.example.emergencylink.presentation;

import android.os.Bundle;
import android.app.Activity;

import com.example.emergencylink.R;
import com.example.emergencylink.presentation.view.IncidentViewInitializer;

//Android calls onCreate() automatically when it launches MainActivity
public class MainActivity extends Activity{
    //calls the parent Activity implementation so Android can initialize the Activity properly.
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        //tells Android to display the UI defined in activity_main_view.xml
        setContentView(R.layout.activity_main_view);

        new IncidentViewInitializer(this);
    }
}
