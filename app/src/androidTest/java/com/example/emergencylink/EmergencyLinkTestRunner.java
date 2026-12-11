package com.example.emergencylink;

import android.app.Application;
import android.content.Context;

import androidx.test.runner.AndroidJUnitRunner;

/**
 * Instrumentation runner that launches {@link TestEmergencyLink} so instrumented tests
 * run against an in-memory database.
 */
public class EmergencyLinkTestRunner extends AndroidJUnitRunner {
    @Override
    public Application newApplication(ClassLoader cl, String className, Context context)
            throws ClassNotFoundException, IllegalAccessException, InstantiationException {
        return super.newApplication(cl, TestEmergencyLink.class.getName(), context);
    }
}
