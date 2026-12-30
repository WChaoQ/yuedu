package com.yuedu.reader.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.Canvas
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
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
import com.yuedu.reader.ui.theme.out
import com.yuedu.reader.ui.theme.pri
import com.yuedu.reader.ui.theme.variant

private data class CoverColor(
    val lightBase: Color,
    val lightRegion: Color,
    val lightText: Color,
    val darkBase: Color,
    val darkRegion: Color,
    val darkText: Color
)

private val coverPalettes = listOf(
    CoverColor(Color(0xFFCFE9D9), Color(0xFF8FCBAA), Color(0xFF0A3622), Color(0xFF202923), Color(0xFF527A63), Color(0xFFE0F2E6)),
    CoverColor(Color(0xFFD3E3FD), Color(0xFF9BBDF9), Color(0xFF062E6F), Color(0xFF202630), Color(0xFF5475A0), Color(0xFFE1ECFA)),
    CoverColor(Color(0xFFFCEBB0), Color(0xFFF2CB57), Color(0xFF3D2E00), Color(0xFF2C2A20), Color(0xFF8A7942), Color(0xFFF4EBC9)),
    CoverColor(Color(0xFFFFDBD1), Color(0xFFFFAD97), Color(0xFF5C1A0A), Color(0xFF2C2522), Color(0xFF966346), Color(0xFFF6E6DB)),
    CoverColor(Color(0xFFECDCFF), Color(0xFFCCAEF5), Color(0xFF2F1058), Color(0xFF282431), Color(0xFF756590), Color(0xFFECE5F8)),
    CoverColor(Color(0xFFC6ECEF), Color(0xFF85CFD6), Color(0xFF00363B), Color(0xFF202A2C), Color(0xFF4F777C), Color(0xFFE0F0F1))
)

private val coverShapes by lazy {
    listOf(
        "M90 50A17 17 0 0 1 78.3 78.3A17 17 0 0 1 50 90A17 17 0 0 1 21.7 78.3A17 17 0 0 1 10 50A17 17 0 0 1 21.7 21.7A17 17 0 0 1 50 10A17 17 0 0 1 78.3 21.7A17 17 0 0 1 90 50Z",
        "M50 20A30 30 0 1 1 80 50A30 30 0 1 1 50 80A30 30 0 1 1 20 50A30 30 0 1 1 50 20Z",
        "M0 100V50a50 50 0 0 1 100 0v50Z",
        "M50 2Q56 2 62 8L92 38Q104 50 92 62L62 92Q50 104 38 92L8 62Q-4 50 8 38L38 8Q44 2 50 2Z",
        "M50 0a50 50 0 1 1 0 100a50 50 0 1 1 0-100Z",
        "M12 57a32 32 0 0 1 0-45a32 32 0 0 1 45 0l31 31a32 32 0 0 1 0 45a32 32 0 0 1-45 0Z"
    ).map { PathParser().parsePathString(it).toPath() }
}

@Composable
fun BookCoverBox(
    bookId: String,
    title: String,
    modifier: Modifier = Modifier,
    fontSize: TextUnit = 16.sp,
    contentPadding: Dp = 12.dp,
    alpha: Float = 1f
) {
    val palette = coverPalettes[bookId.hashCode().mod(coverPalettes.size)]
    val isDark = MaterialTheme.colorScheme.bg.luminance() < 0.5f
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.small,
        color = (if (isDark) palette.darkBase else palette.lightBase).copy(alpha = alpha)
    ) {
        Box {
            BookCoverArtwork(bookId, Modifier.matchParentSize(), alpha)
            Text(
                text = title,
                modifier = Modifier.padding(contentPadding),
                color = (if (isDark) palette.darkText else palette.lightText).copy(alpha = alpha),
                fontSize = fontSize,
                lineHeight = fontSize * 1.4f,
                fontWeight = FontWeight.Bold,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun BookCoverArtwork(bookId: String, modifier: Modifier = Modifier, alpha: Float = 1f) {
    val hash = bookId.hashCode()
    val palette = coverPalettes[hash.mod(coverPalettes.size)]
    val shape = coverShapes[Math.floorDiv(hash, coverPalettes.size).mod(coverShapes.size)]
    val isDark = MaterialTheme.colorScheme.bg.luminance() < 0.5f
    val baseColor = (if (isDark) palette.darkBase else palette.lightBase).copy(alpha = alpha)
    val regionColor = (if (isDark) palette.darkRegion else palette.lightRegion).copy(alpha = alpha)
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        drawRect(baseColor, size = Size(w, h))
        val side = 112.dp.toPx()
        val bleed = 22.dp.toPx()
        withTransform({
            translate(w - side + bleed, h - side + bleed)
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
