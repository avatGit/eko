package com.avat.eko.ui.permissions

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.avat.eko.ui.history.BackArrowIcon
import com.avat.eko.ui.home.LocationPinIcon
import com.avat.eko.ui.theme.EKOTheme
import com.avat.eko.ui.theme.EkoBackground
import com.avat.eko.ui.theme.EkoBorder
import com.avat.eko.ui.theme.EkoGreenContainer
import com.avat.eko.ui.theme.EkoGreenText
import com.avat.eko.ui.theme.EkoOrangeContainer
import com.avat.eko.ui.theme.EkoOrangeText
import com.avat.eko.ui.theme.EkoSurface
import com.avat.eko.ui.theme.EkoSurfaceVariant
import com.avat.eko.ui.theme.EkoTextMuted
import com.avat.eko.ui.theme.EkoTextPrimary
import com.avat.eko.ui.theme.EkoTextSecondary

data class PermissionItem(
    val id: String,
    val title: String,
    val description: String,
    val isGranted: Boolean,
    val statusText: String,
    val actionText: String?
)

@Composable
fun PermissionsScreen(
    onBack: () -> Unit,
    permissionStates: Map<String, Boolean>,
    onPermissionAction: (permissionId: String) -> Unit = {}
) {

    fun permissionItem(
        id: String,
        title: String,
        description: String,
        actionWhenMissing: String
    ): PermissionItem  {
        val isGranted = permissionStates[id] == true

        return PermissionItem(
            id = id,
            title = title,
            description = description,
            isGranted = isGranted,
            statusText = when {
                isGranted -> "Accordé"
                id == "location_background" -> "A configurer"
                else -> "A autoriser"
            },
            actionText = if(isGranted) null else actionWhenMissing
        )
    }

    val essentialPermissions = listOf(
        permissionItem(
            id = "location_precise",
            title = "Localisation précise",
            description = "Enregistre la position du téléphone.",
            actionWhenMissing = "Autoriser"
        ),
        permissionItem(
            id = "location_background",
            title = "Localisation en arrière-plan",
            description = "Enregistre les positions lorsque l’application est fermée.",
            actionWhenMissing = "Gérer"
        ),
        permissionItem(
            id = "sms_receive",
            title = "Réception des SMS",
            description = "Recevoir une demande de récupération.",
            actionWhenMissing = "Autoriser"
        ),
        permissionItem(
            id = "sms_send",
            title = "Envoi des SMS",
            description = "Transmettre la position au demandeur.",
            actionWhenMissing = "Autoriser"
        )
    )

    val optionalPermissions = listOf(
        permissionItem(
            id = "notifications",
            title = "Notifications",
            description = "Recevoir les rappels et les avis de réactivation.",
            actionWhenMissing = "Autoriser"
        )
    )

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

            // Back button
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .clickable(onClick = onBack)
                    .padding(vertical = 4.dp, horizontal = 2.dp),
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

            // Title
            Text(
                text = "Autorisations",
                style = MaterialTheme.typography.displayLarge,
                color = EkoTextPrimary
            )

            Spacer(modifier = Modifier.height(24.dp))

            // ESSENTIELLES Section
            Text(
                text = "ESSENTIELLES",
                style = MaterialTheme.typography.labelSmall,
                color = EkoTextMuted,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )

            Spacer(modifier = Modifier.height(10.dp))

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, EkoBorder, RoundedCornerShape(6.dp)),
                shape = RoundedCornerShape(6.dp),
                colors = CardDefaults.cardColors(containerColor = EkoSurface)
            ) {
                Column {
                    essentialPermissions.forEachIndexed { index, item ->
                        PermissionRow(
                            item = item,
                            onAction = { onPermissionAction(item.id) }
                        )
                        if (index < essentialPermissions.size - 1) {
                            HorizontalDivider(color = EkoBorder)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // FACULTATIVES Section
            Text(
                text = "FACULTATIVES",
                style = MaterialTheme.typography.labelSmall,
                color = EkoTextMuted,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )

            Spacer(modifier = Modifier.height(10.dp))

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, EkoBorder, RoundedCornerShape(6.dp)),
                shape = RoundedCornerShape(6.dp),
                colors = CardDefaults.cardColors(containerColor = EkoSurface)
            ) {
                Column {
                    optionalPermissions.forEachIndexed { index, item ->
                        PermissionRow(
                            item = item,
                            onAction = { onPermissionAction(item.id) }
                        )
                        if (index < optionalPermissions.size - 1) {
                            HorizontalDivider(color = EkoBorder)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
private fun PermissionRow(
    item: PermissionItem,
    onAction: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(14.dp),
        verticalAlignment = Alignment.Top
    ) {
        // Icon Box
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(EkoSurfaceVariant),
            contentAlignment = Alignment.Center
        ) {
            when (item.id) {
                "location_precise" -> LocationPinIcon(modifier = Modifier.size(20.dp), tint = EkoTextSecondary)
                "location_background" -> TargetCrosshairIcon(modifier = Modifier.size(20.dp), tint = EkoTextSecondary)
                "sms_receive" -> SmsReceiveIcon(modifier = Modifier.size(20.dp), tint = EkoTextSecondary)
                "sms_send" -> SmsSendIcon(modifier = Modifier.size(20.dp), tint = EkoTextSecondary)
                "notifications" -> BellIcon(modifier = Modifier.size(20.dp), tint = EkoTextSecondary)
                else -> LocationPinIcon(modifier = Modifier.size(20.dp), tint = EkoTextSecondary)
            }
        }

        Spacer(modifier = Modifier.width(14.dp))

        // Text & Badge Column
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = item.title,
                style = MaterialTheme.typography.titleSmall,
                color = EkoTextPrimary,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(2.dp))

            Text(
                text = item.description,
                style = MaterialTheme.typography.bodyMedium,
                color = EkoTextSecondary
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Status Badge
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(if (item.isGranted) EkoGreenContainer else EkoOrangeContainer)
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(
                    text = item.statusText,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (item.isGranted) EkoGreenText else EkoOrangeText,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // Action Button
        if (item.actionText != null) {
            Spacer(modifier = Modifier.width(10.dp))
            Button(
                onClick = onAction,
                shape = RoundedCornerShape(6.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = EkoSurfaceVariant,
                    contentColor = EkoTextPrimary
                ),
                border = androidx.compose.foundation.BorderStroke(1.dp, EkoBorder),
                modifier = Modifier
                    .align(Alignment.Bottom)
                    .height(36.dp)
            ) {
                Text(
                    text = item.actionText,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun SmsReceiveIcon(
    modifier: Modifier = Modifier,
    tint: Color = EkoTextSecondary
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val strokeW = w * 0.08f

        val rect = Rect(w * 0.15f, h * 0.15f, w * 0.85f, h * 0.70f)
        val bubblePath = Path().apply {
            addRoundRect(RoundRect(rect, CornerRadius(w * 0.12f)))
            moveTo(w * 0.35f, h * 0.70f)
            lineTo(w * 0.25f, h * 0.85f)
            lineTo(w * 0.45f, h * 0.70f)
        }
        drawPath(
            path = bubblePath,
            color = tint,
            style = Stroke(width = strokeW, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
        drawLine(tint, Offset(w * 0.5f, h * 0.30f), Offset(w * 0.5f, h * 0.52f), strokeW, StrokeCap.Round)
        val arrowHead = Path().apply {
            moveTo(w * 0.38f, h * 0.42f)
            lineTo(w * 0.50f, h * 0.54f)
            lineTo(w * 0.62f, h * 0.42f)
        }
        drawPath(arrowHead, tint, style = Stroke(strokeW, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}

@Composable
fun SmsSendIcon(
    modifier: Modifier = Modifier,
    tint: Color = EkoTextSecondary
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val strokeW = w * 0.08f

        val rect = Rect(w * 0.15f, h * 0.15f, w * 0.85f, h * 0.70f)
        val bubblePath = Path().apply {
            addRoundRect(RoundRect(rect, CornerRadius(w * 0.12f)))
            moveTo(w * 0.35f, h * 0.70f)
            lineTo(w * 0.25f, h * 0.85f)
            lineTo(w * 0.45f, h * 0.70f)
        }
        drawPath(
            path = bubblePath,
            color = tint,
            style = Stroke(width = strokeW, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
        drawLine(tint, Offset(w * 0.5f, h * 0.54f), Offset(w * 0.5f, h * 0.32f), strokeW, StrokeCap.Round)
        val arrowHead = Path().apply {
            moveTo(w * 0.38f, h * 0.42f)
            lineTo(w * 0.50f, h * 0.30f)
            lineTo(w * 0.62f, h * 0.42f)
        }
        drawPath(arrowHead, tint, style = Stroke(strokeW, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}

@Composable
fun BellIcon(
    modifier: Modifier = Modifier,
    tint: Color = EkoTextSecondary
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val strokeW = w * 0.08f

        val bellPath = Path().apply {
            moveTo(w * 0.50f, h * 0.15f)
            cubicTo(w * 0.30f, h * 0.15f, w * 0.25f, h * 0.35f, w * 0.25f, h * 0.55f)
            lineTo(w * 0.18f, h * 0.70f)
            lineTo(w * 0.82f, h * 0.70f)
            lineTo(w * 0.75f, h * 0.55f)
            cubicTo(w * 0.75f, h * 0.35f, w * 0.70f, h * 0.15f, w * 0.50f, h * 0.15f)
            close()
        }
        drawPath(bellPath, tint, style = Stroke(strokeW, cap = StrokeCap.Round, join = StrokeJoin.Round))
        val clapperPath = Path().apply {
            moveTo(w * 0.40f, h * 0.72f)
            cubicTo(w * 0.40f, h * 0.82f, w * 0.60f, h * 0.82f, w * 0.60f, h * 0.72f)
        }
        drawPath(clapperPath, tint, style = Stroke(strokeW, cap = StrokeCap.Round))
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
fun PermissionsScreenPreview() {
    PermissionsScreen(
        onBack = {},
        permissionStates = mapOf(
            "location_precise" to true,
            "location_background" to false,
            "sms_receive" to false,
            "sms_send" to true,
            "notifications" to false
        )
    )
}
