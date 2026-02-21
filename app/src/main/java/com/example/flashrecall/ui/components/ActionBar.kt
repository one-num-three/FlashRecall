package com.example.flashrecall.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.flashrecall.ui.theme.OrangeAccent
import com.example.flashrecall.ui.theme.TagGreen
import com.example.flashrecall.ui.theme.TagGreenText
import com.example.flashrecall.ui.theme.TagRed
import com.example.flashrecall.ui.theme.TagRedText

/** 底部操作栏组件 包含：保留(Keep)、删除(Delete)、收藏(Favorite) 三个按钮 */
@Composable
fun ActionBar(
        onKeep: () -> Unit,
        onDelete: () -> Unit,
        onFavorite: () -> Unit,
        isFavorite: Boolean,
        enabled: Boolean = true,
        modifier: Modifier = Modifier
) {
        Row(
                modifier = modifier.fillMaxWidth().padding(top = 16.dp, bottom = 32.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
        ) {
                // 左侧占位，保持视觉平衡
                Spacer(modifier = Modifier.width(56.dp))

                // ===== 中间胶囊底座 =====
                Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = Color(0xFFF5F0EB), // 柔和米色底座
                        shadowElevation = 6.dp
                ) {
                        Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                        ) {
                                // ✅ 保留按钮 (Left)
                                ActionButton(
                                        onClick = onKeep,
                                        enabled = enabled,
                                        backgroundColor = TagGreen,
                                        iconColor = TagGreenText,
                                        size = 56,
                                        contentDescription = "保留"
                                ) {
                                        Icon(
                                                imageVector = Icons.Default.Check,
                                                contentDescription = null,
                                                tint = TagGreenText,
                                                modifier = Modifier.size(28.dp)
                                        )
                                }

                                // ❌ 删除按钮 (Right)
                                ActionButton(
                                        onClick = onDelete,
                                        enabled = enabled,
                                        backgroundColor = TagRed,
                                        iconColor = TagRedText,
                                        size = 56,
                                        contentDescription = "删除"
                                ) {
                                        Icon(
                                                imageVector = Icons.Default.Close,
                                                contentDescription = null,
                                                tint = TagRedText,
                                                modifier = Modifier.size(36.dp)
                                        )
                                }
                        }
                }

                Spacer(modifier = Modifier.width(24.dp))

                // ⭐ 收藏按钮 (Favorite Button)
                ActionButton(
                        onClick = onFavorite,
                        enabled = enabled,
                        backgroundColor = if (isFavorite) Color(0xFFFFEFE8) else Color(0xFFF5F0EB),
                        iconColor = if (isFavorite) OrangeAccent else Color(0xFF9E9E9E),
                        size = 48,
                        contentDescription = if (isFavorite) "取消收藏" else "收藏",
                        elevation = 8.dp
                ) {
                        Icon(
                                imageVector =
                                        if (isFavorite) Icons.Filled.Star else Icons.Outlined.Star,
                                contentDescription = null,
                                tint = if (isFavorite) OrangeAccent else Color(0xFF9E9E9E),
                                modifier = Modifier.size(24.dp)
                        )
                }
        }
}

@Composable
private fun ActionButton(
        onClick: () -> Unit,
        enabled: Boolean,
        backgroundColor: Color,
        iconColor: Color,
        size: Int,
        contentDescription: String,
        elevation: androidx.compose.ui.unit.Dp = 4.dp,
        modifier: Modifier = Modifier,
        content: @Composable () -> Unit
) {
        val interactionSource = remember { MutableInteractionSource() }
        val isPressed by interactionSource.collectIsPressedAsState()

        // 按钮缩放动画
        val scale by
                androidx.compose.animation.core.animateFloatAsState(
                        targetValue = if (isPressed) 0.85f else 1f,
                        animationSpec =
                                androidx.compose.animation.core.spring(
                                        dampingRatio = 0.6f,
                                        stiffness = 500f
                                ),
                        label = "buttonScale"
                )

        Box(
                modifier =
                        modifier.size(size.dp)
                                .graphicsLayer {
                                        scaleX = scale
                                        scaleY = scale
                                }
                                .shadow(
                                        elevation = if (isPressed) 0.dp else elevation,
                                        shape = CircleShape,
                                        ambientColor = iconColor.copy(alpha = 0.3f),
                                        spotColor = iconColor.copy(alpha = 0.6f)
                                )
                                .clip(CircleShape)
                                .background(backgroundColor)
                                .clickable(
                                        enabled = enabled,
                                        interactionSource = interactionSource,
                                        indication = null,
                                        onClick = onClick
                                )
                                .semantics { this.contentDescription = contentDescription },
                contentAlignment = Alignment.Center
        ) {
                content()

                if (isPressed) {
                        Box(
                                modifier =
                                        Modifier.matchParentSize()
                                                .background(Color.Black.copy(alpha = 0.05f))
                        )
                }
        }
}
