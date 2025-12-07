package com.example.textdisplayer

import android.content.res.Configuration
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt
import kotlinx.coroutines.isActive

class DisplayActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val text = intent.getStringExtra("displayText") ?: ""
            val speed = intent.getFloatExtra("speed", 0f)
            val fontColor = intent.getLongExtra("fontColor", Color.White.value.toLong())
            val backgroundColor = intent.getLongExtra("backgroundColor", Color.Black.value.toLong())
            DisplayScreen(
                text = text,
                speed = speed,
                fontColor = Color(fontColor.toULong()),
                backgroundColor = Color(backgroundColor.toULong())
            )
        }
    }
}

@Composable
fun DisplayScreen(text: String, speed: Float, fontColor: Color, backgroundColor: Color) {
    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
    val velocity = when (speed) {
        0f -> 50f
        1f -> 100f
        2f -> 200f
        else -> 400f
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundColor)
            .clipToBounds(),
        contentAlignment = Alignment.Center
    ) {
        PausableMarquee(
            text = text,
            fontColor = fontColor,
            fontSize = if (isLandscape) 100.sp else 50.sp,
            velocity = velocity
        )
    }
}

private val AnimatableSaver = Saver<Animatable<Float, AnimationVector1D>, Float>(
    save = { it.value },
    restore = { Animatable(it) }
)

@Composable
private fun PausableMarquee(text: String, fontColor: Color, fontSize: androidx.compose.ui.unit.TextUnit, velocity: Float) {
    var isPaused by rememberSaveable { mutableStateOf(false) }
    var textWidth by remember { mutableStateOf(0) }
    var containerWidth by remember { mutableStateOf(0) }
    val offset = rememberSaveable(saver = AnimatableSaver) { Animatable(0f) }

    LaunchedEffect(isPaused, textWidth, containerWidth, velocity) {
        if (textWidth == 0 || containerWidth == 0 || velocity == 0f) {
            return@LaunchedEffect
        }

        if (isPaused) {
            offset.stop()
        } else {
            val duration = ((textWidth + containerWidth) / velocity * 1000).toInt()
            val targetValue = -textWidth.toFloat()

            if (offset.value == 0f) {
                offset.snapTo(containerWidth.toFloat())
            }

            val remainingValue = offset.value - targetValue
            val totalValue = containerWidth.toFloat() - targetValue
            val remainingDuration = (duration * (remainingValue / totalValue)).toLong()

            offset.animateTo(
                targetValue = targetValue,
                animationSpec = tween(
                    durationMillis = remainingDuration.toInt(),
                    easing = LinearEasing
                )
            )

            while (isActive) {
                offset.snapTo(containerWidth.toFloat())
                offset.animateTo(
                    targetValue = targetValue,
                    animationSpec = tween(
                        durationMillis = duration,
                        easing = LinearEasing
                    )
                )
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .onSizeChanged { containerWidth = it.width }
            .clickable { isPaused = !isPaused },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = fontColor,
            fontSize = fontSize,
            modifier = Modifier
                .onSizeChanged { textWidth = it.width }
                .offset { IntOffset(offset.value.roundToInt(), 0) },
            maxLines = 1,
            softWrap = false
        )
    }
}
