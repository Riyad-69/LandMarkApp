package com.cse489.landmarkapp

import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.isDisplayed
import androidx.test.espresso.matcher.ViewMatchers.withId
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.core.app.ActivityScenario
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class LandmarkNavigationTest {

    @Test
    fun newEntryTabShowsLandmarkForm() {
        ActivityScenario.launch(MainActivity::class.java).use {
            onView(withId(R.id.bottom_nav)).check(matches(isDisplayed()))
            onView(withId(R.id.nav_new_entry)).perform(click())
            onView(withId(R.id.editTitle)).check(matches(isDisplayed()))
            onView(withId(R.id.btnPickImage)).check(matches(isDisplayed()))
        }
    }
}
