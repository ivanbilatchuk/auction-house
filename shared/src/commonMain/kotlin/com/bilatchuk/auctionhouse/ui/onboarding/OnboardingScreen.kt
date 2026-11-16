package com.bilatchuk.auctionhouse.ui.onboarding

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.displayCutoutPadding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import auction_house.shared.generated.resources.Res
import auction_house.shared.generated.resources.app_name
import auction_house.shared.generated.resources.back
import auction_house.shared.generated.resources.next
import auction_house.shared.generated.resources.onb_tag_1
import auction_house.shared.generated.resources.onb_tag_2
import auction_house.shared.generated.resources.onb_tag_3
import auction_house.shared.generated.resources.onb_tag_4
import auction_house.shared.generated.resources.onb_text_1
import auction_house.shared.generated.resources.onb_text_2
import auction_house.shared.generated.resources.onb_text_3
import auction_house.shared.generated.resources.onb_text_4
import auction_house.shared.generated.resources.onb_title_1
import auction_house.shared.generated.resources.onb_title_2
import auction_house.shared.generated.resources.onb_title_3
import auction_house.shared.generated.resources.onb_title_4
import auction_house.shared.generated.resources.photo_hall
import auction_house.shared.generated.resources.photo_painting
import auction_house.shared.generated.resources.photo_stamps
import auction_house.shared.generated.resources.photo_talar
import auction_house.shared.generated.resources.skip
import auction_house.shared.generated.resources.start
import co.touchlab.kermit.Logger
import com.bilatchuk.auctionhouse.ui.adaptive.ScreenLayout
import com.bilatchuk.auctionhouse.ui.adaptive.currentScreenLayout
import com.bilatchuk.auctionhouse.ui.components.CenteredScrollColumn
import com.bilatchuk.auctionhouse.ui.components.KeepWords
import com.bilatchuk.auctionhouse.ui.components.BackdropPhoto
import com.bilatchuk.auctionhouse.ui.components.Eyebrow
import com.bilatchuk.auctionhouse.ui.components.GoldButton
import com.bilatchuk.auctionhouse.ui.components.FittedGoldFrame
import com.bilatchuk.auctionhouse.ui.components.ObserveEvents
import com.bilatchuk.auctionhouse.ui.components.OutlineButton
import com.bilatchuk.auctionhouse.ui.components.wallpaper
import com.bilatchuk.auctionhouse.ui.theme.Noir
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

private val log = Logger.withTag("Onboarding")

private enum class SlideFrame(val ratio: Float, val arch: Boolean = false) {
    Square(0.85f),
    Wide(1.45f),
    Arch(0.68f, arch = true),
    Tall(0.74f),
}

private data class OnboardingPage(
    val tag: StringResource,
    val title: StringResource,
    val text: StringResource,
    val photo: DrawableResource,
    val frame: SlideFrame,
)

private val pages = listOf(
    OnboardingPage(Res.string.onb_tag_1, Res.string.onb_title_1, Res.string.onb_text_1, Res.drawable.photo_talar, SlideFrame.Square),
    OnboardingPage(Res.string.onb_tag_2, Res.string.onb_title_2, Res.string.onb_text_2, Res.drawable.photo_hall, SlideFrame.Wide),
    OnboardingPage(Res.string.onb_tag_3, Res.string.onb_title_3, Res.string.onb_text_3, Res.drawable.photo_painting, SlideFrame.Arch),
    OnboardingPage(Res.string.onb_tag_4, Res.string.onb_title_4, Res.string.onb_text_4, Res.drawable.photo_stamps, SlideFrame.Tall),
)

@Composable
fun OnboardingScreen(
    onNavigateToAuth: () -> Unit,
    viewModel: OnboardingViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    ObserveEvents(viewModel.events) { event ->
        when (event) {
            OnboardingEvent.NavigateToAuth -> onNavigateToAuth()
        }
    }

    OnboardingContent(state, viewModel::onAction)
}

@Composable
private fun OnboardingContent(state: OnboardingState, onAction: (OnboardingAction) -> Unit) {
    val pager = rememberPagerState(initialPage = state.page) { state.pageCount }

    LaunchedEffect(state.page) {
        log.d { "Onboarding page ${state.page + 1}/${state.pageCount}" }
        if (pager.currentPage != state.page) pager.animateScrollToPage(state.page)
    }
    LaunchedEffect(pager) {
        snapshotFlow { pager.settledPage }.collect { onAction(OnboardingAction.OnPageChanged(it)) }
    }

    val layout = currentScreenLayout()
    val pad = when (layout) {
        ScreenLayout.Compact -> 24.dp
        ScreenLayout.Expanded -> 48.dp
        ScreenLayout.Landscape -> 32.dp
    }
    val barPad = if (layout == ScreenLayout.Landscape) 8.dp else 16.dp

    LaunchedEffect(layout) { log.d { "Onboarding layout: $layout" } }

    Box(Modifier.fillMaxSize().wallpaper()) {
        BackdropPhoto(Modifier.matchParentSize(), topShade = 0.35f, bottomShade = 0.94f)

        Column(Modifier.fillMaxSize().systemBarsPadding().displayCutoutPadding()) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = pad, vertical = barPad),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    stringResource(Res.string.app_name).uppercase(),
                    style = MaterialTheme.typography.titleLarge.copy(letterSpacing = 6.sp),
                    modifier = Modifier.weight(1f, fill = false).padding(end = 12.dp),
                    autoSize = KeepWords,
                )
                Box(
                    Modifier.heightIn(min = 44.dp).clickable(role = Role.Button) { onAction(OnboardingAction.OnSkip) }.padding(horizontal = 4.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        stringResource(Res.string.skip).uppercase(),
                        style = MaterialTheme.typography.labelMedium,
                        color = Noir.Muted,
                        autoSize = KeepWords,
                    )
                }
            }

            HorizontalPager(state = pager, modifier = Modifier.weight(1f)) { index ->
                Slide(pages[index], index, layout, pad)
            }

            Row(
                Modifier.fillMaxWidth().padding(horizontal = pad, vertical = barPad + 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Dots(pager) { target -> onAction(OnboardingAction.OnPageChanged(target)) }
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    if (layout != ScreenLayout.Compact && state.page > 0) {
                        OutlineButton(
                            stringResource(Res.string.back),
                            { onAction(OnboardingAction.OnPageChanged(state.page - 1)) },
                        )
                    }
                    GoldButton(
                        text = stringResource(if (state.isLastPage) Res.string.start else Res.string.next),
                        onClick = { onAction(OnboardingAction.OnNext) },
                    )
                }
            }
        }
    }
}

@Composable
private fun SlideText(page: OnboardingPage, index: Int, layout: ScreenLayout, modifier: Modifier = Modifier) {
    val typography = MaterialTheme.typography
    Column(
        modifier,
        verticalArrangement = Arrangement.spacedBy(if (layout == ScreenLayout.Expanded) 22.dp else 14.dp),
    ) {
        Eyebrow("0${index + 1} / 0${pages.size}", trailing = stringResource(page.tag))
        Text(
            stringResource(page.title),
            style = if (layout == ScreenLayout.Landscape) typography.displaySmall else typography.displayMedium,
            autoSize = KeepWords,
        )
        Text(
            stringResource(page.text),
            style = if (layout == ScreenLayout.Landscape) typography.bodyMedium else typography.bodyLarge,
            color = Noir.Muted,
            modifier = Modifier.widthIn(max = 440.dp),
            autoSize = KeepWords,
        )
    }
}

@Composable
private fun Slide(page: OnboardingPage, index: Int, layout: ScreenLayout, pad: Dp) {
    when (layout) {
        ScreenLayout.Expanded -> Row(Modifier.fillMaxSize()) {
            Box(Modifier.weight(1f).fillMaxHeight().padding(horizontal = pad), contentAlignment = Alignment.CenterStart) {
                SlideText(page, index, layout)
            }
            Box(Modifier.weight(1f).fillMaxHeight()) {
                BackdropPhoto(Modifier.matchParentSize(), topShade = 0.15f, bottomShade = 0.7f)
                PageArt(page, Modifier.matchParentSize())
            }
        }
        ScreenLayout.Landscape -> Row(Modifier.fillMaxSize().padding(horizontal = pad), verticalAlignment = Alignment.CenterVertically) {
            PageArt(page, Modifier.weight(0.8f).fillMaxHeight(), fill = 0.92f)
            CenteredScrollColumn(Modifier.weight(1.2f).fillMaxHeight()) {
                SlideText(page, index, layout, Modifier.padding(start = 24.dp))
            }
        }
        ScreenLayout.Compact -> Column(Modifier.fillMaxSize()) {
            PageArt(page, Modifier.fillMaxWidth().weight(1f))
            SlideText(page, index, layout, Modifier.fillMaxWidth().padding(horizontal = pad))
            Spacer(Modifier.height(8.dp))
        }
    }
}

@Composable
private fun PageArt(page: OnboardingPage, modifier: Modifier = Modifier, fill: Float = 0.78f) {
    FittedGoldFrame(
        ratio = page.frame.ratio,
        modifier = modifier,
        fill = fill,
        arch = page.frame.arch,
        painter = painterResource(page.photo),
    )
}

@Composable
private fun Dots(pager: PagerState, onSelect: (Int) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        repeat(pager.pageCount) { i ->
            val active = pager.currentPage == i
            val w = animateDpAsState(if (active) 26.dp else 10.dp).value
            Box(
                Modifier.heightIn(min = 44.dp).clickable(role = Role.Button) { onSelect(i) }.padding(horizontal = 4.dp),
                contentAlignment = Alignment.Center,
            ) {
                Box(Modifier.width(w).height(4.dp).background(if (active) Noir.Gold else Noir.GoldLine))
            }
        }
    }
}
