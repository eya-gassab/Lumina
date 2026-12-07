package com.eyagassab.lumina;

import static org.junit.Assert.assertEquals;

import android.os.Build;
import android.view.HapticFeedbackConstants;

import com.eyagassab.lumina.ui.haptics.HapticFeedbackHelper;

import org.junit.Test;

import java.util.concurrent.atomic.AtomicInteger;

public class HapticFeedbackHelperTest {

    @Test
    public void swipeCallback_ignoresInitialSelectionAndFiresOnlyOnPageChanges() {
        AtomicInteger feedbackCalls = new AtomicInteger(0);
        HapticFeedbackHelper.SwipeHapticPageCallback callback =
                new HapticFeedbackHelper.SwipeHapticPageCallback(feedbackCalls::incrementAndGet);

        // Initial binding at page 0 must not vibrate
        callback.onPageSelected(0);
        assertEquals(0, feedbackCalls.get());

        // Re-selecting the same page must not vibrate
        callback.onPageSelected(0);
        assertEquals(0, feedbackCalls.get());

        // Swiping forward and backward triggers haptic feedback once per transition
        callback.onPageSelected(1);
        callback.onPageSelected(2);
        callback.onPageSelected(1);
        assertEquals(3, feedbackCalls.get());
        assertEquals(1, callback.getLastSelectedPosition());
    }

    @Test
    public void hapticConstants_matchExpectedApiLevels() {
        assertEquals(HapticFeedbackConstants.CLOCK_TICK, HapticFeedbackHelper.getSwipeFeedbackConstant());
        assertEquals(
                HapticFeedbackConstants.CONFIRM,
                HapticFeedbackHelper.getDoubleTapFeedbackConstant(Build.VERSION_CODES.R)
        );
        assertEquals(
                HapticFeedbackConstants.CONTEXT_CLICK,
                HapticFeedbackHelper.getDoubleTapFeedbackConstant(Build.VERSION_CODES.Q)
        );
    }
}
