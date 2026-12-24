package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.RemoveCircleOutline
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.model.DailyPrayerRecordEntity
import com.example.data.model.DayPhase
import com.example.data.model.PrayerMode
import com.example.data.model.PrayerStatus
import com.example.data.model.PrayerTiming
import com.example.data.model.RakatTemplateEntity
import com.example.data.model.Waqt
import com.example.domain.SunnahChecklistHelper
import com.example.i18n.AppStrings
import com.example.i18n.BengaliStrings
import com.example.i18n.localizeDigits
import com.example.ui.theme.SalahRadius
import com.example.ui.theme.SalahSpacing
import com.example.ui.theme.SalahTheme
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun SectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    trailing: (@Composable () -> Unit)? = null
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
            if (!subtitle.isNullOrBlank()) {
                Spacer(Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        if (trailing != null) {
            Spacer(Modifier.width(SalahSpacing.sm))
            trailing()
        }
    }
}

@Composable
fun PremiumCard(
    modifier: Modifier = Modifier,
    containerColor: Color = SalahTheme.colors.surfaceLevel1,
    borderColor: Color = SalahTheme.colors.cardBorder,
    shape: androidx.compose.ui.graphics.Shape = SalahRadius.card,
    contentPadding: PaddingValues = PaddingValues(SalahSpacing.lg),
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (onClick != null && pressed) 0.985f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "card_press_scale"
    )

    Surface(
        color = containerColor,
        shape = shape,
        border = BorderStroke(1.dp, borderColor),
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .then(
                if (onClick != null) {
                    Modifier
                        .clip(shape)
                        .clickable(
                            interactionSource = interactionSource,
                            indication = androidx.compose.material3.ripple(),
                            onClick = onClick
                        )
                } else {
                    Modifier
                }
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(contentPadding),
            content = content
        )
    }
}

@Composable
fun HeroGradientCard(
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(SalahSpacing.xl),
    content: @Composable ColumnScope.() -> Unit
) {
    val extended = SalahTheme.colors
    Surface(
        shape = SalahRadius.card,
        border = BorderStroke(1.dp, extended.goldHighlight.copy(alpha = 0.28f)),
        color = Color.Transparent,
        modifier = modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = listOf(extended.heroGradientStart, extended.heroGradientEnd)
                    )
                )
        ) {
            GeometricStarWatermark(
                color = extended.goldHighlight.copy(alpha = 0.10f),
                modifier = Modifier
                    .size(164.dp)
                    .align(Alignment.TopEnd)
                    .padding(top = SalahSpacing.sm, end = SalahSpacing.sm)
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(contentPadding),
                content = content
            )
        }
    }
}

@Composable
fun SkyMosqueHeroCard(
    dayPhase: DayPhase,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(SalahSpacing.xl),
    content: @Composable ColumnScope.() -> Unit
) {
    val extended = SalahTheme.colors
    val skyColors = when (dayPhase) {
        DayPhase.FAJR_DAWN -> listOf(Color(0xFF0A1E32), Color(0xFF0D3D38), Color(0xFF282B4C))
        DayPhase.DAY -> listOf(Color(0xFF063B32), Color(0xFF0A4B3C), Color(0xFF092438))
        DayPhase.DUSK_MAGHRIB -> listOf(Color(0xFF1E1D38), Color(0xFF112C3C), Color(0xFF071726))
        DayPhase.NIGHT -> listOf(Color(0xFF06101E), Color(0xFF08232A), Color(0xFF091A30))
    }

    Surface(
        shape = SalahRadius.card,
        border = BorderStroke(1.dp, extended.cardBorder.copy(alpha = 0.75f)),
        color = Color.Transparent,
        modifier = modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.linearGradient(colors = skyColors))
        ) {
            MosqueSkySilhouetteCanvas(
                dayPhase = dayPhase,
                goldColor = extended.goldHighlight,
                emeraldColor = Color(0xFF14B885),
                modifier = Modifier.matchParentSize()
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(contentPadding),
                content = content
            )
        }
    }
}

@Composable
fun MosqueSkySilhouetteCanvas(
    dayPhase: DayPhase,
    goldColor: Color,
    emeraldColor: Color = Color(0xFF14B885),
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val silhouetteColor = Color(0xFF040B14).copy(alpha = 0.45f)
        val windowGlowColor = goldColor.copy(alpha = 0.35f)

        // Subtle stars & crescent moon
        if (dayPhase != DayPhase.DAY) {
            val starPositions = listOf(
                Offset(w * 0.14f, h * 0.18f),
                Offset(w * 0.32f, h * 0.11f),
                Offset(w * 0.52f, h * 0.19f),
                Offset(w * 0.64f, h * 0.12f),
                Offset(w * 0.88f, h * 0.15f),
                Offset(w * 0.93f, h * 0.28f)
            )
            starPositions.forEachIndexed { idx, pos ->
                drawCircle(
                    color = Color.White.copy(alpha = if (idx % 2 == 0) 0.28f else 0.16f),
                    radius = (if (idx % 2 == 0) 1.5 else 1.1).dp.toPx(),
                    center = pos
                )
            }
            // Soft crescent moon in upper right
            val moonCenter = Offset(w * 0.78f, h * 0.24f)
            val moonR = 13.dp.toPx()
            drawCircle(
                color = goldColor.copy(alpha = 0.65f),
                radius = moonR,
                center = moonCenter
            )
            drawCircle(
                color = Color(0xFF071B26),
                radius = moonR * 0.85f,
                center = Offset(moonCenter.x + moonR * 0.38f, moonCenter.y - moonR * 0.16f)
            )
        }

        // Mosque silhouette anchored to bottom-right
        val baseY = h
        val centerX = w * 0.78f
        val domeR = w * 0.105f

        val mosquePath = Path().apply {
            moveTo(w * 0.46f, baseY)
            lineTo(w * 0.46f, h * 0.86f)
            lineTo(w * 0.52f, h * 0.86f)
            arcTo(
                rect = Rect(w * 0.52f, h * 0.72f, w * 0.63f, h * 0.90f),
                startAngleDegrees = 180f,
                sweepAngleDegrees = 180f,
                forceMoveTo = false
            )
            // Left minaret
            lineTo(w * 0.645f, h * 0.84f)
            lineTo(w * 0.645f, h * 0.44f)
            lineTo(w * 0.66f, h * 0.35f)
            lineTo(w * 0.675f, h * 0.44f)
            lineTo(w * 0.675f, h * 0.84f)
            // Central large dome
            arcTo(
                rect = Rect(centerX - domeR, h * 0.56f, centerX + domeR, h * 0.92f),
                startAngleDegrees = 180f,
                sweepAngleDegrees = 180f,
                forceMoveTo = false
            )
            // Right minaret
            lineTo(centerX + domeR + w * 0.015f, h * 0.84f)
            lineTo(centerX + domeR + w * 0.015f, h * 0.46f)
            lineTo(centerX + domeR + w * 0.03f, h * 0.37f)
            lineTo(centerX + domeR + w * 0.045f, h * 0.46f)
            lineTo(centerX + domeR + w * 0.045f, h * 0.86f)
            lineTo(w, h * 0.86f)
            lineTo(w, baseY)
            close()
        }
        drawPath(mosquePath, color = silhouetteColor)

        // Subtle glowing arch windows along the mosque facade
        for (i in -1..1) {
            val winX = centerX + i * (domeR * 0.55f)
            drawRoundRect(
                color = windowGlowColor,
                topLeft = Offset(winX - 3.dp.toPx(), h * 0.84f),
                size = Size(6.dp.toPx(), 10.dp.toPx()),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(3.dp.toPx(), 3.dp.toPx())
            )
        }

        // Subtle emerald horizon glow behind mosque
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(emeraldColor.copy(alpha = 0.14f), Color.Transparent),
                center = Offset(centerX, h * 0.88f),
                radius = w * 0.35f
            ),
            radius = w * 0.35f,
            center = Offset(centerX, h * 0.88f)
        )

        // Subtle gold spire finial on central dome
        drawLine(
            color = goldColor.copy(alpha = 0.45f),
            start = Offset(centerX, h * 0.56f),
            end = Offset(centerX, h * 0.48f),
            strokeWidth = 1.5.dp.toPx()
        )
    }
}

@Composable
fun NamazBrandLogo(
    modifier: Modifier = Modifier,
    size: Dp = 40.dp
) {
    Surface(
        shape = androidx.compose.foundation.shape.RoundedCornerShape(12.dp),
        color = Color(0xFF0A2A2E),
        border = BorderStroke(1.dp, Color(0xFF14B885).copy(alpha = 0.45f)),
        modifier = modifier.size(size)
    ) {
        Canvas(modifier = Modifier.fillMaxSize().padding(7.dp)) {
            val w = this.size.width
            val h = this.size.height
            val emerald = Color(0xFF14B885)
            val tealLight = Color(0xFF34D399)

            // Stylized mosque arch / dome
            val archPath = Path().apply {
                moveTo(w * 0.18f, h * 0.82f)
                lineTo(w * 0.18f, h * 0.50f)
                quadraticTo(w * 0.50f, h * 0.14f, w * 0.82f, h * 0.50f)
                lineTo(w * 0.82f, h * 0.82f)
            }
            drawPath(
                path = archPath,
                color = tealLight,
                style = Stroke(width = 2.2.dp.toPx(), cap = StrokeCap.Round)
            )
            // Flowing emerald leaf/horizon base
            val basePath = Path().apply {
                moveTo(w * 0.12f, h * 0.85f)
                quadraticTo(w * 0.50f, h * 0.68f, w * 0.88f, h * 0.85f)
            }
            drawPath(
                path = basePath,
                color = emerald,
                style = Stroke(width = 2.4.dp.toPx(), cap = StrokeCap.Round)
            )
            // Crescent dot at apex
            drawCircle(
                color = Color(0xFFE9C667),
                radius = 2.2.dp.toPx(),
                center = Offset(w * 0.50f, h * 0.14f)
            )
        }
    }
}

@Composable
fun IslamicArchDivider(
    modifier: Modifier = Modifier,
    color: Color = Color(0xFF14B885).copy(alpha = 0.55f)
) {
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(14.dp)
    ) {
        val w = size.width
        val y = size.height * 0.72f
        val cx = w * 0.5f
        val archHalf = 16.dp.toPx()

        drawLine(
            brush = Brush.horizontalGradient(
                colors = listOf(Color.Transparent, color),
                startX = 0f,
                endX = cx - archHalf
            ),
            start = Offset(0f, y),
            end = Offset(cx - archHalf, y),
            strokeWidth = 1.dp.toPx()
        )
        val archPath = Path().apply {
            moveTo(cx - archHalf, y)
            quadraticTo(cx, y - 10.dp.toPx(), cx + archHalf, y)
        }
        drawPath(
            path = archPath,
            color = color,
            style = Stroke(width = 1.2.dp.toPx(), cap = StrokeCap.Round)
        )
        drawCircle(
            color = color,
            radius = 1.8.dp.toPx(),
            center = Offset(cx, y - 8.dp.toPx())
        )
        drawLine(
            brush = Brush.horizontalGradient(
                colors = listOf(color, Color.Transparent),
                startX = cx + archHalf,
                endX = w
            ),
            start = Offset(cx + archHalf, y),
            end = Offset(w, y),
            strokeWidth = 1.dp.toPx()
        )
    }
}

@Composable
fun IslamicProgressRing(
    progress: Float,
    centerTitle: String,
    centerSubtitle: String,
    modifier: Modifier = Modifier,
    size: Dp = 132.dp,
    strokeWidth: Dp = 12.dp,
    showTopMosqueEmblem: Boolean = false
) {
    val animatedProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 700, easing = FastOutSlowInEasing),
        label = "progress_ring"
    )
    val trackColor = SalahTheme.colors.surfaceLevel3.copy(alpha = 0.7f)
    val startColor = MaterialTheme.colorScheme.primary
    val midColor = SalahTheme.colors.statusDone
    val goldColor = SalahTheme.colors.goldHighlight

    Box(modifier = modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokePx = strokeWidth.toPx()
            val inset = strokePx / 2f
            val arcSize = Size(this.size.width - strokePx, this.size.height - strokePx)
            drawArc(
                color = trackColor,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )
            if (animatedProgress > 0f) {
                drawArc(
                    brush = Brush.sweepGradient(
                        colors = listOf(startColor, midColor, Color(0xFF34D399), startColor)
                    ),
                    startAngle = -90f,
                    sweepAngle = 360f * animatedProgress,
                    useCenter = false,
                    topLeft = Offset(inset, inset),
                    size = arcSize,
                    style = Stroke(width = strokePx, cap = StrokeCap.Round)
                )
            }
            drawCircle(
                color = goldColor,
                radius = strokePx * 0.30f,
                center = Offset(this.size.width / 2f, inset)
            )
        }
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(horizontal = 14.dp)
        ) {
            if (showTopMosqueEmblem) {
                Canvas(modifier = Modifier.size(width = 24.dp, height = 16.dp)) {
                    val w = this.size.width
                    val h = this.size.height
                    val dome = Path().apply {
                        moveTo(w * 0.15f, h * 0.92f)
                        lineTo(w * 0.15f, h * 0.62f)
                        quadraticTo(w * 0.50f, h * 0.10f, w * 0.85f, h * 0.62f)
                        lineTo(w * 0.85f, h * 0.92f)
                        close()
                    }
                    drawPath(dome, color = Color.White.copy(alpha = 0.85f))
                    drawCircle(
                        color = goldColor,
                        radius = 1.8.dp.toPx(),
                        center = Offset(w * 0.50f, h * 0.14f)
                    )
                }
                Spacer(Modifier.height(2.dp))
            }
            Text(
                text = centerTitle,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = centerSubtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun GeometricStarWatermark(
    modifier: Modifier = Modifier,
    color: Color = SalahTheme.colors.goldHighlight.copy(alpha = 0.12f)
) {
    Canvas(modifier = modifier) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val rOuter = minOf(size.width, size.height) * 0.44f
        val rInner = rOuter * 0.64f
        val strokeWidthPx = 1.4.dp.toPx()
        for (angleDeg in listOf(0.0, 45.0)) {
            val pts = (0 until 4).map { i ->
                val rad = Math.toRadians(angleDeg + i * 90.0 + 45.0)
                Offset(cx + (rOuter * cos(rad)).toFloat(), cy + (rOuter * sin(rad)).toFloat())
            }
            for (i in 0 until 4) {
                drawLine(color = color, start = pts[i], end = pts[(i + 1) % 4], strokeWidth = strokeWidthPx)
            }
        }
        drawCircle(color = color, radius = rInner, center = Offset(cx, cy), style = Stroke(strokeWidthPx))
    }
}

@Composable
fun StatusBadge(
    status: PrayerStatus,
    label: String,
    modifier: Modifier = Modifier
) {
    val extended = SalahTheme.colors
    val (tint, icon) = when (status) {
        PrayerStatus.JAMAAT -> extended.statusJamaat to Icons.Default.Groups
        PrayerStatus.COMPLETED -> extended.statusDone to Icons.Default.CheckCircle
        PrayerStatus.INDIVIDUAL -> extended.statusDone to Icons.Default.Person
        PrayerStatus.QADA_AUTO -> extended.statusMissed to Icons.Default.WarningAmber
        PrayerStatus.QADA -> extended.statusQada to Icons.Default.History
        PrayerStatus.NOT_APPLICABLE -> extended.statusPending to Icons.Default.RemoveCircleOutline
        PrayerStatus.NOT_PRAYED -> extended.statusPending to Icons.Default.Schedule
    }

    Surface(
        color = tint.copy(alpha = 0.14f),
        shape = SalahRadius.pill,
        border = BorderStroke(1.dp, tint.copy(alpha = 0.25f)),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(13.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = tint,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1
            )
        }
    }
}

@Composable
fun RakatStepperRow(
    label: String,
    value: Int,
    onValueChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    maxValue: Int = 20,
    isBn: Boolean = false
) {
    val haptics = LocalHapticFeedback.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f)
        )
        Surface(
            color = SalahTheme.colors.surfaceLevel2,
            shape = SalahRadius.pill,
            border = BorderStroke(1.dp, SalahTheme.colors.cardBorder)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onValueChange((value - 1).coerceAtLeast(0))
                    },
                    enabled = value > 0,
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Icon(
                        imageVector = Icons.Default.Remove,
                        contentDescription = "Decrease $label",
                        modifier = Modifier.size(18.dp)
                    )
                }
                Text(
                    text = localizeDigits(value.toString(), isBn),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.width(34.dp)
                )
                IconButton(
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onValueChange((value + 1).coerceAtMost(maxValue))
                    },
                    enabled = value < maxValue,
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Increase $label",
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled) 0.97f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "primary_btn_scale"
    )
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = SalahRadius.pill,
        interactionSource = interactionSource,
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
        modifier = modifier
            .heightIn(min = 50.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun SecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null,
    contentColor: Color = MaterialTheme.colorScheme.primary
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled) 0.97f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "secondary_btn_scale"
    )
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        shape = SalahRadius.pill,
        border = BorderStroke(1.dp, SalahTheme.colors.cardBorder),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = contentColor),
        interactionSource = interactionSource,
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 12.dp),
        modifier = modifier
            .heightIn(min = 48.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun SegmentedPillTabs(
    tabs: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    testTagPrefix: String = "segmented_tab"
) {
    Surface(
        color = SalahTheme.colors.surfaceLevel2,
        shape = SalahRadius.pill,
        border = BorderStroke(1.dp, SalahTheme.colors.cardBorder),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            tabs.forEachIndexed { index, title ->
                val selected = index == selectedIndex
                val bg by animateColorAsState(
                    targetValue = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent,
                    animationSpec = tween(220),
                    label = "tab_bg"
                )
                val fg by animateColorAsState(
                    targetValue = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                    animationSpec = tween(220),
                    label = "tab_fg"
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 42.dp)
                        .clip(SalahRadius.pill)
                        .background(bg)
                        .clickable { onSelect(index) }
                        .padding(horizontal = 8.dp, vertical = 8.dp)
                        .testTag("${testTagPrefix}_$index"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        color = fg,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
fun EmptyState(
    icon: ImageVector,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null
) {
    PremiumCard(
        containerColor = SalahTheme.colors.surfaceLevel1,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = SalahSpacing.lg, horizontal = SalahSpacing.sm),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(SalahSpacing.md)
        ) {
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                shape = CircleShape,
                modifier = Modifier.size(64.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(30.dp)
                    )
                }
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            if (!actionLabel.isNullOrBlank() && onAction != null) {
                SecondaryButton(text = actionLabel, onClick = onAction)
            }
        }
    }
}

@Composable
fun ShimmerSkeletonCard(
    height: Dp = 112.dp,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "shimmer")
    val translateX by transition.animateFloat(
        initialValue = -300f,
        targetValue = 900f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmer_x"
    )
    val base = SalahTheme.colors.surfaceLevel2
    val highlight = SalahTheme.colors.surfaceLevel3
    val brush = Brush.linearGradient(
        colors = listOf(base, highlight, base),
        start = Offset(translateX, 0f),
        end = Offset(translateX + 260f, 180f)
    )
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(SalahRadius.card)
            .border(1.dp, SalahTheme.colors.cardBorder, SalahRadius.card)
            .background(brush)
    )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun PrayerDetailBottomSheet(
    dateKey: String,
    waqt: Waqt,
    existingRecord: DailyPrayerRecordEntity?,
    template: RakatTemplateEntity?,
    strings: AppStrings,
    onDismiss: () -> Unit,
    onSave: (
        status: PrayerStatus,
        fardRakat: Int,
        sunnahBefore: Int,
        sunnahAfter: Int,
        naflRakat: Int,
        witrRakat: Int,
        inJamaat: Boolean,
        note: String
    ) -> Unit,
    onSaveExtended: (
        status: PrayerStatus,
        mode: PrayerMode,
        timing: PrayerTiming,
        fardRakat: Int,
        sunnahBefore: Int,
        sunnahAfter: Int,
        naflRakat: Int,
        witrRakat: Int,
        inJamaat: Boolean,
        sunnahChecklistJson: String,
        howPrayedNote: String,
        note: String
    ) -> Unit = { st, _, _, f, sb, sa, n, w, j, _, _, noteStr ->
        onSave(st, f, sb, sa, n, w, j, noteStr)
    },
    onDelete: ((Long) -> Unit)? = null
) {
    val isBn = strings === BengaliStrings
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val initialStatus = existingRecord?.let { PrayerStatus.fromNameOrDefault(it.status) }
        ?: PrayerStatus.INDIVIDUAL
    var selectedStatus by remember { mutableStateOf(initialStatus) }
    var prayerMode by remember {
        mutableStateOf(
            existingRecord?.let { PrayerMode.fromNameOrDefault(it.prayerMode) }
                ?: if (existingRecord?.inJamaat == true) PrayerMode.JAMAAT else PrayerMode.ALONE
        )
    }
    var prayerTiming by remember {
        mutableStateOf(
            existingRecord?.let { PrayerTiming.fromNameOrDefault(it.prayerTiming) }
                ?: if (initialStatus == PrayerStatus.QADA) PrayerTiming.LATE else PrayerTiming.ON_TIME
        )
    }
    var inJamaat by remember { mutableStateOf(existingRecord?.inJamaat ?: (prayerMode == PrayerMode.JAMAAT)) }
    var fardRakat by remember {
        mutableIntStateOf(
            existingRecord?.fardRakat?.takeIf { it > 0 }
                ?: template?.fardRakat
                ?: waqt.defaultFard
        )
    }
    var sunnahBefore by remember {
        mutableIntStateOf(
            existingRecord?.sunnahBefore
                ?: if (template?.trackSunnahBefore != false) (template?.sunnahBefore ?: waqt.defaultSunnahBefore) else 0
        )
    }
    var sunnahAfter by remember {
        mutableIntStateOf(
            existingRecord?.sunnahAfter
                ?: if (template?.trackSunnahAfter != false) (template?.sunnahAfter ?: waqt.defaultSunnahAfter) else 0
        )
    }
    var witrRakat by remember {
        mutableIntStateOf(
            existingRecord?.witrRakat
                ?: if (waqt == Waqt.ISHA || waqt == Waqt.WITR) (template?.witrRakat ?: waqt.defaultWitr) else 0
        )
    }
    var naflRakat by remember { mutableIntStateOf(existingRecord?.naflRakat ?: 0) }
    var checkedSunnahKeys by remember {
        mutableStateOf(SunnahChecklistHelper.parseCheckedKeys(existingRecord?.sunnahChecklistJson))
    }
    var howPrayedNote by remember { mutableStateOf(existingRecord?.howPrayedNote ?: "") }
    var note by remember { mutableStateOf(existingRecord?.note ?: "") }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    val checklistOptions = remember(waqt) { SunnahChecklistHelper.optionsFor(waqt) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = SalahRadius.sheet,
        containerColor = SalahTheme.colors.surfaceLevel1,
        dragHandle = { BottomSheetDefaults.DragHandle() }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
        ) {
            Column(
                modifier = Modifier
                    .weight(1f, fill = false)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = SalahSpacing.xl, vertical = SalahSpacing.sm)
                    .animateContentSize(),
                verticalArrangement = Arrangement.spacedBy(SalahSpacing.md)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = strings.waqtName(waqt),
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${localizeDigits(dateKey, isBn)} • ${strings.details}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (existingRecord != null && onDelete != null) {
                        IconButton(
                            onClick = { showDeleteConfirm = true },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("delete_prayer_record_button")
                        ) {
                            Icon(
                                Icons.Default.Delete,
                                contentDescription = strings.delete,
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }

                // Group 1: Status, Mode (Alone vs Jamaat) & Timing (On Time vs Late)
                PremiumCard(
                    containerColor = SalahTheme.colors.surfaceLevel2,
                    shape = SalahRadius.inner,
                    contentPadding = PaddingValues(SalahSpacing.md)
                ) {
                    Text(
                        text = strings.statusSectionLabel,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(Modifier.height(SalahSpacing.sm))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        PrayerStatus.entries.forEach { st ->
                            FilterChip(
                                selected = selectedStatus == st,
                                onClick = {
                                    selectedStatus = st
                                    if (st == PrayerStatus.JAMAAT) {
                                        inJamaat = true
                                        prayerMode = PrayerMode.JAMAAT
                                    } else if (st == PrayerStatus.INDIVIDUAL) {
                                        inJamaat = false
                                        prayerMode = PrayerMode.ALONE
                                    }
                                    if (st == PrayerStatus.QADA || st == PrayerStatus.QADA_AUTO) {
                                        prayerTiming = PrayerTiming.LATE
                                    }
                                },
                                shape = SalahRadius.pill,
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                                ),
                                label = { Text(strings.statusName(st)) }
                            )
                        }
                    }

                    Spacer(Modifier.height(SalahSpacing.md))
                    Text(
                        text = strings.prayerModeLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(4.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = prayerMode == PrayerMode.ALONE,
                            onClick = {
                                prayerMode = PrayerMode.ALONE
                                inJamaat = false
                                if (selectedStatus.isPrayedAsFard) selectedStatus = PrayerStatus.INDIVIDUAL
                            },
                            shape = SalahRadius.pill,
                            leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, modifier = Modifier.size(15.dp)) },
                            label = { Text(strings.individualCount) }
                        )
                        FilterChip(
                            selected = prayerMode == PrayerMode.JAMAAT,
                            onClick = {
                                prayerMode = PrayerMode.JAMAAT
                                inJamaat = true
                                if (selectedStatus.isPrayedAsFard) selectedStatus = PrayerStatus.JAMAAT
                            },
                            shape = SalahRadius.pill,
                            leadingIcon = { Icon(Icons.Default.Groups, contentDescription = null, modifier = Modifier.size(15.dp)) },
                            label = { Text(strings.jamaatCount) }
                        )
                    }

                    Spacer(Modifier.height(SalahSpacing.sm))
                    Text(
                        text = strings.prayerTimingLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(4.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = prayerTiming == PrayerTiming.ON_TIME,
                            onClick = { prayerTiming = PrayerTiming.ON_TIME },
                            shape = SalahRadius.pill,
                            label = { Text(strings.timingOnTime) }
                        )
                        FilterChip(
                            selected = prayerTiming == PrayerTiming.LATE,
                            onClick = { prayerTiming = PrayerTiming.LATE },
                            shape = SalahRadius.pill,
                            label = { Text(strings.timingLate) }
                        )
                    }
                }

                // Group 2: Sunnah & Nafl Checklist
                if (checklistOptions.isNotEmpty()) {
                    PremiumCard(
                        containerColor = SalahTheme.colors.surfaceLevel2,
                        shape = SalahRadius.inner,
                        contentPadding = PaddingValues(SalahSpacing.md)
                    ) {
                        Text(
                            text = strings.sunnahChecklistLabel,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(Modifier.height(4.dp))
                        checklistOptions.forEach { opt ->
                            val isChecked = opt.key in checkedSunnahKeys
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(SalahRadius.inner)
                                    .clickable {
                                        val next = checkedSunnahKeys.toMutableSet()
                                        if (isChecked) next.remove(opt.key) else next.add(opt.key)
                                        checkedSunnahKeys = next
                                        // Update stepper counters proportionally
                                        val delta = if (isChecked) -opt.rakat else opt.rakat
                                        when (opt.category) {
                                            "SUNNAH_BEFORE" -> sunnahBefore = (sunnahBefore + delta).coerceAtLeast(0)
                                            "SUNNAH_AFTER" -> sunnahAfter = (sunnahAfter + delta).coerceAtLeast(0)
                                            "WITR" -> witrRakat = (witrRakat + delta).coerceAtLeast(0)
                                            "NAFL" -> naflRakat = (naflRakat + delta).coerceAtLeast(0)
                                        }
                                    }
                                    .padding(vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(
                                    checked = isChecked,
                                    onCheckedChange = null
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = if (isBn) opt.labelBn else opt.labelEn,
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                    }
                }

                // Group 3: Rakat Breakdown
                PremiumCard(
                    containerColor = SalahTheme.colors.surfaceLevel2,
                    shape = SalahRadius.inner,
                    contentPadding = PaddingValues(SalahSpacing.md)
                ) {
                    Text(
                        text = strings.rakatBreakdown,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(Modifier.height(SalahSpacing.xs))
                    if (waqt.isFard) {
                        RakatStepperRow(strings.fard, fardRakat, { fardRakat = it }, maxValue = 12, isBn = isBn)
                    }
                    RakatStepperRow(strings.sunnahBefore, sunnahBefore, { sunnahBefore = it }, maxValue = 12, isBn = isBn)
                    RakatStepperRow(strings.sunnahAfter, sunnahAfter, { sunnahAfter = it }, maxValue = 12, isBn = isBn)
                    if (waqt == Waqt.ISHA || waqt == Waqt.WITR) {
                        RakatStepperRow(strings.witr, witrRakat, { witrRakat = it }, maxValue = 11, isBn = isBn)
                    }
                    RakatStepperRow(strings.nafl, naflRakat, { naflRakat = it }, maxValue = 40, isBn = isBn)
                }

                // Group 4: How Prayed & Personal Note
                OutlinedTextField(
                    value = howPrayedNote,
                    onValueChange = { howPrayedNote = it },
                    label = { Text(strings.howPrayedHint) },
                    shape = SalahRadius.inner,
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text(strings.notesLabel) },
                    placeholder = { Text(strings.manualNoteHint) },
                    shape = SalahRadius.inner,
                    modifier = Modifier.fillMaxWidth(),
                    maxLines = 3
                )
                Spacer(Modifier.height(SalahSpacing.xs))
            }

            // Sticky Save Bar
            HorizontalDivider(color = SalahTheme.colors.cardBorder)
            Surface(color = SalahTheme.colors.surfaceLevel1) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = SalahSpacing.xl, vertical = SalahSpacing.md),
                    horizontalArrangement = Arrangement.spacedBy(SalahSpacing.md)
                ) {
                    SecondaryButton(
                        text = strings.cancel,
                        onClick = onDismiss,
                        modifier = Modifier.weight(0.9f)
                    )
                    PrimaryButton(
                        text = strings.save,
                        icon = Icons.Default.CheckCircle,
                        onClick = {
                            onSaveExtended(
                                selectedStatus,
                                prayerMode,
                                prayerTiming,
                                fardRakat,
                                sunnahBefore,
                                sunnahAfter,
                                naflRakat,
                                witrRakat,
                                inJamaat || prayerMode == PrayerMode.JAMAAT,
                                SunnahChecklistHelper.encodeCheckedKeys(checkedSunnahKeys),
                                howPrayedNote,
                                note
                            )
                        },
                        modifier = Modifier
                            .weight(1.3f)
                            .testTag("save_prayer_details_button")
                    )
                }
            }
        }
    }

    if (showDeleteConfirm && existingRecord != null && onDelete != null) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text(strings.delete) },
            text = { Text("${strings.waqtName(waqt)} (${localizeDigits(dateKey, isBn)}) — ${strings.deleteRecordQuestion}") },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteConfirm = false
                        onDelete(existingRecord.id)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text(strings.delete)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text(strings.cancel)
                }
            }
        )
    }
}
