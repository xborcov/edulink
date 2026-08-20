package cz.muni.fi.pv239.features.materials.presentation.components

import android.graphics.Bitmap
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import cz.muni.fi.pv239.features.materials.presentation.model.ScanCropPoint
import cz.muni.fi.pv239.features.materials.presentation.model.ScanCropSelection
import kotlin.math.min

internal enum class ScanCropDragTarget {
    None,
    Move,
    TopLeft,
    TopRight,
    BottomRight,
    BottomLeft
}

internal data class ScanCropOffsets(
    val topLeft: Offset,
    val topRight: Offset,
    val bottomRight: Offset,
    val bottomLeft: Offset
) {
    val corners: List<Pair<ScanCropDragTarget, Offset>>
        get() = listOf(
            ScanCropDragTarget.TopLeft to topLeft,
            ScanCropDragTarget.TopRight to topRight,
            ScanCropDragTarget.BottomRight to bottomRight,
            ScanCropDragTarget.BottomLeft to bottomLeft
        )
}

internal val DefaultScanCropSelection = ScanCropSelection(
    topLeft = ScanCropPoint(0.06f, 0.06f),
    topRight = ScanCropPoint(0.94f, 0.06f),
    bottomRight = ScanCropPoint(0.94f, 0.94f),
    bottomLeft = ScanCropPoint(0.06f, 0.94f)
)

internal fun calculateImageRect(
    width: Float,
    height: Float,
    bitmap: Bitmap
): Rect {
    val imageAspect = bitmap.width.toFloat() / bitmap.height.toFloat()
    val containerAspect = width / height

    val imageWidth: Float
    val imageHeight: Float
    if (containerAspect > imageAspect) {
        imageHeight = height
        imageWidth = imageHeight * imageAspect
    } else {
        imageWidth = width
        imageHeight = imageWidth / imageAspect
    }

    val left = (width - imageWidth) / 2f
    val top = (height - imageHeight) / 2f
    return Rect(left, top, left + imageWidth, top + imageHeight)
}

internal fun ScanCropSelection.toOffsets(imageRect: Rect): ScanCropOffsets = ScanCropOffsets(
    topLeft = topLeft.toOffset(imageRect),
    topRight = topRight.toOffset(imageRect),
    bottomRight = bottomRight.toOffset(imageRect),
    bottomLeft = bottomLeft.toOffset(imageRect)
)

internal fun ScanCropSelection.drag(
    target: ScanCropDragTarget,
    dx: Float,
    dy: Float
): ScanCropSelection = when (target) {
    ScanCropDragTarget.Move -> move(dx = dx, dy = dy)
    ScanCropDragTarget.TopLeft -> copy(
        topLeft = topLeft.moveCorner(
            dx = dx,
            dy = dy,
            minX = 0f,
            maxX = min(topRight.x, bottomRight.x) - MinCropSpan,
            minY = 0f,
            maxY = min(bottomLeft.y, topRight.y) + 0.18f
        )
    )

    ScanCropDragTarget.TopRight -> copy(
        topRight = topRight.moveCorner(
            dx = dx,
            dy = dy,
            minX = maxOf(topLeft.x, bottomLeft.x) + MinCropSpan,
            maxX = 1f,
            minY = 0f,
            maxY = min(bottomRight.y, topLeft.y) + 0.18f
        )
    )

    ScanCropDragTarget.BottomRight -> copy(
        bottomRight = bottomRight.moveCorner(
            dx = dx,
            dy = dy,
            minX = maxOf(bottomLeft.x, topLeft.x) + MinCropSpan,
            maxX = 1f,
            minY = maxOf(topRight.y, topLeft.y) + MinCropSpan,
            maxY = 1f
        )
    )

    ScanCropDragTarget.BottomLeft -> copy(
        bottomLeft = bottomLeft.moveCorner(
            dx = dx,
            dy = dy,
            minX = 0f,
            maxX = min(bottomRight.x, topRight.x) - MinCropSpan,
            minY = maxOf(topLeft.y, topRight.y) + MinCropSpan,
            maxY = 1f
        )
    )

    ScanCropDragTarget.None -> this
}

internal fun resolveDragTarget(
    offset: Offset,
    cropOffsets: ScanCropOffsets,
    touchTargetPx: Float
): ScanCropDragTarget {
    val closestCorner = cropOffsets.corners.minBy { (_, corner) ->
        (corner - offset).getDistance()
    }

    if ((closestCorner.second - offset).getDistance() <= touchTargetPx) {
        return closestCorner.first
    }

    return if (cropOffsets.contains(offset)) ScanCropDragTarget.Move else ScanCropDragTarget.None
}

private fun ScanCropSelection.move(
    dx: Float,
    dy: Float
): ScanCropSelection {
    val allPoints = listOf(topLeft, topRight, bottomRight, bottomLeft)
    val safeDx = dx.coerceIn(
        minimumValue = -allPoints.minOf { it.x },
        maximumValue = 1f - allPoints.maxOf { it.x }
    )
    val safeDy = dy.coerceIn(
        minimumValue = -allPoints.minOf { it.y },
        maximumValue = 1f - allPoints.maxOf { it.y }
    )

    return copy(
        topLeft = topLeft.translate(safeDx, safeDy),
        topRight = topRight.translate(safeDx, safeDy),
        bottomRight = bottomRight.translate(safeDx, safeDy),
        bottomLeft = bottomLeft.translate(safeDx, safeDy)
    )
}

private fun ScanCropPoint.moveCorner(
    dx: Float,
    dy: Float,
    minX: Float,
    maxX: Float,
    minY: Float,
    maxY: Float
): ScanCropPoint = ScanCropPoint(
    x = (x + dx).coerceInSafe(minX.coerceIn(0f, 1f), maxX.coerceIn(0f, 1f)),
    y = (y + dy).coerceInSafe(minY.coerceIn(0f, 1f), maxY.coerceIn(0f, 1f))
)

private fun ScanCropPoint.translate(
    dx: Float,
    dy: Float
): ScanCropPoint = ScanCropPoint(
    x = (x + dx).coerceIn(0f, 1f),
    y = (y + dy).coerceIn(0f, 1f)
)

private fun ScanCropPoint.toOffset(imageRect: Rect): Offset = Offset(
    x = imageRect.left + imageRect.width * x.coerceIn(0f, 1f),
    y = imageRect.top + imageRect.height * y.coerceIn(0f, 1f)
)

private fun Float.coerceInSafe(
    minValue: Float,
    maxValue: Float
): Float {
    if (minValue <= maxValue) {
        return coerceIn(minValue, maxValue)
    }
    return ((minValue + maxValue) / 2f).coerceIn(0f, 1f)
}

private fun ScanCropOffsets.contains(point: Offset): Boolean {
    val vertices = listOf(topLeft, topRight, bottomRight, bottomLeft)
    var isInside = false
    var previousIndex = vertices.lastIndex

    vertices.forEachIndexed { index, vertex ->
        val previous = vertices[previousIndex]
        val crossesY = (vertex.y > point.y) != (previous.y > point.y)
        val crossesX = point.x < (previous.x - vertex.x) * (point.y - vertex.y) / (previous.y - vertex.y) + vertex.x

        if (crossesY && crossesX) {
            isInside = !isInside
        }
        previousIndex = index
    }

    return isInside
}

private const val MinCropSpan = 0.12f
