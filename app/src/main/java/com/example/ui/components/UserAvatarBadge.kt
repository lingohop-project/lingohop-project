package com.example.ui.components

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ProfileAvatarPreset
import java.io.File
import java.io.FileOutputStream
import kotlin.math.max

@Composable
fun UserAvatarBadge(
    avatarPresetId: String,
    customPhotoPath: String = "",
    size: Dp = 56.dp,
    modifier: Modifier = Modifier
) {
    val preset = ProfileAvatarPreset.fromId(avatarPresetId)
    val customBitmap = remember(customPhotoPath) {
        if (customPhotoPath.isNotBlank()) {
            val file = File(customPhotoPath)
            if (file.exists()) {
                decodeSampledBitmapFromFile(file.absolutePath, maxDim = 256)?.asImageBitmap()
            } else {
                null
            }
        } else {
            null
        }
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(
                brush = Brush.linearGradient(
                    listOf(Color(preset.bgHex), Color(preset.ringHex))
                )
            )
            .border(
                width = 2.dp,
                color = Color.White.copy(alpha = 0.85f),
                shape = CircleShape
            )
    ) {
        if (customBitmap != null) {
            Image(
                bitmap = customBitmap,
                contentDescription = preset.labelTr,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Text(
                text = preset.emoji,
                fontSize = (size.value * 0.48f).sp
            )
        }
    }
}

private fun calculateInSampleSize(width: Int, height: Int, maxDim: Int): Int {
    var sampleSize = 1
    if (width > maxDim || height > maxDim) {
        val halfW = width / 2
        val halfH = height / 2
        while ((halfW / sampleSize) >= maxDim && (halfH / sampleSize) >= maxDim) {
            sampleSize *= 2
        }
    }
    return sampleSize.coerceAtLeast(1)
}

private fun decodeSampledBitmapFromFile(path: String, maxDim: Int): Bitmap? {
    return runCatching {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(path, bounds)
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null
        val opts = BitmapFactory.Options().apply {
            inSampleSize = calculateInSampleSize(bounds.outWidth, bounds.outHeight, maxDim)
        }
        BitmapFactory.decodeFile(path, opts)
    }.getOrNull()
}

fun copyPickedAvatarToInternalStorage(context: Context, uri: Uri): String? {
    return runCatching {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.contentResolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, bounds)
        } ?: return null
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null

        val maxDim = 512
        val decodeOpts = BitmapFactory.Options().apply {
            inSampleSize = calculateInSampleSize(bounds.outWidth, bounds.outHeight, maxDim)
        }
        val rawBitmap = context.contentResolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, decodeOpts)
        } ?: return null

        val largestSide = max(rawBitmap.width, rawBitmap.height).coerceAtLeast(1)
        val scaled = if (largestSide > maxDim) {
            val ratio = maxDim.toFloat() / largestSide.toFloat()
            Bitmap.createScaledBitmap(
                rawBitmap,
                (rawBitmap.width * ratio).toInt().coerceAtLeast(1),
                (rawBitmap.height * ratio).toInt().coerceAtLeast(1),
                true
            )
        } else {
            rawBitmap
        }

        val outFile = File(context.filesDir, "avatar_custom_${System.currentTimeMillis()}.jpg")
        // Clean up older local avatars to avoid orphan disk files
        context.filesDir.listFiles { f -> f.name.startsWith("avatar_custom_") && f.name != outFile.name }
            ?.forEach { it.delete() }

        FileOutputStream(outFile).use { fos ->
            scaled.compress(Bitmap.CompressFormat.JPEG, 88, fos)
        }
        if (scaled != rawBitmap) scaled.recycle()
        rawBitmap.recycle()
        outFile.absolutePath
    }.getOrNull()
}

fun openExternalUrlSafely(context: Context, rawUrl: String) {
    val cleaned = rawUrl.trim()
    if (cleaned.isBlank()) return
    val uri = runCatching { Uri.parse(cleaned) }.getOrNull() ?: return
    val scheme = uri.scheme?.lowercase()
    if (scheme != "https" && scheme != "http") return
    runCatching {
        val intent = Intent(Intent.ACTION_VIEW, uri).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }.onFailure {
        Toast.makeText(context, "Bağlantı açılamadı.", Toast.LENGTH_SHORT).show()
    }
}
