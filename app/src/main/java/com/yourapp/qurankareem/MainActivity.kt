package com.yourapp.qurankareem

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.lifecycleScope
import com.yourapp.qurankareem.core.database.localstate.LocalStateDatabase
import com.yourapp.qurankareem.core.datastore.MushafLayout
import com.yourapp.qurankareem.core.datastore.ReaderPrefs
import com.yourapp.qurankareem.core.datastore.ReaderPreferencesRepository
import com.yourapp.qurankareem.core.designsystem.QuranKareemTheme
import com.yourapp.qurankareem.feature.audio.presentation.AudioPlayerUiState
import com.yourapp.qurankareem.feature.audio.presentation.QuranIslandPlayer
import com.yourapp.qurankareem.feature.audio.presentation.RepeatMode
import com.yourapp.qurankareem.feature.dua_azkar.presentation.DuaAzkarScreen
import com.yourapp.qurankareem.feature.home.presentation.HomeScreen
import com.yourapp.qurankareem.feature.home.presentation.HomeUiState
import com.yourapp.qurankareem.feature.masail_hadith.presentation.MasailHadithScreen
import com.yourapp.qurankareem.feature.materials.presentation.MaterialDestination
import com.yourapp.qurankareem.feature.materials.presentation.MaterialsScreen
import com.yourapp.qurankareem.feature.prayer_azan.presentation.PrayerAzanScreen
import com.yourapp.qurankareem.feature.quran.presentation.AyahListReaderScreen
import com.yourapp.qurankareem.feature.quran.presentation.AyahReaderItem
import com.yourapp.qurankareem.feature.quran.presentation.MushafReaderScreen
import com.yourapp.qurankareem.feature.quran.presentation.SurahReaderHeaderState
import com.yourapp.qurankareem.feature.settings.presentation.SettingsScreen
import com.yourapp.qurankareem.feature.settings.presentation.sheets.BackupInfoSheet
import com.yourapp.qurankareem.feature.settings.presentation.sheets.CreditsLicensesSheet
import com.yourapp.qurankareem.feature.settings.presentation.sheets.EditionsPickerSheet
import com.yourapp.qurankareem.feature.settings.presentation.sheets.ReciterPickerSheet
import com.yourapp.qurankareem.feature.settings.presentation.sheets.SkinsPickerSection
import com.yourapp.qurankareem.feature.settings.presentation.sheets.TypographySheet
import com.yourapp.qurankareem.feature.translation_tafseer.presentation.TafseerScreen
import com.yourapp.qurankareem.ui.components.FloatingPillBottomBar
import com.yourapp.qurankareem.ui.components.TopLevelTab
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject

private enum class SettingsSheetType {
    TYPOGRAPHY, EDITIONS, RECITERS, SKINS, BACKUP, CREDITS
}

/**
 * Single-Activity Compose host wired around the 4-tab Telegram-style floating pill bar:
 * Home · Quran · Materials (Prayer/Azan, Tafseer, Dua/Azkar, Masail/Hadith) · Settings,
 * with the floating Dynamic Island Quran audio player anchored at the top center.
 */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    @Inject lateinit var prefsRepo: ReaderPreferencesRepository
    @Inject lateinit var localStateDb: LocalStateDatabase

    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val prefs by prefsRepo.prefsFlow.collectAsState(initial = ReaderPrefs())
            var selectedTab by remember { mutableStateOf(TopLevelTab.HOME) }
            var activeMaterial by remember { mutableStateOf<MaterialDestination?>(null) }
            var duaStartOnTasbih by remember { mutableStateOf(false) }
            var activeSheet by remember { mutableStateOf<SettingsSheetType?>(null) }
            var playerState by remember { mutableStateOf(AudioPlayerUiState()) }
            var activeTafseerRef by remember { mutableStateOf(1 to 1) }
            val bookmarkedAyahs = remember { mutableStateListOf<Int>() }

            // Starter Surah Al-Faatiha header & items bound to the single canonical state.
            val activeHeader = remember {
                SurahReaderHeaderState(
                    surahNumber = 1,
                    arabicName = "سُورَةُ ٱلْفَاتِحَةِ",
                    transliteratedName = "Al-Faatiha",
                    englishMeaning = "The Opening",
                    revelationType = "MECCAN",
                    ayahCount = 7,
                    pageNumber = 1,
                    juzNumber = 1,
                    hizbNumber = 1
                )
            }
            val starterAyahs = remember(bookmarkedAyahs.toList()) {
                listOf(
                    AyahReaderItem(
                        surahNumber = 1, ayahNumber = 1, juzNumber = 1, hizbNumber = 1, pageMadani = 1,
                        textPlain = "بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ",
                        textTajweed = "[m2]بِسْمِ[/m2] [tk]ٱللَّهِ[/tk] [gn]ٱلرَّحْمَٰنِ[/gn] [m2]ٱلرَّحِيمِ[/m2]",
                        textIndoPakPlain = "بِسْمِ اللّٰهِ الرَّحْمٰنِ الرَّحِيْمِ",
                        primaryTranslation = "In the name of Allah, the Entirely Merciful, the Especially Merciful.",
                        primaryTranslationLabel = "Starter preview · install full translation pack in Settings",
                        isBookmarked = 1 in bookmarkedAyahs
                    ),
                    AyahReaderItem(
                        surahNumber = 1, ayahNumber = 2, juzNumber = 1, hizbNumber = 1, pageMadani = 1,
                        textPlain = "ٱلْحَمْدُ لِلَّهِ رَبِّ ٱلْعَٰلَمِينَ",
                        textTajweed = "[hw]ٱلْحَمْدُ[/hw] لِلَّهِ [tk]رَبِّ[/tk] ٱلْعَٰلَمِينَ",
                        textIndoPakPlain = "اَلْحَمْدُ لِلّٰهِ رَبِّ الْعٰلَمِيْنَ",
                        primaryTranslation = "[All] praise is [due] to Allah, Lord of the worlds.",
                        primaryTranslationLabel = "Starter preview · install full translation pack in Settings",
                        isBookmarked = 2 in bookmarkedAyahs
                    ),
                    AyahReaderItem(
                        surahNumber = 1, ayahNumber = 7, juzNumber = 1, hizbNumber = 1, pageMadani = 1,
                        textPlain = "صِرَٰطَ ٱلَّذِينَ أَنْعَمْتَ عَلَيْهِمْ غَيْرِ ٱلْمَغْضُوبِ عَلَيْهِمْ وَلَا ٱلضَّآلِّينَ",
                        textTajweed = "[tk]صِرَٰطَ[/tk] ٱلَّذِينَ أَنْعَمْتَ عَلَيْهِمْ غَيْرِ ٱلْمَغْضُوبِ عَلَيْهِمْ وَلَا [m6]ٱلضَّآلِّينَ[/m6]",
                        textIndoPakPlain = "صِرَاطَ الَّذِيْنَ اَنْعَمْتَ عَلَيْهِمْ غَيْرِ الْمَغْضُوْبِ عَلَيْهِمْ وَلَا الضَّاۤلِّيْنَ",
                        primaryTranslation = "The path of those upon whom You have bestowed favor, not of those who have earned anger or of those who are astray.",
                        primaryTranslationLabel = "Starter preview · install full translation pack in Settings",
                        isBookmarked = 7 in bookmarkedAyahs
                    )
                )
            }

            QuranKareemTheme(themeMode = prefs.themeMode) {
                Scaffold(
                    bottomBar = {
                        FloatingPillBottomBar(
                            selectedTab = selectedTab,
                            onSelect = {
                                selectedTab = it
                                activeMaterial = null
                                duaStartOnTasbih = false
                            }
                        )
                    }
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(top = innerPadding.calculateTopPadding())
                    ) {
                        when (selectedTab) {
                            TopLevelTab.HOME -> {
                                HomeScreen(
                                    state = HomeUiState(
                                        cityName = prefs.cityName,
                                        hasResumeListening = playerState.positionMs > 0L,
                                        resumeListeningLabel = "${playerState.surahName} · Ayah ${playerState.currentAyah}"
                                    ),
                                    onContinueReading = { selectedTab = TopLevelTab.QURAN },
                                    onResumeListening = {
                                        playerState = playerState.copy(isMinimized = false, isPlaying = true)
                                    },
                                    onOpenQibla = {
                                        selectedTab = TopLevelTab.MATERIALS
                                        activeMaterial = MaterialDestination.PRAYER_AZAN
                                    },
                                    onOpenTasbih = {
                                        duaStartOnTasbih = true
                                        selectedTab = TopLevelTab.MATERIALS
                                        activeMaterial = MaterialDestination.DUA_AZKAR
                                    },
                                    onOpenAzkar = {
                                        duaStartOnTasbih = false
                                        selectedTab = TopLevelTab.MATERIALS
                                        activeMaterial = MaterialDestination.DUA_AZKAR
                                    },
                                    onOpenBookmarks = { selectedTab = TopLevelTab.QURAN }
                                )
                            }
                            TopLevelTab.QURAN -> {
                                if (prefs.mushafLayout == MushafLayout.AYAH_LIST) {
                                    AyahListReaderScreen(
                                        header = activeHeader,
                                        ayahs = starterAyahs,
                                        prefs = prefs,
                                        activeAyahNumber = if (playerState.isPlaying) playerState.currentAyah else null,
                                        onSwitchToMushaf = {
                                            lifecycleScope.launch { prefsRepo.setMushafLayout(MushafLayout.MADANI_15_LINE) }
                                        },
                                        onToggleTajweed = {
                                            lifecycleScope.launch { prefsRepo.setTajweedEnabled(!prefs.tajweedEnabled) }
                                        },
                                        onPlayAyah = { ayahNum ->
                                            playerState = playerState.copy(
                                                currentAyah = ayahNum,
                                                isPlaying = true,
                                                isMinimized = false
                                            )
                                        },
                                        onOpenTafseer = { ayahNum ->
                                            activeTafseerRef = activeHeader.surahNumber to ayahNum
                                            selectedTab = TopLevelTab.MATERIALS
                                            activeMaterial = MaterialDestination.TAFSEER
                                        },
                                        onToggleBookmark = { ayahNum ->
                                            if (ayahNum in bookmarkedAyahs) bookmarkedAyahs.remove(ayahNum)
                                            else bookmarkedAyahs.add(ayahNum)
                                        },
                                        onAddNote = { /* Opens local_state.db note editor sheet */ },
                                        onOpenQuickSettings = { activeSheet = SettingsSheetType.TYPOGRAPHY }
                                    )
                                } else {
                                    MushafReaderScreen(
                                        selectedLayout = prefs.mushafLayout,
                                        initialPageNumber = activeHeader.pageNumber,
                                        pageSurfaceTheme = prefs.pageSurfaceTheme,
                                        bannerSkinId = prefs.surahBannerSkinId,
                                        tajweedEnabled = prefs.tajweedEnabled,
                                        tajweedPaletteId = prefs.tajweedPalette,
                                        activeSurahName = activeHeader.transliteratedName,
                                        activeJuz = activeHeader.juzNumber,
                                        activeHizb = activeHeader.hizbNumber,
                                        onSelectLayout = { layout ->
                                            lifecycleScope.launch { prefsRepo.setMushafLayout(layout) }
                                        },
                                        onPageChanged = { /* Persist LAST_READ_MUSHAF to local_state.db */ },
                                        pageLinesProvider = { _, _ -> emptyList() }
                                    )
                                }
                            }
                            TopLevelTab.MATERIALS -> {
                                when (activeMaterial) {
                                    null -> MaterialsScreen(onOpen = { activeMaterial = it })
                                    MaterialDestination.PRAYER_AZAN -> PrayerAzanScreen(
                                        cityName = prefs.cityName,
                                        latitude = prefs.latitude,
                                        longitude = prefs.longitude,
                                        methodId = prefs.prayerMethodId,
                                        school = prefs.prayerSchool,
                                        azanMask = prefs.azanMask,
                                        onSelectCity = { city ->
                                            lifecycleScope.launch { prefsRepo.setCity(city.name, city.latitude, city.longitude) }
                                        },
                                        onSelectMethod = { m ->
                                            lifecycleScope.launch { prefsRepo.setPrayerMethod(m) }
                                        },
                                        onSelectSchool = { s ->
                                            lifecycleScope.launch { prefsRepo.setPrayerSchool(s) }
                                        },
                                        onToggleAzanBit = { bit, enabled ->
                                            lifecycleScope.launch { prefsRepo.setAzanBit(bit, enabled) }
                                        },
                                        onBack = { activeMaterial = null }
                                    )
                                    MaterialDestination.TAFSEER -> TafseerScreen(
                                        selectedTafseerId = prefs.tafseerId,
                                        tafseerFontSizeSp = prefs.tafseerFontSizeSp,
                                        surahNumber = activeTafseerRef.first,
                                        ayahNumber = activeTafseerRef.second,
                                        onSelectTafseer = { id ->
                                            lifecycleScope.launch { prefsRepo.setTafseerId(id) }
                                        },
                                        onBack = { activeMaterial = null }
                                    )
                                    MaterialDestination.DUA_AZKAR -> DuaAzkarScreen(
                                        startOnTasbih = duaStartOnTasbih,
                                        onBack = {
                                            duaStartOnTasbih = false
                                            activeMaterial = null
                                        }
                                    )
                                    MaterialDestination.MASAIL_HADITH -> MasailHadithScreen(
                                        onBack = { activeMaterial = null }
                                    )
                                }
                            }
                            TopLevelTab.SETTINGS -> {
                                SettingsScreen(
                                    prefs = prefs,
                                    onOpenNotifications = {
                                        activeMaterial = MaterialDestination.PRAYER_AZAN
                                        selectedTab = TopLevelTab.MATERIALS
                                    },
                                    onOpenTypography = { activeSheet = SettingsSheetType.TYPOGRAPHY },
                                    onOpenEditions = { activeSheet = SettingsSheetType.EDITIONS },
                                    onOpenReciters = { activeSheet = SettingsSheetType.RECITERS },
                                    onOpenSkins = { activeSheet = SettingsSheetType.SKINS },
                                    onOpenBackup = { activeSheet = SettingsSheetType.BACKUP },
                                    onOpenCredits = { activeSheet = SettingsSheetType.CREDITS }
                                )
                            }
                        }

                        // Floating Dynamic Island Quran Audio Player overlay at top center
                        QuranIslandPlayer(
                            state = playerState,
                            hapticsEnabled = prefs.islandHapticsEnabled,
                            morphSoundEnabled = prefs.islandMorphSoundEnabled,
                            onToggleMinimized = { min -> playerState = playerState.copy(isMinimized = min) },
                            onTogglePlay = { playerState = playerState.copy(isPlaying = !playerState.isPlaying) },
                            onPrevAyah = {
                                playerState = playerState.copy(currentAyah = (playerState.currentAyah - 1).coerceAtLeast(1))
                            },
                            onNextAyah = {
                                playerState = playerState.copy(currentAyah = (playerState.currentAyah + 1).coerceAtMost(playerState.totalAyahs))
                            },
                            onCycleRepeat = {
                                val next = RepeatMode.entries[(playerState.repeatMode.ordinal + 1) % RepeatMode.entries.size]
                                playerState = playerState.copy(repeatMode = next)
                            },
                            onSeek = { frac ->
                                playerState = playerState.copy(positionMs = (frac * playerState.durationMs).toLong())
                            },
                            onOpenReciters = { activeSheet = SettingsSheetType.RECITERS },
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .statusBarsPadding()
                                .padding(top = 8.dp)
                        )
                    }
                }

                // Material 3 bottom sheets for Settings
                activeSheet?.let { sheet ->
                    ModalBottomSheet(onDismissRequest = { activeSheet = null }) {
                        when (sheet) {
                            SettingsSheetType.TYPOGRAPHY -> TypographySheet(
                                prefs = prefs,
                                onSelectLayout = { lifecycleScope.launch { prefsRepo.setMushafLayout(it) } },
                                onSelectScript = { lifecycleScope.launch { prefsRepo.setArabicScript(it) } },
                                onToggleTajweed = { lifecycleScope.launch { prefsRepo.setTajweedEnabled(it) } },
                                onSelectPalette = { lifecycleScope.launch { prefsRepo.setTajweedPalette(it) } },
                                onChangeArabicSize = { lifecycleScope.launch { prefsRepo.setArabicFontSize(it) } },
                                onChangeTranslationSize = { lifecycleScope.launch { prefsRepo.setTranslationFontSize(it) } },
                                onChangeTafseerSize = { lifecycleScope.launch { prefsRepo.setTafseerFontSize(it) } },
                                onChangeLineMultiplier = { lifecycleScope.launch { prefsRepo.setArabicLineHeightMultiplier(it) } }
                            )
                            SettingsSheetType.EDITIONS -> EditionsPickerSheet(
                                prefs = prefs,
                                onSelectUiLanguage = { lifecycleScope.launch { prefsRepo.setUiLanguage(it) } },
                                onSelectPrimaryTranslation = { lifecycleScope.launch { prefsRepo.setPrimaryTranslation(it) } },
                                onToggleSecondaryTranslation = { lifecycleScope.launch { prefsRepo.setShowSecondaryTranslation(it) } }
                            )
                            SettingsSheetType.RECITERS -> ReciterPickerSheet(
                                prefs = prefs,
                                onSelectReciter = { lifecycleScope.launch { prefsRepo.setReciterId(it) } },
                                onSelectResumeBehavior = { lifecycleScope.launch { prefsRepo.setAudioResumeBehavior(it) } }
                            )
                            SettingsSheetType.SKINS -> SkinsPickerSection(
                                prefs = prefs,
                                onSelectSkin = { lifecycleScope.launch { prefsRepo.setBannerSkin(it) } },
                                onSelectSurface = { lifecycleScope.launch { prefsRepo.setPageSurface(it) } }
                            )
                            SettingsSheetType.BACKUP -> BackupInfoSheet()
                            SettingsSheetType.CREDITS -> CreditsLicensesSheet()
                        }
                    }
                }
            }
        }
    }

    override fun onStop() {
        super.onStop()
        // Section B.5: Safe SQLite WAL checkpoint on app stop for consistent Auto Backup snapshots.
        lifecycleScope.launch {
            localStateDb.safeWalCheckpoint()
        }
    }
}
