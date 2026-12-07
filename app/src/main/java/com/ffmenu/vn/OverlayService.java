package com.ffmenu.vn;

import android.app.*;
import android.content.Context;
import android.graphics.*;
import android.os.*;
import android.view.*;
import android.widget.*;
import java.util.List;

public class OverlayService extends Service {
    private WindowManager wm;
    private View panel, screen;
    private GameReader reader = new GameReader();
    private AimEngine aim = new AimEngine();
    private Handler h = new Handler(Looper.getMainLooper());
    private volatile boolean running = true;

    @Override public IBinder onBind(android.content.Intent i) { return null; }

    @Override public void onCreate() {
        super.onCreate();
        NotificationChannel ch = new NotificationChannel("ff", "FF", NotificationManager.IMPORTANCE_LOW);
        ((NotificationManager) getSystemService(NOTIFICATION_SERVICE)).createNotificationChannel(ch);
        startForeground(1, new Notification.Builder(this, "ff")
                .setContentTitle("FF Menu VN").setSmallIcon(android.R.drawable.ic_menu_compass).build());

        wm = (WindowManager) getSystemService(Context.WINDOW_SERVICE);
        addPanel(); addTouchLayer();
        reader.attach();
    }

    private void addPanel() {
        panel = LayoutInflater.from(this).inflate(R.layout.overlay_menu, null);
        WindowManager.LayoutParams p = new WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE, PixelFormat.TRANSLUCENT);
        p.gravity = Gravity.TOP | Gravity.START; p.x = 40; p.y = 200;
        wm.addView(panel, p);

        ((Switch) panel.findViewById(R.id.swHead)).setOnCheckedChangeListener((v,c)-> aim.autoHead = c);
        ((Switch) panel.findViewById(R.id.swHS)).setOnCheckedChangeListener((v,c)-> aim.autoHead = c);
        ((Switch) panel.findViewById(R.id.swDrag)).setOnCheckedChangeListener((v,c)-> aim.dragDownHead = c);
        ((Switch) panel.findViewById(R.id.swWall)).setOnCheckedChangeListener((v,c)-> aim.wallHack = c);
        ((Switch) panel.findViewById(R.id.swFly)).setOnCheckedChangeListener((v,c)-> aim.flyKill = c);
        ((Switch) panel.findViewById(R.id.swEsp)).setOnCheckedChangeListener((v,c)-> aim.esp = c);
        ((Switch) panel.findViewById(R.id.swSafe)).setOnCheckedChangeListener((v,c)-> aim.safeMode = c);
    }

    private void addTouchLayer() {
        screen = new View(this);
        screen.setBackgroundColor(0x01000000);
        screen.setOnTouchListener(new TouchRouter(() ->
            panel.setVisibility(panel.getVisibility() == View.VISIBLE ? View.GONE : View.VISIBLE)));
        WindowManager.LayoutParams p = new WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT);
        wm.addView(screen, p);
        panel.setVisibility(View.GONE);
    }

    @Override public void onDestroy() {
        running = false;
        if (panel != null) wm.removeView(panel);
        if (screen != null) wm.removeView(screen);
        super.onDestroy();
    }
          }
