package com.ffmenu.vn;

import java.io.*;
import java.util.*;

public class GameReader {
    private static final String PKG = "com.garena.game.kgvn";
    private int pid = -1;

    public boolean attach() { pid = findPid(PKG); return pid > 0; }
    public boolean attached() { return pid > 0; }

    private int findPid(String pkg) {
        File[] dirs = new File("/proc").listFiles();
        if (dirs == null) return -1;
        for (File d : dirs) {
            if (!d.isDirectory() || !d.getName().matches("\\d+")) continue;
            try (BufferedReader r = new BufferedReader(new FileReader("/proc/" + d.getName() + "/cmdline"))) {
                String line = r.readLine();
                if (line != null && line.contains(pkg)) return Integer.parseInt(d.getName());
            } catch (Exception ignored) {}
        }
        return -1;
    }

    public int readInt(long addr) {
        try (RandomAccessFile raf = new RandomAccessFile("/proc/" + pid + "/mem", "r")) {
            raf.seek(addr);
            byte[] buf = new byte[4];
            raf.readFully(buf);
            return (buf[0]&0xff) | (buf[1]&0xff)<<8 | (buf[2]&0xff)<<16 | (buf[3]&0xff)<<24;
        } catch (Exception e) { return 0; }
    }

    public float readFloat(long addr) { return Float.intBitsToFloat(readInt(addr)); }

    public List<float[]> nearbyEnemies(long base, long playerAddr, float radius) {
        List<float[]> out = new ArrayList<>();
        float px = readFloat(playerAddr), py = readFloat(playerAddr + 4);
        for (long off = base + 0x300; off < base + 0x3000; off += 0x100) {
            float ex = readFloat(off), ey = readFloat(off + 4);
            if (ex == 0 && ey == 0) continue;
            double d = Math.hypot(ex - px, ey - py);
            if (d > 0.5 && d < radius) out.add(new float[]{ex, ey});
        }
        return out;
    }
}
