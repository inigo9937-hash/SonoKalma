package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.core.audio.TrafficZone
import com.example.ui.theme.BrandColors

@Composable
fun SchoolHeroBanner(
    badge: String,
    title: String,
    subtitle: String,
    gradientStart: Color,
    gradientEnd: Color,
    privacyPill: String,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(Brush.linearGradient(listOf(gradientStart, gradientEnd)))
            .padding(16.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Surface(
                    color = Color.White.copy(alpha = 0.16f),
                    shape = RoundedCornerShape(99.dp)
                ) {
                    Text(
                        text = badge,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
                Surface(
                    color = BrandColors.Slate950.copy(alpha = 0.45f),
                    shape = RoundedCornerShape(99.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = "Privacidad LOPIVI",
                            tint = Color(0xFFA7F3D0),
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = privacyPill,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFFA7F3D0)
                        )
                    }
                }
            }
            Text(
                text = title,
                style = MaterialTheme.typography.headlineMedium,
                color = Color.White
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.90f)
            )
        }
    }
}

@Composable
fun KpiMetricTile(
    label: String,
    value: String,
    caption: String,
    accentColor: Color = BrandColors.Slate900,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = androidx.compose.foundation.BorderStroke(1.dp, BrandColors.BorderLight)
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = label.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = BrandColors.Slate600
            )
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium,
                color = accentColor
            )
            Text(
                text = caption,
                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 11.5.sp),
                color = BrandColors.Slate600
            )
        }
    }
}

@Composable
fun AnimatedDecibelGauge(
    currentDb: Double,
    thresholdDb: Int,
    zone: TrafficZone,
    calmRatioPct: Int,
    modifier: Modifier = Modifier
) {
    val animatedSweep by animateFloatAsState(
        targetValue = ((currentDb.toFloat() - 30f) / 70f).coerceIn(0.05f, 1f) * 240f,
        animationSpec = spring(),
        label = "db_sweep"
    )
    val zoneColor by animateColorAsState(
        targetValue = when (zone) {
            TrafficZone.GREEN -> BrandColors.SemVerdeBd
            TrafficZone.AMBER -> BrandColors.SemNaranjaBd
            TrafficZone.RED -> BrandColors.SemRojoBd
        },
        label = "zone_color"
    )
    val zoneLabel = when (zone) {
        TrafficZone.GREEN -> "LUZ VERDE · CALMA"
        TrafficZone.AMBER -> "LUZ ÁMBAR · ATENCIÓN"
        TrafficZone.RED -> "LUZ ROJA · EXCESO"
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.size(190.dp)
        ) {
            Canvas(modifier = Modifier.size(180.dp)) {
                val stroke = Stroke(width = 18.dp.toPx(), cap = StrokeCap.Round)
                val arcSize = Size(size.width - 20.dp.toPx(), size.height - 20.dp.toPx())
                val topLeft = Offset(10.dp.toPx(), 10.dp.toPx())
                drawArc(
                    color = BrandColors.BorderLight,
                    startAngle = 150f,
                    sweepAngle = 240f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = stroke
                )
                drawArc(
                    color = zoneColor,
                    startAngle = 150f,
                    sweepAngle = animatedSweep,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = stroke
                )
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "${currentDb.toInt()} dB",
                    style = MaterialTheme.typography.headlineMedium.copy(fontSize = 34.sp),
                    color = BrandColors.Slate900
                )
                Text(
                    text = "Umbral ${thresholdDb} dB",
                    style = MaterialTheme.typography.labelSmall,
                    color = BrandColors.Slate600
                )
                Spacer(modifier = Modifier.height(4.dp))
                Surface(
                    color = zoneColor.copy(alpha = 0.16f),
                    shape = RoundedCornerShape(99.dp)
                ) {
                    Text(
                        text = zoneLabel,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = zoneColor,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
        }
        Text(
            text = "Tiempo en calma: $calmRatioPct%",
            style = MaterialTheme.typography.labelLarge,
            color = BrandColors.TealEduDark
        )
    }
}

@Composable
fun MicroPauseOverlayDialog(
    secondsLeft: Int,
    onDismiss: () -> Unit
) {
    if (secondsLeft <= 0) return
    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = BrandColors.Slate900)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(72.dp)
                        .clip(CircleShape)
                        .background(BrandColors.TealEdu.copy(alpha = 0.25f))
                ) {
                    Icon(
                        imageVector = Icons.Default.SelfImprovement,
                        contentDescription = "Micro-Pausa Vuelta a la Calma",
                        tint = Color(0xFF5EEAD4),
                        modifier = Modifier.size(38.dp)
                    )
                }
                Text(
                    text = "Micro-Pausa · Vuelta a la Calma",
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "${secondsLeft}s",
                    style = MaterialTheme.typography.headlineMedium.copy(fontSize = 42.sp),
                    color = Color(0xFF5EEAD4)
                )
                Text(
                    text = "Respiración 4-4-4 · Cuenco Tibetano 432 Hz activo. Sin gritos ni estímulos.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = BrandColors.Slate400,
                    textAlign = TextAlign.Center
                )
                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(containerColor = BrandColors.TealEdu),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("close_micropause_button")
                ) {
                    Text("Finalizar Pausa")
                }
            }
        }
    }
}
