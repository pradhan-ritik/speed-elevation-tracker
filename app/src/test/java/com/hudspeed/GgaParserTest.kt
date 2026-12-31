package com.hudspeed

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class GgaParserTest {
    @Test
    fun readsMeanSeaLevelAltitude() {
        val sentence = "\$GPGGA,123519,4807.038,N,01131.000,E,1,08,0.9,545.4,M,46.9,M,,*47"
        assertEquals(545.4, parseGgaAltitude(sentence)!!, 0.0)
    }

    @Test
    fun acceptsOtherSatelliteSystemsAndLineEndings() {
        assertEquals(1234.5, parseGgaAltitude(gga(1234.5, talker = "GN") + "\r\n")!!, 0.0)
    }

    @Test
    fun readsAltitudeBelowSeaLevel() {
        assertEquals(-85.9, parseGgaAltitude(gga(-85.9))!!, 0.0)
    }

    @Test
    fun rejectsSentenceWithoutFix() {
        assertNull(parseGgaAltitude(gga(100.0, quality = "0")))
        assertNull(parseGgaAltitude(gga(100.0, quality = "")))
    }

    @Test
    fun rejectsCorruptSentence() {
        assertNull(parseGgaAltitude("\$GPGGA,123519,4807.038,N,01131.000,E,1,08,0.9,945.4,M,46.9,M,,*47"))
        assertNull(parseGgaAltitude(gga(100.0).substringBefore('*')))
        assertNull(parseGgaAltitude(""))
    }

    @Test
    fun rejectsEmptyAltitudeAndOtherSentences() {
        assertNull(parseGgaAltitude(nmea("GPGGA,,,,,,1,,,,M,,M,,")))
        assertNull(parseGgaAltitude(nmea("GPGSV,1,1,00")))
        assertNull(parseGgaAltitude(nmea("GPGGA,123519")))
    }
}
