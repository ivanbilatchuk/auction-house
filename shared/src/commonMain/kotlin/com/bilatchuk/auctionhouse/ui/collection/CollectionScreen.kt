package com.bilatchuk.auctionhouse.ui.collection

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import auction_house.shared.generated.resources.Res
import auction_house.shared.generated.resources.collection_empty
import auction_house.shared.generated.resources.collection_eyebrow
import auction_house.shared.generated.resources.collection_no_details
import auction_house.shared.generated.resources.collection_title
import auction_house.shared.generated.resources.lot_provenance
import auction_house.shared.generated.resources.lot_unsave
import com.bilatchuk.auctionhouse.domain.collection.SavedLot
import com.bilatchuk.auctionhouse.ui.adaptive.ScreenLayout
import com.bilatchuk.auctionhouse.ui.adaptive.currentScreenLayout
import com.bilatchuk.auctionhouse.ui.catalog.conditionLabel
import com.bilatchuk.auctionhouse.ui.catalog.estimateText
import com.bilatchuk.auctionhouse.ui.catalog.statusLabel
import com.bilatchuk.auctionhouse.ui.components.BookmarkToggle
import com.bilatchuk.auctionhouse.ui.components.Eyebrow
import com.bilatchuk.auctionhouse.ui.components.GoldFrame
import com.bilatchuk.auctionhouse.ui.components.KeepWords
import com.bilatchuk.auctionhouse.ui.theme.Noir
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun CollectionScreen(viewModel: CollectionViewModel = koinViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val layout = currentScreenLayout()
    val pad = if (layout == ScreenLayout.Compact) 20.dp else 32.dp

    Column(Modifier.fillMaxSize()) {
        Column(
            Modifier.fillMaxWidth().padding(start = pad, end = pad, top = 24.dp, bottom = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Eyebrow(stringResource(Res.string.collection_eyebrow), trailing = state.lots?.size?.takeIf { it > 0 }?.toString())
            Text(stringResource(Res.string.collection_title), style = MaterialTheme.typography.headlineMedium, autoSize = KeepWords)
        }
        Box(Modifier.fillMaxWidth().height(1.dp).background(Noir.GoldLine))

        val lots = state.lots
        when {
            lots == null -> Centered {
                CircularProgressIndicator(Modifier.size(28.dp), color = Noir.Gold, strokeWidth = 2.dp)
            }
            lots.isEmpty() -> Centered {
                Text(
                    stringResource(Res.string.collection_empty),
                    style = MaterialTheme.typography.bodyLarge,
                    color = Noir.Muted,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.widthIn(max = 420.dp),
                    autoSize = KeepWords,
                )
            }
            else -> LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 320.dp),
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = pad, vertical = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                items(lots, key = { it.details.lot.id }) { saved ->
                    SavedLotCard(saved, onRemove = { viewModel.onAction(CollectionAction.OnRemove(saved.details.lot.id)) })
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SavedLotCard(saved: SavedLot, onRemove: () -> Unit) {
    val details = saved.details
    val lot = details.lot
    Column(
        Modifier.fillMaxWidth().background(Noir.Surface).border(1.dp, Noir.GoldLine).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.Top) {
            GoldFrame("", Modifier.size(72.dp), rim = 3.dp, mat = 5.dp)
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                lot.category?.let {
                    Text(it.uppercase(), style = MaterialTheme.typography.labelSmall, color = Noir.Gold, maxLines = 1, autoSize = KeepWords)
                }
                Text(lot.title, style = MaterialTheme.typography.titleMedium, maxLines = 2, autoSize = KeepWords)
                Text(lot.estimateText, style = MaterialTheme.typography.bodyMedium, color = Noir.Gold, autoSize = KeepWords)
                lot.statusLabel?.let {
                    Text(stringResource(it), style = MaterialTheme.typography.bodySmall, color = Noir.Muted, autoSize = KeepWords)
                }
            }
            BookmarkToggle(saved = true, onToggle = onRemove, description = stringResource(Res.string.lot_unsave))
        }

        if (!saved.hasDetails) {
            Text(stringResource(Res.string.collection_no_details), style = MaterialTheme.typography.bodySmall, color = Noir.Muted, autoSize = KeepWords)
        } else {
            val facts = listOfNotNull(
                details.condition?.let { conditionLabel(it)?.let { res -> stringResource(res) } ?: it },
                details.year?.toString(),
                details.country?.takeIf { it.isNotBlank() },
            )
            if (facts.isNotEmpty()) {
                Text(facts.joinToString(" · "), style = MaterialTheme.typography.bodyMedium, autoSize = KeepWords)
            }
            details.provenance?.takeIf { it.isNotBlank() }?.let {
                Text(
                    "${stringResource(Res.string.lot_provenance)}: $it",
                    style = MaterialTheme.typography.bodySmall,
                    color = Noir.Muted,
                    autoSize = KeepWords,
                )
            }
            if (details.tags.isNotEmpty()) {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    details.tags.forEach { tag ->
                        Text(
                            tag,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.border(1.dp, Noir.GoldLineStrong).padding(horizontal = 10.dp, vertical = 4.dp),
                            autoSize = KeepWords,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun Centered(content: @Composable () -> Unit) {
    Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) { content() }
}
