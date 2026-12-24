package com.example.ui.screens

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SensorsOff
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AppLanguage
import com.example.data.model.TasbihStateEntity
import com.example.domain.PrayerTimeEngine
import com.example.i18n.AppStrings
import com.example.i18n.localized
import com.example.ui.SalahTrackUiState
import com.example.ui.components.HeroGradientCard
import com.example.ui.components.PremiumCard
import com.example.ui.components.SecondaryButton
import com.example.ui.components.SegmentedPillTabs
import com.example.ui.theme.AmiriArabicFamily
import com.example.ui.theme.SalahRadius
import com.example.ui.theme.SalahSpacing
import com.example.ui.theme.SalahTheme
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun QiblaTasbihScreen(
    state: SalahTrackUiState,
    strings: AppStrings,
    onIncrementTasbih: (TasbihStateEntity) -> Unit,
    onUpdateTasbihTarget: (TasbihStateEntity, Int) -> Unit,
    onResetTasbih: (TasbihStateEntity) -> Unit,
    onBack: () -> Unit
) {
    val isBn = AppLanguage.fromNameOrDefault(state.profile.language) == AppLanguage.BN
    val extended = SalahTheme.colors
    var selectedTab by remember { mutableIntStateOf(0) }
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    Scaffold(
        containerColor = Color.Transparent,
        contentWindowInsets = WindowInsets(0.dp),
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            LargeTopAppBar(
                windowInsets = WindowInsets(0.dp),
                scrollBehavior = scrollBehavior,
                colors = TopAppBarDefaults.largeTopAppBarColors(
                    containerColor = Color.Transparent,
                    scrolledContainerColor = extended.surfaceLevel1.copy(alpha = 0.94f)
                ),
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("qibla_tasbih_back")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = strings.stepBack)
                    }
                },
                title = {
                    Text(strings.qiblaTasbihTitle, fontWeight = FontWeight.Bold)
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .widthIn(max = 720.dp)
                    .fillMaxSize(),
                contentPadding = PaddingValues(SalahSpacing.lg),
                verticalArrangement = Arrangement.spacedBy(SalahSpacing.lg)
            ) {
                item {
                    SegmentedPillTabs(
                        tabs = listOf(strings.qiblaLiveTitle, strings.tasbihTitle),
                        selectedIndex = selectedTab,
                        onSelect = { selectedTab = it },
                        testTagPrefix = "qibla_tasbih_tab"
                    )
                }

                if (selectedTab == 0) {
                    item {
                        QiblaCompassSection(state = state, strings = strings, isBn = isBn)
                    }
                } else {
                    item {
                        DigitalTasbihSection(
                            tasbihStates = state.tasbihStates,
                            strings = strings,
                            isBn = isBn,
                            onIncrement = onIncrementTasbih,
                            onUpdateTarget = onUpdateTasbihTarget,
                            onReset = onResetTasbih
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun QiblaCompassSection(
    state: SalahTrackUiState,
    strings: AppStrings,
    isBn: Boolean
) {
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    val extended = SalahTheme.colors

    val qiblaBearing = remember(state.prayerSettings.latitude, state.prayerSettings.longitude) {
        PrayerTimeEngine.calculateQiblaBearing(
            state.prayerSettings.latitude,
            state.prayerSettings.longitude
        )
    }

    var rawAzimuth by remember { mutableFloatStateOf(0f) }
    var hasCompassSensor by remember { mutableStateOf(true) }

    DisposableEffect(context) {
        val sm = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        if (sm == null) {
            hasCompassSensor = false
            return@DisposableEffect onDispose {}
        }

        val rotSensor = sm.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
        val accelSensor = sm.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        val magSensor = sm.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)

        if (rotSensor == null && (accelSensor == null || magSensor == null)) {
            hasCompassSensor = false
            return@DisposableEffect onDispose {}
        }

        val gravity = FloatArray(3)
        val geomagnetic = FloatArray(3)
        var hasGravity = false
        var hasMag = false
        val rotationMatrix = FloatArray(9)
        val orientation = FloatArray(3)

        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                var azimuthDeg: Float? = null
                when (event.sensor.type) {
                    Sensor.TYPE_ROTATION_VECTOR -> {
                        SensorManager.getRotationMatrixFromVector(rotationMatrix, event.values)
                        SensorManager.getOrientation(rotationMatrix, orientation)
                        azimuthDeg = ((Math.toDegrees(orientation[0].toDouble()).toFloat()) + 360f) % 360f
                    }
                    Sensor.TYPE_ACCELEROMETER -> {
                        System.arraycopy(event.values, 0, gravity, 0, 3)
                        hasGravity = true
                    }
                    Sensor.TYPE_MAGNETIC_FIELD -> {
                        System.arraycopy(event.values, 0, geomagnetic, 0, 3)
                        hasMag = true
                    }
                }
                if (azimuthDeg == null && hasGravity && hasMag) {
                    if (SensorManager.getRotationMatrix(rotationMatrix, null, gravity, geomagnetic)) {
                        SensorManager.getOrientation(rotationMatrix, orientation)
                        azimuthDeg = ((Math.toDegrees(orientation[0].toDouble()).toFloat()) + 360f) % 360f
                    }
                }
                if (azimuthDeg != null) {
                    val delta = ((azimuthDeg - rawAzimuth + 540f) % 360f) - 180f
                    rawAzimuth = ((rawAzimuth + delta * 0.25f) + 360f) % 360f
                }
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
        }

        if (rotSensor != null) {
            sm.registerListener(listener, rotSensor, SensorManager.SENSOR_DELAY_UI)
        } else {
            sm.registerListener(listener, accelSensor, SensorManager.SENSOR_DELAY_UI)
            sm.registerListener(listener, magSensor, SensorManager.SENSOR_DELAY_UI)
        }

        onDispose {
            sm.unregisterListener(listener)
        }
    }

    val relativeQibla = ((qiblaBearing.toFloat() - rawAzimuth + 540f) % 360f) - 180f
    val isAligned = hasCompassSensor && abs(relativeQibla) <= 5f

    var wasAligned by remember { mutableStateOf(false) }
    LaunchedEffect(isAligned) {
        if (isAligned && !wasAligned) {
            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
        }
        wasAligned = isAligned
    }

    val ringColor by animateColorAsState(
        targetValue = if (isAligned) extended.statusDone else extended.goldHighlight,
        label = "qibla_ring_color"
    )
    val animatedDialRotation by animateFloatAsState(
        targetValue = -rawAzimuth,
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "dial_rot"
    )
    val animatedNeedleRotation by animateFloatAsState(
        targetValue = relativeQibla,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "needle_rot"
    )

    Column(verticalArrangement = Arrangement.spacedBy(SalahSpacing.lg)) {
        HeroGradientCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = strings.qiblaLiveTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${state.prayerSettings.cityName}, ${state.prayerSettings.countryName}",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.78f)
                    )
                }
                Surface(
                    color = if (isAligned) extended.statusDone else Color.White.copy(alpha = 0.14f),
                    shape = SalahRadius.pill
                ) {
                    Text(
                        text = "${qiblaBearing.roundToInt().localized(isBn)}°",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                    )
                }
            }
            if (isAligned) {
                Spacer(Modifier.height(SalahSpacing.sm))
                Surface(
                    color = extended.statusDone.copy(alpha = 0.25f),
                    shape = SalahRadius.pill,
                    border = BorderStroke(1.dp, extended.statusDone)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                        Text(strings.qiblaAlignedLabel, style = MaterialTheme.typography.labelMedium, color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        PremiumCard(
            borderColor = if (isAligned) extended.statusDone.copy(alpha = 0.6f) else extended.cardBorder
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = SalahSpacing.lg),
                contentAlignment = Alignment.Center
            ) {
                val primaryColor = MaterialTheme.colorScheme.primary
                val tickColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f)
                Canvas(modifier = Modifier.size(256.dp)) {
                    val cx = size.width / 2f
                    val cy = size.height / 2f
                    val radius = size.minDimension / 2f - 16f

                    // Outer circle
                    drawCircle(
                        color = ringColor,
                        radius = radius,
                        center = Offset(cx, cy),
                        style = Stroke(width = 4.dp.toPx())
                    )

                    // Rotating degree dial
                    rotate(degrees = animatedDialRotation, pivot = Offset(cx, cy)) {
                        for (deg in 0 until 360 step 15) {
                            val rad = Math.toRadians(deg.toDouble() - 90.0)
                            val innerR = if (deg % 90 == 0) radius - 18.dp.toPx() else radius - 9.dp.toPx()
                            val start = Offset(
                                cx + (innerR * cos(rad)).toFloat(),
                                cy + (innerR * sin(rad)).toFloat()
                            )
                            val end = Offset(
                                cx + (radius * cos(rad)).toFloat(),
                                cy + (radius * sin(rad)).toFloat()
                            )
                            drawLine(
                                color = if (deg == 0) ringColor else tickColor,
                                start = start,
                                end = end,
                                strokeWidth = if (deg % 90 == 0) 3.dp.toPx() else 1.5.dp.toPx(),
                                cap = StrokeCap.Round
                            )
                        }
                    }

                    // Qibla Needle pointing to Kaaba relative to device top
                    rotate(degrees = animatedNeedleRotation, pivot = Offset(cx, cy)) {
                        val needlePath = Path().apply {
                            moveTo(cx, cy - radius + 24.dp.toPx())
                            lineTo(cx - 12.dp.toPx(), cy + 10.dp.toPx())
                            lineTo(cx, cy)
                            lineTo(cx + 12.dp.toPx(), cy + 10.dp.toPx())
                            close()
                        }
                        drawPath(needlePath, color = if (isAligned) extended.statusDone else primaryColor)
                        drawCircle(color = extended.goldHighlight, radius = 9.dp.toPx(), center = Offset(cx, cy))
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(strings.qiblaDegreesAway, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("${qiblaBearing.roundToInt().localized(isBn)}°", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Heading", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("${rawAzimuth.roundToInt().localized(isBn)}°", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(Modifier.height(SalahSpacing.md))
            Surface(
                color = extended.surfaceLevel2,
                shape = SalahRadius.inner
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(SalahSpacing.md),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = if (hasCompassSensor) Icons.Default.Explore else Icons.Default.SensorsOff,
                        contentDescription = null,
                        tint = extended.goldHighlight,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = if (hasCompassSensor) {
                            strings.qiblaCalibrateHint
                        } else {
                            "${strings.qiblaDegreesAway}: ${qiblaBearing.roundToInt().localized(isBn)}° (Magnetometer unavailable)"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DigitalTasbihSection(
    tasbihStates: List<TasbihStateEntity>,
    strings: AppStrings,
    isBn: Boolean,
    onIncrement: (TasbihStateEntity) -> Unit,
    onUpdateTarget: (TasbihStateEntity, Int) -> Unit,
    onReset: (TasbihStateEntity) -> Unit
) {
    val extended = SalahTheme.colors
    val haptics = LocalHapticFeedback.current
    var selectedPresetId by remember(tasbihStates) {
        mutableStateOf(tasbihStates.firstOrNull()?.presetId ?: "subhanallah")
    }
    val active = tasbihStates.firstOrNull { it.presetId == selectedPresetId }
        ?: tasbihStates.firstOrNull()
        ?: TasbihStateEntity("subhanallah", "SubhanAllah", "সুবহানাল্লাহ", "سُبْحَانَ اللّٰهِ", 0, 33, 0)

    val progress = if (active.target > 0) (active.count.toFloat() / active.target.toFloat()).coerceIn(0f, 1f) else 0f
    val animProgress by animateFloatAsState(targetValue = progress, label = "tasbih_ring")

    Column(verticalArrangement = Arrangement.spacedBy(SalahSpacing.lg)) {
        // Preset Chips
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(tasbihStates, key = { it.presetId }) { item ->
                FilterChip(
                    selected = item.presetId == active.presetId,
                    onClick = { selectedPresetId = item.presetId },
                    shape = SalahRadius.pill,
                    label = { Text(if (isBn) item.labelBn else item.labelEn) },
                    modifier = Modifier.testTag("tasbih_preset_${item.presetId}")
                )
            }
        }

        // Arabic Dhikr Header + Tap Counter
        PremiumCard(containerColor = extended.paperCard, borderColor = extended.goldHighlight.copy(alpha = 0.35f)) {
            Text(
                text = active.arabicText,
                fontFamily = AmiriArabicFamily,
                fontSize = 30.sp,
                lineHeight = 46.sp,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.fillMaxWidth()
            )
            Text(
                text = if (isBn) active.labelBn else active.labelEn,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(SalahSpacing.lg))

            // Huge Interactive Tap Ring
            val interactionSource = remember { MutableInteractionSource() }
            val primaryColor = MaterialTheme.colorScheme.primary
            val trackColor = extended.cardBorder
            Box(
                modifier = Modifier
                    .size(220.dp)
                    .align(Alignment.CenterHorizontally)
                    .clip(CircleShape)
                    .clickable(
                        interactionSource = interactionSource,
                        indication = ripple(bounded = true)
                    ) {
                        val willComplete = active.count + 1 >= active.target
                        haptics.performHapticFeedback(
                            if (willComplete) HapticFeedbackType.LongPress else HapticFeedbackType.TextHandleMove
                        )
                        onIncrement(active)
                    }
                    .testTag("tasbih_tap_ring"),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize().padding(10.dp)) {
                    drawArc(
                        color = trackColor,
                        startAngle = -90f,
                        sweepAngle = 360f,
                        useCenter = false,
                        style = Stroke(width = 14.dp.toPx(), cap = StrokeCap.Round)
                    )
                    drawArc(
                        color = primaryColor,
                        startAngle = -90f,
                        sweepAngle = animProgress * 360f,
                        useCenter = false,
                        style = Stroke(width = 14.dp.toPx(), cap = StrokeCap.Round)
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = active.count.localized(isBn),
                        style = MaterialTheme.typography.displayLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "/ ${active.target.localized(isBn)}",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = strings.tasbihTapHint,
                        style = MaterialTheme.typography.labelSmall,
                        color = extended.goldHighlight
                    )
                }
            }

            Spacer(Modifier.height(SalahSpacing.lg))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = extended.surfaceLevel2,
                    shape = SalahRadius.pill
                ) {
                    Text(
                        text = "${strings.tasbihLifetimeLabel}: ${active.totalLifetime.localized(isBn)}",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }

                SecondaryButton(
                    text = strings.tasbihReset,
                    icon = Icons.Default.Refresh,
                    onClick = { onReset(active) },
                    modifier = Modifier.testTag("tasbih_reset_btn")
                )
            }

            Spacer(Modifier.height(SalahSpacing.md))
            Text(strings.targetLabel, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(6.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(33, 99, 100).forEach { targetOpt ->
                    FilterChip(
                        selected = active.target == targetOpt,
                        onClick = { onUpdateTarget(active, targetOpt) },
                        shape = SalahRadius.pill,
                        label = { Text(targetOpt.localized(isBn)) },
                        modifier = Modifier.testTag("tasbih_target_$targetOpt")
                    )
                }
            }
        }
    }
}
