package com.app.wealthdigest.ui.shared

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.app.wealthdigest.navigation.Screen
import com.app.wealthdigest.ui.theme.*

@Composable
fun RoleSelectScreen(navController: NavController) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(NavyDeep)
            .padding(horizontal = 28.dp),
    ) {
        Spacer(Modifier.weight(0.7f))

        // Brand
        Text(
            text  = "JULIUS BÄR",
            style = MaterialTheme.typography.labelSmall,
            color = GoldPrimary,
            letterSpacing = 5.sp,
            fontWeight = FontWeight.Medium,
        )
        Spacer(Modifier.height(12.dp))
        Text(
            text  = "WealthDigest",
            style = MaterialTheme.typography.headlineLarge,
            color = TextPrimary,
            fontWeight = FontWeight.Light,
        )
        Spacer(Modifier.height(10.dp))
        Text(
            text  = "Personalised intelligence for every client relationship",
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary,
            lineHeight = 19.sp,
        )

        Spacer(Modifier.weight(1f))

        // Thin divider
        HorizontalDivider(color = BorderSubtle, thickness = 0.5.dp)
        Spacer(Modifier.height(24.dp))

        Text(
            text  = "SIGN IN AS",
            style = MaterialTheme.typography.labelSmall,
            color = TextMuted,
            letterSpacing = 2.sp,
        )
        Spacer(Modifier.height(14.dp))

        // Client entry
        EntryRow(
            label    = "Client",
            sublabel = "View your daily market brief and manage your interests",
            onClick  = { navController.navigate(Screen.ClientHome.route) },
        )

        Spacer(Modifier.height(1.dp))
        HorizontalDivider(color = BorderSubtle, thickness = 0.5.dp)
        Spacer(Modifier.height(1.dp))

        // Manager entry
        EntryRow(
            label    = "Relationship Manager",
            sublabel = "Review client dossiers, prepare briefings and manage your book",
            onClick  = { navController.navigate(Screen.ManagerDashboard.route) },
        )

        Spacer(Modifier.height(24.dp))
        HorizontalDivider(color = BorderSubtle, thickness = 0.5.dp)

        Spacer(Modifier.weight(0.6f))

        Text(
            text  = "Julius Bär Group  ·  Powered by Goptarov Gabriel",
            style = MaterialTheme.typography.labelSmall,
            color = TextMuted,
            letterSpacing = 0.5.sp,
        )
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun EntryRow(label: String, sublabel: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 18.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text  = label,
                style = MaterialTheme.typography.titleSmall,
                color = TextPrimary,
                fontWeight = FontWeight.Medium,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text      = sublabel,
                style     = MaterialTheme.typography.bodySmall,
                color     = TextSecondary,
                lineHeight = 18.sp,
            )
        }
        Spacer(Modifier.width(16.dp))
        Text(
            text  = "→",
            color = GoldPrimary,
            fontSize = 16.sp,
        )
    }
}
