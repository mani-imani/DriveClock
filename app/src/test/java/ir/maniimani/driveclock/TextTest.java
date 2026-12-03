package ir.maniimani.driveclock;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/** Persian digits, time text, drive-time text and the blinking colon. */
public class TextTest {

    @Test
    public void fa_digits() {
        assertEquals("۰۱۲۳۴۵۶۷۸۹", Text.fa("0123456789"));
        assertEquals("۱۴۰۵", Text.fa(1405));
        assertEquals("۲۲:۴۰", Text.fa("22:40"));
    }

    @Test
    public void time_persianDigitsWithLeadingZeros() {
        assertEquals("۲۲:۴۰", Text.time(22, 40));
        assertEquals("۰۵:۰۷", Text.time(5, 7));
        assertEquals("۰۰:۰۰", Text.time(0, 0));
    }

    @Test
    public void hour_alwaysOnTheHour() {
        assertEquals("۱۸:۰۰", Text.hour(18));
        assertEquals("۰۶:۰۰", Text.hour(6));
    }

    @Test
    public void drive_emptyUnderAMinute() {
        assertEquals("", Text.drive(0));
        assertEquals("", Text.drive(30_000));
    }

    @Test
    public void drive_minutesHoursAndDays() {
        assertEquals("۱ دقیقه رانندگی", Text.drive(60_000));
        assertEquals("۴۲ دقیقه رانندگی", Text.drive(42 * 60_000L));
        assertEquals("۱ ساعت رانندگی", Text.drive(60 * 60_000L));
        assertEquals("۱ ساعت و ۱۲ دقیقه رانندگی", Text.drive(72 * 60_000L));
        // A trip longer than a day keeps counting instead of restarting.
        assertEquals("۲۵ ساعت رانندگی", Text.drive(25 * 3_600_000L));
    }

    @Test
    public void colonOn_blinksOnceASecond() {
        assertTrue(Text.colonOn(0));
        assertFalse(Text.colonOn(1));
        assertTrue(Text.colonOn(2));
        assertFalse(Text.colonOn(59));
        assertTrue(Text.colonOn(60));
    }
}
