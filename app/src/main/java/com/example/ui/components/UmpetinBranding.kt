package com.example.ui.components

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.Drawable
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.ui.theme.CrimsonBright
import com.example.ui.theme.CrimsonDeep
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.ObsidianSurfaceHigh
import com.example.ui.theme.TextTertiary

@Composable
fun UmpetinLogoBadge(
    size: Dp = 72.dp,
    modifier: Modifier = Modifier,
) {
    val cornerRadius = size * 0.28f
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_umpetin_icon)
    } else {
        null
    }

    Box(
        modifier = modifier
            .size(size)
            .shadow(
                elevation = 16.dp,
                shape = RoundedCornerShape(cornerRadius),
                ambientColor = CrimsonPrimary,
                spotColor = CrimsonPrimary,
            )
            .clip(RoundedCornerShape(cornerRadius))
            .background(
                Brush.linearGradient(
                    colors = listOf(CrimsonBright, CrimsonPrimary, CrimsonDeep),
                ),
            )
            .border(
                width = 1.dp,
                color = Color.White.copy(alpha = 0.22f),
                shape = RoundedCornerShape(cornerRadius),
            ),
        contentAlignment = Alignment.Center,
    ) {
        AsyncImage(
            model = R.drawable.img_umpetin_icon,
            contentDescription = stringResource(R.string.app_name),
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )
    }
}

@Composable
fun AppIconImage(
    drawable: Drawable?,
    contentDescription: String,
    size: Dp = 48.dp,
    modifier: Modifier = Modifier,
) {
    val bitmap = remember(drawable) {
        drawable?.toSafeBitmap(targetSizePx = 128)
    }
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(size * 0.26f))
            .background(ObsidianSurfaceHigh),
        contentAlignment = Alignment.Center,
    ) {
        if (bitmap != null) {
            Image(
                bitmap = bitmap.asImageBitmap(),
                contentDescription = contentDescription,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        } else {
            Icon(
                imageVector = Icons.Rounded.Apps,
                contentDescription = contentDescription,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(size * 0.55f),
            )
        }
    }
}

private fun Drawable.toSafeBitmap(targetSizePx: Int): Bitmap? {
    return runCatching {
        val width = if (intrinsicWidth > 0) intrinsicWidth.coerceAtMost(targetSizePx) else targetSizePx
        val height = if (intrinsicHeight > 0) intrinsicHeight.coerceAtMost(targetSizePx) else targetSizePx
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        setBounds(0, 0, canvas.width, canvas.height)
        draw(canvas)
        bitmap
    }.getOrNull()
}

@Composable
fun CopyrightFooter(
    modifier: Modifier = Modifier,
    color: Color = TextTertiary,
) {
    Text(
        text = stringResource(R.string.copyright_notice),
        style = MaterialTheme.typography.labelSmall,
        color = color,
        textAlign = TextAlign.Center,
        modifier = modifier.padding(vertical = 8.dp),
    )
}
