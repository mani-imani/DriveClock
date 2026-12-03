package ir.maniimani.driveclock;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;

import org.junit.Test;

import java.util.Calendar;
import java.util.GregorianCalendar;

/** Gregorian to Jalali conversion, against dates fixed by the calendar. */
public class JalaliTest {

    @Test
    public void fromGregorian_readmeExample() {
        assertArrayEquals(new int[]{1405, 8, 28}, Jalali.fromGregorian(2026, 11, 19));
    }

    @Test
    public void fromGregorian_nowruz() {
        assertArrayEquals(new int[]{1405, 1, 1}, Jalali.fromGregorian(2026, 3, 21));
        assertArrayEquals(new int[]{1404, 1, 1}, Jalali.fromGregorian(2025, 3, 21));
        assertArrayEquals(new int[]{1403, 1, 1}, Jalali.fromGregorian(2024, 3, 20));
    }

    @Test
    public void fromGregorian_lastDayOfYear() {
        // 1403 is a leap year (30 Esfand); 1404 is not (29 Esfand).
        assertArrayEquals(new int[]{1403, 12, 30}, Jalali.fromGregorian(2025, 3, 20));
        assertArrayEquals(new int[]{1404, 12, 29}, Jalali.fromGregorian(2026, 3, 20));
    }

    @Test
    public void fromGregorian_oldDate() {
        assertArrayEquals(new int[]{1378, 10, 11}, Jalali.fromGregorian(2000, 1, 1));
    }

    @Test
    public void format_readmeExample() {
        Calendar c = new GregorianCalendar(2026, Calendar.NOVEMBER, 19);
        assertEquals("پنجشنبه ۲۸ آبان ۱۴۰۵", Jalali.format(c));
    }
}
