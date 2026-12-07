package com.ff.panel;

import android.accessibilityservice.AccessibilityService;
import android.accessibilityservice.GestureDescription;
import android.graphics.Path;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.view.accessibility.AccessibilityEvent;

public class DragService extends AccessibilityService {
    public static boolean isHeadshotActive = false;
    private long lastTouchTime = 0;

    @Override 
    public void onAccessibilityEvent(AccessibilityEvent event) {
        if (!isHeadshotActive) return;
        
        if (event.getEventType() == AccessibilityEvent.TYPE_TOUCH_INTERACTION_START) {
            long now = System.currentTimeMillis();
            if (now - lastTouchTime > 150) {
                lastTouchTime = now;
                triggerHeadshot();
            }
        }
    }

    private void triggerHeadshot() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            Path path = new Path();
            path.moveTo(500, 500); 
            path.lineTo(500, 470); // 30px drag up

            GestureDescription.StrokeDescription stroke = new GestureDescription.StrokeDescription(path, 0, 30);
            GestureDescription gesture = new GestureDescription.Builder().addStroke(stroke).build();

            new Handler(Looper.getMainLooper()).postDelayed(new Runnable() {
                @Override
                public void run() {
                    dispatchGesture(gesture, null, null);
                }
            }, 20);
        }
    }

    @Override public void onInterrupt() {}
}
