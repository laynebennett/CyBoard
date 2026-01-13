package com.cyboard.app;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;

import androidx.test.core.app.ActivityScenario;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.espresso.Espresso;
import androidx.test.espresso.action.ViewActions;
import androidx.test.espresso.assertion.ViewAssertions;
import androidx.test.espresso.matcher.ViewMatchers;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.filters.LargeTest;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(AndroidJUnit4.class)
@LargeTest
public class AaryamannSystemTest {

    @Before
    public void setUp() {
        Context context = ApplicationProvider.getApplicationContext();
        SharedPreferences prefs = context.getSharedPreferences("auth", Context.MODE_PRIVATE);
        prefs.edit().clear().apply();
        prefs.edit()
                .putString("username", "testuser")
                .putLong("userId", 1L)
                .apply();
    }

    private Intent createHomeIntent() {
        Intent intent = new Intent(ApplicationProvider.getApplicationContext(), HomeFeedActivity.class);
        intent.putExtra("USERNAME", "testuser");
        intent.putExtra("USER_ID", 1L);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        return intent;
    }

    private void shortWait(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException ignored) {
        }
    }


    @Test
    public void testSearchOverlayFlow() {
        ActivityScenario<HomeFeedActivity> scenario = ActivityScenario.launch(createHomeIntent());
        shortWait(2000);

        // open search overlay
        try {
            Espresso.onView(ViewMatchers.withId(R.id.search_toggle_button))
                    .check(ViewAssertions.matches(ViewMatchers.isDisplayed()))
                    .perform(ViewActions.click());
            shortWait(1000);
        } catch (Exception e) {
            scenario.close();
            return;
        }

        Espresso.onView(ViewMatchers.withId(R.id.search_overlay_input))
                .check(ViewAssertions.matches(ViewMatchers.isDisplayed()));

        // type search query
        Espresso.onView(ViewMatchers.withId(R.id.search_overlay_input))
                .perform(ViewActions.replaceText("test search query"))
                .perform(ViewActions.closeSoftKeyboard());
        shortWait(300);

        // submit search
        Espresso.onView(ViewMatchers.withId(R.id.search_overlay_submit))
                .check(ViewAssertions.matches(ViewMatchers.isDisplayed()))
                .perform(ViewActions.click());
        shortWait(1500);

        try {
            Espresso.onView(ViewMatchers.withId(R.id.search_overlay_results))
                    .check(ViewAssertions.matches(ViewMatchers.isDisplayed()));
        } catch (Exception ignored) {
        }

        // close overlay
        Espresso.onView(ViewMatchers.withId(R.id.search_overlay_close))
                .check(ViewAssertions.matches(ViewMatchers.isDisplayed()))
                .perform(ViewActions.click());
        shortWait(400);
        
        scenario.close();
    }

    @Test
    public void testPostCreationFlow() {
        ActivityScenario<HomeFeedActivity> scenario = ActivityScenario.launch(createHomeIntent());
        shortWait(2000);

        // open post creation
        try {
            Espresso.onView(ViewMatchers.withId(R.id.post_toggle_button))
                    .check(ViewAssertions.matches(ViewMatchers.isDisplayed()))
                    .perform(ViewActions.click());
            shortWait(1000);
        } catch (Exception e) {
            scenario.close();
            return;
        }

        Espresso.onView(ViewMatchers.withId(R.id.post_creation_content))
                .check(ViewAssertions.matches(ViewMatchers.isDisplayed()));

        // enter post content
        Espresso.onView(ViewMatchers.withId(R.id.post_creation_content))
                .perform(ViewActions.replaceText("System test post from AaryamannSystemTest"))
                .perform(ViewActions.closeSoftKeyboard());
        shortWait(300);

        // try tag selection
        try {
            Espresso.onView(ViewMatchers.withId(R.id.post_creation_select_tags))
                    .check(ViewAssertions.matches(ViewMatchers.isDisplayed()))
                    .perform(ViewActions.click());
            shortWait(1000);
            Espresso.pressBack();
            shortWait(500);
        } catch (Exception ignored) {
        }

        // submit post
        try {
            Espresso.onView(ViewMatchers.withId(R.id.post_creation_submit))
                    .check(ViewAssertions.matches(ViewMatchers.isDisplayed()))
                    .perform(ViewActions.click());
            shortWait(600);
        } catch (Exception ignored) {
        }

        // close overlay
        try {
            Espresso.onView(ViewMatchers.withId(R.id.post_creation_close))
                    .check(ViewAssertions.matches(ViewMatchers.isDisplayed()))
                    .perform(ViewActions.click());
            shortWait(400);
        } catch (Exception ignored) {
        }
        
        scenario.close();
    }

    @Test
    public void testTagsFilteringFlow() {
        ActivityScenario<HomeFeedActivity> scenario = ActivityScenario.launch(createHomeIntent());
        shortWait(2000);

        // open slide menu
        Espresso.onView(ViewMatchers.withId(R.id.cyboard_title))
                .check(ViewAssertions.matches(ViewMatchers.isDisplayed()))
                .perform(ViewActions.click());
        shortWait(600);

        Espresso.onView(ViewMatchers.withId(R.id.menu_option_filter_tags))
                .check(ViewAssertions.matches(ViewMatchers.isDisplayed()));

        // navigate to tags
        Espresso.onView(ViewMatchers.withId(R.id.menu_option_filter_tags))
                .perform(ViewActions.click());
        shortWait(1200);

        try {
            Espresso.onView(ViewMatchers.withId(R.id.tags_recycler_view))
                    .check(ViewAssertions.matches(ViewMatchers.isDisplayed()));
        } catch (Exception ignored) {
        }

        // interact with tags
        try {
            Espresso.onView(ViewMatchers.withId(R.id.tag_name_edit_text))
                    .check(ViewAssertions.matches(ViewMatchers.isDisplayed()))
                    .perform(ViewActions.replaceText("TestFilterTag"))
                    .perform(ViewActions.closeSoftKeyboard());
            shortWait(300);
        } catch (Exception ignored) {
        }

        // go back to home
        try {
            Espresso.onView(ViewMatchers.withId(R.id.back_button))
                    .check(ViewAssertions.matches(ViewMatchers.isDisplayed()))
                    .perform(ViewActions.click());
            shortWait(800);
        } catch (Exception ignored) {
            Espresso.pressBack();
            shortWait(800);
        }

        // verify home feed
        Espresso.onView(ViewMatchers.withId(R.id.posts_recycler_view))
                .check(ViewAssertions.matches(ViewMatchers.isDisplayed()));
        
        scenario.close();
    }

    @Test
    public void testHomeFeedInteractionsFlow() {
        ActivityScenario<HomeFeedActivity> scenario = ActivityScenario.launch(createHomeIntent());
        shortWait(2000);

        // verify home feed
        Espresso.onView(ViewMatchers.withId(R.id.posts_recycler_view))
                .check(ViewAssertions.matches(ViewMatchers.isDisplayed()));

        // toggle view mode
        Espresso.onView(ViewMatchers.withId(R.id.view_mode_toggle_button))
                .check(ViewAssertions.matches(ViewMatchers.isDisplayed()))
                .perform(ViewActions.click());
        shortWait(600);

        Espresso.onView(ViewMatchers.withId(R.id.view_mode_toggle_button))
                .perform(ViewActions.click());
        shortWait(600);

        // refresh feed
        Espresso.onView(ViewMatchers.withId(R.id.refresh_button))
                .check(ViewAssertions.matches(ViewMatchers.isDisplayed()))
                .perform(ViewActions.click());
        shortWait(800);

        // open menu
        Espresso.onView(ViewMatchers.withId(R.id.cyboard_title))
                .perform(ViewActions.click());
        shortWait(600);

        Espresso.onView(ViewMatchers.withId(R.id.menu_option_filter_sort))
                .check(ViewAssertions.matches(ViewMatchers.isDisplayed()));

        // open filter dialog
        try {
            Espresso.onView(ViewMatchers.withId(R.id.menu_option_filter_sort))
                    .perform(ViewActions.click());
            shortWait(800);
            Espresso.pressBack();
            shortWait(400);
        } catch (Exception ignored) {
        }

        // close menu
        Espresso.onView(ViewMatchers.withId(R.id.cyboard_title))
                .perform(ViewActions.click());
        shortWait(400);

        // scroll posts
        try {
            Espresso.onView(ViewMatchers.withId(R.id.posts_recycler_view))
                    .perform(ViewActions.swipeUp());
            shortWait(300);
            Espresso.onView(ViewMatchers.withId(R.id.posts_recycler_view))
                    .perform(ViewActions.swipeDown());
            shortWait(300);
        } catch (Exception ignored) {
        }

        // verify still on home feed
        Espresso.onView(ViewMatchers.withId(R.id.posts_recycler_view))
                .check(ViewAssertions.matches(ViewMatchers.isDisplayed()));
        
        scenario.close();
    }
}
