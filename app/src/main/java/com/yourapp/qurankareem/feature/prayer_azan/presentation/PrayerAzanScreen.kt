package com.yourapp.qurankareem.feature.prayer_azan.presentation

import android.Manifest
import android.app.AlarmManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.BatteryAlert
import androidx.compose.material.icons.rounded.LocationCity
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.batoulapps.adhan2.CalculationMethod
import com.batoulapps.adhan2.Coordinates
import com.batoulapps.adhan2.HighLatitudeRule
import com.batoulapps.adhan2.Madhab
import com.batoulapps.adhan2.PrayerTimes
import com.batoulapps.adhan2.Qibla
import com.batoulapps.adhan2.data.DateComponents
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

data class PresetCity(val name: String, val latitude: Double, val longitude: Double)

val DefaultCities = listOf(
    PresetCity("Islamabad, Pakistan", 33.6844, 73.0479),
    PresetCity("Peshawar, Pakistan", 34.0151, 71.5249),
    PresetCity("Karachi, Pakistan", 24.8607, 67.0011),
    PresetCity("Kabul, Afghanistan", 34.5553, 69.2075),
    PresetCity("Makkah, Saudi Arabia", 21.4225, 39.8262),
    PresetCity("Madinah, Saudi Arabia", 24.4672, 39.6112),
    PresetCity("Istanbul, Turkiye", 41.0082, 28.9784),
    PresetCity("London, UK", 51.5072, -0.1276),
    PresetCity("Jakarta, Indonesia", -6.2088, 106.8456)
)

data class MethodPreset(val id: String, val label: String, val method: CalculationMethod)

val PrayerMethodPresets = listOf(
    MethodPreset("KARACHI", "Karachi", CalculationMethod.KARACHI),
    MethodPreset("UMM_AL_QURA", "Umm al-Qura", CalculationMethod.UMM_AL_QURA),
    MethodPreset("MWL", "MWL", CalculationMethod.MUSLIM_WORLD_LEAGUE),
    MethodPreset("ISNA", "ISNA", CalculationMethod.NORTH_AMERICA),
    MethodPreset("EGYPTIAN", "Egyptian", CalculationMethod.EGYPTIAN),
    MethodPreset("DIYANET", "Turkiye", CalculationMethod.TURKEY)
)

data class CalculatedPrayerTimes(
    val fajr: String,
    val sunrise: String,
    val dhuhr: String,
    val asr: String,
    val maghrib: String,
    val isha: String,
    val qiblaBearingDegrees: Double
)

object OfflinePrayerCalculator {
    fun calculateForDate(
        latitude: Double,
        longitude: Double,
        methodId: String,
        school: String,
        localDate: LocalDate,
        zoneId: ZoneId = ZoneId.systemDefault()
    ): CalculatedPrayerTimes {
        val date = DateComponents(localDate.year, localDate.monthValue, localDate.dayOfMonth)
        val params = (PrayerMethodPresets.firstOrNull { it.id == methodId }?.method ?: CalculationMethod.KARACHI)
            .parameters
            .copy(
                madhab = if (school.equals("SHAFI", ignoreCase = true)) Madhab.SHAFI else Madhab.HANAFI,
                highLatitudeRule = HighLatitudeRule.TWILIGHT_ANGLE
            )
        val coords = Coordinates(latitude, longitude)
        val times = PrayerTimes(coords, date, params)
        val qibla = Qibla(coords)
        val fmt = DateTimeFormatter.ofPattern("HH:mm", Locale.getDefault()).withZone(zoneId)

        fun fmtInstant(ms: Long): String = fmt.format(Instant.ofEpochMilli(ms))

        return CalculatedPrayerTimes(
            fajr = fmtInstant(times.fajr.toEpochMilliseconds()),
            sunrise = fmtInstant(times.sunrise.toEpochMilliseconds()),
            dhuhr = fmtInstant(times.dhuhr.toEpochMilliseconds()),
            asr = fmtInstant(times.asr.toEpochMilliseconds()),
            maghrib = fmtInstant(times.maghrib.toEpochMilliseconds()),
            isha = fmtInstant(times.isha.toEpochMilliseconds()),
            qiblaBearingDegrees = qibla.direction
        )
    }
}

/**
 * Prayer Times, Azan Alarms & Sensor-based Qibla Compass screen:
 * - Offline astronomical calculation via adhan2 (defaults: Karachi + Hanafi + twilight angle).
 * - Manual city picker (zero forced GPS prompt).
 * - Just-in-time Android 14–16 permission onboarding (POST_NOTIFICATIONS + SCHEDULE_EXACT_ALARM).
 * - Optional OEM battery-saver guidance card.
 */
@Composable
fun PrayerAzanScreen(
    cityName: String,
    latitude: Double,
    longitude: Double,
    methodId: String,
    school: String,
    azanMask: Int,
    onSelectCity: (PresetCity) -> Unit,
    onSelectMethod: (String) -> Unit,
    onSelectSchool: (String) -> Unit,
    onToggleAzanBit: (Int, Boolean) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var showCityMenu by remember { mutableStateOf(false) }

    var hasNotifPermission by remember {
        mutableStateOf(
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
            } else true
        )
    }
    val notifLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        hasNotifPermission = granted
    }
    val canExactAlarm = remember(context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            context.getSystemService(AlarmManager::class.java)?.canScheduleExactAlarms() == true
        } else true
    }

    val calculated = remember(latitude, longitude, methodId, school) {
        OfflinePrayerCalculator.calculateForDate(latitude, longitude, methodId, school, LocalDate.now())
    }
    val azimuth = rememberCompassAzimuth(context)

    val rows = listOf(
        Triple(0, "Fajr", calculated.fajr),
        Triple(-1, "Sunrise", calculated.sunrise),
        Triple(1, "Dhuhr", calculated.dhuhr),
        Triple(2, "Asr", calculated.asr),
        Triple(3, "Maghrib", calculated.maghrib),
        Triple(4, "Isha", calculated.isha)
    )

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 50.dp, bottom = 114.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                }
                Column(Modifier.weight(1f)) {
                    Text("Prayer & Azan", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    Text("Offline adhan2 · Zero GPS required", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Box {
                    OutlinedButton(onClick = { showCityMenu = true }) {
                        Icon(Icons.Rounded.LocationCity, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.size(6.dp))
                        Text(cityName.substringBefore(","), fontSize = 12.sp)
                    }
                    DropdownMenu(expanded = showCityMenu, onDismissRequest = { showCityMenu = false }) {
                        DefaultCities.forEach { city ->
                            DropdownMenuItem(
                                text = { Text(city.name) },
                                onClick = {
                                    onSelectCity(city)
                                    showCityMenu = false
                                }
                            )
                        }
                    }
                }
            }
        }

        // Method presets + Hanafi / Shafi'i school switch
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PrayerMethodPresets.forEach { preset ->
                        FilterChip(
                            selected = preset.id == methodId,
                            onClick = { onSelectMethod(preset.id) },
                            label = { Text(preset.label) }
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = school == "HANAFI", onClick = { onSelectSchool("HANAFI") }, label = { Text("Hanafi Asr") })
                    FilterChip(selected = school == "SHAFI", onClick = { onSelectSchool("SHAFI") }, label = { Text("Shafi'i / Standard Asr") })
                }
            }
        }

        // Prayer schedule card
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 1.dp
            ) {
                Column(Modifier.padding(vertical = 6.dp)) {
                    rows.forEachIndexed { idx, (bit, name, time) ->
                        val enabled = bit >= 0 && ((azanMask shr bit) and 1) == 1
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Medium)
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                Text(time, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                if (bit >= 0) {
                                    Switch(
                                        checked = enabled,
                                        onCheckedChange = { checked ->
                                            if (checked && !hasNotifPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                                notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                            }
                                            onToggleAzanBit(bit, checked)
                                        }
                                    )
                                }
                            }
                        }
                        if (idx < rows.lastIndex) HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                    }
                }
            }
        }

        // Just-in-Time Android 13–16 Azan permission cards (no cold-launch spam)
        if (!hasNotifPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                ) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Rounded.NotificationsActive, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Text("Enable Azan Notifications", fontWeight = FontWeight.SemiBold)
                        }
                        Text("Allow notifications only when you want prayer-time alerts. No accounts or tracking.", style = MaterialTheme.typography.bodySmall)
                        Button(onClick = { notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) }) {
                            Text("Allow Notifications")
                        }
                    }
                }
            }
        }

        if (!canExactAlarm && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
                ) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Rounded.Alarm, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                            Text("Exact Alarms Recommended", fontWeight = FontWeight.SemiBold)
                        }
                        Text("Grant \"Alarms & reminders\" so Azan rings precisely on time even in Doze mode. Alarms auto-reschedule after reboot or timezone changes.", style = MaterialTheme.typography.bodySmall)
                        OutlinedButton(onClick = {
                            runCatching {
                                context.startActivity(Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM))
                            }
                        }) {
                            Text("Open Alarms & Reminders")
                        }
                    }
                }
            }
        }

        // Qibla Compass Card (SensorManager rotation vector / magnetometer)
        item {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("Qibla Compass", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(
                        text = "${"%.1f".format(calculated.qiblaBearingDegrees)}° from true north · $cityName",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    QiblaDial(
                        qiblaBearing = calculated.qiblaBearingDegrees.toFloat(),
                        deviceAzimuth = azimuth,
                        primaryColor = MaterialTheme.colorScheme.primary,
                        goldColor = MaterialTheme.colorScheme.secondary
                    )
                    Text(
                        text = "Move your phone in a figure-8 to calibrate the compass sensor.",
                        fontSize = 11.5.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // OEM Battery Saver Guidance
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 1.dp
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(Icons.Rounded.BatteryAlert, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text("Battery Optimization Tip", fontWeight = FontWeight.SemiBold, fontSize = 13.5.sp)
                        Text(
                            "On Xiaomi, Oppo, Vivo, Huawei, or Samsung phones, allow Quran Kareem to run without battery restrictions so scheduled Azan alarms aren't delayed.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun QiblaDial(
    qiblaBearing: Float,
    deviceAzimuth: Float,
    primaryColor: Color,
    goldColor: Color
) {
    Box(
        modifier = Modifier
            .size(190.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f)),
        contentAlignment = Alignment.Center
    ) {
        Canvas(Modifier.size(172.dp)) {
            val r = size.minDimension / 2f
            drawCircle(color = primaryColor.copy(alpha = 0.22f), radius = r, style = Stroke(width = 3.dp.toPx()))
            // Rotate dial so North stays aligned with real North and needle points toward Makkah.
            rotate(degrees = qiblaBearing - deviceAzimuth) {
                drawLine(
                    color = goldColor,
                    start = center,
                    end = Offset(center.x, center.y - r + 18.dp.toPx()),
                    strokeWidth = 6.dp.toPx(),
                    cap = StrokeCap.Round
                )
                drawCircle(
                    color = primaryColor,
                    radius = 9.dp.toPx(),
                    center = Offset(center.x, center.y - r + 18.dp.toPx())
                )
            }
            drawCircle(color = primaryColor, radius = 6.dp.toPx())
        }
    }
}

@Composable
private fun rememberCompassAzimuth(context: Context): Float {
    var azimuth by remember { mutableFloatStateOf(0f) }
    DisposableEffect(context) {
        val manager = context.getSystemService(SensorManager::class.java)
        val rotationSensor = manager?.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
        if (manager == null || rotationSensor == null) {
            return@DisposableEffect onDispose {}
        }
        val listener = object : SensorEventListener {
            private val matrix = FloatArray(9)
            private val orientation = FloatArray(3)
            override fun onSensorChanged(event: SensorEvent) {
                SensorManager.getRotationMatrixFromVector(matrix, event.values)
                SensorManager.getOrientation(matrix, orientation)
                azimuth = ((Math.toDegrees(orientation[0].toDouble()) + 360.0) % 360.0).toFloat()
            }
            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }
        manager.registerListener(listener, rotationSensor, SensorManager.SENSOR_DELAY_UI)
        onDispose { manager.unregisterListener(listener) }
    }
    return azimuth
}
