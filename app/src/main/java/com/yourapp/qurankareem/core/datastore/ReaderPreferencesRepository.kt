package com.yourapp.qurankareem.core.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.readerDataStore: DataStore<Preferences> by preferencesDataStore(name = "quran_prefs")

enum class MushafLayout(val id: String, val label: String, val linesPerPage: Int, val defaultPageCount: Int) {
    AYAH_LIST("AYAH_LIST", "Ayah-by-Ayah List", 0, 0),
    MADANI_15_LINE("MADANI_15_LINE", "Madani 15-Line (Hafs)", 15, 604),
    INDOPAK_15_LINE("INDOPAK_15_LINE", "IndoPak 15-Line", 15, 611),
    INDOPAK_16_LINE("INDOPAK_16_LINE", "IndoPak 16-Line", 16, 548),
    INDOPAK_13_LINE("INDOPAK_13_LINE", "IndoPak 13-Line", 13, 849),
    INDOPAK_14_LINE("INDOPAK_14_LINE", "IndoPak 14-Line", 14, 640);

    companion object {
        fun fromId(id: String?): MushafLayout = entries.firstOrNull { it.id == id } ?: AYAH_LIST
    }
}

enum class TajweedPaletteId { STANDARD, HIGH_CONTRAST, COLORBLIND, DARK_ADAPTED }
enum class ArabicScript { UTHMANI_HAFS, INDOPAK }
enum class PageSurfaceTheme { WHITE, PARCHMENT, SEPIA, DARK }
enum class AudioResumeBehavior { ASK, AUTO_RESUME, RESTART }
enum class AppThemeMode { SYSTEM, LIGHT, DARK }

data class ReaderPrefs(
    val uiLanguageTag: String = "en",
    val themeMode: AppThemeMode = AppThemeMode.SYSTEM,
    val mushafLayout: MushafLayout = MushafLayout.AYAH_LIST,
    val arabicScript: ArabicScript = ArabicScript.UTHMANI_HAFS,
    val tajweedEnabled: Boolean = true,
    val tajweedPalette: TajweedPaletteId = TajweedPaletteId.STANDARD,
    val arabicFontFamily: String = "uthmani_hafs",
    val translationFontFamily: String = "vazirmatn",
    val tafseerFontFamily: String = "vazirmatn",
    val arabicFontSizeSp: Float = 28f,
    val translationFontSizeSp: Float = 15.5f,
    val tafseerFontSizeSp: Float = 15f,
    val arabicLineHeightMultiplier: Float = 2.15f,
    val showPrimaryTranslation: Boolean = true,
    val showSecondaryTranslation: Boolean = false,
    val primaryTranslationId: String = "ps.abdulwali",
    val secondaryTranslationId: String? = null,
    val tafseerId: String = "ur.ibn_kathir",
    val selectedReciterId: String = "ar.alafasy",
    val audioResumeBehavior: AudioResumeBehavior = AudioResumeBehavior.ASK,
    val pageSurfaceTheme: PageSurfaceTheme = PageSurfaceTheme.PARCHMENT,
    val surahBannerSkinId: String = "emerald",
    val islandHapticsEnabled: Boolean = true,
    val islandMorphSoundEnabled: Boolean = true,
    // Regional prayer defaults: Karachi method + Hanafi Asr
    val prayerMethodId: String = "KARACHI",
    val prayerSchool: String = "HANAFI",
    val cityName: String = "Islamabad, Pakistan",
    val latitude: Double = 33.6844,
    val longitude: Double = 73.0479,
    val azanMask: Int = 0b11111 // Fajr, Dhuhr, Asr, Maghrib, Isha enabled by default
)

@Singleton
class ReaderPreferencesRepository @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private object Keys {
        val UI_LANG = stringPreferencesKey("ui_language_tag")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val MUSHAF_LAYOUT = stringPreferencesKey("mushaf_layout")
        val ARABIC_SCRIPT = stringPreferencesKey("arabic_script")
        val TAJWEED_ENABLED = booleanPreferencesKey("tajweed_enabled")
        val TAJWEED_PALETTE = stringPreferencesKey("tajweed_palette_id")
        val ARABIC_FONT = stringPreferencesKey("arabic_font_family")
        val TRANS_FONT = stringPreferencesKey("translation_font_family")
        val TAFSEER_FONT = stringPreferencesKey("tafseer_font_family")
        val ARABIC_SIZE = floatPreferencesKey("arabic_font_size_sp")
        val TRANS_SIZE = floatPreferencesKey("translation_font_size_sp")
        val TAFSEER_SIZE = floatPreferencesKey("tafseer_font_size_sp")
        val ARABIC_LINE_MULT = floatPreferencesKey("arabic_line_height_multiplier")
        val SHOW_TRANS_1 = booleanPreferencesKey("show_primary_translation")
        val SHOW_TRANS_2 = booleanPreferencesKey("show_secondary_translation")
        val TRANS_1_ID = stringPreferencesKey("primary_translation_id")
        val TRANS_2_ID = stringPreferencesKey("secondary_translation_id")
        val TAFSEER_ID = stringPreferencesKey("tafseer_id")
        val RECITER_ID = stringPreferencesKey("selected_reciter_id")
        val AUDIO_RESUME = stringPreferencesKey("audio_resume_behavior")
        val PAGE_SURFACE = stringPreferencesKey("page_surface_theme")
        val BANNER_SKIN = stringPreferencesKey("surah_banner_skin_id")
        val ISLAND_HAPTICS = booleanPreferencesKey("island_haptics_enabled")
        val ISLAND_SOUND = booleanPreferencesKey("island_morph_sound_enabled")
        val PRAYER_METHOD = stringPreferencesKey("prayer_method_id")
        val PRAYER_SCHOOL = stringPreferencesKey("prayer_school")
        val CITY_NAME = stringPreferencesKey("city_name")
        val LAT_STR = stringPreferencesKey("city_lat")
        val LNG_STR = stringPreferencesKey("city_lng")
        val AZAN_MASK = intPreferencesKey("azan_mask")
    }

    val prefsFlow: Flow<ReaderPrefs> = context.readerDataStore.data.map { p ->
        ReaderPrefs(
            uiLanguageTag = p[Keys.UI_LANG] ?: "en",
            themeMode = runCatching { AppThemeMode.valueOf(p[Keys.THEME_MODE] ?: "SYSTEM") }.getOrDefault(AppThemeMode.SYSTEM),
            mushafLayout = MushafLayout.fromId(p[Keys.MUSHAF_LAYOUT]),
            arabicScript = runCatching { ArabicScript.valueOf(p[Keys.ARABIC_SCRIPT] ?: "UTHMANI_HAFS") }.getOrDefault(ArabicScript.UTHMANI_HAFS),
            tajweedEnabled = p[Keys.TAJWEED_ENABLED] ?: true,
            tajweedPalette = runCatching { TajweedPaletteId.valueOf(p[Keys.TAJWEED_PALETTE] ?: "STANDARD") }.getOrDefault(TajweedPaletteId.STANDARD),
            arabicFontFamily = p[Keys.ARABIC_FONT] ?: "uthmani_hafs",
            translationFontFamily = p[Keys.TRANS_FONT] ?: "vazirmatn",
            tafseerFontFamily = p[Keys.TAFSEER_FONT] ?: "vazirmatn",
            arabicFontSizeSp = p[Keys.ARABIC_SIZE] ?: 28f,
            translationFontSizeSp = p[Keys.TRANS_SIZE] ?: 15.5f,
            tafseerFontSizeSp = p[Keys.TAFSEER_SIZE] ?: 15f,
            arabicLineHeightMultiplier = p[Keys.ARABIC_LINE_MULT] ?: 2.15f,
            showPrimaryTranslation = p[Keys.SHOW_TRANS_1] ?: true,
            showSecondaryTranslation = p[Keys.SHOW_TRANS_2] ?: false,
            primaryTranslationId = p[Keys.TRANS_1_ID] ?: "ps.abdulwali",
            secondaryTranslationId = p[Keys.TRANS_2_ID],
            tafseerId = p[Keys.TAFSEER_ID] ?: "ur.ibn_kathir",
            selectedReciterId = p[Keys.RECITER_ID] ?: "ar.alafasy",
            audioResumeBehavior = runCatching { AudioResumeBehavior.valueOf(p[Keys.AUDIO_RESUME] ?: "ASK") }.getOrDefault(AudioResumeBehavior.ASK),
            pageSurfaceTheme = runCatching { PageSurfaceTheme.valueOf(p[Keys.PAGE_SURFACE] ?: "PARCHMENT") }.getOrDefault(PageSurfaceTheme.PARCHMENT),
            surahBannerSkinId = p[Keys.BANNER_SKIN] ?: "emerald",
            islandHapticsEnabled = p[Keys.ISLAND_HAPTICS] ?: true,
            islandMorphSoundEnabled = p[Keys.ISLAND_SOUND] ?: true,
            prayerMethodId = p[Keys.PRAYER_METHOD] ?: "KARACHI",
            prayerSchool = p[Keys.PRAYER_SCHOOL] ?: "HANAFI",
            cityName = p[Keys.CITY_NAME] ?: "Islamabad, Pakistan",
            latitude = p[Keys.LAT_STR]?.toDoubleOrNull() ?: 33.6844,
            longitude = p[Keys.LNG_STR]?.toDoubleOrNull() ?: 73.0479,
            azanMask = p[Keys.AZAN_MASK] ?: 0b11111
        )
    }

    suspend fun setMushafLayout(layout: MushafLayout) {
        context.readerDataStore.edit { it[Keys.MUSHAF_LAYOUT] = layout.id }
    }

    suspend fun setTajweedEnabled(enabled: Boolean) {
        context.readerDataStore.edit { it[Keys.TAJWEED_ENABLED] = enabled }
    }

    suspend fun setBannerSkin(skinId: String) {
        context.readerDataStore.edit { it[Keys.BANNER_SKIN] = skinId }
    }

    suspend fun setPageSurface(surface: PageSurfaceTheme) {
        context.readerDataStore.edit { it[Keys.PAGE_SURFACE] = surface.name }
    }

    suspend fun setAudioResumeBehavior(behavior: AudioResumeBehavior) {
        context.readerDataStore.edit { it[Keys.AUDIO_RESUME] = behavior.name }
    }

    suspend fun setUiLanguage(tag: String) {
        context.readerDataStore.edit { it[Keys.UI_LANG] = tag }
    }

    suspend fun setArabicScript(script: ArabicScript) {
        context.readerDataStore.edit { it[Keys.ARABIC_SCRIPT] = script.name }
    }

    suspend fun setTajweedPalette(palette: TajweedPaletteId) {
        context.readerDataStore.edit { it[Keys.TAJWEED_PALETTE] = palette.name }
    }

    suspend fun setArabicFontSize(sp: Float) {
        context.readerDataStore.edit { it[Keys.ARABIC_SIZE] = sp }
    }

    suspend fun setTranslationFontSize(sp: Float) {
        context.readerDataStore.edit { it[Keys.TRANS_SIZE] = sp }
    }

    suspend fun setTafseerFontSize(sp: Float) {
        context.readerDataStore.edit { it[Keys.TAFSEER_SIZE] = sp }
    }

    suspend fun setArabicLineHeightMultiplier(mult: Float) {
        context.readerDataStore.edit { it[Keys.ARABIC_LINE_MULT] = mult }
    }

    suspend fun setPrimaryTranslation(id: String) {
        context.readerDataStore.edit { it[Keys.TRANS_1_ID] = id }
    }

    suspend fun setShowSecondaryTranslation(show: Boolean) {
        context.readerDataStore.edit { it[Keys.SHOW_TRANS_2] = show }
    }

    suspend fun setTafseerId(id: String) {
        context.readerDataStore.edit { it[Keys.TAFSEER_ID] = id }
    }

    suspend fun setReciterId(id: String) {
        context.readerDataStore.edit { it[Keys.RECITER_ID] = id }
    }

    suspend fun setPrayerMethod(methodId: String) {
        context.readerDataStore.edit { it[Keys.PRAYER_METHOD] = methodId }
    }

    suspend fun setPrayerSchool(school: String) {
        context.readerDataStore.edit { it[Keys.PRAYER_SCHOOL] = school }
    }

    suspend fun setCity(name: String, lat: Double, lng: Double) {
        context.readerDataStore.edit {
            it[Keys.CITY_NAME] = name
            it[Keys.LAT_STR] = lat.toString()
            it[Keys.LNG_STR] = lng.toString()
        }
    }

    suspend fun setAzanBit(bitIndex: Int, enabled: Boolean) {
        context.readerDataStore.edit { prefs ->
            val current = prefs[Keys.AZAN_MASK] ?: 0b11111
            prefs[Keys.AZAN_MASK] = if (enabled) current or (1 shl bitIndex) else current and (1 shl bitIndex).inv()
        }
    }
}
