package com.example.workshiftcountdown;

import android.Manifest;
import android.app.*;
import android.content.*;
import android.content.pm.ActivityInfo;
import android.graphics.Color;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.*;
import android.provider.Settings;
import android.view.*;
import android.widget.*;
import java.text.SimpleDateFormat;
import java.util.*;

public class MainActivity extends Activity {
    private TextView status, countdown, nextWork, reminder, music;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final SimpleDateFormat fmt = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.CHINA);
    private static final int REQ_AUDIO = 88;

    private final Runnable tick = new Runnable() {
        @Override public void run() { updateUi(); handler.postDelayed(this, 1000); }
    };

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        hideSystemBars();
        buildUi();
        requestNotificationPermission();
        handler.post(tick);
    }

    @Override public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) hideSystemBars();
    }

    private void hideSystemBars() {
        Window window = getWindow();
        window.setStatusBarColor(Color.BLACK);
        window.setNavigationBarColor(Color.BLACK);
        View decor = window.getDecorView();
        decor.setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                        | View.SYSTEM_UI_FLAG_FULLSCREEN
                        | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                        | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                        | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                        | View.SYSTEM_UI_FLAG_LAYOUT_STABLE
        );
    }

    private void buildUi() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.HORIZONTAL);
        root.setPadding(dp(32), dp(18), dp(32), dp(18));
        root.setGravity(Gravity.CENTER);
        root.setBackgroundColor(Color.rgb(7, 11, 20));
        setContentView(root);

        LinearLayout left = new LinearLayout(this);
        left.setOrientation(LinearLayout.VERTICAL);
        left.setGravity(Gravity.CENTER);
        left.setPadding(dp(12), 0, dp(24), 0);
        root.addView(left, new LinearLayout.LayoutParams(0, -1, 3.2f));

        TextView title = tv("上班倒计时", 30, true, Color.rgb(160, 174, 205));
        status = tv("", 34, true, Color.rgb(114, 176, 255));
        countdown = tv("00:00:00", 112, true, Color.WHITE);
        nextWork = tv("", 22, false, Color.rgb(205, 214, 232));
        reminder = tv("", 19, false, Color.rgb(255, 204, 128));
        left.addView(title);
        left.addView(status);
        left.addView(countdown);
        left.addView(nextWork);
        left.addView(reminder);

        LinearLayout right = new LinearLayout(this);
        right.setOrientation(LinearLayout.VERTICAL);
        right.setGravity(Gravity.CENTER);
        right.setPadding(dp(16), dp(10), 0, dp(10));
        root.addView(right, new LinearLayout.LayoutParams(0, -1, 1.05f));

        music = tv("", 16, false, Color.rgb(205, 214, 232));
        right.addView(music);
        right.addView(btn("设置第一次上班时间", v -> pickFirstStart()));
        right.addView(btn("选择提醒音乐", v -> pickMusic()));
        right.addView(btn("开启精确闹钟权限", v -> openExactAlarmSettings()));
        right.addView(btn("停止当前提醒", v -> stopReminder()));
        right.addView(btn("重新全屏显示", v -> hideSystemBars()));

        TextView tip = tv("平板横屏全屏版\n上班前15分钟响铃\n需手动关闭", 15, false, Color.rgb(125, 139, 166));
        right.addView(tip);
    }

    private int dp(int v) { return Math.round(v * getResources().getDisplayMetrics().density); }

    private TextView tv(String text, int sp, boolean bold, int color) {
        TextView t = new TextView(this);
        t.setText(text);
        t.setTextSize(sp);
        t.setTextColor(color);
        t.setGravity(Gravity.CENTER);
        t.setPadding(0, dp(6), 0, dp(6));
        if (bold) t.setTypeface(Typeface.DEFAULT_BOLD);
        return t;
    }

    private Button btn(String text, View.OnClickListener listener) {
        Button b = new Button(this);
        b.setText(text);
        b.setTextSize(15);
        b.setAllCaps(false);
        b.setOnClickListener(listener);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.setMargins(0, dp(8), 0, dp(8));
        b.setLayoutParams(lp);
        return b;
    }

    private void pickFirstStart() {
        Calendar cal = Calendar.getInstance();
        long existing = Prefs.getFirstStart(this);
        if (existing > 0) cal.setTimeInMillis(existing);
        new DatePickerDialog(this, (view, y, m, d) -> {
            Calendar c = Calendar.getInstance(); c.set(y, m, d);
            new TimePickerDialog(this, (tv, h, min) -> {
                c.set(Calendar.HOUR_OF_DAY, h); c.set(Calendar.MINUTE, min); c.set(Calendar.SECOND, 0); c.set(Calendar.MILLISECOND, 0);
                Prefs.setFirstStart(this, c.getTimeInMillis());
                ReminderScheduler.schedule(this);
                updateUi();
                hideSystemBars();
            }, cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE), true).show();
        }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void pickMusic() {
        Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        i.setType("audio/*");
        i.addCategory(Intent.CATEGORY_OPENABLE);
        i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);
        startActivityForResult(i, REQ_AUDIO);
    }

    @Override protected void onActivityResult(int req, int res, Intent data) {
        super.onActivityResult(req, res, data);
        if (req == REQ_AUDIO && res == RESULT_OK && data != null && data.getData() != null) {
            Uri uri = data.getData();
            try { getContentResolver().takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION); } catch (Exception ignored) {}
            Prefs.setMusicUri(this, uri);
            updateUi();
            hideSystemBars();
        }
    }

    private void stopReminder() {
        Intent i = new Intent(this, ReminderService.class);
        i.setAction(ReminderService.ACTION_STOP);
        startService(i);
        hideSystemBars();
    }

    private void updateUi() {
        long first = Prefs.getFirstStart(this), now = System.currentTimeMillis();
        status.setText(ShiftUtils.status(first, now));
        long target = ShiftUtils.targetTime(first, now);
        countdown.setText(target == 0 ? "--:--:--" : ShiftUtils.formatDuration(target - now));
        long nw = ShiftUtils.nextWorkStart(first, now);
        nextWork.setText(nw == 0 ? "下一次上班：未设置" : "下一次上班：" + fmt.format(new Date(nw)));
        reminder.setText(nw == 0 ? "提醒时间：未设置" : "音乐提醒：" + fmt.format(new Date(nw - ShiftUtils.REMINDER_BEFORE_MS)) + "（提前15分钟）");
        String mu = Prefs.getMusicUri(this);
        music.setText(mu == null || mu.isEmpty() ? "提醒音乐：系统默认闹钟声" : "提醒音乐：已选择本地音乐");
    }

    private void requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= 33) requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 10);
    }

    private void openExactAlarmSettings() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) startActivity(new Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM));
        else Toast.makeText(this, "当前安卓版本不需要单独开启", Toast.LENGTH_SHORT).show();
    }

    @Override protected void onDestroy() { handler.removeCallbacks(tick); super.onDestroy(); }
}
