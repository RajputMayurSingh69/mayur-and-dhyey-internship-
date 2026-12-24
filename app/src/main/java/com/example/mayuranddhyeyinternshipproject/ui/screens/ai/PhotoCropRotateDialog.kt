package com.example.mayuranddhyeyinternshipproject.ui.screens.ai

import android.graphics.Bitmap
import android.graphics.Matrix
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.RotateLeft
import androidx.compose.material.icons.automirrored.filled.RotateRight
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Crop
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import com.example.mayuranddhyeyinternshipproject.ui.motion.AnimatedMedMateDialog
import com.example.mayuranddhyeyinternshipproject.data.repository.tr
import com.example.mayuranddhyeyinternshipproject.ui.components.EmeraldPillButton
import com.example.mayuranddhyeyinternshipproject.ui.theme.MedMateColors
import com.example.mayuranddhyeyinternshipproject.ui.theme.PlusJakartaSansFamily
import kotlin.math.abs
import kotlin.math.roundToInt

private enum class DragMode {
    NONE, TOP_LEFT, TOP_RIGHT, BOTTOM_LEFT, BOTTOM_RIGHT, MOVE
}

/**
 * Built-in Emerald Bioluminescent Photo Crop & Rotate editor so users can adjust
 * gallery or camera medicine/prescription photos directly inside MedMate before scanning.
 */
@Composable
fun PhotoCropRotateDialog(
    sourceBitmap: Bitmap,
    onDismiss: () -> Unit,
    onApply: (Bitmap) -> Unit
) {
    val palette = MedMateColors.current
    var rotationDegrees by remember { mutableIntStateOf(0) }
    var cropLeft by remember { mutableFloatStateOf(0.05f) }
    var cropTop by remember { mutableFloatStateOf(0.05f) }
    var cropRight by remember { mutableFloatStateOf(0.95f) }
    var cropBottom by remember { mutableFloatStateOf(0.95f) }

    val rotatedBitmap = remember(sourceBitmap, rotationDegrees) {
        rotateBitmap(sourceBitmap, rotationDegrees)
    }

    fun resetCrop() {
        cropLeft = 0f
        cropTop = 0f
        cropRight = 1f
        cropBottom = 1f
    }

    AnimatedMedMateDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Crop,
                    contentDescription = null,
                    tint = palette.accent,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = tr("Edit Scan Photo", "स्कैन फोटो संपादित करें"),
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = PlusJakartaSansFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = palette.textPrimary
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = tr(
                    "Drag corners to crop around the medicine name, or rotate sideways photos.",
                    "दवाई के नाम के पास क्रॉप करने के लिए कोने खींचें, या तिरछी फोटो घुमाएं।"
                ),
                style = MaterialTheme.typography.labelMedium,
                color = palette.textSecondary
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Interactive Crop Canvas (clamped height so Cancel/Apply stay reachable on compact phones)
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(270.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(if (palette.isDark) Color(0xFF0A1411) else Color(0xFF102A24)),
                contentAlignment = Alignment.Center
            ) {
                    val density = LocalDensity.current
                    val containerW = with(density) { maxWidth.toPx() }.coerceAtLeast(1f)
                    val containerH = with(density) { maxHeight.toPx() }.coerceAtLeast(1f)

                    val bmpW = rotatedBitmap.width.toFloat().coerceAtLeast(1f)
                    val bmpH = rotatedBitmap.height.toFloat().coerceAtLeast(1f)
                    val scale = minOf(containerW / bmpW, containerH / bmpH)
                    val drawW = bmpW * scale
                    val drawH = bmpH * scale
                    val offsetX = (containerW - drawW) / 2f
                    val offsetY = (containerH - drawH) / 2f

                    val handleHitRadius = with(density) { 28.dp.toPx() }
                    val minSizeFrac = 0.16f

                    Image(
                        bitmap = rotatedBitmap.asImageBitmap(),
                        contentDescription = tr("Photo preview for editing", "संपादन के लिए फोटो"),
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.fillMaxSize()
                    )

                    Canvas(
                        modifier = Modifier
                            .fillMaxSize()
                            .pointerInput(rotatedBitmap) {
                                var mode = DragMode.NONE
                                detectDragGestures(
                                    onDragStart = { start ->
                                        val leftPx = offsetX + cropLeft * drawW
                                        val topPx = offsetY + cropTop * drawH
                                        val rightPx = offsetX + cropRight * drawW
                                        val bottomPx = offsetY + cropBottom * drawH

                                        mode = when {
                                            (start - Offset(leftPx, topPx)).getDistance() <= handleHitRadius -> DragMode.TOP_LEFT
                                            (start - Offset(rightPx, topPx)).getDistance() <= handleHitRadius -> DragMode.TOP_RIGHT
                                            (start - Offset(leftPx, bottomPx)).getDistance() <= handleHitRadius -> DragMode.BOTTOM_LEFT
                                            (start - Offset(rightPx, bottomPx)).getDistance() <= handleHitRadius -> DragMode.BOTTOM_RIGHT
                                            start.x in leftPx..rightPx && start.y in topPx..bottomPx -> DragMode.MOVE
                                            else -> DragMode.NONE
                                        }
                                    },
                                    onDragEnd = { mode = DragMode.NONE },
                                    onDragCancel = { mode = DragMode.NONE },
                                    onDrag = { change, dragAmount ->
                                        change.consume()
                                        val dx = dragAmount.x / drawW
                                        val dy = dragAmount.y / drawH
                                        when (mode) {
                                            DragMode.TOP_LEFT -> {
                                                cropLeft = (cropLeft + dx).coerceIn(0f, cropRight - minSizeFrac)
                                                cropTop = (cropTop + dy).coerceIn(0f, cropBottom - minSizeFrac)
                                            }
                                            DragMode.TOP_RIGHT -> {
                                                cropRight = (cropRight + dx).coerceIn(cropLeft + minSizeFrac, 1f)
                                                cropTop = (cropTop + dy).coerceIn(0f, cropBottom - minSizeFrac)
                                            }
                                            DragMode.BOTTOM_LEFT -> {
                                                cropLeft = (cropLeft + dx).coerceIn(0f, cropRight - minSizeFrac)
                                                cropBottom = (cropBottom + dy).coerceIn(cropTop + minSizeFrac, 1f)
                                            }
                                            DragMode.BOTTOM_RIGHT -> {
                                                cropRight = (cropRight + dx).coerceIn(cropLeft + minSizeFrac, 1f)
                                                cropBottom = (cropBottom + dy).coerceIn(cropTop + minSizeFrac, 1f)
                                            }
                                            DragMode.MOVE -> {
                                                val w = cropRight - cropLeft
                                                val h = cropBottom - cropTop
                                                val newLeft = (cropLeft + dx).coerceIn(0f, 1f - w)
                                                val newTop = (cropTop + dy).coerceIn(0f, 1f - h)
                                                cropLeft = newLeft
                                                cropRight = newLeft + w
                                                cropTop = newTop
                                                cropBottom = newTop + h
                                            }
                                            DragMode.NONE -> Unit
                                        }
                                    }
                                )
                            }
                    ) {
                        val leftPx = offsetX + cropLeft * drawW
                        val topPx = offsetY + cropTop * drawH
                        val rightPx = offsetX + cropRight * drawW
                        val bottomPx = offsetY + cropBottom * drawH
                        val cropW = (rightPx - leftPx).coerceAtLeast(1f)
                        val cropH = (bottomPx - topPx).coerceAtLeast(1f)

                        val scrimColor = Color.Black.copy(alpha = 0.56f)
                        // Top, Bottom, Left, Right scrim outside crop box
                        drawRect(scrimColor, Offset(offsetX, offsetY), Size(drawW, (topPx - offsetY).coerceAtLeast(0f)))
                        drawRect(scrimColor, Offset(offsetX, bottomPx), Size(drawW, (offsetY + drawH - bottomPx).coerceAtLeast(0f)))
                        drawRect(scrimColor, Offset(offsetX, topPx), Size((leftPx - offsetX).coerceAtLeast(0f), cropH))
                        drawRect(scrimColor, Offset(rightPx, topPx), Size((offsetX + drawW - rightPx).coerceAtLeast(0f), cropH))

                        // Subtle grid inside crop box
                        val gridColor = Color.White.copy(alpha = 0.25f)
                        for (i in 1..2) {
                            val gx = leftPx + cropW * (i / 3f)
                            val gy = topPx + cropH * (i / 3f)
                            drawLine(gridColor, Offset(gx, topPx), Offset(gx, bottomPx), strokeWidth = 1.dp.toPx())
                            drawLine(gridColor, Offset(leftPx, gy), Offset(rightPx, gy), strokeWidth = 1.dp.toPx())
                        }

                        // Emerald crop border
                        drawRect(
                            color = palette.accent,
                            topLeft = Offset(leftPx, topPx),
                            size = Size(cropW, cropH),
                            style = Stroke(width = 2.dp.toPx())
                        )

                        // Corner handles
                        val handleRadius = 7.dp.toPx()
                        listOf(
                            Offset(leftPx, topPx),
                            Offset(rightPx, topPx),
                            Offset(leftPx, bottomPx),
                            Offset(rightPx, bottomPx)
                        ).forEach { corner ->
                            drawCircle(color = palette.accent, radius = handleRadius, center = corner)
                            drawCircle(color = Color.White, radius = handleRadius * 0.45f, center = corner)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Rotation + Quick Aspect Presets
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = {
                            rotationDegrees = (rotationDegrees - 90 + 360) % 360
                            resetCrop()
                        },
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, palette.cardBorder),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.RotateLeft,
                            contentDescription = null,
                            tint = palette.accent,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(tr("Left", "बाएं"), color = palette.textPrimary, fontSize = 12.sp)
                    }

                    OutlinedButton(
                        onClick = {
                            rotationDegrees = (rotationDegrees + 90) % 360
                            resetCrop()
                        },
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, palette.cardBorder),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.RotateRight,
                            contentDescription = null,
                            tint = palette.accent,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(tr("Right", "दाएं"), color = palette.textPrimary, fontSize = 12.sp)
                    }

                    val fullSelected = abs(cropLeft) < 0.01f && abs(cropTop) < 0.01f && abs(cropRight - 1f) < 0.01f && abs(cropBottom - 1f) < 0.01f
                    FilterChip(
                        selected = fullSelected,
                        onClick = { resetCrop() },
                        label = { Text(tr("Full", "पूरा"), fontSize = 12.sp) },
                        border = BorderStroke(1.dp, if (fullSelected) palette.accent else palette.cardBorder),
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = palette.inputBackground,
                            labelColor = palette.textPrimary,
                            selectedContainerColor = palette.accentSoft,
                            selectedLabelColor = palette.accent
                        ),
                        modifier = Modifier.height(40.dp)
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, palette.cardBorder),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(tr("Cancel", "रद्द करें"), color = palette.textPrimary)
                    }
                    EmeraldPillButton(
                        text = tr("Apply Edit", "बदलाव लागू करें"),
                        leadingIcon = Icons.Default.Check,
                        onClick = {
                            val edited = cropBitmap(
                                source = rotatedBitmap,
                                leftFrac = cropLeft,
                                topFrac = cropTop,
                                rightFrac = cropRight,
                                bottomFrac = cropBottom
                            )
                            onApply(edited)
                        },
                        modifier = Modifier.weight(1.3f)
                    )
                }
        }
    }
}

private fun rotateBitmap(bitmap: Bitmap, degrees: Int): Bitmap {
    if (degrees % 360 == 0) return bitmap
    val matrix = Matrix().apply { postRotate(degrees.toFloat()) }
    return Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
}

private fun cropBitmap(
    source: Bitmap,
    leftFrac: Float,
    topFrac: Float,
    rightFrac: Float,
    bottomFrac: Float
): Bitmap {
    if (source.width <= 0 || source.height <= 0) return source
    val x = (leftFrac * source.width).roundToInt().coerceIn(0, source.width - 1)
    val y = (topFrac * source.height).roundToInt().coerceIn(0, source.height - 1)
    val maxW = (source.width - x).coerceAtLeast(1)
    val maxH = (source.height - y).coerceAtLeast(1)
    val w = ((rightFrac - leftFrac) * source.width).roundToInt().coerceIn(1, maxW)
    val h = ((bottomFrac - topFrac) * source.height).roundToInt().coerceIn(1, maxH)
    return Bitmap.createBitmap(source, x, y, w, h)
}
