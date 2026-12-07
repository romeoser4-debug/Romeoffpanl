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
        
        // നീ സ്ക്രീനിൽ തൊടുമ്പോൾ
        if (event.getEventType() == AccessibilityEvent.TYPE_TOUCH_INTERACTION_START) {
            long now = System.currentTimeMillis();
            if (now - lastTouchTime > 200) { // 200ms delay to prevent double drag
                lastTouchTime = now;
                doDrag();
            }
        }
    }

    private void doDrag() {
        if (Build.VERSION.SDK_INT >= 24) {
            Path path = new Path();
            
            // ഇവിടെയാണ് നമ്മൾ ഡ്രാഗ് സെറ്റ് ചെയ്യുന്നത്.
            // 500, 1000 എന്നത് സ്ക്രീനിന്റെ അടിഭാഗം.
            // 500, 750 എന്നത് മുകളിലേക്ക് വലിക്കുന്നു (Headshot ലക്ഷ്യമിട്ട്).
            path.moveTo(500, 1000); 
            path.lineTo(500, 750); 

            // ഡ്രാഗ് സ്പീഡ് (50ms). കൂട്ടിയാൽ വേഗം കൂടും.
            GestureDescription.StrokeDescription stroke = new GestureDescription.StrokeDescription(path, 0, 50);
            GestureDescription gesture = new GestureDescription.Builder().addStroke(stroke).build();

            new Handler(Looper.getMainLooper()).postDelayed(new Runnable() {
                @Override
                public void run() {
                    dispatchGesture(gesture, null, null);
                }
            }, 10);
        }
    }

    @Override public void onInterrupt() {}
}
