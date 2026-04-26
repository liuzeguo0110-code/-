package com.example.workshiftcountdown;

import android.content.Context;
import android.content.SharedPreferences;
import android.net.Uri;

public class Prefs {
    private static SharedPreferences sp(Context c) { return c.getSharedPreferences("shift_prefs", Context.MODE_PRIVATE); }
    public static long getFirstStart(Context c) { return sp(c).getLong("firstStart", 0); }
    public static void setFirstStart(Context c, long v) { sp(c).edit().putLong("firstStart", v).apply(); }
    public static String getMusicUri(Context c) { return sp(c).getString("musicUri", ""); }
    public static void setMusicUri(Context c, Uri uri) { sp(c).edit().putString("musicUri", uri == null ? "" : uri.toString()).apply(); }
}
