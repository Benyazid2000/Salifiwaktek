package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.audio.PlayerState
import com.example.data.localization.AppLanguage
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldLight
import java.util.Locale

@Composable
fun BottomPlayerBar(
    playerState: PlayerState,
    currentLanguage: AppLanguage = AppLanguage.ARABIC,
    onTogglePlayPause: () -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    onStop: () -> Unit = {},
    onRetry: () -> Unit = {},
    onBarClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val surah = playerState.currentSurah ?: return
    val isArabic = currentLanguage == AppLanguage.ARABIC

    val progress = if (playerState.durationMs > 0) {
        (playerState.currentPositionMs.toFloat() / playerState.durationMs.toFloat()).coerceIn(0f, 1f)
    } else {
        0f
    }

    Surface(
        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
        color = EmeraldDark,
        shadowElevation = 8.dp,
        modifier = modifier
            .fillMaxWidth()
            .testTag("bottom_audio_player_bar")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp),
                color = if (playerState.errorMessage != null) MaterialTheme.colorScheme.error else GoldAccent,
                trackColor = Color.White.copy(alpha = 0.2f),
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onBarClick() }
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Surah Name and Reciter / Error status
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .background(
                                if (playerState.errorMessage != null) MaterialTheme.colorScheme.error.copy(alpha = 0.25f)
                                else GoldAccent.copy(alpha = 0.2f),
                                CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        when {
                            playerState.isBuffering -> {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    color = GoldAccent,
                                    strokeWidth = 2.dp
                                )
                            }
                            playerState.errorMessage != null -> {
                                Icon(
                                    imageVector = Icons.Default.ErrorOutline,
                                    contentDescription = null,
                                    tint = Color(0xFFFF8A80),
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            else -> {
                                Icon(
                                    imageVector = Icons.Default.VolumeUp,
                                    contentDescription = null,
                                    tint = GoldLight,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isArabic) "سورة ${surah.arabicName}" else "${surah.frenchName} (${surah.arabicName})",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (playerState.errorMessage != null) {
                                if (isArabic) "تعذر التشغيل • اضغط للإعادة" else "Playback failed • Tap to retry"
                            } else if (playerState.isBuffering) {
                                if (isArabic) "جاري تحميل التلاوة..." else "Loading audio..."
                            } else {
                                "${playerState.currentReciter.nameArabic} • ${formatTime(playerState.currentPositionMs)} / ${formatTime(playerState.durationMs)}"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = if (playerState.errorMessage != null) Color(0xFFFFB4AB) else GoldLight,
                            fontSize = 11.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                // Controls (Prev, Play/Pause or Retry, Next, Close) with 48dp targets
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onPrevious,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.SkipPrevious,
                            contentDescription = if (isArabic) "السابق" else "Previous",
                            tint = Color.White
                        )
                    }

                    IconButton(
                        onClick = {
                            if (playerState.errorMessage != null) onRetry() else onTogglePlayPause()
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .padding(4.dp)
                            .background(GoldAccent, CircleShape)
                            .testTag("mini_player_play_pause")
                    ) {
                        Icon(
                            imageVector = when {
                                playerState.errorMessage != null -> Icons.Default.Refresh
                                playerState.isPlaying -> Icons.Default.Pause
                                else -> Icons.Default.PlayArrow
                            },
                            contentDescription = when {
                                playerState.errorMessage != null -> if (isArabic) "إعادة" else "Retry"
                                playerState.isPlaying -> if (isArabic) "إيقاف مؤقت" else "Pause"
                                else -> if (isArabic) "تشغيل" else "Play"
                            },
                            tint = EmeraldDark,
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    IconButton(
                        onClick = onNext,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.SkipNext,
                            contentDescription = if (isArabic) "التالي" else "Next",
                            tint = Color.White
                        )
                    }

                    IconButton(
                        onClick = onStop,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("mini_player_close")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = if (isArabic) "إغلاق المشغل" else "Close Player",
                            tint = Color.White.copy(alpha = 0.8f),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

private fun formatTime(millis: Long): String {
    if (millis <= 0) return "00:00"
    val totalSeconds = millis / 1000
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return String.format(Locale.getDefault(), "%02d:%02d", minutes, seconds)
}
