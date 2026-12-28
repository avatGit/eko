package com.avat.eko.ui.home

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.avat.eko.ui.theme.EKOTheme
import com.avat.eko.ui.theme.EkoBackground
import com.avat.eko.ui.theme.EkoBorder
import com.avat.eko.ui.theme.EkoGreenActive
import com.avat.eko.ui.theme.EkoGreenText
import com.avat.eko.ui.theme.EkoOrangeContainer
import com.avat.eko.ui.theme.EkoOrangeSuspended
import com.avat.eko.ui.theme.EkoOrangeText
import com.avat.eko.ui.theme.EkoSurface
import com.avat.eko.ui.theme.EkoSurfaceVariant
import com.avat.eko.ui.theme.EkoTextMuted
import com.avat.eko.ui.theme.EkoTextPrimary
import com.avat.eko.ui.theme.EkoTextSecondary

@Composable
fun HomeScreen(
    protectionActive: Boolean,
    reactivationMessage: String?,
    lastPositionMessage: String?,
    onToggleProtection: () -> Unit,
    onOpenHistory: () -> Unit,
    permissionsGranted: Boolean = true,
    onOpenPermissions: () -> Unit = {},
    lastPositionRawCoordinates: String? = null
) {
    val context = LocalContext.current

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = EkoBackground
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            // Header EKO - Title and Subtitle side by side as in mockups
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "EKO",
                    style = MaterialTheme.typography.displayLarge,
                    color = EkoTextPrimary
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "Suivi des positions du téléphone",
                    style = MaterialTheme.typography.bodyMedium,
                    color = EkoTextSecondary,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider(color = EkoBorder)
            Spacer(modifier = Modifier.height(20.dp))

            // Section Suivi de position
            Text(
                text = "Suivi de position",
                style = MaterialTheme.typography.titleLarge,
                color = EkoTextPrimary
            )
            Spacer(modifier = Modifier.height(12.dp))

            // Status Card / Badge
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(6.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color.Transparent
                ),
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(
                                if (protectionActive) Color(0xFF1B4031) else Color(0xFF4B281D)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (protectionActive) {
                            ShieldIcon(
                                modifier = Modifier.size(24.dp),
                                tint = EkoGreenText,
                                isCheck = true
                            )
                        } else {
                            ShieldIcon(
                                modifier = Modifier.size(24.dp),
                                tint = EkoOrangeText,
                                isCheck = false
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(14.dp))

                    Column {
                        Text(
                            text = if (protectionActive) "Actif" else "Désactivée",
                            style = MaterialTheme.typography.titleMedium,
                            color = if (protectionActive) EkoGreenText else EkoOrangeText,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = if (protectionActive) {
                                "L’enregistrement des positions est actif."
                            } else {
                                reactivationMessage ?: "Réactivation prévue à 18:30"
                            },
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontStyle = if (protectionActive) FontStyle.Italic else FontStyle.Normal
                            ),
                            color = EkoTextSecondary
                        )
                    }
                }
            }

            // Main Central Action Button
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 28.dp, bottom = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(144.dp)
                        .clip(CircleShape)
                        .background(if (protectionActive) EkoGreenActive else EkoOrangeSuspended)
                        .clickable(onClick = onToggleProtection),
                    contentAlignment = Alignment.Center
                ) {
                    if (protectionActive) {
                        ShieldPauseIcon(
                            modifier = Modifier.size(64.dp),
                            tint = Color(0xFF0F1012)
                        )
                    } else {
                        ShieldCheckIcon(
                            modifier = Modifier.size(64.dp),
                            tint = Color(0xFF0F1012)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = if (protectionActive) "DÉSACTIVER LE SUIVI" else "ACTIVER LE SUIVI",
                    style = MaterialTheme.typography.labelLarge,
                    color = EkoTextPrimary,
                    fontWeight = FontWeight.Bold
                )
            }

            // Card Autorisations under circular tracking button
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, EkoBorder, RoundedCornerShape(6.dp))
                    .clickable(onClick = onOpenPermissions),
                shape = RoundedCornerShape(6.dp),
                colors = CardDefaults.cardColors(containerColor = EkoSurface)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color.Transparent),
                        contentAlignment = Alignment.Center
                    ) {
                        if (permissionsGranted) {
                            CheckMarkIcon(
                                modifier = Modifier.size(20.dp),
                                tint = EkoGreenText
                            )
                        } else {
                            ExclamationIcon(
                                modifier = Modifier.size(20.dp),
                                tint = EkoOrangeText
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(14.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Autorisations",
                            style = MaterialTheme.typography.titleSmall,
                            color = EkoTextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = if (permissionsGranted) "Autorisations essentielles accordées" else "Configuration incomplète",
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (permissionsGranted) EkoGreenText else EkoOrangeText,
                            fontWeight = FontWeight.Medium
                        )
                        if (!permissionsGranted) {
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Gérer les autorisations",
                                style = MaterialTheme.typography.bodySmall,
                                color = EkoTextSecondary
                            )
                        }
                    }

                    ChevronRightIcon(
                        modifier = Modifier.size(20.dp),
                        tint = EkoTextSecondary
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Section Dernière position
            Text(
                text = "Dernière position",
                style = MaterialTheme.typography.titleLarge,
                color = EkoTextPrimary
            )
            Spacer(modifier = Modifier.height(12.dp))

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, EkoBorder, RoundedCornerShape(6.dp)),
                shape = RoundedCornerShape(6.dp),
                colors = CardDefaults.cardColors(containerColor = EkoSurface)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(6.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        LocationPinIcon(
                            modifier = Modifier.size(20.dp),
                            tint = EkoTextSecondary
                        )
                    }

                    Spacer(modifier = Modifier.width(14.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        if (lastPositionMessage != null) {
                            val lines = lastPositionMessage.split("\n")
                            Text(
                                text = lines.firstOrNull() ?: lastPositionMessage,
                                style = MaterialTheme.typography.titleSmall,
                                color = EkoTextPrimary,
                                fontWeight = FontWeight.SemiBold
                            )
                            lines.drop(1).forEach { line ->
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = line,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = EkoTextSecondary
                                )
                            }
                        } else {
                            Text(
                                text = "Aucune position enregistrée",
                                style = MaterialTheme.typography.titleSmall,
                                color = EkoTextPrimary,
                                fontWeight = FontWeight.SemiBold
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Les positions s'afficheront ici.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = EkoTextSecondary
                            )
                        }
                    }

                    if (lastPositionMessage != null) {
                        val textToCopy = lastPositionRawCoordinates ?: extractCoordinatesToCopy(lastPositionMessage)
                        if (textToCopy.isNotBlank()) {
                            Spacer(modifier = Modifier.width(8.dp))
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(EkoSurfaceVariant)
                                    .clickable {
                                        val clipboardManager = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                                        val clip = ClipData.newPlainText("Coordonnées", textToCopy)
                                        clipboardManager?.setPrimaryClip(clip)
                                        Toast.makeText(context, "Coordonnées copiées", Toast.LENGTH_SHORT).show()
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                CopyIcon(
                                    modifier = Modifier.size(18.dp),
                                    tint = EkoTextSecondary
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Action Row: Voir l'historique
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(6.dp))
                    .clickable(onClick = onOpenHistory)
                    .padding(vertical = 12.dp, horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                HistoryClockIcon(
                    modifier = Modifier.size(20.dp),
                    tint = EkoTextSecondary
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "Voir l’historique",
                    style = MaterialTheme.typography.bodyLarge,
                    color = EkoTextPrimary,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.weight(1f)
                )
                ChevronRightIcon(
                    modifier = Modifier.size(20.dp),
                    tint = EkoTextSecondary
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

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

/**
 * Extraction lisible des coordonnées depuis un message ou une chaîne de texte.
 */
fun extractCoordinatesToCopy(text: String): String {
    val lines = text.split("\n")
    val coordLine = lines.firstOrNull { it.contains("°") || it.contains(",") || it.contains(".") } ?: text
    return coordLine.replace(" · ", ", ").trim()
}

/**
 * Composable pour l'écran de suspension / désactivation temporaire du suivi.
 */
@Composable
fun DisableProtectionContent(
    onConfirm: (durationMinutes: Int?) -> Unit,
    onCancel: () -> Unit
) {
    var selectedOption by remember { mutableIntStateOf(4) }
    var customHours by remember { mutableIntStateOf(2) }
    var customMinutes by remember { mutableIntStateOf(15) }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = EkoBackground
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            // Top Badge Suspension
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(EkoOrangeContainer),
                    contentAlignment = Alignment.Center
                ) {
                    PauseIcon(
                        modifier = Modifier.size(16.dp),
                        tint = EkoOrangeText
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "SUSPENSION",
                    style = MaterialTheme.typography.labelSmall,
                    color = EkoOrangeText,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Désactiver le suivi de position",
                style = MaterialTheme.typography.headlineMedium,
                color = EkoTextPrimary
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Le suivi sera suspendu pendant la durée choisie.",
                style = MaterialTheme.typography.bodyMedium,
                color = EkoTextSecondary
            )

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Durée de suspension",
                style = MaterialTheme.typography.titleMedium,
                color = EkoTextPrimary
            )

            Spacer(modifier = Modifier.height(14.dp))

            val options = listOf(
                "1 heure",
                "3 heures",
                "8 heures",
                "24 heures",
                "Jusqu’à réactivation manuelle",
                "Choisir une durée..."
            )

            options.forEachIndexed { index, optionText ->
                val isSelected = selectedOption == index
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 5.dp)
                        .border(
                            width = 1.dp,
                            color = if (isSelected) EkoOrangeText else EkoBorder,
                            shape = RoundedCornerShape(6.dp)
                        )
                        .clickable { selectedOption = index },
                    shape = RoundedCornerShape(6.dp),
                    colors = CardDefaults.cardColors(containerColor = EkoSurface)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = optionText,
                            style = MaterialTheme.typography.bodyLarge,
                            color = EkoTextPrimary,
                            fontWeight = FontWeight.Medium
                        )

                        RadioButton(
                            selected = isSelected,
                            onClick = { selectedOption = index },
                            colors = RadioButtonDefaults.colors(
                                selectedColor = EkoOrangeText,
                                unselectedColor = EkoTextMuted
                            )
                        )
                    }
                }

                if (index == 5 && isSelected) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp, bottom = 6.dp)
                            .border(1.dp, EkoBorder, RoundedCornerShape(6.dp)),
                        shape = RoundedCornerShape(6.dp),
                        colors = CardDefaults.cardColors(containerColor = EkoSurfaceVariant)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceAround
                            ) {
                                Text(
                                    text = "Heures",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = EkoTextSecondary,
                                    modifier = Modifier.weight(1f),
                                    fontWeight = FontWeight.Medium
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = "Minutes",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = EkoTextSecondary,
                                    modifier = Modifier.weight(1f),
                                    fontWeight = FontWeight.Medium
                                )
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                CustomStepper(
                                    value = customHours,
                                    onDecrease = { if (customHours > 0) customHours-- },
                                    onIncrease = { customHours++ },
                                    modifier = Modifier.weight(1f)
                                )

                                CustomStepper(
                                    value = customMinutes,
                                    onDecrease = { if (customMinutes > 0) customMinutes -= 5 },
                                    onIncrease = { if (customMinutes < 55) customMinutes += 5 },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            // Action Buttons
            Button(
                onClick = {
                    val minutes = when (selectedOption) {
                        0 -> 60
                        1 -> 180
                        2 -> 480
                        3 -> 1440
                        4 -> null
                        5 -> (customHours * 60) + customMinutes
                        else -> null
                    }
                    onConfirm(minutes)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(6.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = EkoOrangeSuspended,
                    contentColor = Color(0xFF0F1012)
                )
            ) {
                Text(
                    text = "Désactiver le suivi",
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            TextButton(
                onClick = onCancel,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Text(
                    text = "Annuler",
                    style = MaterialTheme.typography.bodyLarge,
                    color = EkoTextPrimary,
                    fontWeight = FontWeight.Medium
                )
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

@Composable
private fun CustomStepper(
    value: Int,
    onDecrease: () -> Unit,
    onIncrease: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .border(1.dp, EkoBorder, RoundedCornerShape(6.dp))
            .background(EkoSurface, RoundedCornerShape(6.dp))
            .padding(horizontal = 4.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        IconButton(
            onClick = onDecrease,
            modifier = Modifier.size(32.dp)
        ) {
            RemoveIcon(
                modifier = Modifier.size(18.dp),
                tint = EkoOrangeText
            )
        }

        Text(
            text = "$value",
            style = MaterialTheme.typography.titleMedium,
            color = EkoTextPrimary,
            fontWeight = FontWeight.Bold
        )

        IconButton(
            onClick = onIncrease,
            modifier = Modifier.size(32.dp)
        ) {
            AddIcon(
                modifier = Modifier.size(18.dp),
                tint = EkoOrangeText
            )
        }
    }
}

@Composable
fun CopyIcon(
    modifier: Modifier = Modifier,
    tint: Color = EkoTextSecondary
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val strokeW = w * 0.10f

        val backRect = Rect(w * 0.35f, h * 0.15f, w * 0.85f, h * 0.65f)
        drawRoundRect(
            color = tint,
            topLeft = Offset(backRect.left, backRect.top),
            size = Size(backRect.width, backRect.height),
            cornerRadius = CornerRadius(w * 0.08f),
            style = Stroke(width = strokeW)
        )

        val frontRect = Rect(w * 0.15f, h * 0.35f, w * 0.65f, h * 0.85f)
        drawRoundRect(
            color = tint,
            topLeft = Offset(frontRect.left, frontRect.top),
            size = Size(frontRect.width, frontRect.height),
            cornerRadius = CornerRadius(w * 0.08f),
            style = Stroke(width = strokeW)
        )
    }
}

@Composable
fun CheckMarkIcon(
    modifier: Modifier = Modifier,
    tint: Color = EkoGreenText
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val strokeW = w * 0.12f

        val checkPath = Path().apply {
            moveTo(w * 0.22f, h * 0.50f)
            lineTo(w * 0.42f, h * 0.70f)
            lineTo(w * 0.78f, h * 0.30f)
        }
        drawPath(checkPath, tint, style = Stroke(strokeW, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}

@Composable
fun ExclamationIcon(
    modifier: Modifier = Modifier,
    tint: Color = EkoOrangeText
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val strokeW = w * 0.10f

        drawCircle(
            color = tint,
            radius = w * 0.38f,
            center = Offset(w / 2, h / 2),
            style = Stroke(width = strokeW)
        )
        drawLine(tint, Offset(w * 0.5f, h * 0.28f), Offset(w * 0.5f, h * 0.52f), strokeW, StrokeCap.Round)
        drawCircle(tint, radius = strokeW * 0.6f, center = Offset(w * 0.5f, h * 0.68f))
    }
}

@Composable
fun LocationPinIcon(
    modifier: Modifier = Modifier,
    tint: Color = EkoTextSecondary
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val center = Offset(w * 0.5f, h * 0.38f)
        val r = w * 0.26f

        val path = Path().apply {
            addOval(Rect(center, r))
            moveTo(center.x - r * 0.9f, center.y + r * 0.2f)
            lineTo(center.x, h * 0.92f)
            lineTo(center.x + r * 0.9f, center.y + r * 0.2f)
        }
        drawPath(
            path = path,
            color = tint,
            style = Stroke(width = w * 0.09f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
        drawCircle(
            color = tint,
            radius = r * 0.4f,
            center = center,
            style = Stroke(width = w * 0.08f)
        )
    }
}

@Composable
fun HistoryClockIcon(
    modifier: Modifier = Modifier,
    tint: Color = EkoTextSecondary
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val center = Offset(w / 2, h / 2)
        val r = w * 0.35f
        val strokeW = w * 0.08f

        drawCircle(
            color = tint,
            radius = r,
            center = center,
            style = Stroke(width = strokeW)
        )
        drawLine(
            color = tint,
            start = center,
            end = Offset(center.x, center.y - r * 0.6f),
            strokeWidth = strokeW,
            cap = StrokeCap.Round
        )
        drawLine(
            color = tint,
            start = center,
            end = Offset(center.x + r * 0.5f, center.y),
            strokeWidth = strokeW,
            cap = StrokeCap.Round
        )
    }
}

@Composable
fun ChevronRightIcon(
    modifier: Modifier = Modifier,
    tint: Color = EkoTextSecondary
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val path = Path().apply {
            moveTo(w * 0.35f, h * 0.20f)
            lineTo(w * 0.65f, h * 0.50f)
            lineTo(w * 0.35f, h * 0.80f)
        }
        drawPath(
            path = path,
            color = tint,
            style = Stroke(width = w * 0.10f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
    }
}

@Composable
fun LockIcon(
    modifier: Modifier = Modifier,
    tint: Color = EkoTextMuted
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val strokeW = w * 0.10f

        val shacklePath = Path().apply {
            moveTo(w * 0.30f, h * 0.50f)
            lineTo(w * 0.30f, h * 0.32f)
            cubicTo(w * 0.30f, h * 0.14f, w * 0.70f, h * 0.14f, w * 0.70f, h * 0.32f)
            lineTo(w * 0.70f, h * 0.50f)
        }
        drawPath(
            path = shacklePath,
            color = tint,
            style = Stroke(width = strokeW, cap = StrokeCap.Round)
        )

        val bodyRect = Rect(w * 0.20f, h * 0.45f, w * 0.80f, h * 0.90f)
        drawRoundRect(
            color = tint,
            topLeft = Offset(bodyRect.left, bodyRect.top),
            size = Size(bodyRect.width, bodyRect.height),
            cornerRadius = CornerRadius(w * 0.10f),
            style = Stroke(width = strokeW)
        )

        drawCircle(
            color = tint,
            radius = w * 0.08f,
            center = Offset(w * 0.50f, h * 0.65f)
        )
    }
}

@Composable
private fun AddIcon(modifier: Modifier = Modifier, tint: Color = EkoOrangeText) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val strokeW = w * 0.12f
        drawLine(tint, Offset(w * 0.2f, h * 0.5f), Offset(w * 0.8f, h * 0.5f), strokeW, StrokeCap.Round)
        drawLine(tint, Offset(w * 0.5f, h * 0.2f), Offset(w * 0.5f, h * 0.8f), strokeW, StrokeCap.Round)
    }
}

@Composable
private fun RemoveIcon(modifier: Modifier = Modifier, tint: Color = EkoOrangeText) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val strokeW = w * 0.12f
        drawLine(tint, Offset(w * 0.2f, h * 0.5f), Offset(w * 0.8f, h * 0.5f), strokeW, StrokeCap.Round)
    }
}

@Composable
private fun PauseIcon(modifier: Modifier = Modifier, tint: Color = EkoOrangeText) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val barW = w * 0.20f
        val barH = h * 0.60f
        val topY = h * 0.20f
        drawRoundRect(tint, Offset(w * 0.30f - barW / 2, topY), Size(barW, barH), CornerRadius(barW / 2))
        drawRoundRect(tint, Offset(w * 0.70f - barW / 2, topY), Size(barW, barH), CornerRadius(barW / 2))
    }
}

@Composable
private fun ShieldIcon(
    modifier: Modifier = Modifier,
    tint: Color = EkoGreenText,
    isCheck: Boolean = true
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val path = Path().apply {
            moveTo(w * 0.5f, h * 0.08f)
            cubicTo(w * 0.78f, h * 0.08f, w * 0.90f, h * 0.20f, w * 0.90f, h * 0.38f)
            cubicTo(w * 0.90f, h * 0.70f, w * 0.65f, h * 0.90f, w * 0.5f, h * 0.95f)
            cubicTo(w * 0.35f, h * 0.90f, w * 0.10f, h * 0.70f, w * 0.10f, h * 0.38f)
            cubicTo(w * 0.10f, h * 0.20f, w * 0.22f, h * 0.08f, w * 0.5f, h * 0.08f)
            close()
        }
        drawPath(
            path = path,
            color = tint,
            style = Stroke(width = w * 0.10f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )

        if (isCheck) {
            val checkPath = Path().apply {
                moveTo(w * 0.36f, h * 0.50f)
                lineTo(w * 0.46f, h * 0.62f)
                lineTo(w * 0.66f, h * 0.40f)
            }
            drawPath(
                path = checkPath,
                color = tint,
                style = Stroke(width = w * 0.10f, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
        } else {
            val barW = w * 0.08f
            val barH = h * 0.24f
            val topY = h * 0.38f
            drawRoundRect(
                color = tint,
                topLeft = Offset(w * 0.40f - barW / 2, topY),
                size = Size(barW, barH),
                cornerRadius = CornerRadius(barW / 2)
            )
            drawRoundRect(
                color = tint,
                topLeft = Offset(w * 0.59f - barW / 2, topY),
                size = Size(barW, barH),
                cornerRadius = CornerRadius(barW / 2)
            )
        }
    }
}

@Composable
private fun ShieldPauseIcon(
    modifier: Modifier = Modifier,
    tint: Color = Color(0xFF0F1012)
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val path = Path().apply {
            moveTo(w * 0.5f, h * 0.08f)
            cubicTo(w * 0.78f, h * 0.08f, w * 0.90f, h * 0.20f, w * 0.90f, h * 0.38f)
            cubicTo(w * 0.90f, h * 0.70f, w * 0.65f, h * 0.90f, w * 0.5f, h * 0.95f)
            cubicTo(w * 0.35f, h * 0.90f, w * 0.10f, h * 0.70f, w * 0.10f, h * 0.38f)
            cubicTo(w * 0.10f, h * 0.20f, w * 0.22f, h * 0.08f, w * 0.5f, h * 0.08f)
            close()
        }
        drawPath(
            path = path,
            color = tint,
            style = Stroke(width = w * 0.09f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
        val barW = w * 0.08f
        val barH = h * 0.26f
        val topY = h * 0.37f
        drawRoundRect(
            color = tint,
            topLeft = Offset(w * 0.41f - barW / 2, topY),
            size = Size(barW, barH),
            cornerRadius = CornerRadius(barW / 2)
        )
        drawRoundRect(
            color = tint,
            topLeft = Offset(w * 0.59f - barW / 2, topY),
            size = Size(barW, barH),
            cornerRadius = CornerRadius(barW / 2)
        )
    }
}

@Composable
private fun ShieldCheckIcon(
    modifier: Modifier = Modifier,
    tint: Color = Color(0xFF0F1012)
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val path = Path().apply {
            moveTo(w * 0.5f, h * 0.08f)
            cubicTo(w * 0.78f, h * 0.08f, w * 0.90f, h * 0.20f, w * 0.90f, h * 0.38f)
            cubicTo(w * 0.90f, h * 0.70f, w * 0.65f, h * 0.90f, w * 0.5f, h * 0.95f)
            cubicTo(w * 0.35f, h * 0.90f, w * 0.10f, h * 0.70f, w * 0.10f, h * 0.38f)
            cubicTo(w * 0.10f, h * 0.20f, w * 0.22f, h * 0.08f, w * 0.5f, h * 0.08f)
            close()
        }
        drawPath(
            path = path,
            color = tint,
            style = Stroke(width = w * 0.09f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
        val checkPath = Path().apply {
            moveTo(w * 0.36f, h * 0.50f)
            lineTo(w * 0.46f, h * 0.62f)
            lineTo(w * 0.66f, h * 0.40f)
        }
        drawPath(
            path = checkPath,
            color = tint,
            style = Stroke(width = w * 0.09f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
    }
}

@Preview(showBackground = true)
@Composable
fun HomeScreenActivePreview() {
    EKOTheme {
        HomeScreen(
            protectionActive = true,
            reactivationMessage = null,
            lastPositionMessage = "16 déc. 2026 à 14:32\n48,8566° N  ·  2,3522° E\nPrécision estimée : ± 8 m",
            onToggleProtection = {},
            onOpenHistory = {},
            permissionsGranted = true,
            onOpenPermissions = {},
            lastPositionRawCoordinates = "48.8566, 2.3522"
        )
    }
}

@Preview(showBackground = true)
@Composable
fun HomeScreenPermissionsIncompletePreview() {
    EKOTheme {
        HomeScreen(
            protectionActive = true,
            reactivationMessage = null,
            lastPositionMessage = "16 déc. 2026 à 14:32\n48,8566° N  ·  2,3522° E\nPrécision estimée : ± 8 m",
            onToggleProtection = {},
            onOpenHistory = {},
            permissionsGranted = false,
            onOpenPermissions = {},
            lastPositionRawCoordinates = "48.8566, 2.3522"
        )
    }
}

@Preview(showBackground = true)
@Composable
fun HomeScreenDisabledPreview() {
    EKOTheme {
        HomeScreen(
            protectionActive = false,
            reactivationMessage = "Réactivation prévue à 18:30",
            lastPositionMessage = null,
            onToggleProtection = {},
            onOpenHistory = {},
            permissionsGranted = false,
            onOpenPermissions = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
fun DisableProtectionContentPreview() {
    EKOTheme {
        DisableProtectionContent(
            onConfirm = {},
            onCancel = {}
        )
    }
}
