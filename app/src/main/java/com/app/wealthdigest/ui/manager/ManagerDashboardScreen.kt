package com.app.wealthdigest.ui.manager

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.app.wealthdigest.data.models.Client
import com.app.wealthdigest.navigation.Screen
import com.app.wealthdigest.ui.shared.RefreshableBox
import com.app.wealthdigest.ui.theme.*
import com.app.wealthdigest.viewmodel.ManagerViewModel

@Composable
fun ManagerDashboardScreen(
    navController: NavController,
    viewModel: ManagerViewModel,
) {
    LaunchedEffect(Unit) {
        viewModel.loadClients()
    }

    val clients by viewModel.clients.collectAsState()
    val alerted = viewModel.alertedClients

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(NavyDeep),
    ) {
        // Header
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 20.dp, end = 20.dp, top = 48.dp, bottom = 16.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(
                    onClick = { navController.popBackStack() },
                    modifier = Modifier.offset(x = (-12).dp),
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextSecondary)
                }
                Text(
                    text  = "${clients.size} clients",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted,
                )
            }
            Spacer(Modifier.height(2.dp))
            Text(
                text  = "JULIUS BAER  ·  RELATIONSHIP MANAGER",
                style = MaterialTheme.typography.labelSmall,
                color = GoldPrimary,
                letterSpacing = 2.sp,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text  = "Client Overview",
                style = MaterialTheme.typography.headlineMedium,
                color = TextPrimary,
                fontWeight = FontWeight.Light,
            )
        }

        HorizontalDivider(color = BorderSubtle, thickness = 0.5.dp)

        RefreshableBox(
            onRefresh = { viewModel.loadClients() },
            modifier = Modifier.fillMaxWidth().weight(1f),
        ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(0.dp),
        ) {
            // Attention required
            if (alerted.isNotEmpty()) {
                item {
                    Spacer(Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.padding(horizontal = 20.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .background(AlertAmber, CircleShape),
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text  = "REQUIRES ATTENTION",
                            style = MaterialTheme.typography.labelSmall,
                            color = AlertAmber,
                            letterSpacing = 1.5.sp,
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                }

                items(alerted) { client ->
                    ClientRow(
                        client    = client,
                        showAlert = true,
                        onClick   = {
                            viewModel.selectClient(client.id)
                            navController.navigate(Screen.ClientInsight.withId(client.id))
                        },
                    )
                    HorizontalDivider(color = BorderSubtle, thickness = 0.5.dp,
                        modifier = Modifier.padding(horizontal = 20.dp))
                }

                item { Spacer(Modifier.height(20.dp)) }
            }

            // All clients
            item {
                Text(
                    text  = "ALL CLIENTS",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted,
                    letterSpacing = 1.5.sp,
                    modifier = Modifier.padding(horizontal = 20.dp),
                )
                Spacer(Modifier.height(10.dp))
            }

            items(clients) { client ->
                ClientRow(
                    client    = client,
                    showAlert = false,
                    onClick   = {
                        viewModel.selectClient(client.id)
                        navController.navigate(Screen.ClientInsight.withId(client.id))
                    },
                )
                HorizontalDivider(color = BorderSubtle, thickness = 0.5.dp,
                    modifier = Modifier.padding(horizontal = 20.dp))
            }
        }
        }
    }
}

@Composable
private fun ClientRow(
    client: Client,
    showAlert: Boolean,
    onClick: () -> Unit,
) {
    val hasAlert = showAlert && client.recentChanges.isNotEmpty()

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(CircleShape)
                .background(if (hasAlert) AlertAmber.copy(alpha = 0.08f) else NavyCard)
                .border(
                    0.5.dp,
                    if (hasAlert) AlertAmber.copy(alpha = 0.4f) else BorderMedium,
                    CircleShape,
                ),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text  = client.name.split(" ").take(2).joinToString("") { it.first().uppercase() },
                style = MaterialTheme.typography.labelMedium,
                color = if (hasAlert) AlertAmber else GoldPrimary,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 0.5.sp,
            )
        }

        Spacer(Modifier.width(14.dp))

        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text  = client.name,
                    style = MaterialTheme.typography.titleSmall,
                    color = TextPrimary,
                    fontWeight = FontWeight.Medium,
                )
                if (hasAlert) {
                    Spacer(Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(3.dp))
                            .background(AlertAmber.copy(alpha = 0.10f))
                            .border(0.5.dp, AlertAmber.copy(alpha = 0.35f), RoundedCornerShape(3.dp))
                            .padding(horizontal = 6.dp, vertical = 2.dp),
                    ) {
                        Text(
                            text  = "Interest update",
                            style = MaterialTheme.typography.labelSmall,
                            color = AlertAmber,
                            fontSize = 9.sp,
                            letterSpacing = 0.3.sp,
                        )
                    }
                }
            }
            Spacer(Modifier.height(3.dp))
            Text(
                text     = client.interests.joinToString("  ·  ") { it.label },
                style    = MaterialTheme.typography.bodySmall,
                color    = TextMuted,
                maxLines = 1,
                fontSize = 11.sp,
            )
        }

        Spacer(Modifier.width(8.dp))
        Text(text = "→", color = TextMuted, fontSize = 14.sp)
    }
}
