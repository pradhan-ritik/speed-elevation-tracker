package com.hudspeed

private const val MPH_PER_METER_PER_SECOND = 2.2369362920544
private const val KILOMETERS_PER_MILE = 1.609344
private const val FEET_PER_METER = 3.280839895013123

fun metersPerSecondToMph(metersPerSecond: Double): Double = metersPerSecond * MPH_PER_METER_PER_SECOND

fun mphToKmh(mph: Double): Double = mph * KILOMETERS_PER_MILE

fun metersToFeet(meters: Double): Double = meters * FEET_PER_METER
