package com.bilatchuk.auctionhouse.ui.catalog

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
import androidx.compose.material3.adaptive.layout.AnimatedPane
import androidx.compose.material3.adaptive.layout.ListDetailPaneScaffold
import androidx.compose.material3.adaptive.layout.ListDetailPaneScaffoldRole
import androidx.compose.material3.adaptive.layout.calculatePaneScaffoldDirective
import androidx.compose.material3.adaptive.navigation.rememberListDetailPaneScaffoldNavigator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import androidx.paging.LoadState
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemContentType
import androidx.paging.compose.itemKey
import auction_house.shared.generated.resources.Res
import auction_house.shared.generated.resources.catalog_back
import auction_house.shared.generated.resources.catalog_details_error
import auction_house.shared.generated.resources.catalog_empty
import auction_house.shared.generated.resources.catalog_estimate
import auction_house.shared.generated.resources.catalog_eyebrow
import auction_house.shared.generated.resources.catalog_pick
import auction_house.shared.generated.resources.catalog_refresh
import auction_house.shared.generated.resources.catalog_retry
import auction_house.shared.generated.resources.catalog_title
import auction_house.shared.generated.resources.lot_condition
import auction_house.shared.generated.resources.lot_country
import auction_house.shared.generated.resources.lot_description
import auction_house.shared.generated.resources.lot_provenance
import auction_house.shared.generated.resources.lot_save
import auction_house.shared.generated.resources.lot_tags
import auction_house.shared.generated.resources.lot_unsave
import auction_house.shared.generated.resources.lot_year
import com.bilatchuk.auctionhouse.domain.catalog.Lot
import com.bilatchuk.auctionhouse.domain.catalog.LotDetails
import com.bilatchuk.auctionhouse.ui.adaptive.ScreenLayout
import com.bilatchuk.auctionhouse.ui.adaptive.currentScreenLayout
import com.bilatchuk.auctionhouse.ui.components.BookmarkToggle
import com.bilatchuk.auctionhouse.ui.components.Eyebrow
import com.bilatchuk.auctionhouse.ui.components.GoldFrame
import com.bilatchuk.auctionhouse.ui.components.KeepWords
import com.bilatchuk.auctionhouse.ui.components.OutlineButton
import com.bilatchuk.auctionhouse.ui.theme.Noir
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@OptIn(ExperimentalMaterial3AdaptiveApi::class)
@Composable
fun CatalogScreen(viewModel: CatalogViewModel = koinViewModel()) {
    val lots = viewModel.lots.collectAsLazyPagingItems()
    val state by viewModel.state.collectAsStateWithLifecycle()
    val savedIds by viewModel.savedIds.collectAsStateWithLifecycle()
    val onToggleSave: (Lot) -> Unit = { viewModel.onAction(CatalogAction.OnToggleSave(it)) }
    val layout = currentScreenLayout()
    val singlePane = layout == ScreenLayout.Compact

    val directive = calculatePaneScaffoldDirective(currentWindowAdaptiveInfoV2()).copy(
        maxHorizontalPartitions = if (singlePane) 1 else 2,
        horizontalPartitionSpacerSize = 0.dp,
    )
    val navigator = rememberListDetailPaneScaffoldNavigator<Long>(scaffoldDirective = directive)
    val scope = rememberCoroutineScope()
    val selectedId = navigator.currentDestination?.contentKey

    LaunchedEffect(selectedId) {
        selectedId?.let { viewModel.onAction(CatalogAction.OnLotSelected(it)) }
    }

    NavigationBackHandler(
        state = rememberNavigationEventState(NavigationEventInfo.None),
        isBackEnabled = singlePane && selectedId != null,
        onBackCompleted = { scope.launch { navigator.navigateBack() } },
    )

    ListDetailPaneScaffold(
        directive = navigator.scaffoldDirective,
        value = navigator.scaffoldValue,
        listPane = {
            AnimatedPane {
                LotList(
                    lots = lots,
                    selectedId = selectedId.takeUnless { singlePane },
                    savedIds = savedIds,
                    pendingSaveIds = state.pendingSaveIds,
                    onToggleSave = onToggleSave,
                    layout = layout,
                    onOpen = { lot ->
                        viewModel.onAction(CatalogAction.OnLotSelected(lot.id, lot))
                        scope.launch { navigator.navigateTo(ListDetailPaneScaffoldRole.Detail, lot.id) }
                    },
                )
            }
        },
        detailPane = {
            AnimatedPane {
                LotDetailPane(
                    state = state,
                    selectedId = selectedId,
                    savedIds = savedIds,
                    onToggleSave = onToggleSave,
                    layout = layout,
                    onBack = if (singlePane) ({ scope.launch { navigator.navigateBack() } }) else null,
                    onRetry = { viewModel.onAction(CatalogAction.OnRetryDetails) },
                )
            }
        },
    )
}

@Composable
private fun LotList(
    lots: LazyPagingItems<Lot>,
    selectedId: Long?,
    savedIds: Set<Long>,
    pendingSaveIds: Set<Long>,
    onToggleSave: (Lot) -> Unit,
    layout: ScreenLayout,
    onOpen: (Lot) -> Unit,
) {
    val pad = if (layout == ScreenLayout.Compact) 20.dp else 32.dp
    val refresh = lots.loadState.refresh

    Column(Modifier.fillMaxSize()) {
        Column(
            Modifier.fillMaxWidth().padding(start = pad, end = pad, top = 24.dp, bottom = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Eyebrow(stringResource(Res.string.catalog_eyebrow))
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Text(
                    stringResource(Res.string.catalog_title),
                    style = MaterialTheme.typography.headlineMedium,
                    modifier = Modifier.weight(1f),
                    autoSize = KeepWords,
                )
                OutlineButton(stringResource(Res.string.catalog_refresh), onClick = lots::refresh)
            }
        }
        Box(Modifier.fillMaxWidth().height(2.dp)) {
            if (refresh is LoadState.Loading && lots.itemCount > 0) {
                LinearProgressIndicator(Modifier.fillMaxSize(), color = Noir.Gold, trackColor = Noir.GoldLine)
            }
        }

        when {
            lots.itemCount == 0 && refresh is LoadState.Loading -> Centered { Spinner() }
            lots.itemCount == 0 && refresh is LoadState.Error -> Centered {
                ErrorBlock(refresh.error.catalogMessage, onRetry = lots::retry)
            }
            lots.itemCount == 0 && refresh is LoadState.NotLoading && lots.loadState.append.endOfPaginationReached ->
                Centered { Message(Res.string.catalog_empty) }
            else -> LazyColumn(
                Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = pad, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                if (refresh is LoadState.Error) {
                    item(key = "refresh-error") { ErrorBlock(refresh.error.catalogMessage, onRetry = lots::retry) }
                }
                items(
                    count = lots.itemCount,
                    key = lots.itemKey { it.id },
                    contentType = lots.itemContentType { "lot" },
                ) { index ->
                    lots[index]?.let { lot ->
                        LotRow(
                            lot = lot,
                            selected = lot.id == selectedId,
                            saved = lot.id in savedIds,
                            saving = lot.id in pendingSaveIds,
                            onToggleSave = { onToggleSave(lot) },
                            onClick = { onOpen(lot) },
                        )
                    }
                }
                when (val append = lots.loadState.append) {
                    is LoadState.Loading -> item(key = "append-loading") {
                        Box(Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) { Spinner() }
                    }
                    is LoadState.Error -> item(key = "append-error") {
                        ErrorBlock(append.error.catalogMessage, onRetry = lots::retry)
                    }
                    is LoadState.NotLoading -> Unit
                }
            }
        }
    }
}

@Composable
private fun LotRow(
    lot: Lot,
    selected: Boolean,
    saved: Boolean,
    saving: Boolean,
    onToggleSave: () -> Unit,
    onClick: () -> Unit,
) {
    Row(
        Modifier
            .fillMaxWidth()
            .background(if (selected) Noir.SurfaceHigh else Noir.Surface)
            .border(1.dp, if (selected) Noir.Gold else Noir.GoldLine)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(14.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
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
        BookmarkToggle(
            saved = saved,
            enabled = !saving,
            onToggle = onToggleSave,
            description = stringResource(if (saved) Res.string.lot_unsave else Res.string.lot_save),
        )
    }
}

@Composable
private fun LotDetailPane(
    state: CatalogState,
    selectedId: Long?,
    savedIds: Set<Long>,
    onToggleSave: (Lot) -> Unit,
    layout: ScreenLayout,
    onBack: (() -> Unit)?,
    onRetry: () -> Unit,
) {
    val divider = Modifier.drawBehind {
        if (onBack == null) drawLine(Noir.GoldLine, Offset(0f, 0f), Offset(0f, size.height), strokeWidth = 1.dp.toPx())
    }
    if (selectedId == null) {
        Box(divider.fillMaxSize().padding(32.dp), contentAlignment = Alignment.Center) { Message(Res.string.catalog_pick) }
        return
    }

    val lot = state.details?.lot ?: state.preview?.takeIf { it.id == selectedId }
    val pad = if (layout == ScreenLayout.Compact) 20.dp else 32.dp
    Column(
        divider.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = pad, vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        if (onBack != null) {
            Text(
                stringResource(Res.string.catalog_back),
                style = MaterialTheme.typography.labelLarge,
                color = Noir.Gold,
                modifier = Modifier.heightIn(min = 44.dp).clickable(role = Role.Button, onClick = onBack).padding(vertical = 12.dp),
                autoSize = KeepWords,
            )
        }
        GoldFrame("", Modifier.fillMaxWidth().height(if (layout == ScreenLayout.Landscape) 180.dp else 260.dp))

        if (lot != null) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Eyebrow(lot.category.orEmpty(), trailing = lot.sku.takeIf { it.isNotBlank() })
                Text(lot.title, style = MaterialTheme.typography.displaySmall, autoSize = KeepWords)
                lot.statusLabel?.let {
                    Text(stringResource(it), style = MaterialTheme.typography.bodyMedium, color = Noir.Muted, autoSize = KeepWords)
                }
            }
            Fact(Res.string.catalog_estimate, lot.estimateText, highlight = true)
            val saved = lot.id in savedIds
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                val label = stringResource(if (saved) Res.string.lot_unsave else Res.string.lot_save)
                BookmarkToggle(
                    saved = saved,
                    enabled = lot.id !in state.pendingSaveIds,
                    onToggle = { onToggleSave(lot) },
                    description = label,
                )
                Text(label, style = MaterialTheme.typography.labelLarge, color = Noir.Gold, autoSize = KeepWords)
            }
        }

        when {
            state.isDetailsLoading -> Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) { Spinner() }
            state.detailsError != null -> ErrorBlock(Res.string.catalog_details_error, onRetry = onRetry)
            state.details != null -> DetailsFacts(state.details)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DetailsFacts(details: LotDetails) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        details.condition?.let { Fact(Res.string.lot_condition, conditionLabel(it)?.let { res -> stringResource(res) } ?: it) }
        details.year?.let { Fact(Res.string.lot_year, it.toString()) }
        details.country?.takeIf { it.isNotBlank() }?.let { Fact(Res.string.lot_country, it) }
        details.provenance?.takeIf { it.isNotBlank() }?.let { Fact(Res.string.lot_provenance, it) }
        details.description?.takeIf { it.isNotBlank() }?.let { Fact(Res.string.lot_description, it) }
        if (details.tags.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                FactLabel(Res.string.lot_tags)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    details.tags.forEach { tag ->
                        Text(
                            tag,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.border(1.dp, Noir.GoldLineStrong).padding(horizontal = 12.dp, vertical = 6.dp),
                            autoSize = KeepWords,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun Fact(label: StringResource, value: String, highlight: Boolean = false) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        FactLabel(label)
        Text(
            value,
            style = if (highlight) MaterialTheme.typography.titleLarge else MaterialTheme.typography.bodyLarge,
            color = if (highlight) Noir.Gold else Noir.Ink,
            autoSize = KeepWords,
        )
    }
}

@Composable
private fun FactLabel(label: StringResource) {
    Text(stringResource(label).uppercase(), style = MaterialTheme.typography.labelMedium, color = Noir.Muted, autoSize = KeepWords)
}

@Composable
private fun ErrorBlock(message: StringResource, onRetry: () -> Unit) {
    Column(
        Modifier.fillMaxWidth().border(1.dp, Noir.GoldLine).padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Text(
            stringResource(message),
            style = MaterialTheme.typography.bodyMedium,
            color = Noir.Danger,
            textAlign = TextAlign.Center,
            autoSize = KeepWords,
        )
        OutlineButton(stringResource(Res.string.catalog_retry), onClick = onRetry)
    }
}

@Composable
private fun Message(text: StringResource) {
    Text(
        stringResource(text),
        style = MaterialTheme.typography.bodyLarge,
        color = Noir.Muted,
        textAlign = TextAlign.Center,
        autoSize = KeepWords,
    )
}

@Composable
private fun Spinner() {
    CircularProgressIndicator(Modifier.size(28.dp), color = Noir.Gold, strokeWidth = 2.dp)
}

@Composable
private fun Centered(content: @Composable () -> Unit) {
    Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) { content() }
}
