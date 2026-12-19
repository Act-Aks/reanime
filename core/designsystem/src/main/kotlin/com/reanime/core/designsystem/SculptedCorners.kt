package com.reanime.core.designsystem

import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection

internal class SculptedCorners(
    topStart: CornerSize,
    topEnd: CornerSize,
    bottomEnd: CornerSize,
    bottomStart: CornerSize
) : CornerBasedShape(topStart, topEnd, bottomEnd, bottomStart) {
    constructor(large: Dp, small: Dp) : this(CornerSize(large), CornerSize(small), CornerSize(large), CornerSize(small))

    override fun copy(
        topStart: CornerSize,
        topEnd: CornerSize,
        bottomEnd: CornerSize,
        bottomStart: CornerSize
    ): CornerBasedShape = SculptedCorners(topStart, topEnd, bottomEnd, bottomStart)

    override fun createOutline(
        size: Size,
        topStart: Float,
        topEnd: Float,
        bottomEnd: Float,
        bottomStart: Float,
        layoutDirection: LayoutDirection
    ): Outline {
        val rtl = layoutDirection == LayoutDirection.Rtl
        val topLeft = if (rtl) topEnd else topStart
        val topRight = if (rtl) topStart else topEnd
        val bottomRight = if (rtl) bottomStart else bottomEnd
        val bottomLeft = if (rtl) bottomEnd else bottomStart
        val width = size.width
        val height = size.height
        // Pull the curve toward each corner for fuller shoulders than a circular arc.
        val shoulder = 0.22f
        val inset = minOf(topLeft, topRight, bottomLeft, bottomRight) * 0.16f
        val path = Path().apply {
            moveTo(topLeft, 0f)
            sculptedEdge(Offset(topLeft, 0f), Offset(width - topRight, 0f), Offset(0f, inset))
            cubicTo(width - topRight * shoulder, 0f, width, topRight * shoulder, width, topRight)
            sculptedEdge(Offset(width, topRight), Offset(width, height - bottomRight), Offset(-inset, 0f))
            val bottomControl = bottomRight * shoulder
            cubicTo(width, height - bottomControl, width - bottomControl, height, width - bottomRight, height)
            sculptedEdge(Offset(width - bottomRight, height), Offset(bottomLeft, height), Offset(0f, -inset))
            cubicTo(bottomLeft * shoulder, height, 0f, height - bottomLeft * shoulder, 0f, height - bottomLeft)
            sculptedEdge(Offset(0f, height - bottomLeft), Offset(0f, topLeft), Offset(inset, 0f))
            cubicTo(0f, topLeft * shoulder, topLeft * shoulder, 0f, topLeft, 0f)
            close()
        }
        return Outline.Generic(path)
    }
}

private fun Path.sculptedEdge(start: Offset, end: Offset, inset: Offset) {
    // Flat tangents at both shoulders and the midpoint keep the shallow bow smooth.
    val edge = end - start
    val handle = edge / 6f
    val maxInset = edge.getDistance() * 0.08f
    val insetLength = inset.getDistance()
    val bow = if (insetLength > maxInset) inset * (maxInset / insetLength) else inset
    val middle = (start + end) / 2f + bow
    cubicTo(start + handle, middle - handle, middle)
    cubicTo(middle + handle, end - handle, end)
}

private fun Path.cubicTo(first: Offset, second: Offset, end: Offset) =
    cubicTo(first.x, first.y, second.x, second.y, end.x, end.y)
