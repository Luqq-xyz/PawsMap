package com.example.pawsmap;

import android.graphics.Color;
import android.view.View;
import android.view.Window;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;

public class SystemBarInsets {

    public static void apply(AppCompatActivity activity, View root, View headerView, boolean darkHeader) {
        if (root == null || activity == null) return;

        Window window = activity.getWindow();
        if (window != null) {
            window.setStatusBarColor(darkHeader ? Color.parseColor("#164E43") : Color.parseColor("#F5F7F5"));
            WindowInsetsControllerCompat controller = new WindowInsetsControllerCompat(window, root);
            controller.setAppearanceLightStatusBars(!darkHeader);
        }

        int rootLeft = root.getPaddingLeft();
        int rootTop = root.getPaddingTop();
        int rootRight = root.getPaddingRight();
        int rootBottom = root.getPaddingBottom();

        if (darkHeader && headerView != null) {
            int headerLeft = headerView.getPaddingLeft();
            int headerTop = headerView.getPaddingTop();
            int headerRight = headerView.getPaddingRight();
            int headerBottom = headerView.getPaddingBottom();

            ViewCompat.setOnApplyWindowInsetsListener(root, (view, insets) -> {
                Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());

                view.setPadding(
                        rootLeft + bars.left,
                        rootTop,
                        rootRight + bars.right,
                        rootBottom + bars.bottom
                );

                headerView.setPadding(
                        headerLeft + bars.left,
                        headerTop + bars.top,
                        headerRight + bars.right,
                        headerBottom
                );

                return insets;
            });
        } else {
            ViewCompat.setOnApplyWindowInsetsListener(root, (view, insets) -> {
                Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());

                view.setPadding(
                        rootLeft + bars.left,
                        rootTop + bars.top,
                        rootRight + bars.right,
                        rootBottom + bars.bottom
                );

                return insets;
            });
        }

        ViewCompat.requestApplyInsets(root);
    }
}
