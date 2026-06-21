package com.app.wealthdigest.ui.shared

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.app.wealthdigest.data.models.Briefing
import com.app.wealthdigest.data.models.Synthesis
import com.app.wealthdigest.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun BriefingCard(briefing: Briefing, modifier: Modifier = Modifier) {
    SynthesisCard(
        clientSummary = briefing.clientSummary,
        managerNotes  = briefing.managerNotes,
        timeLabel     = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(briefing.generatedAt)),
        accent        = true,
        modifier      = modifier,
    )
}

@Composable
fun SynthesisCard(synthesis: Synthesis, accent: Boolean, modifier: Modifier = Modifier) {
    SynthesisCard(
        clientSummary = synthesis.clientSummary,
        managerNotes  = synthesis.managerNotes,
        timeLabel     = friendlyTimestamp(synthesis.releasedAt),
        accent        = accent,
        modifier      = modifier,
    )
}

@Composable
fun SynthesisCard(
    clientSummary: String,
    managerNotes: String,
    timeLabel: String,
    accent: Boolean,
    modifier: Modifier = Modifier,
) {
    val shape       = RoundedCornerShape(4.dp)
    val borderColor = if (accent) GoldDark.copy(alpha = 0.5f) else BorderSubtle
    val accentColor = if (accent) GoldPrimary else TextMuted
    val bodyColor   = if (accent) TextPrimary else TextSecondary

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(NavyCard)
            .border(if (accent) 1.dp else 0.5.dp, borderColor, shape)
            .padding(horizontal = 20.dp, vertical = 18.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(5.dp, 14.dp)
                        .background(accentColor, RoundedCornerShape(2.dp)),
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "AI SYNTHESIS",
                    style = MaterialTheme.typography.labelSmall,
                    color = accentColor,
                    letterSpacing = 2.sp,
                )
            }
            Text(
                text = timeLabel,
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted,
                letterSpacing = 0.5.sp,
            )
        }

        Spacer(Modifier.height(14.dp))

        Text(
            text = clientSummary,
            style = if (accent) MaterialTheme.typography.bodyMedium else MaterialTheme.typography.bodySmall,
            color = bodyColor,
            lineHeight = if (accent) 23.sp else 20.sp,
        )

        if (managerNotes.isNotBlank()) {
            Spacer(Modifier.height(14.dp))
            HorizontalDivider(color = BorderSubtle, thickness = 0.5.dp)
            Spacer(Modifier.height(14.dp))
            Text(
                text = "NOTE FROM YOUR ADVISER",
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted,
                letterSpacing = 1.5.sp,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = managerNotes,
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
                lineHeight = 19.sp,
            )
        }
    }
}

/** "Today · 08:30" / "Yesterday" / "13 Jun" depending on how long ago. */
private fun friendlyTimestamp(millis: Long): String {
    val now      = Calendar.getInstance()
    val then     = Calendar.getInstance().apply { timeInMillis = millis }
    val sameYear = now.get(Calendar.YEAR) == then.get(Calendar.YEAR)
    val dayDiff  = now.get(Calendar.DAY_OF_YEAR) - then.get(Calendar.DAY_OF_YEAR)
    return when {
        sameYear && dayDiff == 0 -> "Today · " + SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(millis))
        sameYear && dayDiff == 1 -> "Yesterday"
        else                     -> SimpleDateFormat("d MMM", Locale.getDefault()).format(Date(millis))
    }
}
