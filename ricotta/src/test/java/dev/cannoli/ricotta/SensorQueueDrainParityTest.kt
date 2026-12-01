package dev.cannoli.ricotta

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class SensorQueueDrainParityTest {
    private val source = File("../retroarch/input/drivers/android_input.c").readText()

    private fun pollUserBody(): String {
        val start = source.indexOf("static void android_input_poll_user(")
        assertTrue("android_input_poll_user not found", start >= 0)
        val end = source.indexOf("\n}\n", start)
        assertTrue("android_input_poll_user has no end", end > start)
        return source.substring(start, end)
    }

    @Test fun `losing focus with sensors disabled still drains the queue`() {
        val body = pollUserBody()
        val drain = body.indexOf("ASensorEventQueue_getEvents(")
        assertTrue("android_input_poll_user no longer reads the sensor queue", drain >= 0)
        assertFalse(
            "the sensor queue is only read while a sensor is on",
            Regex("""if\s*\(\s*!?\s*\(?\s*poll_(accelerometer|gyroscope)""").containsMatchIn(body.substring(0, drain)),
        )
    }
}
