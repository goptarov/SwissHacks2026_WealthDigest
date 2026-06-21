package com.app.wealthdigest.ui.shared

import androidx.compose.foundation.layout.BoxScope
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.app.wealthdigest.ui.theme.GoldPrimary
import com.app.wealthdigest.ui.theme.NavyElevated
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

//Allows refreshing pages by pulling up
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RefreshableBox(
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    val scope = rememberCoroutineScope()
    var isRefreshing by remember { mutableStateOf(false) }
    val state = rememberPullToRefreshState()

    PullToRefreshBox(
        isRefreshing = isRefreshing,
        onRefresh = {
            onRefresh()
            scope.launch {
                isRefreshing = true
                delay(650)
                isRefreshing = false
            }
        },
        state = state,
        modifier = modifier,
        indicator = {
            PullToRefreshDefaults.Indicator(
                state = state,
                isRefreshing = isRefreshing,
                color = GoldPrimary,
                containerColor = NavyElevated,
                modifier = Modifier.align(Alignment.TopCenter),
            )
        },
        content = content,
    )
}
