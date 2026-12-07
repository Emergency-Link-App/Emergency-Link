package com.example.emergencylink.ui;

import static androidx.test.espresso.Espresso.closeSoftKeyboard;
import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.replaceText;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.hasDescendant;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;

import androidx.test.core.app.ApplicationProvider;
import androidx.test.espresso.contrib.RecyclerViewActions;
import androidx.test.ext.junit.rules.ActivityScenarioRule;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.example.emergencylink.EmergencyLink;
import com.example.emergencylink.R;
import com.example.emergencylink.business.services.UnitService;
import com.example.emergencylink.objects.Unit;
import com.example.emergencylink.presentation.view.MainActivity;

import org.junit.After;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

/**
 * Story: As a Manager I want to be able to edit existing Units so that I can keep them up-to-date.
 *
 * Acceptance Criteria:
 *    - From the main menu users can open the Units list.
 *    - Selecting a unit in the list opens it in the edit form, pre-filled with its details.
 *    - Saving changes returns to the list, which shows the updated unit.
 */
@RunWith(AndroidJUnit4.class)
public class UnitManagementUiTest {

    // Seeded by UnitDataSeeder into the real SQLite database.
    private static final String ORIGINAL_NAME = "Fire Unit 1";
    private static final String EDITED_NAME = "Fire Unit 1 Edited";

    @Rule
    public ActivityScenarioRule<MainActivity> rule = new ActivityScenarioRule<>(MainActivity.class);

    @Test
    public void testCanEditUnit() {

        // Start from main menu and go to unit management.
        onView(withId(R.id.btnDashboardUnits)).perform(click());
        onView(withId(R.id.btnCreateUnit)).check(matches(isDisplayed()));

        // Open the seeded unit.
        onView(withId(R.id.recyclerViewUnits))
                .perform(RecyclerViewActions.actionOnItem(
                        hasDescendant(withText(ORIGINAL_NAME)),
                        click()
                ));

        // The form opens in edit mode, pre-filled with the unit.
        onView(withId(R.id.btnDeleteUnit)).check(matches(isDisplayed()));
        onView(withId(R.id.editTextUnitName)).check(matches(withText(ORIGINAL_NAME)));
        onView(withId(R.id.btnSubmitUnit)).check(matches(withText("Save Changes")));

        // Rename and save.
        onView(withId(R.id.editTextUnitName)).perform(replaceText(EDITED_NAME));
        closeSoftKeyboard();
        onView(withId(R.id.btnSubmitUnit)).perform(click());

        // Back on the list, the unit shows its new name.
        onView(withId(R.id.recyclerViewUnits))
                .perform(RecyclerViewActions.scrollTo(hasDescendant(withText(EDITED_NAME))));
        onView(withText(EDITED_NAME)).check(matches(isDisplayed()));
    }

    /** Restores the seeded unit's name so the persistent database is unchanged for later runs. */
    @After
    public void restoreUnitName() {
        EmergencyLink app = ApplicationProvider.getApplicationContext();
        UnitService unitService = app.getUnitService();

        for (Unit unit : unitService.getAll()) {
            if (EDITED_NAME.equals(unit.getUnitName())) {
                unit.setUnitName(ORIGINAL_NAME);
                unitService.update(unit);
            }
        }
    }
}
