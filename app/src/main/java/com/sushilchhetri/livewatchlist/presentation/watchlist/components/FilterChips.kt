package com.sushilchhetri.livewatchlist.presentation.watchlist.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.sushilchhetri.livewatchlist.presentation.watchlist.model.WatchlistFilter

private val ChipShape = RoundedCornerShape(50)

@Composable
fun FilterChips(
    selected: WatchlistFilter,
    onSelected: (WatchlistFilter) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = modifier) {
        WatchlistFilter.entries.forEach { filter ->
            FilterPill(
                label = stringResource(filter.label),
                selected = filter == selected,
                onClick = { onSelected(filter) },
            )
        }
    }
}

@Composable
private fun FilterPill(label: String, selected: Boolean, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val container = animateColorAsState(if (selected) colors.primary else colors.surface, label = "chipBg")
    val content = animateColorAsState(if (selected) colors.onPrimary else colors.onSurface, label = "chipFg")
    val border = if (selected) Color.Transparent else colors.outline

    Text(
        text = label,
        style = MaterialTheme.typography.labelLarge,
        color = content.value,
        modifier = Modifier
            .clip(ChipShape)
            .background(container.value)
            .border(1.dp, border, ChipShape)
            .clickable(role = Role.Tab, onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 10.dp),
    )
}
