package com.sushilchhetri.livewatchlist.presentation.watchlist

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import androidx.lifecycle.Lifecycle
import com.sushilchhetri.livewatchlist.R
import com.sushilchhetri.livewatchlist.presentation.theme.LiveWatchlistTheme
import com.sushilchhetri.livewatchlist.presentation.watchlist.components.FilterChips
import com.sushilchhetri.livewatchlist.presentation.watchlist.components.IntegrityWarningBanner
import com.sushilchhetri.livewatchlist.presentation.watchlist.components.SecureFooter
import com.sushilchhetri.livewatchlist.presentation.watchlist.components.SpotlightCard
import com.sushilchhetri.livewatchlist.presentation.watchlist.components.SpotlightStyle
import com.sushilchhetri.livewatchlist.presentation.watchlist.components.StockRow
import com.sushilchhetri.livewatchlist.presentation.watchlist.components.WatchlistHeader
import com.sushilchhetri.livewatchlist.presentation.watchlist.model.WatchlistEvent
import com.sushilchhetri.livewatchlist.presentation.watchlist.model.WatchlistFilter
import com.sushilchhetri.livewatchlist.presentation.watchlist.model.WatchlistUiState

@Composable
fun WatchlistRoute(viewModel: WatchlistViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    LaunchedEffect(viewModel, lifecycleOwner) {
        lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
            viewModel.events.collect { event ->
                when (event) {
                    is WatchlistEvent.ShowMessage ->
                        snackbarHostState.showSnackbar(context.getString(event.message))
                }
            }
        }
    }

    val notificationPermission = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (granted) viewModel.onBackgroundTickerToggled(true) else viewModel.onNotificationPermissionDenied()
    }

    WatchlistScreen(
        uiState = uiState,
        snackbarHostState = snackbarHostState,
        onFilterSelected = viewModel::onFilterSelected,
        onBackgroundTickerClick = {
            val enable = !uiState.backgroundTickerEnabled
            val needsPermission = enable &&
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
                PackageManager.PERMISSION_GRANTED

            if (needsPermission) {
                notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
            } else {
                viewModel.onBackgroundTickerToggled(enable)
            }
        },
    )
}

@Composable
fun WatchlistScreen(
    uiState: WatchlistUiState,
    snackbarHostState: SnackbarHostState,
    onFilterSelected: (WatchlistFilter) -> Unit,
    onBackgroundTickerClick: () -> Unit,
) {
    Box(
        Modifier
            .fillMaxSize()
            .background(LiveWatchlistTheme.marketColors.canvasGradient),
    ) {
        Scaffold(
            containerColor = Color.Transparent,
            snackbarHost = { SnackbarHost(snackbarHostState) },
        ) { innerPadding ->
            WatchlistContent(
                uiState = uiState,
                contentPadding = innerPadding,
                onFilterSelected = onFilterSelected,
                onBackgroundTickerClick = onBackgroundTickerClick,
            )
        }
    }
}

@Composable
private fun WatchlistContent(
    uiState: WatchlistUiState,
    contentPadding: PaddingValues,
    onFilterSelected: (WatchlistFilter) -> Unit,
    onBackgroundTickerClick: () -> Unit,
) {
    val horizontal = Modifier.padding(horizontal = 20.dp)

    LazyColumn(
        contentPadding = PaddingValues(
            top = contentPadding.calculateTopPadding() + 12.dp,
            bottom = contentPadding.calculateBottomPadding() + 24.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxSize(),
    ) {
        item(key = "header", contentType = "header") {
            WatchlistHeader(
                connection = uiState.connection,
                backgroundTickerEnabled = uiState.backgroundTickerEnabled,
                onBackgroundTickerClick = onBackgroundTickerClick,
                modifier = horizontal,
            )
        }

        if (uiState.deviceCompromised) {
            item(key = "integrity", contentType = "banner") {
                IntegrityWarningBanner(horizontal)
            }
        }

        if (uiState.spotlight.isNotEmpty()) {
            item(key = "spotlightTitle", contentType = "sectionTitle") {
                SectionTitle(stringResource(R.string.watchlist_spotlight), horizontal.padding(top = 10.dp))
            }
            item(key = "spotlight", contentType = "spotlight") {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    itemsIndexed(uiState.spotlight, key = { _, stock -> stock.symbol }) { index, stock ->
                        SpotlightCard(
                            stock = stock,
                            style = if (index % 2 == 0) SpotlightStyle.HERO else SpotlightStyle.SOFT,
                        )
                    }
                }
            }
        }

        item(key = "filters", contentType = "filters") {
            FilterChips(
                selected = uiState.filter,
                onSelected = onFilterSelected,
                modifier = horizontal.padding(top = 14.dp, bottom = 4.dp),
            )
        }

        // Stable keys + contentType: rows are reused, and only rows whose model changed recompose.
        items(items = uiState.stocks, key = { it.symbol }, contentType = { "stock" }) { stock ->
            StockRow(
                stock = stock,
                modifier = horizontal.animateItem(),
            )
        }

        if (uiState.stocks.isEmpty() && uiState.filter != WatchlistFilter.ALL) {
            item(key = "empty", contentType = "empty") {
                Text(
                    text = stringResource(R.string.watchlist_empty_filter),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = horizontal
                        .fillMaxWidth()
                        .padding(vertical = 32.dp),
                )
            }
        }

        item(key = "footer", contentType = "footer") {
            SecureFooter(Modifier.padding(top = 12.dp))
        }
    }
}

@Composable
private fun SectionTitle(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleLarge,
        color = MaterialTheme.colorScheme.onBackground,
        modifier = modifier,
    )
}
