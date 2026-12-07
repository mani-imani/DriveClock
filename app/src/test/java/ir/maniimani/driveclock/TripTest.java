package ir.maniimani.driveclock;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import org.junit.Test;

/** When a trip restarts, judged only by what the head unit's own clocks say. */
public class TripTest {

    // boot count, then elapsed / slept when the trip began, and the same later on
    private static String change(long bootThen, long bootNow, long elapsedThen, long elapsedNow,
                                 long sleptThen, long sleptNow) {
        return Trip.change(true, bootThen, bootNow, elapsedThen, elapsedNow, sleptThen, sleptNow);
    }

    @Test
    public void noTripSavedYet_startsOne() {
        assertEquals(Trip.FIRST, Trip.change(false, -1, 5, 0, 1_000, 0, 0));
    }

    @Test
    public void sameTripKeepsGoing() {
        // two hours later, no deep sleep at all
        assertNull(change(7, 7, 1_000, 1_000 + 2 * 3_600_000L, 0, 0));
        // earlier sleeps (before the trip began) do not count
        assertNull(change(7, 7, 1_000, 900_000, 600_000, 600_000));
    }

    @Test
    public void deepSleepAfterTheTripBegan_isANewIgnition() {
        // car off for 40 seconds
        assertEquals(Trip.SLEEP, change(7, 7, 1_000, 3_600_000, 0, 40_000));
        // even a short one
        assertEquals(Trip.SLEEP, change(7, 7, 1_000, 3_600_000, 0, Trip.SLEEP_GAP_MS));
        // measuring jitter is not a sleep
        assertNull(change(7, 7, 1_000, 3_600_000, 0, 5));
    }

    @Test
    public void restart_isANewIgnition() {
        assertEquals(Trip.BOOT, change(7, 8, 1_000, 5_000, 0, 0));
        // boot counter unreadable: the clock going back still shows the restart
        assertEquals(Trip.BOOT, change(-1, -1, 900_000, 20_000, 0, 0));
    }

    @Test
    public void length_usesOnlyTheMonotonicClock() {
        assertEquals(42 * 60_000L, Trip.length(1_000, 1_000 + 42 * 60_000L));
        assertEquals(0, Trip.length(1_000, 1_000));
    }

    @Test
    public void length_unusableStartIsMinusOne() {
        assertEquals(-1, Trip.length(-1, 5_000));
        assertEquals(-1, Trip.length(9_000, 5_000));
    }

    @Test
    public void length_noneMeansNoText() {
        // Text.drive shows nothing for it, so no trip line is drawn
        assertEquals("", Text.drive(Trip.length(-1, 5_000)));
    }
}
