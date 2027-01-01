package com.hudspeed

import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale

private val NORMAL_TIME = DateTimeFormatter.ofPattern("h:mm", Locale.ROOT)
private val MILITARY_TIME = DateTimeFormatter.ofPattern("HH:mm", Locale.ROOT)

fun formatTime(time: LocalTime, military: Boolean): String =
    time.format(if (military) MILITARY_TIME else NORMAL_TIME)

fun isMorning(time: LocalTime): Boolean = time.hour < 12
