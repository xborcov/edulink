package cz.muni.fi.pv239.features.materials.presentation.components

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.DragIndicator
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import cz.muni.fi.pv239.R
import cz.muni.fi.pv239.features.materials.domain.ScannedImageBitmapDecoder
import cz.muni.fi.pv239.features.materials.presentation.model.ScannedMaterialPage
import cz.muni.fi.pv239.ui.theme.Cloud200
import cz.muni.fi.pv239.ui.theme.EduLinkSpacing
import cz.muni.fi.pv239.ui.theme.Navy950
import cz.muni.fi.pv239.ui.theme.White
import sh.calvin.reorderable.ReorderableItem
import sh.calvin.reorderable.rememberReorderableLazyGridState

@Composable
fun ScannedPagesGrid(
    pages: List<ScannedMaterialPage>,
    enabled: Boolean,
    onEditPage: (ScannedMaterialPage) -> Unit,
    onRemovePage: (ScannedMaterialPage) -> Unit,
    onReorderPages: (fromIndex: Int, toIndex: Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val gridState = rememberLazyGridState()
    val hapticFeedback = LocalHapticFeedback.current
    val reorderableGridState = rememberReorderableLazyGridState(gridState) { from, to ->
        if (enabled && pages.size > 1) {
            onReorderPages(from.index, to.index)
            hapticFeedback.performHapticFeedback(HapticFeedbackType.SegmentFrequentTick)
        }
    }

    LazyVerticalGrid(
        columns = GridCells.Adaptive(ScanPageMinCellWidth),
        state = gridState,
        modifier = modifier
            .fillMaxWidth()
            .height(scanGridHeight(pages.size)),
        contentPadding = PaddingValues(2.dp),
        verticalArrangement = Arrangement.spacedBy(EduLinkSpacing.small),
        horizontalArrangement = Arrangement.spacedBy(EduLinkSpacing.small)
    ) {
        itemsIndexed(
            items = pages,
            key = { _, page -> page.originalFile.absolutePath }
        ) { index, page ->
            val pageKey = page.originalFile.absolutePath
            ReorderableItem(
                state = reorderableGridState,
                key = pageKey
            ) { isDragging ->
                ScannedPageGridCard(
                    index = index,
                    totalCount = pages.size,
                    page = page,
                    enabled = enabled,
                    isDragging = isDragging,
                    dragHandleModifier = Modifier.draggableHandle(
                        enabled = enabled && pages.size > 1,
                        onDragStarted = {
                            hapticFeedback.performHapticFeedback(HapticFeedbackType.GestureThresholdActivate)
                        },
                        onDragStopped = {
                            hapticFeedback.performHapticFeedback(HapticFeedbackType.GestureEnd)
                        }
                    ),
                    onEdit = { onEditPage(page) },
                    onRemove = { onRemovePage(page) }
                )
            }
        }
    }
}

@Composable
private fun ScannedPageGridCard(
    index: Int,
    totalCount: Int,
    page: ScannedMaterialPage,
    enabled: Boolean,
    isDragging: Boolean,
    dragHandleModifier: Modifier,
    onEdit: () -> Unit,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier
) {
    val elevation by animateDpAsState(if (isDragging) 10.dp else 0.dp)

    Surface(
        modifier = modifier.height(ScanPageCardHeight),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(
            width = if (isDragging) 2.dp else 1.dp,
            color = if (isDragging) MaterialTheme.colorScheme.primary else Cloud200.copy(alpha = 0.7f)
        ),
        shadowElevation = elevation
    ) {
        Column {
            ScannedPageThumbnail(
                page = page,
                index = index,
                totalCount = totalCount,
                dragHandleModifier = dragHandleModifier,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(ScanPageThumbnailHeight)
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = EduLinkSpacing.xSmall),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onEdit, enabled = enabled) {
                        Icon(
                            imageVector = Icons.Rounded.Edit,
                            contentDescription = stringResource(R.string.materials_create_scan_crop_edit)
                        )
                    }
                    IconButton(onClick = onRemove, enabled = enabled) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = stringResource(R.string.materials_create_scan_remove_page)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ScannedPageThumbnail(
    page: ScannedMaterialPage,
    index: Int,
    totalCount: Int,
    dragHandleModifier: Modifier,
    modifier: Modifier = Modifier
) {
    val previewBitmap = remember(page.file.absolutePath, page.version) {
        ScannedImageBitmapDecoder.decode(
            file = page.file,
            maxWidth = 640,
            maxHeight = 640
        )
    }
    DisposableEffect(previewBitmap) {
        onDispose {
            previewBitmap?.recycle()
        }
    }

    Box(modifier = modifier) {
        if (previewBitmap != null) {
            Image(
                bitmap = previewBitmap.asImageBitmap(),
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        } else {
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = MaterialTheme.colorScheme.surface
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.Description,
                        contentDescription = null,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
        }

        Surface(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(EduLinkSpacing.xSmall),
            shape = MaterialTheme.shapes.small,
            color = Navy950.copy(alpha = 0.82f)
        ) {
            Text(
                text = stringResource(R.string.materials_create_scan_page_short, index + 1, totalCount),
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                style = MaterialTheme.typography.labelSmall,
                color = White,
                fontWeight = FontWeight.Bold
            )
        }

        Surface(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(EduLinkSpacing.xSmall),
            shape = MaterialTheme.shapes.small,
            color = Navy950.copy(alpha = 0.82f)
        ) {
            Box(
                modifier = dragHandleModifier.size(38.dp),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.DragIndicator,
                    contentDescription = stringResource(R.string.materials_create_scan_reorder_page),
                    tint = White,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

private fun scanGridHeight(pageCount: Int): Dp = when {
    pageCount <= 2 -> 236.dp
    pageCount <= 4 -> 452.dp
    else -> 520.dp
}

private val ScanPageMinCellWidth = 150.dp
private val ScanPageCardHeight = 220.dp
private val ScanPageThumbnailHeight = 158.dp
