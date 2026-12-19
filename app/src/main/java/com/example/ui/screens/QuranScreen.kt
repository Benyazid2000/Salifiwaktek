package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.audio.PlayerState
import com.example.data.localization.AppLanguage
import com.example.data.localization.LocalizedStrings
import com.example.data.model.Reciter
import com.example.data.model.RevelationType
import com.example.data.model.Surah
import com.example.ui.components.AppLogoBadge
import com.example.ui.components.KeyboardLanguageToggleBadge
import com.example.ui.components.LanguageSwitcherButton
import com.example.ui.components.VirtualKeyboardRibbon
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldLight

@Composable
fun QuranScreen(
    surahs: List<Surah>,
    playerState: PlayerState,
    searchQuery: String,
    revelationFilter: RevelationType?,
    strings: LocalizedStrings,
    currentLanguage: AppLanguage,
    onSearchChange: (String) -> Unit,
    onFilterChange: (RevelationType?) -> Unit,
    onSurahClick: (Surah) -> Unit,
    onPlaySurah: (Surah) -> Unit,
    onTogglePlayPause: () -> Unit,
    onSelectReciter: (Reciter) -> Unit,
    onClearError: () -> Unit = {},
    onPrivacyPolicyClick: () -> Unit = {},
    onToggleLanguage: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val isArabic = currentLanguage == AppLanguage.ARABIC
    var showReciterDialog by remember { mutableStateOf(false) }

    // Keyboard language state & Virtual keyboard expansion
    var keyboardInputLang by remember(currentLanguage) { mutableStateOf(currentLanguage) }
    var isKeyboardExpanded by remember { mutableStateOf(false) }

    val quickSurahsArabic = listOf("الفاتحة", "البقرة", "يس", "الكهف", "الرحمن", "الملك", "الإخلاص", "الفلق", "الناس")
    val quickSurahsEnglish = listOf("Fatiha", "Baqarah", "Ya-Sin", "Kahf", "Rahman", "Mulk", "Ikhlas", "Falaq", "Nas")

    val focusManager = androidx.compose.ui.platform.LocalFocusManager.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(top = 16.dp, start = 16.dp, end = 16.dp)
    ) {
        // Top Brand & Language Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            AppLogoBadge(
                currentLanguage = currentLanguage,
                modifier = Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .clickable { onPrivacyPolicyClick() }
            )
            LanguageSwitcherButton(
                currentLanguage = currentLanguage,
                onToggleLanguage = onToggleLanguage,
                testTag = "quran_language_toggle_button"
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Screen Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                Text(
                    text = strings.quranTitle,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = strings.quranSubtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // Reciter selector button
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(16.dp))
                    .clickable { showReciterDialog = true }
                    .testTag("reciter_picker_button")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Mic,
                        contentDescription = null,
                        tint = EmeraldPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = playerState.currentReciter.nameArabic,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Search bar with Keyboard Language Toggle [ AR | EN ]
        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchChange,
            placeholder = {
                Text(if (keyboardInputLang == AppLanguage.ARABIC) "ابحث بالعربية أو بالإنجليزية..." else "Search in Arabic or English...")
            },
            leadingIcon = {
                Icon(imageVector = Icons.Default.Search, contentDescription = "Search")
            },
            trailingIcon = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchChange("") }) {
                            Icon(imageVector = Icons.Default.Clear, contentDescription = "Clear", modifier = Modifier.size(18.dp))
                        }
                    }
                    KeyboardLanguageToggleBadge(
                        activeLanguage = keyboardInputLang,
                        onLanguageChange = { keyboardInputLang = it },
                        isKeyboardExpanded = isKeyboardExpanded,
                        onToggleKeyboardExpanded = { isKeyboardExpanded = !isKeyboardExpanded }
                    )
                }
            },
            singleLine = true,
            keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                imeAction = androidx.compose.ui.text.input.ImeAction.Search
            ),
            keyboardActions = androidx.compose.foundation.text.KeyboardActions(
                onSearch = { focusManager.clearFocus() }
            ),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("quran_search_field")
        )

        // Virtual Keyboard Ribbon (Arabic / English)
        AnimatedVisibility(
            visible = isKeyboardExpanded,
            enter = expandVertically(),
            exit = shrinkVertically()
        ) {
            VirtualKeyboardRibbon(
                activeLanguage = keyboardInputLang,
                quickSuggestions = if (keyboardInputLang == AppLanguage.ARABIC) quickSurahsArabic else quickSurahsEnglish,
                onSuggestionClick = { onSearchChange(it) },
                onLetterClick = { onSearchChange(searchQuery + it) },
                onBackspace = {
                    if (searchQuery.isNotEmpty()) {
                        onSearchChange(searchQuery.dropLast(1))
                    }
                },
                onClear = { onSearchChange("") }
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Filter chips (All, Makki, Madani)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = revelationFilter == null,
                onClick = { onFilterChange(null) },
                label = { Text("${strings.allSurahs} (${surahs.size})") },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = EmeraldPrimary,
                    selectedLabelColor = Color.White
                )
            )

            FilterChip(
                selected = revelationFilter == RevelationType.MAKKI,
                onClick = { onFilterChange(RevelationType.MAKKI) },
                label = { Text(strings.makki) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = EmeraldPrimary,
                    selectedLabelColor = Color.White
                )
            )

            FilterChip(
                selected = revelationFilter == RevelationType.MADANI,
                onClick = { onFilterChange(RevelationType.MADANI) },
                label = { Text(strings.madani) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = EmeraldPrimary,
                    selectedLabelColor = Color.White
                )
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Visible Audio Streaming Error Banner with Retry / Dismiss
        playerState.errorMessage?.let { errMsg ->
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.errorContainer,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp)
                    .testTag("quran_audio_error_banner")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isArabic) errMsg else "Unable to play recitation. Please check internet connection.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.weight(1f)
                    )
                    androidx.compose.material3.TextButton(
                        onClick = {
                            onClearError()
                            val target = playerState.currentSurah ?: surahs.firstOrNull()
                            target?.let { onPlaySurah(it) }
                        }
                    ) {
                        Text(if (isArabic) "إعادة المحاولة" else "Retry", fontWeight = FontWeight.Bold)
                    }
                    IconButton(onClick = onClearError) {
                        Icon(
                            imageVector = Icons.Default.Clear,
                            contentDescription = if (isArabic) "إغلاق" else "Dismiss",
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }

        // Empty State if search/filter returns no surahs
        if (surahs.isEmpty()) {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 16.dp)
                    .testTag("quran_empty_state")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = if (isArabic) "لم يتم العثور على أي سورة مطابقة لبحثك" else "No matching Surahs found",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = {
                            onSearchChange("")
                            onFilterChange(null)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                        modifier = Modifier.testTag("quran_reset_search_button")
                    ) {
                        Text(
                            text = if (isArabic) "عرض جميع السور (114)" else "Show All 114 Surahs",
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        } else {
            // 114 Surahs list
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(bottom = 90.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(surahs, key = { it.number }) { surah ->
                    val isThisPlaying = playerState.currentSurah?.number == surah.number && playerState.isPlaying
                    val isThisBuffering = playerState.currentSurah?.number == surah.number && playerState.isBuffering
                    val isThisActive = playerState.currentSurah?.number == surah.number

                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isThisActive) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                        else MaterialTheme.colorScheme.surface
                    ),
                    border = if (isThisActive) androidx.compose.foundation.BorderStroke(1.5.dp, EmeraldPrimary)
                    else null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { onSurahClick(surah) }
                        .testTag("surah_card_${surah.number}")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Surah number in circular emblem & Name details
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .weight(1f)
                                .padding(end = 8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .background(
                                        if (isThisActive) EmeraldPrimary else MaterialTheme.colorScheme.surfaceVariant,
                                        CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = surah.number.toString(),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isThisActive) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            Spacer(modifier = Modifier.width(14.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (currentLanguage == AppLanguage.ARABIC) "سورة ${surah.arabicName}" else "${surah.frenchName} (${surah.arabicName})",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = if (currentLanguage == AppLanguage.ARABIC) surah.subtitleArabic else "${surah.frenchMeaning} • ${surah.versesCount} ${strings.verses}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        // Play/Pause Action Button (48dp touch target)
                        IconButton(
                            onClick = {
                                if (isThisActive && (playerState.isPlaying || playerState.isBuffering || playerState.currentPositionMs > 0)) {
                                    onTogglePlayPause()
                                } else {
                                    onPlaySurah(surah)
                                }
                            },
                            modifier = Modifier
                                .size(48.dp)
                                .background(
                                    if (isThisPlaying) GoldAccent else EmeraldPrimary,
                                    CircleShape
                                )
                                .testTag("play_surah_button_${surah.number}")
                        ) {
                            if (isThisBuffering) {
                                androidx.compose.material3.CircularProgressIndicator(
                                    color = Color.White,
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(20.dp)
                                )
                            } else {
                                Icon(
                                    imageVector = if (isThisPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                    contentDescription = if (isThisPlaying) strings.pause else strings.listen,
                                    tint = if (isThisPlaying) EmeraldDark else Color.White,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
        }
    }

    // Reciter Selection Dialog
    if (showReciterDialog) {
        Dialog(onDismissRequest = { showReciterDialog = false }) {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 16.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp)
                ) {
                    Text(
                        text = strings.chooseReciter,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(14.dp))

                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Reciter.AVAILABLE_RECITERS.forEach { reciter ->
                            val isSelected = reciter.id == playerState.currentReciter.id
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (isSelected) MaterialTheme.colorScheme.primaryContainer
                                else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                border = if (isSelected) androidx.compose.foundation.BorderStroke(1.5.dp, EmeraldPrimary)
                                else null,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable {
                                        onSelectReciter(reciter)
                                        showReciterDialog = false
                                    }
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(
                                            text = reciter.nameArabic,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = reciter.riwayahArabic,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }

                                    if (isSelected) {
                                        Icon(
                                            imageVector = Icons.Default.Check,
                                            contentDescription = null,
                                            tint = EmeraldPrimary,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
