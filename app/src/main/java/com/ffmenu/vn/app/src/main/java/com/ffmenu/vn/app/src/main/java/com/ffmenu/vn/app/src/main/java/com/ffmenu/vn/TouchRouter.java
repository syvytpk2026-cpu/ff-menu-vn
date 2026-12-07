package com.ffmenu.vn;

import android.view.MotionEvent;
import android.view.View;

public class TouchRouter implements View.OnTouchListener {
    private static final int TRIGGER = 4;
    private final Runnable onOpen;
    private int maxPointers = 0;

    public TouchRouter(Runnable onOpen) { this.onOpen = onOpen; }

    @Override public boolean onTouch(View v, MotionEvent e) {
        if (e.getActionMasked() == MotionEvent.ACTION_DOWN) maxPointers = 0;
        maxPointers = Math.max(maxPointers, e.getPointerCount());
        if (e.getActionMasked() == MotionEvent.ACTION_UP && maxPointers >= TRIGGER) {
            onOpen.run();
            maxPointers = 0;
        }
        return true;
    }
}
