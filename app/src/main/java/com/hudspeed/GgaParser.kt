package com.hudspeed

private const val FIX_QUALITY_FIELD = 6
private const val ALTITUDE_FIELD = 9
private const val ALTITUDE_UNIT_FIELD = 10
private const val NO_FIX = "0"

/** Returns the height above mean sea level in meters, or null if the sentence is not a valid GGA fix. */
fun parseGgaAltitude(sentence: String): Double? {
    val body = verifiedBody(sentence.trim()) ?: return null
    val fields = body.split(',')
    if (!fields[0].endsWith("GGA") || fields.size <= ALTITUDE_UNIT_FIELD) return null
    if (fields[FIX_QUALITY_FIELD].isEmpty() || fields[FIX_QUALITY_FIELD] == NO_FIX) return null
    if (fields[ALTITUDE_UNIT_FIELD] != "M") return null
    return fields[ALTITUDE_FIELD].toDoubleOrNull()?.takeIf { it.isFinite() }
}

private fun verifiedBody(sentence: String): String? {
    if (!sentence.startsWith('$') || '*' !in sentence) return null
    val body = sentence.substring(1).substringBefore('*')
    val expected = sentence.substringAfter('*').toIntOrNull(16)
    val actual = body.fold(0) { checksum, char -> checksum xor char.code }
    return body.takeIf { actual == expected }
}
