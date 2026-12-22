package com.avat.eko.ui.history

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.avat.eko.ui.home.LocationPinIcon
import com.avat.eko.ui.home.LockIcon
import com.avat.eko.ui.theme.EKOTheme
import com.avat.eko.ui.theme.EkoBackground
import com.avat.eko.ui.theme.EkoBorder
import com.avat.eko.ui.theme.EkoSurface
import com.avat.eko.ui.theme.EkoSurfaceVariant
import com.avat.eko.ui.theme.EkoTextMuted
import com.avat.eko.ui.theme.EkoTextPrimary
import com.avat.eko.ui.theme.EkoTextSecondary

data class LocationHistoryItem(
    val date: String,
    val coordinates: String,
    val accuracy: String?
)

@Composable
fun HistoryScreen(
    locations: List<LocationHistoryItem>,
    onBack: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = EkoBackground
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp)
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            // Back button
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = onBack)
                    .padding(vertical = 78.dp, horizontal = 2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                BackArrowIcon(
                    modifier = Modifier.size(18.dp),
                    tint = EkoTextPrimary
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Accueil",
                    style = MaterialTheme.typography.bodyLarge,
                    color = EkoTextPrimary,
                    fontWeight = FontWeight.Medium
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Header Title
            Text(
                text = "Historique",
                style = MaterialTheme.typography.displayLarge,
                color = EkoTextPrimary
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "Positions enregistrées sur ce téléphone",
                style = MaterialTheme.typography.bodyMedium,
                color = EkoTextSecondary
            )

            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider(color = EkoBorder)
            Spacer(modifier = Modifier.height(16.dp))

            // Main Content Area
            if (locations.isEmpty()) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .border(1.dp, EkoBorder, RoundedCornerShape(16.dp))
                            .background(EkoSurface, RoundedCornerShape(16.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        TargetCrosshairIcon(
                            modifier = Modifier.size(28.dp),
                            tint = EkoTextSecondary
                        )
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    Text(
                        text = "Aucune position enregistrée",
                        style = MaterialTheme.typography.titleLarge,
                        color = EkoTextPrimary,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = "Les positions enregistrées apparaîtront ici.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = EkoTextSecondary
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(locations) { location ->
                        LocationHistoryCard(location)
                    }
                }
            }

            // Footer
            HorizontalDivider(color = EkoBorder)
            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                LockIcon(
                    modifier = Modifier.size(14.dp),
                    tint = EkoTextMuted
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Données stockées sur cet appareil",
                    style = MaterialTheme.typography.labelSmall,
                    color = EkoTextMuted
                )
            }
        }
    }
}

@Composable
private fun LocationHistoryCard(location: LocationHistoryItem) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, EkoBorder, RoundedCornerShape(14.dp)),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = EkoSurface)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(EkoSurfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                LocationPinIcon(
                    modifier = Modifier.size(20.dp),
                    tint = EkoTextSecondary
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = location.date,
                    style = MaterialTheme.typography.titleSmall,
                    color = EkoTextPrimary,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = location.coordinates,
                    style = MaterialTheme.typography.bodySmall,
                    color = EkoTextSecondary
                )
            }

            location.accuracy?.let { accuracyText ->
                Spacer(modifier = Modifier.width(8.dp))
                val formattedAccuracy = if (accuracyText.startsWith("±")) accuracyText else "± $accuracyText"
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(EkoSurfaceVariant)
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = formattedAccuracy,
                        style = MaterialTheme.typography.bodySmall,
                        color = EkoTextSecondary
                    )
                }
            }
        }
    }
}

@Composable
fun BackArrowIcon(
    modifier: Modifier = Modifier,
    tint: Color = EkoTextPrimary
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val strokeW = w * 0.10f

        drawLine(
            color = tint,
            start = Offset(w * 0.85f, h * 0.50f),
            end = Offset(w * 0.15f, h * 0.50f),
            strokeWidth = strokeW,
            cap = StrokeCap.Round
        )
        val headPath = Path().apply {
            moveTo(w * 0.45f, h * 0.22f)
            lineTo(w * 0.15f, h * 0.50f)
            lineTo(w * 0.45f, h * 0.78f)
        }
        drawPath(
            path = headPath,
            color = tint,
            style = Stroke(width = strokeW, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
    }
}

@Composable
private fun TargetCrosshairIcon(
    modifier: Modifier = Modifier,
    tint: Color = EkoTextSecondary
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val center = Offset(w / 2, h / 2)
        val radius = w * 0.28f
        val strokeW = w * 0.08f

        drawCircle(
            color = tint,
            radius = radius,
            center = center,
            style = Stroke(width = strokeW)
        )
        drawCircle(
            color = tint,
            radius = w * 0.06f,
            center = center
        )
        val tickLen = w * 0.14f
        val offsetFromCenter = radius + w * 0.06f
        drawLine(tint, Offset(center.x, center.y - offsetFromCenter), Offset(center.x, center.y - offsetFromCenter - tickLen), strokeW, StrokeCap.Round)
        drawLine(tint, Offset(center.x, center.y + offsetFromCenter), Offset(center.x, center.y + offsetFromCenter + tickLen), strokeW, StrokeCap.Round)
        drawLine(tint, Offset(center.x - offsetFromCenter, center.y), Offset(center.x - offsetFromCenter - tickLen, center.y), strokeW, StrokeCap.Round)
        drawLine(tint, Offset(center.x + offsetFromCenter, center.y), Offset(center.x + offsetFromCenter + tickLen, center.y), strokeW, StrokeCap.Round)
    }
}

@Preview(showBackground = true)
@Composable
fun HistoryScreenEmptyPreview() {
    EKOTheme {
        HistoryScreen(
            locations = emptyList(),
            onBack = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
fun HistoryScreenPopulatedPreview() {
    EKOTheme {
        HistoryScreen(
            locations = listOf(
                LocationHistoryItem("16 déc. 2026 à 14:32", "48,8566° N · 2,3522° E", "8 m"),
                LocationHistoryItem("16 déc. 2026 à 13:48", "48,8591° N · 2,3470° E", "12 m"),
                LocationHistoryItem("16 déc. 2026 à 12:16", "48,8610° N · 2,3361° E", "15 m"),
                LocationHistoryItem("15 déc. 2026 à 19:05", "48,8528° N · 2,3498° E", "9 m"),
                LocationHistoryItem("15 déc. 2026 à 17:41", "48,8486° N · 2,3553° E", null)
            ),
            onBack = {}
        )
    }
}
