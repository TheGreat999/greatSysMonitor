package dev.thegreat.greatsys

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class StatsTest {
    @Test fun parsesUptimeOutput() {
        assertEquals(
            listOf("2.30", "2.35", "2.59"),
            parseLoad(" 13:11:17 up 5 days,  3:20,  0 users,  load average: 2.30, 2.35, 2.59\n"),
        )
        assertNull(parseLoad("uptime: Permission denied"))
    }

    @Test fun shortensHighLoad() {
        assertEquals("2.42", formatLoad("2.42"))
        assertEquals("12.4", formatLoad("12.42"))
    }

    @Test fun formatsWatts() {
        assertEquals("−1.0 W", formatWatts(toWatts(-222_000, 4322)))
        assertEquals("+45.2 W", formatWatts(45.2))
        assertEquals("0.0 W", formatWatts(-0.04))
    }

    @Test fun formatsUptime() {
        assertEquals("5d 3h", formatUptime((5 * 24 + 3) * 3_600_000L + 1))
        assertEquals("3h 12m", formatUptime((3 * 60 + 12) * 60_000L))
    }

    @Test fun formatsSizes() {
        assertEquals("2.4", formatGb(2_539_236L * 1024))
        assertEquals("43", formatGb(43L * 1024 * 1024 * 1024))
        assertEquals(0, percent(1, 0))
        assertEquals(33, percent(2_539_236, 7_649_704))
    }
}
