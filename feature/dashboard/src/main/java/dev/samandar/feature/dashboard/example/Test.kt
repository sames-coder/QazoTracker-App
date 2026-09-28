package dev.samandar.feature.dashboard.example

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp


@Composable
fun AnimatedBox(){
    var expanded by remember { mutableStateOf(false) }

    val size by animateDpAsState(
        targetValue = if (expanded) 200.dp else 100.dp,
    )

    Box(
        modifier = Modifier
            .size(size)
            .background(MaterialTheme.colorScheme.primary)
    )
}

@Composable
fun Like(){
    var like by remember { mutableStateOf(false) }

    val animationSpec = spring(
        dampingRatio = Spring.DampingRatioMediumBouncy,
        stiffness = Spring.StiffnessMedium,
        visibilityThreshold = 0.001f
    )

    val scale by animateFloatAsState(
        targetValue = if (like) 1.3f else 1f,
        animationSpec = animationSpec)

    val tint by animateColorAsState(
        targetValue = if (like) MaterialTheme.colorScheme.primary
        else MaterialTheme.colorScheme.onBackground,
    )

    Icon(
        imageVector = Icons.Default.Favorite,
        contentDescription = "Like",
        modifier = Modifier
            .size(24.dp)
            .graphicsLayer(
                scaleX = scale,
                scaleY = scale
            )
            .clickable { like = !like },
        tint = tint
    )
}



