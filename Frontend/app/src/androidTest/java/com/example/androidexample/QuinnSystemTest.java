package com.example.androidexample;

import androidx.test.ext.junit.rules.ActivityScenarioRule;

import org.junit.Rule;
import org.junit.Test;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.closeSoftKeyboard;
import static androidx.test.espresso.action.ViewActions.typeText;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;


import android.os.SystemClock;

import com.cyboard.app.LoginActivity;
import com.cyboard.app.R;

public class QuinnSystemTest {
    //start with login
    @Rule
    public ActivityScenarioRule<LoginActivity> activityRule = new ActivityScenarioRule<>(LoginActivity.class);

    //method to stop tests from happening too fast
    public void pause(){
        SystemClock.sleep(1000);
    }

    //helper method to streamline login
    private void loginUser(){
        onView(withId(R.id.login_username_edt))
                .perform(typeText("quinn_log"),closeSoftKeyboard());

        onView(withId(R.id.login_password_edt))
                .perform(typeText("password"),closeSoftKeyboard());

        onView(withId(R.id.login_login_btn)).perform(click());
    }
@Test
    public void testLogin(){
        loginUser();
}

@Test
    public void sendDM(){
        loginUser();

        pause();

        onView(withId(R.id.profile_messages_btn)).perform(click());

        onView(withId(R.id.dm_user_edit)).perform(typeText("quinn_mahoney"),closeSoftKeyboard());

        onView(withId(R.id.dm_connect_btn)).perform(click());

        onView(withId(R.id.dm_msg_edit_text))
            .perform(typeText("its that me espresso"),closeSoftKeyboard());

        onView(withId(R.id.dm_send_btn)).perform(click());
}

@Test
    public void testMakePost(){
        loginUser();

        pause();

        onView(withId(R.id.profile_pp_btn)).perform(click());

        onView(withId(R.id.post_toggle_button)).perform(click());

        onView(withId(R.id.post_creation_content)).
                perform(typeText("i love espresso!"),closeSoftKeyboard());

        onView(withId(R.id.post_creation_submit)).perform(click());

        pause();

    }
@Test
    public void testAblumCreation(){
        loginUser();

        pause();

        onView(withId(R.id.Albums_btn)).perform(click());

        onView(withId(R.id.new_album_name_input)).
            perform(typeText("Espressos!"),closeSoftKeyboard());

        onView(withId(R.id.create_album_btn)).perform(click());
}

}
