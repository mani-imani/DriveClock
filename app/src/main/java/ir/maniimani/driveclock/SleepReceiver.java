package ir.maniimani.driveclock;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.SystemClock;

/**
 * Ignition off/on.
 *
 * When the car is switched off, the head unit force-stops every installed app, so regular
 * broadcasts like BOOT_COMPLETED never reach us. The vendor's own wake-up broadcasts are
 * sent so that they do reach stopped apps.
 *
 *  - ENTER_SLEEP: note whether the clock was on screen (and not closed with Back).
 *  - wake-up / boot: start a new trip from zero and, if the clock was on screen,
 *    ask ShowService to bring it back. Every ignition starts a new trip, even if
 *    the car was off for only a few seconds.
 *
 * A missed message must not break the trip counter, so the app also checks the head unit
 * itself (see Ignition), and what the last message was can be read with a long press.
 */
public class SleepReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        if (intent == null || intent.getAction() == null) return;
        String action = intent.getAction();
        Ignition.processStart(context);
        SharedPreferences p = Prefs.get(context);
        long now = System.currentTimeMillis();
        p.edit().putString(Prefs.LAST_MSG, action).putLong(Prefs.LAST_MSG_AT, now).commit();

        if (Prefs.ENTER_SLEEP.equals(action)) {
            long gone = now - p.getLong(Prefs.PAUSED_AT, 0);
            boolean onScreen = p.getBoolean(Prefs.VISIBLE, false) || (gone >= 0 && gone < 30_000);
            boolean leftByUser = p.getBoolean(Prefs.LEFT_BY_USER, false);
            p.edit().putBoolean(Prefs.RESUME, onScreen && !leftByUser)
                    .putBoolean(Prefs.ASLEEP, true)
                    .commit();
            return;
        }

        // woke up or booted. EXIT_SLEEP, CAR_BOOT_COMPLETED and BOOT_COMPLETED often arrive
        // together, so only the first of a burst starts the trip.
        String why = Ignition.detect(context);
        long age = Trip.length(p.getLong(Prefs.TRIP_ELAPSED, -1), SystemClock.elapsedRealtime());
        boolean fresh = age >= 0 && age < Ignition.BURST_MS;
        boolean wake = why != null || p.getBoolean(Prefs.ASLEEP, false)
                || Prefs.EXIT_SLEEP.equals(action);
        if (wake && !fresh) Ignition.start(context, why != null ? why : Trip.WAKE);
        p.edit().putBoolean(Prefs.ASLEEP, false).commit();

        if (p.getBoolean(Prefs.RESUME, false)) ShowService.start(context);
    }
}
