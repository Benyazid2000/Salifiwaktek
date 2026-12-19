package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.draw.clip
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CompassCalibration
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.calculator.QiblaInfo
import com.example.data.localization.AppLanguage
import com.example.data.localization.LocalizedStrings
import com.example.data.model.CityLocation
import com.example.ui.components.AppLogoBadge
import com.example.ui.components.LanguageSwitcherButton
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldLight
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun QiblaScreen(
    city: CityLocation,
    qiblaInfo: QiblaInfo,
    azimuth: Float,
    hasSensor: Boolean,
    strings: LocalizedStrings,
    currentLanguage: AppLanguage,
    onSimulatedAzimuthChange: (Float) -> Unit,
    onPrivacyPolicyClick: () -> Unit = {},
    onToggleLanguage: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    var diff = (qiblaInfo.qiblaBearing - azimuth + 360f) % 360f
    if (diff > 180f) diff -= 360f

    val isAligned = abs(diff) < 4.0f

    val cardBgColor by animateColorAsState(
        targetValue = if (isAligned) EmeraldPrimary else MaterialTheme.colorScheme.surface,
        animationSpec = tween(400)
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Top Header with Ibnyazid Logo (Pigeon + Hilal) & Language Switcher Icon (AR | EN)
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
                testTag = "qibla_language_toggle_button"
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Title & Location
        Text(
            text = strings.qiblaTitle,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )

        Spacer(modifier = Modifier.height(6.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Default.LocationOn,
                contentDescription = null,
                tint = EmeraldPrimary,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = if (currentLanguage == AppLanguage.ARABIC) city.displayTitle else city.displayTitleEnglish,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Distance & Angle Info Card
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = cardBgColor),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (isAligned) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = GoldLight,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = strings.alignedMessage,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = strings.qiblaAngle,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (isAligned) Color.White.copy(alpha = 0.8f) else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "${qiblaInfo.qiblaBearing.toInt()}°",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (isAligned) GoldLight else EmeraldPrimary
                        )
                        Text(
                            text = qiblaInfo.cardinalDirectionArabic,
                            style = MaterialTheme.typography.bodySmall,
                            color = if (isAligned) Color.White.copy(alpha = 0.9f) else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = strings.distanceToMakkah,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (isAligned) Color.White.copy(alpha = 0.8f) else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "${qiblaInfo.distanceKm.toInt()} ${strings.kmUnit}",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (isAligned) GoldLight else EmeraldPrimary
                        )
                        Text(
                            text = if (currentLanguage == AppLanguage.ARABIC) "المسجد الحرام" else "Holy Mosque",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (isAligned) Color.White.copy(alpha = 0.9f) else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Big Interactive Qibla Compass Dial
        Box(
            modifier = Modifier
                .size(290.dp)
                .testTag("qibla_compass_dial"),
            contentAlignment = Alignment.Center
        ) {
            val animatedDialRotation by animateFloatAsState(
                targetValue = -azimuth,
                animationSpec = tween(150),
                label = "dial_rotation"
            )

            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .rotate(animatedDialRotation)
            ) {
                val center = Offset(size.width / 2f, size.height / 2f)
                val radius = size.width / 2f - 12.dp.toPx()

                // Outer circle ring
                drawCircle(
                    color = Color(0xFF1E3A2E),
                    radius = radius,
                    style = Stroke(width = 6.dp.toPx())
                )

                // Inner circle
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(0xFF0E2219),
                            Color(0xFF081711)
                        ),
                        center = center,
                        radius = radius
                    ),
                    radius = radius - 3.dp.toPx()
                )

                // 360 degree ticks
                for (i in 0 until 360 step 15) {
                    val angleRad = Math.toRadians(i.toDouble() - 90.0)
                    val isMajor = i % 90 == 0
                    val isSubMajor = i % 45 == 0
                    val tickLen = if (isMajor) 16.dp.toPx() else if (isSubMajor) 10.dp.toPx() else 6.dp.toPx()
                    val strokeW = if (isMajor) 3.dp.toPx() else if (isSubMajor) 2.dp.toPx() else 1.dp.toPx()

                    val p1 = Offset(
                        (center.x + (radius - 8.dp.toPx()) * cos(angleRad)).toFloat(),
                        (center.y + (radius - 8.dp.toPx()) * sin(angleRad)).toFloat()
                    )
                    val p2 = Offset(
                        (center.x + (radius - 8.dp.toPx() - tickLen) * cos(angleRad)).toFloat(),
                        (center.y + (radius - 8.dp.toPx() - tickLen) * sin(angleRad)).toFloat()
                    )

                    drawColorTick(
                        i = i,
                        p1 = p1,
                        p2 = p2,
                        strokeW = strokeW,
                        drawScope = this
                    )
                }
            }

            // Target Qibla Needle
            val animatedQiblaNeedleAngle by animateFloatAsState(
                targetValue = qiblaInfo.qiblaBearing - azimuth,
                animationSpec = tween(150),
                label = "qibla_needle"
            )

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .rotate(animatedQiblaNeedleAngle),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(top = 18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = Color.Black,
                        border = androidx.compose.foundation.BorderStroke(2.dp, GoldAccent),
                        modifier = Modifier.size(34.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = "🕋",
                                fontSize = 18.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = if (currentLanguage == AppLanguage.ARABIC) "القبلة" else "Qibla",
                        color = GoldLight,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Needle Line
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val center = Offset(size.width / 2f, size.height / 2f)
                    val arrowPath = Path().apply {
                        moveTo(center.x, center.y - 75.dp.toPx())
                        lineTo(center.x - 7.dp.toPx(), center.y - 20.dp.toPx())
                        lineTo(center.x + 7.dp.toPx(), center.y - 20.dp.toPx())
                        close()
                    }
                    drawPath(
                        path = arrowPath,
                        color = if (isAligned) Color(0xFF4EE299) else GoldAccent
                    )
                }
            }

            // Compass Center Core
            Surface(
                shape = CircleShape,
                color = if (isAligned) Color(0xFF4EE299) else GoldAccent,
                border = androidx.compose.foundation.BorderStroke(3.dp, Color.White),
                modifier = Modifier.size(46.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.Navigation,
                        contentDescription = null,
                        tint = EmeraldDark,
                        modifier = Modifier
                            .size(24.dp)
                            .rotate(animatedQiblaNeedleAngle)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Compass Heading Degree Text
        Text(
            text = "${strings.deviceHeading}${azimuth.toInt()}°",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Simulation Slider
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.CompassCalibration,
                            contentDescription = null,
                            tint = EmeraldPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = strings.compassSimulation,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Text(
                        text = "${azimuth.toInt()}°",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = EmeraldPrimary
                    )
                }

                Slider(
                    value = azimuth,
                    onValueChange = { onSimulatedAzimuthChange(it) },
                    valueRange = 0f..360f,
                    colors = SliderDefaults.colors(
                        thumbColor = EmeraldPrimary,
                        activeTrackColor = EmeraldPrimary
                    ),
                    modifier = Modifier.testTag("compass_simulation_slider")
                )

                Text(
                    text = strings.compassHint,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(modifier = Modifier.height(80.dp))
    }
}

private fun drawColorTick(
    i: Int,
    p1: Offset,
    p2: Offset,
    strokeW: Float,
    drawScope: androidx.compose.ui.graphics.drawscope.DrawScope
) {
    val color = when (i) {
        0 -> Color(0xFFE53935)
        90 -> GoldAccent
        180 -> Color.White.copy(alpha = 0.7f)
        270 -> Color.White.copy(alpha = 0.7f)
        else -> Color.White.copy(alpha = 0.35f)
    }
    drawScope.drawLine(
        color = color,
        start = p1,
        end = p2,
        strokeWidth = strokeW
    )
}
