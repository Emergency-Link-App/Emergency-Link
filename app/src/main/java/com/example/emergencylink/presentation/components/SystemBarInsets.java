package com.example.emergencylink.presentation.components;

import android.view.View;

import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

/**
 * Keeps a screen's content clear of the status bar and the navigation bar.
 */
public final class SystemBarInsets {

    private SystemBarInsets() {}

    /**
     * Adds the size of the system bars to the view's existing padding, so its content is not
     * drawn underneath them. The padding set in the layout file is kept.
     * @param root the screen's outermost view
     */
    public static void applyTo(View root) {
        final int left = root.getPaddingLeft();
        final int top = root.getPaddingTop();
        final int right = root.getPaddingRight();
        final int bottom = root.getPaddingBottom();

        ViewCompat.setOnApplyWindowInsetsListener(root, (view, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            view.setPadding(left + bars.left, top + bars.top, right + bars.right, bottom + bars.bottom);
            return insets;
        });
        ViewCompat.requestApplyInsets(root);
    }
}