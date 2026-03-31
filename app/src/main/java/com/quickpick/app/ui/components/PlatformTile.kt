package com.quickpick.app.ui.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.quickpick.app.data.ETAResult
import com.quickpick.app.data.Platform
import com.quickpick.app.ui.theme.*

@Composable
fun PlatformTile(
    platform: Platform,
    etaResult: ETAResult?,
    onClick: () -> Unit,
) {
    val isUnavailable = etaResult?.available == false
    val isLoading = etaResult == null || (etaResult.available && etaResult.eta == null)

    val infiniteTransition = rememberInfiniteTransition(label = "shimmer")
    val shimmerAlpha by infiniteTransition.animateFloat(
        initialValue = 0.2f,
        targetValue = 0.5f,
        animationSpec = infiniteRepeatable(tween(700), RepeatMode.Reverse),
        label = "shimmer_alpha",
    )

    val pressScale by animateFloatAsState(
        targetValue = 1f,
        animationSpec = tween(100),
        label = "press_scale",
    )

    Column(
        modifier = Modifier
            .width(88.dp)
            .scale(pressScale)
            .clickable { onClick() }
            .padding(6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        // App icon
        Box(
            modifier = Modifier
                .size(72.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(
                    Color(platform.bgColor).copy(alpha = if (isUnavailable) 0.45f else 1f)
                ),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = platform.emoji,
                fontSize = 34.sp,
                modifier = Modifier.offset(y = (-1).dp),
            )

            // ETA badge — bottom-right corner of icon
            if (!isLoading && !isUnavailable) {
                val eta = etaResult?.eta ?: ""
                val minutes = eta.replace(" min", "").toIntOrNull() ?: 0
                val badgeColor = when {
                    minutes < 10 -> ETAFast
                    minutes < 20 -> ETAMedium
                    else -> ETASlow
                }
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(4.dp)
                        .clip(RoundedCornerShape(5.dp))
                        .background(badgeColor)
                        .padding(horizontal = 4.dp, vertical = 2.dp),
                ) {
                    Text(
                        text = eta,
                        color = Color.White,
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.sp,
                    )
                }
            }

            // Shimmer overlay while loading
            if (isLoading) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(18.dp))
                        .background(Color.White.copy(alpha = shimmerAlpha)),
                )
            }
        }

        Spacer(modifier = Modifier.height(7.dp))

        // Platform name
        Text(
            text = platform.name,
            color = Color.White.copy(alpha = if (isUnavailable) 0.45f else 1f),
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
        )

        // Status line below name
        Spacer(modifier = Modifier.height(2.dp))
        when {
            isLoading -> {
                Box(
                    modifier = Modifier
                        .width(36.dp)
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(Color.White.copy(alpha = shimmerAlpha)),
                )
            }
            isUnavailable -> {
                Text(
                    text = "Unavailable",
                    color = ETAUnavailable,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium,
                )
            }
            else -> {
                // ETA already shown as badge on icon — show nothing extra
                Spacer(modifier = Modifier.height(10.dp))
            }
        }
    }
}
