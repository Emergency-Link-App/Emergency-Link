package com.example.emergencylink;

import com.example.emergencylink.persistence.real.DbContract;

/**
 * Application used by instrumented tests. Opens an in-memory database (seeded by the
 * normal seeders in {@link EmergencyLink#onCreate()}) instead of the on-device one.
 */
public class TestEmergencyLink extends EmergencyLink {
    @Override
    protected String getDatabaseName() {
        return DbContract.TEST_DB_NAME; // null -> in-memory database
    }
}
