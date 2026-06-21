package com.app.wealthdigest.ui.manager

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.clickable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.app.wealthdigest.data.models.ImpactType
import com.app.wealthdigest.data.models.NewsArticle
import com.app.wealthdigest.ui.theme.*
import com.app.wealthdigest.viewmodel.ManagerViewModel

@Composable
fun ClientInsightScreen(
    navController: NavController,
    clientId: String,
    viewModel: ManagerViewModel,
) {
    LaunchedEffect(clientId) {
        viewModel.selectClient(clientId)
    }

    val client              by viewModel.selectedClient.collectAsState()
    val briefing            by viewModel.selectedBriefing.collectAsState()
    val isLoading           by viewModel.isLoadingBriefing.collectAsState()
    val managerNotes        by viewModel.managerNotes.collectAsState()
    val editedClientSummary by viewModel.editedClientSummary.collectAsState()

    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Client View", "Preparation")

    var showReleaseDialog by remember { mutableStateOf(false) }

    if (showReleaseDialog) {
        AlertDialog(
            onDismissRequest = { showReleaseDialog = false },
            containerColor   = NavyCard,
            shape            = RoundedCornerShape(6.dp),
            title = { Text("Release to Client?", color = TextPrimary, style = MaterialTheme.typography.titleMedium) },
            text = {
                Text(
                    "The briefing will be sent to ${client?.name?.split(" ")?.firstOrNull() ?: "the client"}'s app. " +
                        "This action cannot be undone.",
                    color = TextSecondary,
                    style = MaterialTheme.typography.bodySmall,
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.releaseBriefingToClient()
                        showReleaseDialog = false
                        navController.popBackStack()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary),
                    shape  = RoundedCornerShape(4.dp),
                ) {
                    Text("Confirm Release", color = NavyDeep, fontWeight = FontWeight.SemiBold,
                        style = MaterialTheme.typography.labelLarge)
                }
            },
            dismissButton = {
                TextButton(onClick = { showReleaseDialog = false }) {
                    Text("Cancel", color = TextSecondary, style = MaterialTheme.typography.labelLarge)
                }
            },
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(NavyDeep),
    ) {
        // Top bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 4.dp, end = 20.dp, top = 48.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = { navController.popBackStack() }) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextSecondary)
            }
            Spacer(Modifier.width(2.dp))
            Column {
                Text(
                    text  = "CLIENT DOSSIER",
                    style = MaterialTheme.typography.labelSmall,
                    color = GoldPrimary,
                    letterSpacing = 2.sp,
                )
                Text(
                    text  = client?.name ?: "Client Insight",
                    style = MaterialTheme.typography.headlineSmall,
                    color = TextPrimary,
                    fontWeight = FontWeight.Light,
                )
            }
        }

        HorizontalDivider(color = BorderSubtle, thickness = 0.5.dp)

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
        ) {
            Spacer(Modifier.height(20.dp))

            //Client profile row
            client?.let { c ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(CircleShape)
                            .background(NavyCard)
                            .border(1.dp, BorderMedium, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text  = c.name.split(" ").take(2).joinToString("") { it.first().uppercase() },
                            style = MaterialTheme.typography.titleMedium,
                            color = GoldPrimary,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                    Spacer(Modifier.width(14.dp))
                    Column {
                        Text(c.name, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                        Spacer(Modifier.height(3.dp))
                        Text(
                            text  = "${c.interests.size} active interests",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextMuted,
                        )
                    }
                }

                Spacer(Modifier.height(14.dp))

                // Interest chips
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    c.interests.forEach { interest ->
                        val isNew      = interest in c.recentChanges
                        val chipShape  = RoundedCornerShape(3.dp)
                        Box(
                            modifier = Modifier
                                .clip(chipShape)
                                .background(if (isNew) AlertAmber.copy(alpha = 0.08f) else NavyCard)
                                .border(
                                    0.5.dp,
                                    if (isNew) AlertAmber.copy(alpha = 0.4f) else BorderMedium,
                                    chipShape,
                                )
                                .padding(horizontal = 10.dp, vertical = 5.dp),
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text  = interest.label.uppercase(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isNew) AlertAmber else TextSecondary,
                                    letterSpacing = 0.8.sp,
                                    fontSize = 9.sp,
                                )
                                if (isNew) {
                                    Spacer(Modifier.width(5.dp))
                                    Text(
                                        text  = "NEW",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = AlertAmber,
                                        fontSize = 8.sp,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 1.sp,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(24.dp))
            HorizontalDivider(color = BorderSubtle, thickness = 0.5.dp)
            Spacer(Modifier.height(20.dp))

            // Tab row
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor   = NavySurface,
                contentColor     = GoldPrimary,
                modifier         = Modifier.clip(RoundedCornerShape(4.dp)),
            ) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTab == index,
                        onClick  = { selectedTab = index },
                        text = {
                            Text(
                                text  = title,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (selectedTab == index) GoldPrimary else TextMuted,
                                letterSpacing = 0.5.sp,
                            )
                        },
                    )
                }
            }

            Spacer(Modifier.height(20.dp))

            // Tab content
            if (isLoading) {
                Box(
                    modifier = Modifier.fillMaxWidth().height(180.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(
                            color = GoldPrimary,
                            modifier = Modifier.size(28.dp),
                            strokeWidth = 1.5.dp,
                        )
                        Spacer(Modifier.height(12.dp))
                        Text("Generating briefing…", style = MaterialTheme.typography.labelSmall,
                            color = TextMuted, letterSpacing = 0.5.sp)
                    }
                }
            } else if (briefing != null) {
                when (selectedTab) {

                    0 -> {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text  = "AI SYNTHESIS  ·  WHAT CLIENT RECEIVES",
                                style = MaterialTheme.typography.labelSmall,
                                color = GoldPrimary,
                                letterSpacing = 1.5.sp,
                            )
                            Text(
                                text  = "Editable",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextMuted,
                            )
                        }
                        Spacer(Modifier.height(10.dp))
                        OutlinedTextField(
                            value          = editedClientSummary,
                            onValueChange  = { viewModel.updateEditedClientSummary(it) },
                            modifier       = Modifier.fillMaxWidth().heightIn(min = 140.dp),
                            shape          = RoundedCornerShape(4.dp),
                            colors         = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor      = GoldPrimary,
                                unfocusedBorderColor    = GoldDark.copy(alpha = 0.4f),
                                focusedTextColor        = TextPrimary,
                                unfocusedTextColor      = TextPrimary,
                                cursorColor             = GoldPrimary,
                                focusedContainerColor   = NavyCard,
                                unfocusedContainerColor = NavyCard,
                            ),
                            textStyle = MaterialTheme.typography.bodySmall.copy(lineHeight = 20.sp),
                        )

                        // Article data for context
                        if (briefing!!.articles.isNotEmpty()) {
                            Spacer(Modifier.height(24.dp))
                            Text(
                                text  = "SOURCE ARTICLES",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextMuted,
                                letterSpacing = 1.5.sp,
                            )
                            Spacer(Modifier.height(10.dp))
                            briefing!!.articles.forEach { article ->
                                ArticleDataRow(article)
                                Spacer(Modifier.height(6.dp))
                            }
                        }
                    }


                    else -> {
                        var articlesExpanded by remember { mutableStateOf(true) }

                        // Key market data from articles - collapsable
                        if (briefing!!.articles.isNotEmpty()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { articlesExpanded = !articlesExpanded }
                                    .padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text  = "MARKET DATA  ·  RELEVANT TO CLIENT",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextMuted,
                                    letterSpacing = 1.5.sp,
                                )
                                Icon(
                                    imageVector = if (articlesExpanded) Icons.Filled.KeyboardArrowUp
                                                  else Icons.Filled.KeyboardArrowDown,
                                    contentDescription = if (articlesExpanded) "Collapse" else "Expand",
                                    tint = TextMuted,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                            if (articlesExpanded) {
                                Spacer(Modifier.height(12.dp))
                                briefing!!.articles.forEachIndexed { index, article ->
                                    MarketDataCard(article)
                                    if (index < briefing!!.articles.lastIndex) {
                                        Spacer(Modifier.height(8.dp))
                                    }
                                }
                            }
                            Spacer(Modifier.height(24.dp))
                            HorizontalDivider(color = BorderSubtle, thickness = 0.5.dp)
                            Spacer(Modifier.height(24.dp))
                        }

                        // Personal note from the adviser - included in what the client receives
                        Text(
                            text  = "ADVISER NOTE  ·  SENT TO CLIENT",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted,
                            letterSpacing = 1.5.sp,
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text  = "Appears below the AI synthesis in the client's brief",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted.copy(alpha = 0.6f),
                        )
                        Spacer(Modifier.height(10.dp))
                        OutlinedTextField(
                            value          = managerNotes,
                            onValueChange  = { viewModel.updateManagerNotes(it) },
                            placeholder = {
                                Text(
                                    "A personal observation, key takeaway, or guidance for the client…",
                                    color = TextMuted.copy(alpha = 0.6f),
                                    style = MaterialTheme.typography.bodySmall,
                                    lineHeight = 18.sp,
                                )
                            },
                            modifier  = Modifier.fillMaxWidth().heightIn(min = 140.dp),
                            shape     = RoundedCornerShape(4.dp),
                            colors    = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor      = GoldPrimary,
                                unfocusedBorderColor    = BorderMedium,
                                focusedTextColor        = TextPrimary,
                                unfocusedTextColor      = TextPrimary,
                                cursorColor             = GoldPrimary,
                                focusedContainerColor   = NavyCard,
                                unfocusedContainerColor = NavyCard,
                            ),
                            textStyle = MaterialTheme.typography.bodySmall.copy(lineHeight = 20.sp),
                        )
                    }
                }
            } else {
                // No briefing
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(4.dp))
                        .background(NavyCard)
                        .border(0.5.dp, BorderMedium, RoundedCornerShape(4.dp))
                        .padding(24.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text  = "No briefing generated",
                            style = MaterialTheme.typography.titleSmall,
                            color = TextSecondary,
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text  = "Use Regenerate to prepare a brief for this client",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextMuted,
                        )
                    }
                }
            }

            Spacer(Modifier.height(24.dp))

            // Action buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedButton(
                    onClick  = { viewModel.generateBriefingForSelected() },
                    modifier = Modifier.weight(1f).height(48.dp),
                    shape    = RoundedCornerShape(4.dp),
                    border   = BorderStroke(0.5.dp, BorderMedium),
                    colors   = ButtonDefaults.outlinedButtonColors(contentColor = TextSecondary),
                ) {
                    Text("Regenerate", style = MaterialTheme.typography.labelLarge, letterSpacing = 0.5.sp)
                }

                Button(
                    onClick  = { if (briefing != null) showReleaseDialog = true },
                    modifier = Modifier.weight(1f).height(48.dp),
                    shape    = RoundedCornerShape(4.dp),
                    colors   = ButtonDefaults.buttonColors(
                        containerColor         = GoldPrimary,
                        disabledContainerColor = NavyElevated,
                    ),
                    enabled = briefing != null && briefing?.isReleasedToClient == false,
                ) {
                    Text(
                        text  = if (briefing?.isReleasedToClient == true) "Released" else "Release to Client",
                        style = MaterialTheme.typography.labelLarge,
                        color = if (briefing?.isReleasedToClient == true) TextMuted else NavyDeep,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 0.3.sp,
                    )
                }
            }

            Spacer(Modifier.height(40.dp))
        }
    }
}

@Composable
private fun ArticleDataRow(article: NewsArticle) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(3.dp))
            .background(NavyCard)
            .border(0.5.dp, BorderSubtle, RoundedCornerShape(3.dp))
            .padding(10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text     = article.title,
            style    = MaterialTheme.typography.labelSmall,
            color    = TextSecondary,
            modifier = Modifier.weight(1f),
            maxLines = 2,
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text  = article.source,
            style = MaterialTheme.typography.labelSmall,
            color = TextMuted,
        )
    }
}

@Composable
private fun MarketDataCard(article: NewsArticle) {
    val impactColor = when (article.impactType) {
        ImpactType.POSITIVE -> PositiveGreen
        ImpactType.NEGATIVE -> NegativeRed
        ImpactType.WATCH    -> AlertAmber
        ImpactType.NEUTRAL  -> TextMuted
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(4.dp))
            .background(NavyCard)
            .border(0.5.dp, BorderMedium, RoundedCornerShape(4.dp))
            .padding(12.dp),
        verticalAlignment = Alignment.Top,
    ) {
        // Impact indicator bar
        Box(
            modifier = Modifier
                .width(2.dp)
                .height(40.dp)
                .background(impactColor.copy(alpha = 0.7f), RoundedCornerShape(1.dp)),
        )
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text     = article.impactLabel.uppercase().ifBlank {
                        article.relevantInterests.firstOrNull()?.label?.uppercase() ?: ""
                    },
                    style    = MaterialTheme.typography.labelSmall,
                    color    = impactColor,
                    letterSpacing = 0.8.sp,
                    fontSize = 9.sp,
                )
                article.keyFigure?.let {
                    Text(
                        text  = it,
                        style = MaterialTheme.typography.labelSmall,
                        color = GoldPrimary,
                        fontWeight = FontWeight.Medium,
                        letterSpacing = 0.3.sp,
                    )
                }
            }
            Spacer(Modifier.height(4.dp))
            Text(
                text     = article.title,
                style    = MaterialTheme.typography.labelMedium,
                color    = TextPrimary,
                maxLines = 2,
                lineHeight = 17.sp,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text  = "${article.source}  ·  ${article.publishedAt}",
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted,
                fontSize = 9.sp,
            )
        }
    }
}
