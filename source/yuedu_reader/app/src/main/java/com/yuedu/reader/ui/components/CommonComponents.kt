package com.yuedu.reader.ui.components

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yuedu.reader.ui.theme.bg
import com.yuedu.reader.ui.theme.on
import com.yuedu.reader.ui.theme.onPri
import com.yuedu.reader.ui.theme.pri
import com.yuedu.reader.ui.theme.variant
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private data class CoverColor(
    val lightBase: Color,
    val lightRegion: Color,
    val lightText: Color,
    val darkBase: Color,
    val darkRegion: Color,
    val darkText: Color
)

/**
 * Pastel self-drawn cover palettes matching the reference design (light & dark adapted).
 */
private val coverPalettes = listOf(
    // Soft Lavender (夜航笔记)
    CoverColor(
        lightBase = Color(0xFFEEE0FF), lightRegion = Color(0xFFD0B1FA), lightText = Color(0xFF33145C),
        darkBase = Color(0xFF2B2238), darkRegion = Color(0xFF5D4680), darkText = Color(0xFFEDE0FF)
    ),
    // Soft Peach (小城气象)
    CoverColor(
        lightBase = Color(0xFFFFDFD6), lightRegion = Color(0xFFFFB099), lightText = Color(0xFF5E1D0C),
        darkBase = Color(0xFF332320), darkRegion = Color(0xFF8C5342), darkText = Color(0xFFFFE1D8)
    ),
    // Soft Cyan / Mint (林间算术)
    CoverColor(
        lightBase = Color(0xFFC8EFF2), lightRegion = Color(0xFF89CFD6), lightText = Color(0xFF003B40),
        darkBase = Color(0xFF1D2C2E), darkRegion = Color(0xFF3E7075), darkText = Color(0xFFCFF2F5)
    ),
    // Soft Sage Green
    CoverColor(
        lightBase = Color(0xFFCFE9D9), lightRegion = Color(0xFF8FCBAA), lightText = Color(0xFF0A3622),
        darkBase = Color(0xFF202923), darkRegion = Color(0xFF4F7A61), darkText = Color(0xFFE0F2E6)
    ),
    // Soft Sky Blue
    CoverColor(
        lightBase = Color(0xFFD3E3FD), lightRegion = Color(0xFF9BBDF9), lightText = Color(0xFF062E6F),
        darkBase = Color(0xFF202630), darkRegion = Color(0xFF4D6F9B), darkText = Color(0xFFE1ECFA)
    ),
    // Soft Butter Yellow
    CoverColor(
        lightBase = Color(0xFFFCEBB0), lightRegion = Color(0xFFF2CB57), lightText = Color(0xFF3D2E00),
        darkBase = Color(0xFF2C2A20), darkRegion = Color(0xFF84723D), darkText = Color(0xFFF4EBC9)
    )
)

/**
 * Pure SVG geometric paths for self-drawn book covers.
 * Includes circle, rounded rotated square, tilted capsule, dome arch, scallop, and ring.
 */
private val coverShapes by lazy {
    listOf(
        // Full soft circle
        "M50 0A50 50 0 1 1 50 100A50 50 0 1 1 50 0Z",
        // Rotated rounded diamond / squircle
        "M50 4Q58 4 65 11L89 35Q100 46 89 57L65 89Q50 102 35 89L11 57Q0 46 11 35L35 11Q42 4 50 4Z",
        // Tilted capsule / pill
        "M12 57a32 32 0 0 1 0-45a32 32 0 0 1 45 0l31 31a32 32 0 0 1 0 45a32 32 0 0 1-45 0Z",
        // Soft arch / dome
        "M0 100V50a50 50 0 0 1 100 0v50Z",
        // Four-petal rounded clover
        "M90 50A17 17 0 0 1 78.3 78.3A17 17 0 0 1 50 90A17 17 0 0 1 21.7 78.3A17 17 0 0 1 10 50A17 17 0 0 1 21.7 21.7A17 17 0 0 1 50 10A17 17 0 0 1 78.3 21.7A17 17 0 0 1 90 50Z",
        // Soft rounded triangle / wave peak
        "M50 8Q60 8 68 20L92 66Q100 84 82 88L18 88Q0 84 8 66L32 20Q40 8 50 8Z"
    ).map { PathParser().parsePathString(it).toPath() }
}

private fun coverPaletteFor(bookId: String): CoverColor {
    val hash = bookId.hashCode()
    return coverPalettes[hash.mod(coverPalettes.size)]
}

private fun coverShapeIndexFor(bookId: String): Int {
    val hash = bookId.hashCode()
    return Math.floorDiv(hash, coverPalettes.size).mod(coverShapes.size)
}

@Composable
fun rememberCoverBitmap(coverPath: String?, targetPx: Int = 512): Bitmap? {
    var bmp by remember(coverPath) { mutableStateOf<Bitmap?>(null) }
    LaunchedEffect(coverPath) {
        bmp = coverPath?.let { path ->
            withContext(Dispatchers.IO) {
                runCatching {
                    val file = File(path)
                    if (!file.exists()) return@runCatching null
                    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                    BitmapFactory.decodeFile(path, bounds)
                    if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return@runCatching null
                    var sample = 1
                    while (bounds.outWidth / (sample * 2) >= targetPx && bounds.outHeight / (sample * 2) >= targetPx) {
                        sample *= 2
                    }
                    BitmapFactory.decodeFile(path, BitmapFactory.Options().apply { inSampleSize = sample })
                }.getOrNull()
            }
        }
    }
    return bmp
}

/**
 * Book cover container:
 * - Library grid uses [useRealCover] = false so every card displays the unified self-drawn SVG cover.
 * - Detail screen uses [useRealCover] = true to display the real EPUB cover (falling back to SVG if absent).
 */
@Composable
fun BookCoverBox(
    bookId: String,
    title: String,
    modifier: Modifier = Modifier,
    coverPath: String? = null,
    useRealCover: Boolean = false,
    fontSize: TextUnit = 16.sp,
    contentPadding: Dp = 14.dp,
    cornerRadius: Dp = 16.dp,
    alpha: Float = 1f
) {
    val shape = RoundedCornerShape(cornerRadius)
    val bmp = if (useRealCover) rememberCoverBitmap(coverPath) else null
    if (bmp != null) {
        Image(
            bitmap = bmp.asImageBitmap(),
            contentDescription = title,
            contentScale = ContentScale.Crop,
            alpha = alpha,
            modifier = modifier.clip(shape)
        )
    } else {
        val palette = coverPaletteFor(bookId)
        val isDark = MaterialTheme.colorScheme.bg.luminance() < 0.5f
        Surface(
            modifier = modifier,
            shape = shape,
            color = (if (isDark) palette.darkBase else palette.lightBase).copy(alpha = alpha)
        ) {
            Box {
                BookCoverArtwork(bookId = bookId, modifier = Modifier.matchParentSize(), alpha = alpha)
                Text(
                    text = title,
                    modifier = Modifier.padding(contentPadding),
                    color = (if (isDark) palette.darkText else palette.lightText).copy(alpha = alpha),
                    fontSize = fontSize,
                    lineHeight = fontSize * 1.35f,
                    fontWeight = FontWeight.Bold,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

/**
 * Pure SVG geometric cover artwork adapted for light & dark themes.
 * Never decodes or renders real cover bitmaps so the detail header background
 * is always an enlarged version of the book's self-drawn SVG cover.
 */
@Composable
fun BookCoverArtwork(
    bookId: String,
    modifier: Modifier = Modifier,
    enlarged: Boolean = false,
    alpha: Float = 1f
) {
    val palette = coverPaletteFor(bookId)
    val shape = coverShapes[coverShapeIndexFor(bookId)]
    val isDark = MaterialTheme.colorScheme.bg.luminance() < 0.5f
    val baseColor = (if (isDark) palette.darkBase else palette.lightBase).copy(alpha = alpha)
    val regionColor = (if (isDark) palette.darkRegion else palette.lightRegion).copy(alpha = alpha)
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        if (w <= 0f || h <= 0f) return@Canvas
        drawRect(baseColor, size = Size(w, h))
        val side = if (enlarged) {
            maxOf(w, h) * 0.92f
        } else {
            minOf(w * 0.96f, h * 0.78f)
        }
        val tx = if (enlarged) w - side * 0.66f else w - side * 0.74f
        val ty = if (enlarged) h - side * 0.64f else h - side * 0.74f
        withTransform({
            translate(tx, ty)
            scale(side / 100f, side / 100f, pivot = Offset.Zero)
        }) {
            drawPath(shape, regionColor)
        }
    }
}

@Composable
fun EmptyOrErrorState(
    icon: ImageVector,
    title: String,
    message: String,
    buttonLabel: String,
    onAction: () -> Unit,
    modifier: Modifier = Modifier
) {
    val c = MaterialTheme.colorScheme
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 40.dp, vertical = 72.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(icon, contentDescription = null, tint = c.pri, modifier = Modifier.size(48.dp))
        Text(title, style = MaterialTheme.typography.titleLarge, color = c.on, textAlign = TextAlign.Center, modifier = Modifier.padding(top = 8.dp))
        Text(message, style = MaterialTheme.typography.bodyMedium, color = c.variant, textAlign = TextAlign.Center, modifier = Modifier.padding(bottom = 16.dp))
        Button(
            onClick = onAction,
            shape = MaterialTheme.shapes.extraLarge,
            colors = ButtonDefaults.buttonColors(containerColor = c.pri, contentColor = c.onPri),
            modifier = Modifier.height(56.dp)
        ) {
            Text(buttonLabel, style = MaterialTheme.typography.labelLarge)
        }
    }
}
