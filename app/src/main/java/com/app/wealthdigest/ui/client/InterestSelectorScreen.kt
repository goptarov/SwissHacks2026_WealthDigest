package com.app.wealthdigest.ui.client

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.app.wealthdigest.data.models.Interest
import com.app.wealthdigest.ui.theme.*
import com.app.wealthdigest.viewmodel.ClientViewModel
import kotlinx.coroutines.delay

@Composable
fun InterestSelectorScreen(viewModel: ClientViewModel) {
    val client by viewModel.client.collectAsState()
    var selected by remember(client) {
        mutableStateOf<Set<Interest>>(client?.interests?.toSet() ?: emptySet())
    }

    val saved      = client?.interests?.toSet() ?: emptySet()
    val hasChanges = selected != saved

    // Transient "saved" confirmation after the user commits a change.
    var showSaved by remember { mutableStateOf(false) }
    LaunchedEffect(showSaved) {
        if (showSaved) {
            delay(2200)
            showSaved = false
        }
    }
    val showingSaved = showSaved && !hasChanges

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(NavyDeep),
    ) {
        // Header (no back button — using bottom tabs)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(top = 56.dp, bottom = 14.dp),
        ) {
            Text(
                text = "PREFERENCES",
                style = MaterialTheme.typography.labelSmall,
                color = GoldPrimary,
                letterSpacing = 3.sp,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "My Interests",
                style = MaterialTheme.typography.headlineSmall,
                color = TextPrimary,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "Choose the themes that shape your daily market brief.",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
                lineHeight = 18.sp,
            )
        }

        HorizontalDivider(color = BorderSubtle, thickness = 0.5.dp)
        Spacer(Modifier.height(16.dp))

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            items(Interest.entries) { interest ->
                InterestTile(
                    interest = interest,
                    isSelected = interest in selected,
                    onClick = {
                        selected = if (interest in selected) selected - interest else selected + interest
                    },
                )
            }
        }

        // Footer — status line + save
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(top = 14.dp, bottom = 16.dp),
        ) {
            Text(
                text = if (showingSaved) "Saved — your brief is updating"
                       else "${selected.size} of ${Interest.entries.size} selected",
                style = MaterialTheme.typography.labelMedium,
                color = if (showingSaved) GoldLight else TextSecondary,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center,
                letterSpacing = 0.5.sp,
            )
            Spacer(Modifier.height(12.dp))
            Button(
                onClick = {
                    viewModel.updateInterests(selected.toList())
                    showSaved = true
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(4.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor         = GoldPrimary,
                    disabledContainerColor = NavyElevated,
                ),
                enabled = selected.isNotEmpty() && hasChanges,
            ) {
                Text(
                    text = if (hasChanges) "Save Interests" else "Saved",
                    style = MaterialTheme.typography.titleSmall,
                    color = if (selected.isNotEmpty() && hasChanges) NavyDeep else TextMuted,
                    letterSpacing = 0.3.sp,
                )
            }
        }
    }
}

@Composable
private fun InterestTile(
    interest: Interest,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    val shape       = RoundedCornerShape(6.dp)
    val bgColor     = if (isSelected) NavyElevated else NavyCard
    val borderColor = if (isSelected) GoldPrimary else BorderMedium
    val borderWidth = if (isSelected) 1.dp else 0.5.dp

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(68.dp)
            .clip(shape)
            .background(bgColor)
            .border(borderWidth, borderColor, shape)
            .clickable(onClick = onClick)
            .padding(start = 14.dp, end = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = interest.label,
                style = MaterialTheme.typography.titleSmall,
                color = if (isSelected) TextPrimary else TextSecondary,
                fontWeight = if (isSelected) FontWeight.Medium else FontWeight.Normal,
                maxLines = 1,
            )
            Spacer(Modifier.height(3.dp))
            Text(
                text = interest.description,
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted,
                fontSize = 10.sp,
                lineHeight = 13.sp,
                maxLines = 2,
            )
        }
        Spacer(Modifier.width(8.dp))
        SelectionIndicator(isSelected = isSelected)
    }
}

@Composable
private fun SelectionIndicator(isSelected: Boolean) {
    Box(
        modifier = Modifier
            .size(18.dp)
            .clip(CircleShape)
            .then(
                if (isSelected) Modifier.background(GoldPrimary)
                else Modifier.border(1.dp, BorderMedium, CircleShape)
            ),
        contentAlignment = Alignment.Center,
    ) {
        if (isSelected) {
            Icon(
                imageVector = Icons.Default.Check,
                contentDescription = null,
                tint = NavyDeep,
                modifier = Modifier.size(11.dp),
            )
        }
    }
}
