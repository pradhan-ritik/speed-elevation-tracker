package com.hudspeed

import java.util.Locale

fun nmea(body: String): String {
    val checksum = body.fold(0) { sum, char -> sum xor char.code }
    return "$%s*%02X".format(Locale.ROOT, body, checksum)
}

fun gga(altitudeMeters: Double, talker: String = "GP", quality: String = "1"): String =
    nmea("${talker}GGA,123519,4807.038,N,01131.000,E,$quality,08,0.9,$altitudeMeters,M,46.9,M,,")
