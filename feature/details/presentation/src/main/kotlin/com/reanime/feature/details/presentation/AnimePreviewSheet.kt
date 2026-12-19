package com.reanime.feature.details.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.rememberViewModelStoreOwner
import coil3.compose.AsyncImage
import com.reanime.core.designsystem.ReAnimeLayers
import com.reanime.core.designsystem.ReAnimeSpacing
import com.reanime.core.designsystem.components.LoadingMotion
import com.reanime.core.designsystem.components.LoadingRegion
import com.reanime.core.designsystem.components.LoadingSkeleton
import com.reanime.core.designsystem.components.ReAnimeArtwork
import com.reanime.core.designsystem.components.ReAnimeTag
import com.reanime.core.domain.model.catalogue.AnimeSummary
import com.reanime.core.domain.model.catalogue.CatalogueMirror
import com.reanime.feature.details.domain.AnimeDetails
import com.reanime.feature.details.domain.AnimeRequest
import kotlinx.coroutines.launch
import org.koin.androidx.compose.koinViewModel
import org.koin.core.parameter.parametersOf

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnimePreviewSheet(anime: AnimeSummary, mirror: CatalogueMirror, onDismiss: () -> Unit, onOpenDetails: () -> Unit) {
    val owner = rememberViewModelStoreOwner(savedStateRegistryOwner = null)
    val viewModel = koinViewModel<AnimePreviewScreenViewModel>(viewModelStoreOwner = owner) {
        parametersOf(AnimeRequest(anime.id, mirror))
    }
    val state by viewModel.state.collectAsStateWithLifecycle()
    val sheetState = rememberBottomSheetState(
        initialValue = SheetValue.Hidden,
        enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded)
    )
    val scope = rememberCoroutineScope()
    var closing by remember { mutableStateOf(false) }
    val close: (() -> Unit) -> Unit = { afterClose ->
        if (!closing) {
            closing = true
            scope.launch {
                try {
                    sheetState.hide()
                    onDismiss()
                    afterClose()
                } finally {
                    closing = false
                }
            }
        }
    }
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = MaterialTheme.shapes.extraLarge,
        containerColor = ReAnimeLayers.previewSurface,
        contentColor = MaterialTheme.colorScheme.onSurface
    ) {
        PreviewContent(
            anime,
            state,
            viewModel::onAction,
            closing,
            onClose = { close {} },
            onOpenDetails = { close(onOpenDetails) }
        )
    }
}

@Composable
private fun PreviewContent(
    anime: AnimeSummary,
    state: AnimePreviewScreenState,
    onAction: (AnimePreviewScreenAction) -> Unit,
    closing: Boolean,
    onClose: () -> Unit,
    onOpenDetails: () -> Unit
) {
    Column(
        Modifier.fillMaxWidth().verticalScroll(rememberScrollState())
            .padding(horizontal = ReAnimeSpacing.screen)
            .padding(bottom = ReAnimeSpacing.screen),
        verticalArrangement = Arrangement.spacedBy(ReAnimeSpacing.medium)
    ) {
        PreviewArtwork(anime)
        PreviewMetadataSlot(state, onAction)
        FlowRow(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(ReAnimeSpacing.small, Alignment.End)
        ) {
            TextButton(onClick = onClose, enabled = !closing, shape = MaterialTheme.shapes.small) {
                Text(stringResource(R.string.preview_close))
            }
            Button(onClick = onOpenDetails, enabled = !closing, shape = MaterialTheme.shapes.medium) {
                Text(stringResource(R.string.preview_open_details))
            }
        }
    }
}

@Composable
private fun PreviewMetadataSlot(state: AnimePreviewScreenState, onAction: (AnimePreviewScreenAction) -> Unit) {
    val typography = MaterialTheme.typography
    val slotHeight = with(LocalDensity.current) {
        typography.bodyMedium.lineHeight.toDp() * (PREVIEW_SYNOPSIS_LINES + 1) +
            typography.labelMedium.lineHeight.toDp() * 2 + ReAnimeSpacing.large + ReAnimeSpacing.medium * 2
    }
    // Keep the sheet anchor and buttons stationary when the request finishes or is retried.
    Box(Modifier.fillMaxWidth().height(slotHeight)) {
        when (state) {
            AnimePreviewScreenState.Loading -> PreviewMetadataSkeleton()

            is AnimePreviewScreenState.Content -> Column(
                Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(ReAnimeSpacing.medium)
            ) { PreviewMetadata(state.details) }

            is AnimePreviewScreenState.Error -> Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState())) {
                DetailsFailure(state.error.messageResource()) { onAction(AnimePreviewScreenAction.Retry) }
            }
        }
    }
}

@Composable
private fun PreviewMetadataSkeleton() {
    val typography = MaterialTheme.typography
    val lineHeight = with(LocalDensity.current) { typography.bodyMedium.lineHeight.toDp() }
    val tagHeight = with(LocalDensity.current) { typography.labelMedium.lineHeight.toDp() } + ReAnimeSpacing.small
    LoadingMotion(active = true) {
        LoadingRegion(stringResource(R.string.preview_loading), Modifier.fillMaxWidth()) {
            Column(verticalArrangement = Arrangement.spacedBy(ReAnimeSpacing.medium)) {
                Row(horizontalArrangement = Arrangement.spacedBy(ReAnimeSpacing.small)) {
                    LoadingSkeleton(Modifier.width(64.dp).height(tagHeight), MaterialTheme.shapes.small)
                    LoadingSkeleton(Modifier.width(78.dp).height(tagHeight), MaterialTheme.shapes.small)
                }
                Column(verticalArrangement = Arrangement.spacedBy(lineHeight / 2)) {
                    repeat(PREVIEW_SYNOPSIS_LINES) { index ->
                        val width = if (index == PREVIEW_SYNOPSIS_LINES - 1) 0.62f else 1f
                        LoadingSkeleton(Modifier.fillMaxWidth(width).height(lineHeight / 2))
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(ReAnimeSpacing.large)) {
                    repeat(PREVIEW_FACTS) {
                        Column(verticalArrangement = Arrangement.spacedBy(ReAnimeSpacing.extraSmall)) {
                            LoadingSkeleton(Modifier.width(40.dp).height(lineHeight / 2))
                            LoadingSkeleton(Modifier.width(54.dp).height(lineHeight / 2))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PreviewArtwork(anime: AnimeSummary) {
    ReAnimeArtwork(
        modifier = Modifier.fillMaxWidth(),
        minHeight = if (anime.posterUrl == null) 0.dp else 164.dp,
        captionPadding = ReAnimeSpacing.large,
        artwork = {
            anime.posterUrl?.let { poster ->
                AsyncImage(
                    model = poster,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    alignment = Alignment.TopCenter,
                    modifier = Modifier.matchParentSize()
                )
            }
        }
    ) {
        Text(stringResource(R.string.preview_heading), style = MaterialTheme.typography.labelLarge)
        Text(anime.title, Modifier.semantics { heading() }, style = MaterialTheme.typography.headlineSmall)
    }
}

@Composable
private fun PreviewMetadata(details: AnimeDetails) {
    if (details.genres.isNotEmpty()) {
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(ReAnimeSpacing.small),
            verticalArrangement = Arrangement.spacedBy(ReAnimeSpacing.small)
        ) {
            details.genres.take(PREVIEW_GENRES).forEach { ReAnimeTag(it) }
        }
    }
    details.synopsis?.let { synopsis ->
        Text(
            synopsis,
            style = MaterialTheme.typography.bodyMedium,
            maxLines = PREVIEW_SYNOPSIS_LINES,
            overflow = TextOverflow.Ellipsis
        )
    }
    if (details.facts.isNotEmpty()) {
        FlowRow(horizontalArrangement = Arrangement.spacedBy(ReAnimeSpacing.large)) {
            details.facts.take(PREVIEW_FACTS).forEach { fact ->
                Column {
                    Text(fact.label, style = MaterialTheme.typography.labelMedium)
                    Text(fact.value, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
    }
}

private const val PREVIEW_GENRES = 3
private const val PREVIEW_FACTS = 3
private const val PREVIEW_SYNOPSIS_LINES = 4
