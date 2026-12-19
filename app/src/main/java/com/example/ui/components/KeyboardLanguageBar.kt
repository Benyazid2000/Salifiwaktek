package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Backspace
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material.icons.filled.Language
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.localization.AppLanguage
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldLight

@Composable
fun KeyboardLanguageToggleBadge(
    activeLanguage: AppLanguage,
    onLanguageChange: (AppLanguage) -> Unit,
    onToggleKeyboardExpanded: () -> Unit,
    isKeyboardExpanded: Boolean,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.padding(end = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Virtual Keyboard expansion toggle
        IconButton(
            onClick = onToggleKeyboardExpanded,
            modifier = Modifier
                .size(48.dp)
                .testTag("toggle_virtual_keyboard_button")
        ) {
            Icon(
                imageVector = Icons.Default.Keyboard,
                contentDescription = "لوحة المفاتيح / Keyboard",
                tint = if (isKeyboardExpanded) EmeraldPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp)
            )
        }

        // Language Pill Toggle [ AR | EN ]
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.surfaceVariant,
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .clip(RoundedCornerShape(12.dp))
                .clickable {
                    val next = if (activeLanguage == AppLanguage.ARABIC) AppLanguage.ENGLISH else AppLanguage.ARABIC
                    onLanguageChange(next)
                }
                .testTag("keyboard_lang_switch_pill")
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // AR segment
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(
                            if (activeLanguage == AppLanguage.ARABIC) EmeraldPrimary else Color.Transparent
                        )
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "عربي",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (activeLanguage == AppLanguage.ARABIC) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Spacer(modifier = Modifier.width(2.dp))

                // EN segment
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(
                            if (activeLanguage == AppLanguage.ENGLISH) EmeraldPrimary else Color.Transparent
                        )
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "EN",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (activeLanguage == AppLanguage.ENGLISH) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
fun VirtualKeyboardRibbon(
    activeLanguage: AppLanguage,
    quickSuggestions: List<String>,
    onSuggestionClick: (String) -> Unit,
    onLetterClick: (String) -> Unit,
    onBackspace: () -> Unit,
    onClear: () -> Unit,
    modifier: Modifier = Modifier
) {
    val arabicLettersRow1 = listOf("ا", "ب", "ت", "ث", "ج", "ح", "خ", "د", "ذ", "ر")
    val arabicLettersRow2 = listOf("ز", "س", "ش", "ص", "ض", "ط", "ظ", "ع", "غ", "ف")
    val arabicLettersRow3 = listOf("ق", "ك", "ل", "م", "ن", "هـ", "و", "ي", "ة", "ء")

    val englishLettersRow1 = listOf("Q", "W", "E", "R", "T", "Y", "U", "I", "O", "P")
    val englishLettersRow2 = listOf("A", "S", "D", "F", "G", "H", "J", "K", "L")
    val englishLettersRow3 = listOf("Z", "X", "C", "V", "B", "N", "M")

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp)
        ) {
            // Quick words / Surah / City suggestions bar
            if (quickSuggestions.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (activeLanguage == AppLanguage.ARABIC) "اقتراحات سريعة:" else "Suggestions:",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = EmeraldPrimary,
                        modifier = Modifier.padding(end = 4.dp)
                    )

                    quickSuggestions.forEach { suggestion ->
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = androidx.compose.foundation.BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.3f)),
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { onSuggestionClick(suggestion) }
                        ) {
                            Text(
                                text = suggestion,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
            }

            // Virtual Alphabet Rows
            if (activeLanguage == AppLanguage.ARABIC) {
                // Arabic Letter rows
                KeyboardRow(letters = arabicLettersRow1, onLetterClick = onLetterClick)
                Spacer(modifier = Modifier.height(6.dp))
                KeyboardRow(letters = arabicLettersRow2, onLetterClick = onLetterClick)
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Backspace button
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.surface,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onBackspace() }
                            .padding(horizontal = 6.dp, vertical = 6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Backspace,
                            contentDescription = "حذف",
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(16.dp)
                        )
                    }

                    // Row 3 letters (weight-distributed so nothing clips on narrow widths)
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        arabicLettersRow3.forEach { letter ->
                            LetterKey(
                                letter = letter,
                                onClick = { onLetterClick(letter) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    // Space key
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.surface,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onLetterClick(" ") }
                            .padding(horizontal = 6.dp, vertical = 6.dp)
                    ) {
                        Text(text = "مسافة", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                }
            } else {
                // English Letter rows
                KeyboardRow(letters = englishLettersRow1, onLetterClick = onLetterClick)
                Spacer(modifier = Modifier.height(6.dp))
                KeyboardRow(letters = englishLettersRow2, onLetterClick = onLetterClick)
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.surface,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onBackspace() }
                            .padding(horizontal = 6.dp, vertical = 6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Backspace,
                            contentDescription = "Backspace",
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(16.dp)
                        )
                    }

                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        englishLettersRow3.forEach { letter ->
                            LetterKey(
                                letter = letter,
                                onClick = { onLetterClick(letter.lowercase()) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.surface,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onLetterClick(" ") }
                            .padding(horizontal = 6.dp, vertical = 6.dp)
                    ) {
                        Text(text = "Space", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun KeyboardRow(
    letters: List<String>,
    onLetterClick: (String) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(3.dp, Alignment.CenterHorizontally)
    ) {
        letters.forEach { letter ->
            LetterKey(
                letter = letter,
                onClick = { onLetterClick(letter) },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun LetterKey(
    letter: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 1.dp,
        modifier = modifier
            .height(34.dp)
            .clip(RoundedCornerShape(8.dp))
            .clickable { onClick() }
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = letter,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
