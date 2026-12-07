package com.ffmenu.vn;

import java.util.List;

public class AimEngine {
    public boolean autoHead = true, dragDownHead = true, wallHack = true,
                    flyKill = false, esp = true, safeMode = true;

    public float[] computeAim(float px, float py, float camYaw, List<float[]> enemies, boolean dragDown) {
        if (enemies.isEmpty()) return null;
        float[] best = null; double bestD = 1e9;
        for (float[] e : enemies) {
            double d = Math.hypot(e[0] - px, e[1] - py);
            if (d < bestD) { bestD = d; best = e; }
        }
        if (best == null) return null;
        float dx = best[0] - px, dy = best[1] - py;
        float targetYaw = (float) Math.toDegrees(Math.atan2(dy, dx));
        float delta = targetYaw - camYaw;
        if (safeMode) delta = Math.max(-8f, Math.min(8f, delta));
        float pitch = (dragDown && dragDownHead) ? -0.18f : 0f;
        return new float[]{delta, pitch};
    }
}
