package ir.maniimani.driveclock;

/**
 * When a new trip starts, and how long the current one has lasted.
 *
 * Only plain numbers go in, so this can be unit-tested without Android. The numbers come from
 * the system's monotonic clocks, not from the wall clock: head units often boot with a wrong
 * date and fix it later (GPS / network), and that must never change the drive time.
 *
 *  - elapsed = SystemClock.elapsedRealtime(): ms since boot, counting deep sleep
 *  - slept   = elapsed - SystemClock.uptimeMillis(): ms spent in deep sleep since boot
 */
final class Trip {
    private Trip() {
    }

    /** Reasons a trip starts (also shown by a long press on the screen). */
    static final String FIRST = "first";     // nothing saved yet: first run or an update
    static final String WAKE = "wake";       // the vendor's wake-up message arrived
    static final String BOOT = "boot";       // the head unit restarted
    static final String SLEEP = "sleep";     // the head unit went to deep sleep
    static final String KILLED = "killed";   // the app was stopped while the clock was on screen

    /** Deep sleep longer than this since the trip began means the car was switched off. */
    static final long SLEEP_GAP_MS = 3_000;

    /**
     * Compares the device now with how it was when the current trip began.
     *
     * @param hasTrip      a trip start is saved
     * @return null if the same trip goes on, otherwise the reason a new one must start
     */
    static String change(boolean hasTrip, long bootThen, long bootNow,
                         long elapsedThen, long elapsedNow, long sleptThen, long sleptNow) {
        if (!hasTrip) return FIRST;
        if (bootThen != bootNow || elapsedNow < elapsedThen) return BOOT;
        if (sleptNow - sleptThen >= SLEEP_GAP_MS) return SLEEP;
        return null;
    }

    /** Length of the trip in ms, or -1 when the saved start cannot be used. */
    static long length(long startElapsed, long elapsedNow) {
        if (startElapsed < 0 || startElapsed > elapsedNow) return -1;
        return elapsedNow - startElapsed;
    }
}
