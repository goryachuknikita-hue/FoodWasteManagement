package com.foodwastemanagement;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static org.junit.Assert.*;

import androidx.test.ext.junit.rules.ActivityScenarioRule;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.filters.LargeTest;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(AndroidJUnit4.class)
@LargeTest
public class MainActivityTest {

    @Rule
    public ActivityScenarioRule activityRule =
            new ActivityScenarioRule<>(SearchActivityProduct.class);
    @Before
    public void setUp() throws Exception {
        //before test execution

    }

    @Test
    public void listGoesOverTheFold() {
        onView(withId(R.id.recyclerSearch)).check(matches(isDisplayed()));
    }

    @After
    public void tearDown() throws Exception{
        //after test execution

    }
}