package ir.maniimani.driveclock;

import android.content.Context;
import android.content.SharedPreferences;

/** Settings and the little state shared between the screen and the receivers. */
final class Prefs {
    private Prefs() {
    }

    static final String MODE = "mode";                   // NORMAL / LOW / VERY_LOW / AUTO
    static final String NIGHT_START = "nightStart";      // hour, default 18
    static final String NIGHT_END = "nightEnd";          // hour, default 6
    // The trip is kept on the system's monotonic clocks, as they were when it began (see Trip).
    static final String TRIP_ELAPSED = "tripElapsed";    // ms since boot, incl. deep sleep
    static final String TRIP_BOOT = "tripBoot";          // boot counter of the head unit
    static final String TRIP_SLEPT = "tripSlept";        // ms in deep sleep since boot
    static final String TRIP_WALL = "tripWall";          // wall-clock ms, only to show in the status text
    static final String TRIP_WHY = "tripWhy";            // why the trip began (Trip.WAKE, ...)
    static final String ASLEEP = "asleep";               // ENTER_SLEEP seen, no wake-up yet
    static final String LAST_MSG = "lastMsg";            // last vendor message received
    static final String LAST_MSG_AT = "lastMsgAt";       // wall-clock ms of that message
    static final String VISIBLE = "visible";             // the clock is on screen
    static final String PAUSED_AT = "pausedAt";          // ms: last time it left the screen
    static final String LEFT_BY_USER = "leftByUser";     // closed with Back
    static final String RESUME = "resumeAfterSleep";     // bring the clock back after wake-up

    static final String ENTER_SLEEP = "android.car.action.ENTER_SLEEP";
    static final String EXIT_SLEEP = "android.car.action.EXIT_SLEEP";

    static final int NORMAL = 0, LOW = 1, VERY_LOW = 2, AUTO = 3;

    static SharedPreferences get(Context c) {
        return c.getSharedPreferences("clock", Context.MODE_PRIVATE);
    }

    /** The dimming level in effect now: 0 normal, 1 low, 2 very low. */
    static int level(SharedPreferences p, int hourNow) {
        return level(p.getInt(MODE, AUTO), p.getInt(NIGHT_START, 18),
                p.getInt(NIGHT_END, 6), hourNow);
    }

    /** Same as above, on plain values so it can be unit-tested without Android. */
    static int level(int mode, int start, int end, int hourNow) {
        if (mode != AUTO) return mode;
        int s = start, e = end;
        boolean night;
        if (s == e) night = false;
        else if (s < e) night = hourNow >= s && hourNow < e;
        else night = hourNow >= s || hourNow < e;
        return night ? LOW : NORMAL;
    }
}
