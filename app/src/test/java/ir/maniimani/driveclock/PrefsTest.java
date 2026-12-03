package ir.maniimani.driveclock;

import static ir.maniimani.driveclock.Prefs.AUTO;
import static ir.maniimani.driveclock.Prefs.LOW;
import static ir.maniimani.driveclock.Prefs.NORMAL;
import static ir.maniimani.driveclock.Prefs.VERY_LOW;
import static org.junit.Assert.assertEquals;

import org.junit.Test;

/** Brightness level: fixed modes win, automatic follows the night hours. */
public class PrefsTest {

    @Test
    public void level_fixedModesIgnoreTheHour() {
        for (int hour : new int[]{0, 6, 12, 18, 23}) {
            assertEquals(NORMAL, Prefs.level(Prefs.NORMAL, 18, 6, hour));
            assertEquals(LOW, Prefs.level(Prefs.LOW, 18, 6, hour));
            assertEquals(VERY_LOW, Prefs.level(Prefs.VERY_LOW, 18, 6, hour));
        }
    }

    @Test
    public void level_autoOvernightWindow() {
        assertEquals(LOW, Prefs.level(AUTO, 18, 6, 0));
        assertEquals(LOW, Prefs.level(AUTO, 18, 6, 5));
        assertEquals(NORMAL, Prefs.level(AUTO, 18, 6, 6));
        assertEquals(NORMAL, Prefs.level(AUTO, 18, 6, 12));
        assertEquals(NORMAL, Prefs.level(AUTO, 18, 6, 17));
        assertEquals(LOW, Prefs.level(AUTO, 18, 6, 18));
        assertEquals(LOW, Prefs.level(AUTO, 18, 6, 23));
    }

    @Test
    public void level_autoDaytimeWindow() {
        assertEquals(NORMAL, Prefs.level(AUTO, 8, 20, 7));
        assertEquals(LOW, Prefs.level(AUTO, 8, 20, 8));
        assertEquals(LOW, Prefs.level(AUTO, 8, 20, 19));
        assertEquals(NORMAL, Prefs.level(AUTO, 8, 20, 20));
    }

    @Test
    public void level_autoEqualBoundsMeansNeverNight() {
        // The +/- buttons in the UI never let start and end meet; if it ever
        // happens, automatic stays on normal instead of guessing.
        for (int hour : new int[]{0, 6, 12, 18, 23}) {
            assertEquals(NORMAL, Prefs.level(AUTO, 18, 18, hour));
        }
    }
}
