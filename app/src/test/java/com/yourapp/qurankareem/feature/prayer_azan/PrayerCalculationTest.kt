package com.yourapp.qurankareem.feature.prayer_azan

import com.batoulapps.adhan2.CalculationMethod
import com.batoulapps.adhan2.Coordinates
import com.batoulapps.adhan2.HighLatitudeRule
import com.batoulapps.adhan2.Madhab
import com.batoulapps.adhan2.PrayerTimes
import com.batoulapps.adhan2.Qibla
import com.batoulapps.adhan2.data.DateComponents
import org.junit.Assert.assertTrue
import org.junit.Test

class PrayerCalculationTest {
    @Test
    fun hanafiAsr_isLaterThanShafiAsr_inIslamabad() {
        val islamabad = Coordinates(33.6844, 73.0479)
        val date = DateComponents(2026, 6, 21)

        val shafiParams = CalculationMethod.KARACHI.parameters.copy(
            madhab = Madhab.SHAFI,
            highLatitudeRule = HighLatitudeRule.TWILIGHT_ANGLE
        )
        val hanafiParams = CalculationMethod.KARACHI.parameters.copy(
            madhab = Madhab.HANAFI,
            highLatitudeRule = HighLatitudeRule.TWILIGHT_ANGLE
        )

        val shafiTimes = PrayerTimes(islamabad, date, shafiParams)
        val hanafiTimes = PrayerTimes(islamabad, date, hanafiParams)

        assertTrue(
            "Expected Hanafi Asr (${hanafiTimes.asr}) to be later than Shafi'i Asr (${shafiTimes.asr})",
            hanafiTimes.asr.toEpochMilliseconds() > shafiTimes.asr.toEpochMilliseconds()
        )
    }

    @Test
    fun qiblaBearing_fromIslamabad_pointsWestSouthwest() {
        val qibla = Qibla(Coordinates(33.6844, 73.0479))
        // Expected Qibla bearing from Islamabad toward Makkah is ~255.9 degrees.
        assertTrue(
            "Unexpected Qibla bearing from Islamabad: ${qibla.direction}",
            qibla.direction in 254.0..258.0
        )
    }

    @Test
    fun highLatitude_twilightAngleProducesOrderedTimes() {
        val oslo = Coordinates(59.9139, 10.7522)
        val date = DateComponents(2026, 6, 21)
        val params = CalculationMethod.MUSLIM_WORLD_LEAGUE.parameters.copy(
            madhab = Madhab.HANAFI,
            highLatitudeRule = HighLatitudeRule.TWILIGHT_ANGLE
        )
        val t = PrayerTimes(oslo, date, params)
        assertTrue(t.fajr.toEpochMilliseconds() < t.sunrise.toEpochMilliseconds())
        assertTrue(t.sunrise.toEpochMilliseconds() < t.dhuhr.toEpochMilliseconds())
        assertTrue(t.dhuhr.toEpochMilliseconds() < t.asr.toEpochMilliseconds())
        assertTrue(t.asr.toEpochMilliseconds() < t.maghrib.toEpochMilliseconds())
        assertTrue(t.maghrib.toEpochMilliseconds() < t.isha.toEpochMilliseconds())
    }
}
