package ir.maniimani.driveclock;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.SystemClock;
import android.provider.Settings;

import java.util.Calendar;
import java.util.GregorianCalendar;

/**
 * Keeps the trip clock: every ignition starts a new trip.
 *
 * The vendor's wake-up messages (see SleepReceiver) are one way to know the car was switched
 * off and on, but a message can be missed. So the app also checks the head unit itself every
 * time it looks at the trip: a restart, a deep sleep, or a stop while the clock was on screen
 * all mean a new trip. See {@link Trip}.
 */
final class Ignition {
    private Ignition() {
    }

    /** A trip that began this recently already covers a burst of wake-up messages. */
    static final long BURST_MS = 20_000;

    private static boolean processChecked;
    private static long bootCount = Long.MIN_VALUE;

    private static long boot(Context c) {
        if (bootCount == Long.MIN_VALUE) {
            long v = -1;
            try {
                v = Settings.Global.getInt(c.getContentResolver(), Settings.Global.BOOT_COUNT, -1);
            } catch (Throwable ignored) {
            }
            bootCount = v;
        }
        return bootCount;
    }

    /** Why the trip must restart right now, or null. Changes nothing. */
    static synchronized String detect(Context c) {
        SharedPreferences p = Prefs.get(c);
        long elapsed = SystemClock.elapsedRealtime();
        long slept = elapsed - SystemClock.uptimeMillis();
        return Trip.change(p.contains(Prefs.TRIP_ELAPSED),
                p.getLong(Prefs.TRIP_BOOT, -1), boot(c),
                p.getLong(Prefs.TRIP_ELAPSED, 0), elapsed,
                p.getLong(Prefs.TRIP_SLEPT, 0), slept);
    }

    /** Starts a new trip if the head unit says the car was switched off since the last one began. */
    static synchronized boolean sync(Context c) {
        String why = detect(c);
        if (why == null) return false;
        start(c, why);
        return true;
    }

    /** A new trip begins now. */
    static synchronized void start(Context c, String why) {
        long up = SystemClock.uptimeMillis();
        long elapsed = SystemClock.elapsedRealtime();
        Prefs.get(c).edit()
                .putLong(Prefs.TRIP_ELAPSED, elapsed)
                .putLong(Prefs.TRIP_BOOT, boot(c))
                .putLong(Prefs.TRIP_SLEPT, elapsed - up)
                .putLong(Prefs.TRIP_WALL, System.currentTimeMillis())
                .putString(Prefs.TRIP_WHY, why)
                .commit();
    }

    /**
     * Runs once in every new process, from the first component that starts (the clock screen or
     * a receiver). If the previous process ended while the clock was on screen, it never got to
     * onPause: the system stopped it by force, which is what the head unit does at ignition off.
     */
    static synchronized void processStart(Context c) {
        if (processChecked) return;
        processChecked = true;
        SharedPreferences p = Prefs.get(c);
        if (p.getBoolean(Prefs.VISIBLE, false)) {
            p.edit().putBoolean(Prefs.VISIBLE, false).commit();
            start(c, Trip.KILLED);
        } else {
            sync(c);
        }
    }

    /** Length of the current trip in ms; -1 if there is none yet. */
    static long tripMs(Context c) {
        return Trip.length(Prefs.get(c).getLong(Prefs.TRIP_ELAPSED, -1), SystemClock.elapsedRealtime());
    }

    private static String reasonText(String why) {
        if (Trip.FIRST.equals(why)) return "اولین اجرا";
        if (Trip.WAKE.equals(why)) return "بیدار شدن ماشین";
        if (Trip.BOOT.equals(why)) return "راه‌اندازی دوباره‌ی مانیتور";
        if (Trip.SLEEP.equals(why)) return "خواب مانیتور";
        if (Trip.KILLED.equals(why)) return "بسته شدن اپ هنگام نمایش";
        return "نامشخص";
    }

    private static String clockText(long wall) {
        Calendar c = new GregorianCalendar();
        c.setTimeInMillis(wall);
        return Text.time(c.get(Calendar.HOUR_OF_DAY), c.get(Calendar.MINUTE));
    }

    /** Small status text for a long press: the version, why the trip began, the last system message. */
    static String describe(Context c, String version) {
        SharedPreferences p = Prefs.get(c);
        StringBuilder b = new StringBuilder("DriveClock ").append(Text.fa(version));
        long wall = p.getLong(Prefs.TRIP_WALL, 0);
        if (wall > 0) {
            b.append("\nشروع سفر: ").append(clockText(wall))
                    .append(" (").append(reasonText(p.getString(Prefs.TRIP_WHY, ""))).append(")");
        }
        String msg = p.getString(Prefs.LAST_MSG, null);
        if (msg == null) {
            b.append("\nهنوز پیامی از سیستم نرسیده");
        } else {
            b.append("\nآخرین پیام سیستم: ")
                    .append(msg.substring(msg.lastIndexOf('.') + 1))
                    .append(" ").append(clockText(p.getLong(Prefs.LAST_MSG_AT, 0)));
        }
        return b.toString();
    }
}
