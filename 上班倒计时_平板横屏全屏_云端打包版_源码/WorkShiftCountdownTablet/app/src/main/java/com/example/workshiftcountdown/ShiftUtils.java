package com.example.workshiftcountdown;

public class ShiftUtils {
    public static final long WORK_MS = 2L * 60 * 60 * 1000;
    public static final long REST_MS = 8L * 60 * 60 * 1000;
    public static final long CYCLE_MS = WORK_MS + REST_MS;
    public static final long REMINDER_BEFORE_MS = 15L * 60 * 1000;

    public static long nextWorkStart(long firstStart, long now) {
        if (firstStart <= 0) return 0;
        if (now < firstStart) return firstStart;
        long elapsed = now - firstStart;
        long cycles = elapsed / CYCLE_MS;
        long cycleStart = firstStart + cycles * CYCLE_MS;
        if (now < cycleStart + WORK_MS) return cycleStart;
        return cycleStart + CYCLE_MS;
    }

    public static long nextReminderAt(long firstStart, long now) {
        long nextStart = nextWorkStart(firstStart, now);
        if (nextStart == 0) return 0;
        long reminder = nextStart - REMINDER_BEFORE_MS;
        if (reminder <= now) {
            return nextWorkStart(firstStart, now + REMINDER_BEFORE_MS + 1000) - REMINDER_BEFORE_MS;
        }
        return reminder;
    }

    public static String status(long firstStart, long now) {
        if (firstStart <= 0) return "请先设置第一次上班时间";
        if (now < firstStart) return "距离第一次上班";
        long phase = (now - firstStart) % CYCLE_MS;
        return phase < WORK_MS ? "正在上班，距离休息" : "正在休息，距离上班";
    }

    public static long targetTime(long firstStart, long now) {
        if (firstStart <= 0) return 0;
        if (now < firstStart) return firstStart;
        long phase = (now - firstStart) % CYCLE_MS;
        long cycleStart = now - phase;
        if (phase < WORK_MS) return cycleStart + WORK_MS;
        return cycleStart + CYCLE_MS;
    }

    public static String formatDuration(long ms) {
        if (ms < 0) ms = 0;
        long total = ms / 1000;
        long h = total / 3600;
        long m = (total % 3600) / 60;
        long s = total % 60;
        return String.format("%02d:%02d:%02d", h, m, s);
    }
}
