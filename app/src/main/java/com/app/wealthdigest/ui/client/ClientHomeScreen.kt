package com.app.wealthdigest.ui.client

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.shape.CircleShape
import com.app.wealthdigest.data.models.ImpactType
import com.app.wealthdigest.ui.shared.RefreshableBox
import com.app.wealthdigest.ui.theme.*
import com.app.wealthdigest.viewmodel.ClientViewModel
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun ClientHomeScreen(viewModel: ClientViewModel) {
    LaunchedEffect(Unit) {
        viewModel.loadClient("1")
    }

    val client    by viewModel.client.collectAsState()
    val briefing  by viewModel.briefing.collectAsState()
    val syntheses by viewModel.syntheses.collectAsState()

    val greeting = when (Calendar.getInstance().get(Calendar.HOUR_OF_DAY)) {
        in 0..11  -> "Good morning"
        in 12..17 -> "Good afternoon"
        else      -> "Good evening"
    }
    val firstName = client?.name?.split(" ")?.firstOrNull() ?: "there"
    val dateStr   = SimpleDateFormat("EEEE, d MMMM", Locale.getDefault()).format(Date())

    RefreshableBox(
        onRefresh = { viewModel.refreshBriefing() },
        modifier = Modifier.fillMaxSize(),
    ) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(NavyDeep)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp),
    ) {
        Spacer(Modifier.height(56.dp))

        Text(
            text = "JULIUS BÄR",
            style = MaterialTheme.typography.labelSmall,
            color = GoldPrimary,
            letterSpacing = 3.sp,
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = "$greeting,\n$firstName",
            style = MaterialTheme.typography.headlineLarge,
            color = TextPrimary,
            lineHeight = 36.sp,
            fontWeight = FontWeight.Light,
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = dateStr,
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary,
        )

        Spacer(Modifier.height(28.dp))
        HorizontalDivider(color = BorderSubtle, thickness = 0.5.dp)
        Spacer(Modifier.height(20.dp))

        // Brief status
        Text(
            text = "TODAY'S BRIEF",
            style = MaterialTheme.typography.labelSmall,
            color = TextMuted,
            letterSpacing = 1.5.sp,
        )
        Spacer(Modifier.height(10.dp))

        val articleCount = briefing?.articles?.size ?: 0
        when {
            syntheses.isNotEmpty() -> BriefStatusRow(ready = true, articleCount = articleCount)
            briefing != null       -> BriefStatusRow(ready = false, articleCount = articleCount)
            else -> {
                Text(
                    text = "Set your interests to receive your personalised brief.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    lineHeight = 19.sp,
                )
            }
        }

        // Market pulse — key figures from today's articles
        val articlesWithFigures = briefing?.articles?.filter { it.keyFigure != null } ?: emptyList()
        if (articlesWithFigures.isNotEmpty()) {
            Spacer(Modifier.height(28.dp))
            HorizontalDivider(color = BorderSubtle, thickness = 0.5.dp)
            Spacer(Modifier.height(20.dp))

            Text(
                text = "MARKET PULSE",
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted,
                letterSpacing = 1.5.sp,
            )
            Spacer(Modifier.height(12.dp))

            articlesWithFigures.take(6).forEach { article ->
                val impactColor = when (article.impactType) {
                    ImpactType.POSITIVE -> PositiveGreen
                    ImpactType.NEGATIVE -> NegativeRed
                    ImpactType.WATCH    -> AlertAmber
                    ImpactType.NEUTRAL  -> TextMuted
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 7.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "${article.impactType.symbol}  ${
                            article.impactLabel.uppercase().ifBlank {
                                article.relevantInterests.firstOrNull()?.label?.uppercase() ?: article.source
                            }
                        }",
                        style = MaterialTheme.typography.labelSmall,
                        color = impactColor,
                        fontSize = 10.sp,
                        letterSpacing = 0.5.sp,
                    )
                    Text(
                        text = article.keyFigure!!,
                        style = MaterialTheme.typography.labelSmall,
                        color = GoldPrimary,
                        fontWeight = FontWeight.Medium,
                        letterSpacing = 0.3.sp,
                    )
                }
                HorizontalDivider(color = BorderSubtle.copy(alpha = 0.5f), thickness = 0.5.dp)
            }
        }

        Spacer(Modifier.height(40.dp))
    }
    }
}

@Composable
private fun BriefStatusRow(ready: Boolean, articleCount: Int) {
    val shape = RoundedCornerShape(4.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(NavyCard)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .background(if (ready) GoldPrimary else TextMuted, CircleShape),
        )
        Spacer(Modifier.width(12.dp))
        Column {
            Text(
                text = if (ready) "Morning brief is ready" else "Being prepared by your adviser",
                style = MaterialTheme.typography.titleSmall,
                color = if (ready) TextPrimary else TextSecondary,
                fontWeight = if (ready) FontWeight.Medium else FontWeight.Normal,
            )
            if (articleCount > 0) {
                Spacer(Modifier.height(3.dp))
                Text(
                    text = "$articleCount market intelligence articles available",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted,
                )
            }
        }
    }
}
