package com.abhinay.ISLEnglishGujaratiApp.ui

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.SurfaceTexture
import android.media.MediaMetadataRetriever
import android.media.MediaPlayer
import android.media.PlaybackParams
import android.util.LruCache
import android.view.Surface
import android.view.TextureView
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.LifecycleStartEffect
import com.abhinay.ISLEnglishGujaratiApp.data.Category
import com.abhinay.ISLEnglishGujaratiApp.data.Sign
import com.abhinay.ISLEnglishGujaratiApp.data.SignMedia
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** The sign's picture or looping silent video. Tap the video to pause or resume. */
@Composable
fun SignClip(sign: Sign, useVideo: Boolean, modifier: Modifier = Modifier, speed: Float = 1f) {
    val clip = SignMedia.of(sign.id)
    val description = "Sign for ${sign.english}"
    Box(modifier, contentAlignment = Alignment.Center) {
        when {
            clip == null -> StateMessage("No clip in this version", "This version of the app has no clip for this one.", icon = AppIcons.info)
            clip.video != null && (useVideo || clip.image == null) -> LoopingVideo(clip.video, "$description, video. Tap to pause or play.", speed)
            clip.image != null -> Picture(clip.image, description)
        }
    }
}

@Composable
private fun Picture(res: Int, description: String) {
    val context = LocalContext.current
    val bitmap by produceState<Bitmap?>(null, res) { value = withContext(Dispatchers.IO) { picture(context, res, 1080) } }
    val shown by animateFloatAsState(if (bitmap == null) 0f else 1f, tween(150), label = "photo")
    bitmap?.let {
        Image(
            it.asImageBitmap(), description,
            Modifier.aspectRatio(it.width.toFloat() / it.height).clip(MaterialTheme.shapes.large).graphicsLayer { alpha = shown },
            contentScale = ContentScale.Fit,
        )
    }
}

/** Plays in a TextureView, which is drawn with the rest of the screen and so follows the rounded corners. */
@Composable
private fun LoopingVideo(res: Int, description: String, speed: Float) = key(res) {
    var wanted by remember { mutableStateOf(true) }
    var visible by remember { mutableStateOf(false) }
    var ratio by remember { mutableFloatStateOf(16f / 9f) }
    var player by remember { mutableStateOf<MediaPlayer?>(null) } // set once it is ready to play
    var drawn by remember { mutableStateOf(false) } // the first frame is on screen
    val cover by animateFloatAsState(if (drawn) 0f else 1f, tween(150), label = "cover")
    LifecycleStartEffect(Unit) { visible = true; onStopOrDispose { visible = false } }
    LaunchedEffect(player, wanted, visible, speed) {
        val p = player ?: return@LaunchedEffect
        runCatching {
            if (wanted && visible) { p.start(); p.playbackParams = PlaybackParams().setSpeed(speed) } else if (p.isPlaying) p.pause()
        }
    }
    Box(
        Modifier.aspectRatio(ratio).clip(MaterialTheme.shapes.large)
            .clickable { wanted = !wanted }.semantics { contentDescription = description },
    ) {
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { context ->
                TextureView(context).apply {
                    surfaceTextureListener = object : TextureView.SurfaceTextureListener {
                        private var media: MediaPlayer? = null

                        override fun onSurfaceTextureAvailable(texture: SurfaceTexture, w: Int, h: Int) {
                            media = MediaPlayer().apply {
                                context.resources.openRawResourceFd(res).use { setDataSource(it.fileDescriptor, it.startOffset, it.length) }
                                setSurface(Surface(texture))
                                isLooping = true
                                setVolume(0f, 0f)
                                setOnVideoSizeChangedListener { _, vw, vh -> if (vw > 0 && vh > 0) ratio = vw.toFloat() / vh }
                                setOnPreparedListener { player = it }
                                prepareAsync()
                            }
                        }

                        override fun onSurfaceTextureDestroyed(texture: SurfaceTexture): Boolean {
                            player = null
                            drawn = false
                            media?.release()
                            media = null
                            return true
                        }

                        override fun onSurfaceTextureSizeChanged(texture: SurfaceTexture, w: Int, h: Int) = Unit
                        override fun onSurfaceTextureUpdated(texture: SurfaceTexture) { drawn = true }
                    }
                }
            },
        )
        if (cover > 0f) Box(Modifier.fillMaxSize().graphicsLayer { alpha = cover }.background(MaterialTheme.colorScheme.surfaceVariant))
        if (!wanted) Row(
            Modifier.align(Alignment.BottomCenter).padding(8.dp).clip(CircleShape)
                .background(MaterialTheme.colorScheme.surface).padding(horizontal = 16.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Glyph(AppIcons.play, null, tint = MaterialTheme.colorScheme.primary)
            Text("Paused. Tap to play.", color = MaterialTheme.colorScheme.onSurface)
        }
    }
}

/** A small still of the sign for lists. The name is always beside it, so screen readers skip the picture. */
@Composable
fun SignStill(sign: Sign, modifier: Modifier = Modifier) {
    val clip = SignMedia.of(sign.id) ?: return
    val context = LocalContext.current
    // Keyed, so a row that is reused for another sign never keeps the old picture.
    val bitmap by key(sign.id) {
        produceState(stills.get(sign.id), sign.id) {
            if (value == null) value = withContext(Dispatchers.IO) {
                runCatching { clip.image?.let { picture(context, it, STILL) } ?: clip.video?.let { videoStill(context, it) } }.getOrNull()
            }?.also { stills.put(sign.id, it) }
        }
    }
    val shown by animateFloatAsState(if (bitmap == null) 0f else 1f, tween(150), label = "still")
    Box(
        modifier.size(width = 64.dp, height = 52.dp).clip(MaterialTheme.shapes.small).background(MaterialTheme.colorScheme.surfaceVariant),
        contentAlignment = Alignment.Center,
    ) {
        if (bitmap == null) Glyph(AppIcons.of(Category.GREETINGS), null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
        bitmap?.let {
            val fit = if (clip.image != null) ContentScale.Fit else ContentScale.Crop
            Image(it.asImageBitmap(), null, Modifier.fillMaxSize().graphicsLayer { alpha = shown }, contentScale = fit)
        }
    }
}

private const val STILL = 192
private val stills = LruCache<String, Bitmap>(80)

/** Reads a bundled picture at no more than about twice [side] pixels, so a large photo never fills the memory. */
private fun picture(context: Context, res: Int, side: Int): Bitmap? {
    val options = BitmapFactory.Options().apply { inJustDecodeBounds = true; inScaled = false }
    BitmapFactory.decodeResource(context.resources, res, options)
    options.inJustDecodeBounds = false
    options.inSampleSize = Integer.highestOneBit((maxOf(options.outWidth, options.outHeight) / side).coerceAtLeast(1))
    return BitmapFactory.decodeResource(context.resources, res, options)
}

/** The middle of the clip, where the sign is usually being made. */
private fun videoStill(context: Context, res: Int): Bitmap? {
    val reader = MediaMetadataRetriever()
    try {
        context.resources.openRawResourceFd(res).use { reader.setDataSource(it.fileDescriptor, it.startOffset, it.length) }
        val ms = reader.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull() ?: 0
        val frame = reader.getFrameAtTime(ms * 500, MediaMetadataRetriever.OPTION_CLOSEST) ?: return null
        val scale = STILL.toFloat() / minOf(frame.width, frame.height)
        return Bitmap.createScaledBitmap(frame, (frame.width * scale).toInt(), (frame.height * scale).toInt(), true)
    } finally {
        reader.release()
    }
}
