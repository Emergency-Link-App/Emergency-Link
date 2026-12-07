package com.example.emergencylink.ui;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.assertion.ViewAssertions.doesNotExist;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.hasDescendant;
import static androidx.test.espresso.matcher.ViewMatchers.isDescendantOfA;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withSpinnerText;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static org.hamcrest.Matchers.allOf;
import static org.hamcrest.Matchers.containsString;

import androidx.test.core.app.ApplicationProvider;
import androidx.test.espresso.contrib.RecyclerViewActions;
import androidx.test.ext.junit.rules.ActivityScenarioRule;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.example.emergencylink.EmergencyLink;
import com.example.emergencylink.R;
import com.example.emergencylink.business.services.DispatchService;
import com.example.emergencylink.business.services.IncidentService;
import com.example.emergencylink.objects.Incident;
import com.example.emergencylink.objects.IncidentPriority;
import com.example.emergencylink.objects.IncidentStatus;
import com.example.emergencylink.objects.IncidentType;
import com.example.emergencylink.objects.SessionToken;
import com.example.emergencylink.objects.Unit;
import com.example.emergencylink.objects.User;
import com.example.emergencylink.objects.UserType;
import com.example.emergencylink.presentation.view.MainActivity;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.List;

/**
 * Story: As a Dispatcher I want incidents to be automatically queued and assigned to available
 * first responders based on their current availability, with an estimated time to completion.
 * <p>
 * Acceptance Criteria:
 *    - Incidents waiting for a unit are listed in the queue with an estimated wait.
 *    - Resolving an incident frees its unit, which is automatically assigned to the most urgent
 *      queued incident of the same type.
 *    - The assigned incident leaves the queue and shows its unit in the incident list.
 */
@RunWith(AndroidJUnit4.class)
public class IncidentQueueUiTest {

    // Seeded by IncidentDataSeeder: Critical, Fire, no unit, so it waits in the queue.
    private static final String QUEUED_TITLE = "Fire at Home";
    // Seeded by IncidentDataSeeder: a different type, so it must stay queued.
    private static final String OTHER_QUEUED_TITLE = "Heart Attack";
    // Seeded by UnitDataSeeder: the only Fire unit, with an available first responder.
    private static final String FIRE_UNIT_NAME = "Fire Unit 1";
    // Created by this test on Fire Unit 1; the unique title keeps it apart from seeded data.
    private static final String TEST_TITLE = "Queue UI Test Incident";

    @Rule
    public ActivityScenarioRule<MainActivity> rule = new ActivityScenarioRule<>(MainActivity.class);

    /**
     * Signs in a dispatcher (saving needs a session token) and creates a test incident that holds
     * Fire Unit 1, so resolving it later frees that unit.
     */
    @Before
    public void setUp() {
        EmergencyLink app = ApplicationProvider.getApplicationContext();

        List<User> dispatchers = app.getUserService().findUsers(UserType.Dispatcher, null, null);
        User u = dispatchers.get(0);
        app.setSessionToken(new SessionToken(u.getId(), u.getUserName(),
                u.getFirstName(), u.getLastName(), u.getUserType()));

        Unit fireUnit = null;
        for (Unit unit : app.getUnitService().getAll()) {
            if (FIRE_UNIT_NAME.equals(unit.getUnitName())) fireUnit = unit;
        }
        if (fireUnit == null) throw new AssertionError("Seeded unit not found: " + FIRE_UNIT_NAME);

        Incident incident = new Incident(TEST_TITLE, "Created by the queue UI test", "151 GREENWAY CRES E Unit 58",
                IncidentStatus.NEW, IncidentType.FIRE, IncidentPriority.HIGH);
        incident.addAssignedUnit(fireUnit.getId());
        app.getDispatchService().createIncident(incident, app.getSessionToken());
    }

    @Test
    public void testResolvingIncidentAssignsFreedUnitToQueuedIncident() {

        // Stage 1: the queue lists "Fire at Home" as waiting, with an estimated wait.
        onView(withId(R.id.btnDashboardIncidents)).perform(click());
        onView(withId(R.id.btnViewQueue)).perform(click());
        onView(withId(R.id.recyclerViewQueue))
                .perform(RecyclerViewActions.scrollTo(allOf(
                        hasDescendant(withText(QUEUED_TITLE)),
                        hasDescendant(withText(containsString("Estimated wait:")))
                )));
        onView(withId(R.id.btnQueueBack)).perform(click());

        // Stage 2: open the test incident (it holds Fire Unit 1) from the incident list.
        onView(withId(R.id.recyclerViewIncidents))
                .perform(RecyclerViewActions.actionOnItem(
                        hasDescendant(withText(TEST_TITLE)),
                        click()
                ));
        onView(withId(R.id.btnDeleteIncident)).check(matches(isDisplayed()));
        onView(withId(R.id.editTextIncidentTitle)).check(matches(withText(TEST_TITLE)));

        // Stage 3: mark it Resolved and save. This frees Fire Unit 1.
        onView(withId(R.id.spinnerIncidentStatus)).perform(click());
        onView(withText(IncidentStatus.RESOLVED.getDisplayValue())).perform(click());
        onView(withId(R.id.spinnerIncidentStatus))
                .check(matches(withSpinnerText(IncidentStatus.RESOLVED.getDisplayValue())));
        onView(withId(R.id.btnSubmitIncident)).perform(click());

        // Stage 4: back on the list, open the queue. "Fire at Home" took the freed unit,
        // so it is gone from the queue, while the other-type incident is still waiting.
        onView(withId(R.id.btnViewQueue)).perform(click());
        onView(withId(R.id.recyclerViewQueue))
                .perform(RecyclerViewActions.scrollTo(hasDescendant(withText(OTHER_QUEUED_TITLE))));
        onView(allOf(withText(QUEUED_TITLE), isDescendantOfA(withId(R.id.recyclerViewQueue))))
                .check(doesNotExist());
        onView(withId(R.id.btnQueueBack)).perform(click());

        // Stage 5: the incident list now shows "Fire at Home" assigned to Fire Unit 1.
        onView(withId(R.id.recyclerViewIncidents))
                .perform(RecyclerViewActions.scrollTo(allOf(
                        hasDescendant(withText(QUEUED_TITLE)),
                        hasDescendant(withText(containsString(FIRE_UNIT_NAME)))
                )));
    }

    /**
     * Puts the database back for later runs: takes the unit off "Fire at Home" so it is queued
     * again, then deletes the test incident. A resolved incident cannot be deleted, so it is
     * re-opened first.
     */
    @After
    public void cleanUp() {
        EmergencyLink app = ApplicationProvider.getApplicationContext();
        IncidentService incidentService = app.getIncidentService();
        DispatchService dispatchService = app.getDispatchService();
        SessionToken token = app.getSessionToken();

        // Release the unit first, so re-opening the test incident below can take it again.
        for (Incident incident : incidentService.getAll()) {
            if (QUEUED_TITLE.equals(incident.getTitle()) && !incident.getAssignedUnits().isEmpty()) {
                incident.replaceAssignedUnits(null);
                dispatchService.updateIncident(incident, token);
            }
        }

        for (Incident incident : incidentService.getAll()) {
            if (TEST_TITLE.equals(incident.getTitle())) {
                if (incident.getStatus() == IncidentStatus.RESOLVED) {
                    incident.setStatus(IncidentStatus.NEW);
                    dispatchService.updateIncident(incident, token);
                }
                dispatchService.deleteIncident(incident.getId(), token);
            }
        }
    }
}