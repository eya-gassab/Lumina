package com.eyagassab.lumina.ui.haptics;

import android.os.Build;
import android.view.HapticFeedbackConstants;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.viewpager2.widget.ViewPager2;

/**
 * Centralise les retours haptiques sur les gestes clés (swipe vertical et double tap).
 */
public class HapticFeedbackHelper {

    /**
     * Retourne la constante haptique utilisée lors du changement de carte (swipe).
     */
    public static int getSwipeFeedbackConstant() {
        return HapticFeedbackConstants.CLOCK_TICK;
    }

    /**
     * Retourne la constante haptique utilisée lors du double tap (confirmation premium).
     */
    public static int getDoubleTapFeedbackConstant(int sdkInt) {
        if (sdkInt >= Build.VERSION_CODES.R) {
            return HapticFeedbackConstants.CONFIRM;
        }
        return HapticFeedbackConstants.CONTEXT_CLICK;
    }

    public boolean performSwipeFeedback(@Nullable View view) {
        if (view == null) {
            return false;
        }
        view.setHapticFeedbackEnabled(true);
        return view.performHapticFeedback(getSwipeFeedbackConstant());
    }

    public boolean performDoubleTapFeedback(@Nullable View view) {
        if (view == null) {
            return false;
        }
        view.setHapticFeedbackEnabled(true);
        return view.performHapticFeedback(getDoubleTapFeedbackConstant(Build.VERSION.SDK_INT));
    }

    /**
     * Déclenche une vibration discrète uniquement lors d'un véritable changement de page par swipe.
     */
    public static class SwipeHapticPageCallback extends ViewPager2.OnPageChangeCallback {

        private final Runnable feedbackAction;
        private int lastSelectedPosition = -1;

        public SwipeHapticPageCallback(@NonNull Runnable feedbackAction) {
            this.feedbackAction = feedbackAction;
        }

        @Override
        public void onPageSelected(int position) {
            if (lastSelectedPosition == -1) {
                lastSelectedPosition = position;
                return;
            }
            if (position != lastSelectedPosition) {
                lastSelectedPosition = position;
                feedbackAction.run();
            }
        }

        public int getLastSelectedPosition() {
            return lastSelectedPosition;
        }
    }
}
