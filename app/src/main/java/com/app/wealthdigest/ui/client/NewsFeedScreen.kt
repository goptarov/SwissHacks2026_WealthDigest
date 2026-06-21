package com.app.wealthdigest.ui.client

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.app.wealthdigest.data.models.ImpactType
import com.app.wealthdigest.data.models.NewsArticle
import com.app.wealthdigest.data.models.Synthesis
import com.app.wealthdigest.ui.shared.RefreshableBox
import com.app.wealthdigest.ui.shared.SynthesisCard
import com.app.wealthdigest.ui.theme.*
import com.app.wealthdigest.viewmodel.ClientViewModel
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun NewsFeedScreen(viewModel: ClientViewModel) {
    val client    by viewModel.client.collectAsState()
    val briefing  by viewModel.briefing.collectAsState()
    val syntheses by viewModel.syntheses.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val context   = LocalContext.current
    val dateStr   = SimpleDateFormat("EEEE, d MMMM yyyy", Locale.getDefault()).format(Date())


    LaunchedEffect(client) {
        if (briefing == null && client != null && client!!.interests.isNotEmpty()) {
            viewModel.generateNewsBriefing()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(NavyDeep),
    ) {
        // Header
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(top = 56.dp, bottom = 16.dp),
        ) {
            Text(
                text = "JULIUS BÄR  ·  MORNING BRIEF",
                style = MaterialTheme.typography.labelSmall,
                color = GoldPrimary,
                letterSpacing = 2.sp,
            )
            Spacer(Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom,
            ) {
                Text(
                    text = "Market Brief",
                    style = MaterialTheme.typography.headlineMedium,
                    color = TextPrimary,
                    fontWeight = FontWeight.Light,
                )
                Text(
                    text = dateStr,
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted,
                )
            }
        }

        HorizontalDivider(color = BorderSubtle, thickness = 0.5.dp)

        if (isLoading) {
            Box(
                modifier = Modifier.fillMaxWidth().weight(1f),
                contentAlignment = Alignment.Center,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator(
                        color = GoldPrimary,
                        modifier = Modifier.size(32.dp),
                        strokeWidth = 1.5.dp,
                    )
                    Spacer(Modifier.height(16.dp))
                    Text(
                        text = "Preparing your brief…",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted,
                        letterSpacing = 0.5.sp,
                    )
                }
            }
        } else {
            RefreshableBox(
                onRefresh = { viewModel.refreshBriefing() },
                modifier = Modifier.fillMaxWidth().weight(1f),
            ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(top = 24.dp, bottom = 32.dp),
            ) {
                briefing?.let { b ->
                    // Synthesis card — driven by the persistent released-synthesis history, so it
                    // survives interest changes and refreshes. History is collapsible below it.
                    item {
                        Box(modifier = Modifier.padding(horizontal = 20.dp)) {
                            Column {
                                val latest = syntheses.firstOrNull()
                                if (latest != null) {
                                    SynthesisCard(synthesis = latest, accent = true)
                                    val stale = client?.interests?.toSet() != latest.interests.toSet()
                                    if (stale) {
                                        Spacer(Modifier.height(8.dp))
                                        Text(
                                            text = "Based on your previous interests · your adviser is preparing an updated synthesis.",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = TextMuted,
                                            lineHeight = 14.sp,
                                        )
                                    }
                                    if (syntheses.size > 1) {
                                        Spacer(Modifier.height(14.dp))
                                        PreviousBriefingsSection(history = syntheses.drop(1))
                                    }
                                } else {
                                    PendingSynthesisCard()
                                }
                            }
                        }
                    }

                    if (b.articles.isNotEmpty()) {
                        item {
                            Spacer(Modifier.height(28.dp))
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 20.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "MARKET INTELLIGENCE",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextMuted,
                                    letterSpacing = 2.sp,
                                )
                                Text(
                                    text = "${b.articles.size} articles",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextMuted,
                                )
                            }
                            Spacer(Modifier.height(12.dp))
                            HorizontalDivider(
                                color = BorderSubtle,
                                thickness = 0.5.dp,
                                modifier = Modifier.padding(horizontal = 20.dp),
                            )
                        }

                        items(b.articles) { article ->
                            ArticleCard(article = article) {
                                runCatching {
                                    context.startActivity(
                                        Intent(Intent.ACTION_VIEW, Uri.parse(resolveUrl(article)))
                                    )
                                }
                            }
                            HorizontalDivider(
                                color = BorderSubtle,
                                thickness = 0.5.dp,
                                modifier = Modifier.padding(horizontal = 20.dp),
                            )
                        }
                    }
                } ?: run {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 48.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = if (client?.interests.isNullOrEmpty())
                                        "No interests selected"
                                    else
                                        "No briefing available",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = TextSecondary,
                                )
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = if (client?.interests.isNullOrEmpty())
                                        "Add your interests in the Interests tab to receive your brief"
                                    else
                                        "Your personalised brief will appear here shortly",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextMuted,
                                )
                            }
                        }
                    }
                }
            }
            }
        }
    }
}

/** If the URL is just a bare root domain (no article path), fall back to a Google News search. */
private fun resolveUrl(article: NewsArticle): String {
    val uri = Uri.parse(article.url)
    return if (uri.path.isNullOrBlank() || uri.path == "/") {
        "https://www.google.com/search?q=${Uri.encode(article.title)}&tbm=nws"
    } else {
        article.url
    }
}

@Composable
private fun PreviousBriefingsSection(history: List<Synthesis>) {
    var expanded by remember { mutableStateOf(false) }
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(4.dp))
                .clickable { expanded = !expanded }
                .padding(vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "PREVIOUS BRIEFINGS (${history.size})",
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted,
                letterSpacing = 1.5.sp,
            )
            Icon(
                imageVector = if (expanded) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown,
                contentDescription = if (expanded) "Collapse" else "Expand",
                tint = TextMuted,
                modifier = Modifier.size(18.dp),
            )
        }
        if (expanded) {
            history.forEach { synthesis ->
                Spacer(Modifier.height(10.dp))
                SynthesisCard(synthesis = synthesis, accent = false)
            }
        }
    }
}

@Composable
private fun PendingSynthesisCard() {
    val shape = RoundedCornerShape(4.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(NavyCard)
            .border(1.dp, BorderSubtle, shape)
            .padding(horizontal = 20.dp, vertical = 18.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(5.dp, 14.dp)
                    .background(TextMuted, RoundedCornerShape(2.dp)),
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = "AI SYNTHESIS  ·  PENDING REVIEW",
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted,
                letterSpacing = 2.sp,
            )
        }
        Spacer(Modifier.height(14.dp))
        Text(
            text = "Your adviser is reviewing today's market intelligence and preparing your personalised synthesis. The articles below are available now.",
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary,
            lineHeight = 19.sp,
        )
    }
}

@Composable
private fun ArticleCard(article: NewsArticle, onClick: () -> Unit) {
    val impactColor = when (article.impactType) {
        ImpactType.POSITIVE -> PositiveGreen
        ImpactType.NEGATIVE -> NegativeRed
        ImpactType.WATCH    -> AlertAmber
        ImpactType.NEUTRAL  -> TextMuted
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 18.dp),
    ) {
        // Impact pill + interest tag (no emoji)
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (article.impactLabel.isNotBlank()) {
                ImpactPill(
                    symbol = article.impactType.symbol,
                    label  = article.impactLabel,
                    color  = impactColor,
                )
            }

            article.relevantInterests.firstOrNull()?.let { interest ->
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(3.dp))
                        .background(NavyElevated)
                        .padding(horizontal = 7.dp, vertical = 3.dp),
                ) {
                    Text(
                        text  = interest.label.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted,
                        letterSpacing = 0.8.sp,
                        fontSize = 9.sp,
                    )
                }
            }
        }

        Spacer(Modifier.height(10.dp))

        Text(
            text  = article.title,
            style = MaterialTheme.typography.titleSmall,
            color = TextPrimary,
            fontWeight = FontWeight.Medium,
            lineHeight = 20.sp,
        )

        Spacer(Modifier.height(8.dp))

        Text(
            text  = article.summary,
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary,
            lineHeight = 19.sp,
        )

        Spacer(Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (article.keyFigure != null) {
                Text(
                    text  = article.keyFigure,
                    style = MaterialTheme.typography.labelSmall,
                    color = GoldPrimary,
                    fontWeight = FontWeight.Medium,
                    letterSpacing = 0.5.sp,
                )
            } else {
                Spacer(Modifier.size(0.dp))
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text  = article.source,
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted,
                    letterSpacing = 0.3.sp,
                )
                if (article.publishedAt.isNotBlank()) {
                    Text(
                        text  = "  ·  ${article.publishedAt}",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted,
                    )
                }
                Spacer(Modifier.width(6.dp))
                Text(
                    text  = "→",
                    style = MaterialTheme.typography.labelSmall,
                    color = GoldDark,
                )
            }
        }
    }
}

@Composable
private fun ImpactPill(symbol: String, label: String, color: androidx.compose.ui.graphics.Color) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(3.dp))
            .background(color.copy(alpha = 0.10f))
            .border(0.5.dp, color.copy(alpha = 0.30f), RoundedCornerShape(3.dp))
            .padding(horizontal = 8.dp, vertical = 3.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text  = symbol,
                style = MaterialTheme.typography.labelSmall,
                color = color,
                fontSize = 9.sp,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(Modifier.width(4.dp))
            Text(
                text  = label.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = color,
                letterSpacing = 0.8.sp,
                fontSize = 9.sp,
                fontWeight = FontWeight.Medium,
            )
        }
    }
}
