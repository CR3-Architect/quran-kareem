package com.yourapp.qurankareem.feature.audio.presentation

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.RepeatOne
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yourapp.qurankareem.core.audio.IslandFeedbackHelper
import kotlin.math.abs
import kotlin.math.sin

enum class RepeatMode(val label: String) {
    ONCE("Play surah once"),
    SURAH("Repeat surah"),
    AYAH("Repeat this Ayah"),
    AYAH_3X("Each Ayah 3 times")
}

data class AudioPlayerUiState(
    val surahNumber: Int = 1,
    val surahName: String = "Al-Faatiha",
    val surahArabicName: String = "سُورَةُ ٱلْفَاتِحَةِ",
    val reciterName: String = "Mishary Rashid Alafasy",
    val currentAyah: Int = 1,
    val totalAyahs: Int = 7,
    val positionMs: Long = 0L,
    val durationMs: Long = 44_000L,
    val isPlaying: Boolean = false,
    val repeatMode: RepeatMode = RepeatMode.ONCE,
    val isMinimized: Boolean = true
)

private val IslandGreen = Color(0xFF6FD39B)
private val IslandDeep = Color(0xFF142D22)

/**
 * Native Compose floating Dynamic Island Quran audio player:
 * - Layered artwork badge with duotone open-Quran glyph + white play/pause pip.
 * - Slim minimized pill (play ring + 5-bar waveform, NO ayah count when minimized).
 * - NO playback-speed button.
 * - Recitation-safe morph sound & haptics via [IslandFeedbackHelper].
 * - Respects Android's animator duration scale (reduced motion).
 */
@Composable
fun QuranIslandPlayer(
    state: AudioPlayerUiState,
    hapticsEnabled: Boolean,
    morphSoundEnabled: Boolean,
    onToggleMinimized: (Boolean) -> Unit,
    onTogglePlay: () -> Unit,
    onPrevAyah: () -> Unit,
    onNextAyah: () -> Unit,
    onCycleRepeat: () -> Unit,
    onSeek: (Float) -> Unit,
    onOpenReciters: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val view = LocalView.current
    val reducedMotion = remember(context) { IslandFeedbackHelper.isReducedMotionEnabled(context) }

    val width by animateDpAsState(
        targetValue = if (state.isMinimized) 96.dp else 360.dp,
        animationSpec = if (reducedMotion) tween(0) else spring(dampingRatio = 0.78f, stiffness = 420f),
        label = "island_w"
    )
    val height by animateDpAsState(
        targetValue = if (state.isMinimized) 32.dp else 166.dp,
        animationSpec = if (reducedMotion) tween(0) else spring(dampingRatio = 0.8f, stiffness = 420f),
        label = "island_h"
    )
    val radius by animateDpAsState(
        targetValue = if (state.isMinimized) 16.dp else 34.dp,
        animationSpec = if (reducedMotion) tween(0) else tween(260),
        label = "island_r"
    )
    val progress = (state.positionMs.toFloat() / state.durationMs.coerceAtLeast(1L).toFloat()).coerceIn(0f, 1f)
    val animatedProgress by animateFloatAsState(targetValue = progress, label = "island_prog")

    fun setMinimized(min: Boolean) {
        if (min != state.isMinimized) {
            IslandFeedbackHelper.triggerMorphFeedback(
                context = context,
                view = view,
                minimising = min,
                isRecitationPlaying = state.isPlaying,
                hapticsEnabled = hapticsEnabled,
                morphSoundEnabled = morphSoundEnabled
            )
            onToggleMinimized(min)
        }
    }

    Box(
        modifier = modifier
            .width(width)
            .height(height)
            .clip(RoundedCornerShape(radius))
            .background(
                if (state.isMinimized) {
                    Brush.linearGradient(listOf(Color.Black, Color.Black))
                } else {
                    Brush.radialGradient(
                        colors = listOf(Color(0xFF12452F), Color(0xFF071711), Color.Black),
                        center = Offset(100f, 520f),
                        radius = 520f
                    )
                }
            )
            .border(1.dp, Color.White.copy(alpha = 0.09f), RoundedCornerShape(radius))
    ) {
        AnimatedContent(
            targetState = state.isMinimized,
            transitionSpec = {
                if (reducedMotion) fadeIn(tween(0)) togetherWith fadeOut(tween(0))
                else fadeIn(tween(180, delayMillis = 80)) togetherWith fadeOut(tween(100))
            },
            label = "island_body"
        ) { isMin ->
            if (isMin) {
                // Slim minimized pill: play ring + 5-bar waveform (NO ayah count!)
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .clickable { setMinimized(false) }
                        .padding(start = 4.dp, end = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .clip(CircleShape)
                            .clickable { onTogglePlay() },
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(Modifier.fillMaxSize()) {
                            drawCircle(color = IslandGreen.copy(alpha = 0.22f), style = Stroke(width = 2.dp.toPx()))
                            drawArc(
                                color = IslandGreen,
                                startAngle = -90f,
                                sweepAngle = 360f * animatedProgress,
                                useCenter = false,
                                style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
                            )
                        }
                        Icon(
                            imageVector = if (state.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = if (state.isPlaying) "Pause" else "Play",
                            tint = IslandGreen,
                            modifier = Modifier.size(13.dp)
                        )
                    }
                    MiniWaveform(isPlaying = state.isPlaying, modifier = Modifier.width(44.dp).height(14.dp))
                }
            } else {
                // Expanded control card (NO speed button!)
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 18.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        LayeredQuranBadge(isPlaying = state.isPlaying)
                        Spacer(Modifier.width(10.dp))
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { onOpenReciters() }
                        ) {
                            Text(
                                text = "${state.surahName}  ${state.surahArabicName}",
                                color = Color.White,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = state.reciterName,
                                color = Color(0xFF8B9096),
                                fontSize = 11.5.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(IslandDeep)
                                .border(1.dp, IslandGreen.copy(alpha = 0.2f), RoundedCornerShape(50))
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = "${state.currentAyah}/${state.totalAyahs}",
                                color = IslandGreen,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }

                    // Seekbar
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(formatMs(state.positionMs), color = Color(0xFF9AA0A6), fontSize = 11.sp)
                        Slider(
                            value = progress,
                            onValueChange = onSeek,
                            modifier = Modifier.weight(1f).height(20.dp),
                            colors = SliderDefaults.colors(
                                thumbColor = Color.White,
                                activeTrackColor = IslandGreen,
                                inactiveTrackColor = Color(0xFF2A2C2F)
                            )
                        )
                        Text(formatMs(state.durationMs), color = Color(0xFF9AA0A6), fontSize = 11.sp)
                    }

                    // Balanced transport controls: Repeat left | Prev/Play/Next centered | Minimize right
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = onCycleRepeat, modifier = Modifier.size(34.dp)) {
                            Icon(
                                imageVector = if (state.repeatMode == RepeatMode.AYAH) Icons.Rounded.RepeatOne else Icons.Rounded.Repeat,
                                contentDescription = state.repeatMode.label,
                                tint = if (state.repeatMode == RepeatMode.ONCE) Color(0xFF767C84) else IslandGreen,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            IconButton(onClick = onPrevAyah, modifier = Modifier.size(34.dp)) {
                                Icon(Icons.Rounded.SkipPrevious, contentDescription = "Previous", tint = Color.White, modifier = Modifier.size(22.dp))
                            }
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(IslandGreen.copy(alpha = 0.16f))
                                    .border(1.dp, IslandGreen.copy(alpha = 0.28f), CircleShape)
                                    .clickable { onTogglePlay() },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (state.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                    contentDescription = if (state.isPlaying) "Pause" else "Play",
                                    tint = IslandGreen,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            IconButton(onClick = onNextAyah, modifier = Modifier.size(34.dp)) {
                                Icon(Icons.Rounded.SkipNext, contentDescription = "Next", tint = Color.White, modifier = Modifier.size(22.dp))
                            }
                        }
                        IconButton(onClick = { setMinimized(true) }, modifier = Modifier.size(34.dp)) {
                            Icon(Icons.Rounded.KeyboardArrowUp, contentDescription = "Minimise", tint = Color(0xFF767C84), modifier = Modifier.size(22.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LayeredQuranBadge(isPlaying: Boolean) {
    Box(modifier = Modifier.size(38.dp)) {
        // Back stacked card
        Box(
            modifier = Modifier
                .size(28.dp)
                .align(Alignment.BottomStart)
                .offset(x = 2.dp, y = (-2).dp)
                .clip(RoundedCornerShape(7.dp))
                .background(Color.White.copy(alpha = 0.10f))
        )
        // Front card with crisp open-Quran glyph
        Box(
            modifier = Modifier
                .size(28.dp)
                .align(Alignment.TopEnd)
                .offset(x = (-2).dp, y = 2.dp)
                .clip(RoundedCornerShape(7.dp))
                .background(Color.White.copy(alpha = 0.20f)),
            contentAlignment = Alignment.Center
        ) {
            Canvas(Modifier.size(16.dp)) {
                val w = size.width
                val h = size.height
                drawRoundRect(
                    color = Color.White.copy(alpha = 0.78f),
                    topLeft = Offset(0f, h * 0.15f),
                    size = Size(w * 0.44f, h * 0.72f),
                    cornerRadius = CornerRadius(2.dp.toPx())
                )
                drawRoundRect(
                    color = Color.White.copy(alpha = 0.96f),
                    topLeft = Offset(w * 0.56f, h * 0.15f),
                    size = Size(w * 0.44f, h * 0.72f),
                    cornerRadius = CornerRadius(2.dp.toPx())
                )
            }
        }
        // Bottom-right white circular play/pause pip
        Box(
            modifier = Modifier
                .size(15.dp)
                .align(Alignment.BottomEnd)
                .clip(CircleShape)
                .background(Color.White),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                contentDescription = null,
                tint = Color(0xFF111513),
                modifier = Modifier.size(10.dp)
            )
        }
    }
}

@Composable
private fun MiniWaveform(isPlaying: Boolean, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val bars = 5
        val step = size.width / bars
        val barW = step * 0.52f
        for (i in 0 until bars) {
            val amp = if (isPlaying) 0.35f + 0.55f * abs(sin(i * 1.4f + 0.6f)) else 0.26f
            val h = (size.height * amp).coerceAtLeast(barW)
            drawRoundRect(
                color = IslandGreen,
                topLeft = Offset(i * step + (step - barW) / 2f, (size.height - h) / 2f),
                size = Size(barW, h),
                cornerRadius = CornerRadius(barW / 2f)
            )
        }
    }
}

private fun formatMs(ms: Long): String {
    val totalSec = (ms / 1000).coerceAtLeast(0)
    return "%d:%02d".format(totalSec / 60, totalSec % 60)
}
