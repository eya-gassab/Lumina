package com.eyagassab.lumina;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.doubleClick;
import static androidx.test.espresso.action.ViewActions.swipeUp;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static org.hamcrest.Matchers.allOf;
import static org.hamcrest.Matchers.containsString;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import android.app.UiAutomation;
import android.content.Context;
import android.os.Build;
import android.os.SystemClock;

import androidx.recyclerview.widget.RecyclerView;
import androidx.test.core.app.ActivityScenario;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import androidx.viewpager2.widget.ViewPager2;

import com.eyagassab.lumina.data.Concept;
import com.eyagassab.lumina.data.LuminaDatabase;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.Arrays;

@RunWith(AndroidJUnit4.class)
public class BookmarksAndHapticsInstrumentedTest {

    @Before
    public void setUp() {
        Context context = ApplicationProvider.getApplicationContext();
        if (Build.VERSION.SDK_INT >= 37) {
            UiAutomation uiAutomation = InstrumentationRegistry.getInstrumentation().getUiAutomation();
            try {
                uiAutomation.grantRuntimePermission(
                        context.getPackageName(),
                        "android.permission.ACCESS_LOCAL_NETWORK"
                );
            } catch (RuntimeException ignored) {
                // Ignoré sur les builds/émulateurs où la permission est déjà gérée autrement
            }
        }

        LuminaDatabase db = LuminaDatabase.getInstance(context);
        db.conceptDao().replaceAll(Arrays.asList(
                new Concept(1, "Rasoir d'Ockham", "TLDR 1", "Practice 1", false),
                new Concept(2, "Loi de Parkinson", "TLDR 2", "Practice 2", false),
                new Concept(3, "Loi de Conway", "TLDR 3", "Practice 3", false)
        ));
    }

    @Test
    public void bookmarkDoubleTapAndBookmarksFragmentFlow_worksEndToEnd() {
        try (ActivityScenario<MainActivity> scenario = ActivityScenario.launch(MainActivity.class)) {
            SystemClock.sleep(500);

            // 1. Double-tap sur la carte visible -> ajoute aux favoris
            onView(allOf(withId(R.id.cardRoot), isDisplayed())).perform(doubleClick());
            SystemClock.sleep(300);
            onView(withId(R.id.tvBookmarksPill)).check(matches(withText(containsString("· 1"))));

            // 2. Ouverture du BookmarksFragment -> affiche 1 favori sauvegardé
            onView(withId(R.id.btnBookmarks)).perform(click());
            SystemClock.sleep(300);
            onView(withId(R.id.tvBookmarksTitle)).check(matches(isDisplayed()));
            onView(withId(R.id.rvBookmarks)).check((view, noViewFoundException) -> {
                if (noViewFoundException != null) {
                    throw noViewFoundException;
                }
                RecyclerView rv = (RecyclerView) view;
                assertEquals(1, rv.getAdapter().getItemCount());
            });

            // 3. Suppression du favori depuis BookmarksFragment -> affiche l'état vide
            onView(allOf(withId(R.id.btnRemoveBookmark), isDisplayed())).perform(click());
            SystemClock.sleep(300);
            onView(withId(R.id.emptyBookmarksView)).check(matches(isDisplayed()));

            // 4. Retour au fil et swipe vertical -> passe à la carte suivante sans blocage tactile
            onView(withId(R.id.btnBackFromBookmarks)).perform(click());
            SystemClock.sleep(300);
            onView(withId(R.id.viewPager)).perform(swipeUp());
            SystemClock.sleep(400);

            scenario.onActivity(activity -> {
                ViewPager2 viewPager = activity.findViewById(R.id.viewPager);
                assertTrue("Le swipe vertical doit faire avancer le ViewPager2", viewPager.getCurrentItem() >= 1);
            });
        }
    }
}
