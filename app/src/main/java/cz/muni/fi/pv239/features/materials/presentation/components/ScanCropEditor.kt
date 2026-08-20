package cz.muni.fi.pv239.features.materials.presentation.components

import android.graphics.Bitmap
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import cz.muni.fi.pv239.features.materials.presentation.model.ScanCropSelection
import cz.muni.fi.pv239.ui.theme.White

@Composable
fun ScanCropEditor(
    bitmap: Bitmap,
    cropSelection: ScanCropSelection,
    onCropSelectionChange: (ScanCropSelection) -> Unit,
    enabled: Boolean,
    modifier: Modifier = Modifier
) {
    val imageBitmap = remember(bitmap) { bitmap.asImageBitmap() }
    val currentCropSelection by rememberUpdatedState(cropSelection)
    val currentOnCropSelectionChange by rememberUpdatedState(onCropSelectionChange)
    val touchTargetPx = with(LocalDensity.current) { 56.dp.toPx() }
    val handleRadius = with(LocalDensity.current) { HandleRadius.toPx() }
    val innerHandleRadius = with(LocalDensity.current) { InnerHandleRadius.toPx() }
    val outlineWidth = with(LocalDensity.current) { 3.dp.toPx() }
    val gridWidth = with(LocalDensity.current) { 1.dp.toPx() }

    Canvas(
        modifier = modifier.pointerInput(bitmap, enabled) {
            var dragTarget = ScanCropDragTarget.None
            detectDragGestures(
                onDragStart = { offset ->
                    if (!enabled) {
                        dragTarget = ScanCropDragTarget.None
                        return@detectDragGestures
                    }
                    val imageRect = calculateImageRect(size.width.toFloat(), size.height.toFloat(), bitmap)
                    dragTarget = resolveDragTarget(
                        offset = offset,
                        cropOffsets = currentCropSelection.toOffsets(imageRect),
                        touchTargetPx = touchTargetPx
                    )
                },
                onDragEnd = { dragTarget = ScanCropDragTarget.None },
                onDragCancel = { dragTarget = ScanCropDragTarget.None }
            ) { change, dragAmount ->
                if (enabled && dragTarget != ScanCropDragTarget.None) {
                    change.consume()
                    val imageRect = calculateImageRect(size.width.toFloat(), size.height.toFloat(), bitmap)
                    currentOnCropSelectionChange(
                        currentCropSelection.drag(
                            target = dragTarget,
                            dx = dragAmount.x / imageRect.width,
                            dy = dragAmount.y / imageRect.height
                        )
                    )
                }
            }
        }
    ) {
        val imageRect = calculateImageRect(size.width, size.height, bitmap)
        val cropOffsets = cropSelection.toOffsets(imageRect)

        drawImage(
            image = imageBitmap,
            dstOffset = IntOffset(imageRect.left.toInt(), imageRect.top.toInt()),
            dstSize = IntSize(imageRect.width.toInt(), imageRect.height.toInt())
        )

        drawDimOverlay(imageRect = imageRect, cropOffsets = cropOffsets)
        drawPerspectiveGrid(cropOffsets = cropOffsets, strokeWidth = gridWidth)
        drawCropOutline(cropOffsets = cropOffsets, strokeWidth = outlineWidth)
        drawCornerHandles(
            cropOffsets = cropOffsets,
            handleRadius = handleRadius,
            innerHandleRadius = innerHandleRadius
        )
    }
}

private fun DrawScope.drawDimOverlay(
    imageRect: Rect,
    cropOffsets: ScanCropOffsets
) {
    val overlayPath = Path().apply {
        fillType = PathFillType.EvenOdd
        addRect(imageRect)
        moveTo(cropOffsets.topLeft.x, cropOffsets.topLeft.y)
        lineTo(cropOffsets.topRight.x, cropOffsets.topRight.y)
        lineTo(cropOffsets.bottomRight.x, cropOffsets.bottomRight.y)
        lineTo(cropOffsets.bottomLeft.x, cropOffsets.bottomLeft.y)
        close()
    }

    drawPath(
        path = overlayPath,
        color = Color.Black.copy(alpha = 0.56f)
    )
}

private fun DrawScope.drawPerspectiveGrid(
    cropOffsets: ScanCropOffsets,
    strokeWidth: Float
) {
    val gridColor = White.copy(alpha = 0.52f)
    repeat(2) { index ->
        val factor = (index + 1) / 3f
        drawLine(
            color = gridColor,
            start = cropOffsets.topLeft.lerp(cropOffsets.topRight, factor),
            end = cropOffsets.bottomLeft.lerp(cropOffsets.bottomRight, factor),
            strokeWidth = strokeWidth,
            cap = StrokeCap.Round
        )
        drawLine(
            color = gridColor,
            start = cropOffsets.topLeft.lerp(cropOffsets.bottomLeft, factor),
            end = cropOffsets.topRight.lerp(cropOffsets.bottomRight, factor),
            strokeWidth = strokeWidth,
            cap = StrokeCap.Round
        )
    }
}

private fun DrawScope.drawCropOutline(
    cropOffsets: ScanCropOffsets,
    strokeWidth: Float
) {
    val outlinePath = Path().apply {
        moveTo(cropOffsets.topLeft.x, cropOffsets.topLeft.y)
        lineTo(cropOffsets.topRight.x, cropOffsets.topRight.y)
        lineTo(cropOffsets.bottomRight.x, cropOffsets.bottomRight.y)
        lineTo(cropOffsets.bottomLeft.x, cropOffsets.bottomLeft.y)
        close()
    }

    drawPath(
        path = outlinePath,
        color = White,
        style = Stroke(width = strokeWidth)
    )
}

private fun DrawScope.drawCornerHandles(
    cropOffsets: ScanCropOffsets,
    handleRadius: Float,
    innerHandleRadius: Float
) {
    cropOffsets.corners.forEach { (_, corner) ->
        drawCircle(
            color = White,
            radius = handleRadius,
            center = corner
        )
        drawCircle(
            color = Color(0xFF2563EB),
            radius = innerHandleRadius,
            center = corner
        )
    }
}

private fun Offset.lerp(
    target: Offset,
    fraction: Float
): Offset = Offset(
    x = x + (target.x - x) * fraction,
    y = y + (target.y - y) * fraction
)

private val HandleRadius = 10.dp
private val InnerHandleRadius = 7.dp
