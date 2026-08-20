package cz.muni.fi.pv239.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import cz.muni.fi.pv239.R
import cz.muni.fi.pv239.ui.theme.Cloud200
import cz.muni.fi.pv239.ui.theme.EduLinkSpacing
import cz.muni.fi.pv239.ui.theme.Slate500
import cz.muni.fi.pv239.ui.theme.Slate900
import cz.muni.fi.pv239.ui.theme.White

data class EduLinkNavigationMenuItem(
    val label: String,
    val icon: ImageVector,
    val isSelected: Boolean = false,
    val enabled: Boolean = true,
    val onClick: () -> Unit
)

@Composable
fun EduLinkNavigationMenu(
    isVisible: Boolean,
    items: List<EduLinkNavigationMenuItem>,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    logoutItem: EduLinkNavigationMenuItem? = null
) {
    BackHandler(enabled = isVisible, onBack = onDismiss)

    val dismissInteractionSource = remember { MutableInteractionSource() }

    AnimatedVisibility(
        visible = isVisible,
        enter = fadeIn(animationSpec = tween(durationMillis = 70)),
        exit = fadeOut(animationSpec = tween(durationMillis = 70)),
        modifier = modifier.fillMaxSize()
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Slate900.copy(alpha = 0.18f))
                    .clickable(
                        interactionSource = dismissInteractionSource,
                        indication = null,
                        onClick = onDismiss
                    )
            )

            Surface(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .fillMaxHeight()
                    .fillMaxWidth(0.72f)
                    .widthIn(max = 300.dp)
                    .animateEnterExit(
                        enter = slideInHorizontally(
                            animationSpec = tween(
                                durationMillis = 140,
                                easing = FastOutSlowInEasing
                            ),
                            initialOffsetX = { fullWidth -> fullWidth }
                        ),
                        exit = slideOutHorizontally(
                            animationSpec = tween(
                                durationMillis = 100,
                                easing = FastOutSlowInEasing
                            ),
                            targetOffsetX = { fullWidth -> fullWidth }
                        )
                    ),
                color = White,
                tonalElevation = 0.dp,
                shadowElevation = 12.dp,
                shape = RoundedCornerShape(topStart = 28.dp, bottomStart = 28.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                        .padding(
                            horizontal = EduLinkSpacing.large,
                            vertical = EduLinkSpacing.large
                        ),
                    verticalArrangement = Arrangement.spacedBy(EduLinkSpacing.large)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.menu_title),
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold
                        )

                        Surface(
                            color = White,
                            shape = RoundedCornerShape(10.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, Cloud200)
                        ) {
                            IconButton(onClick = onDismiss) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = stringResource(R.string.menu_close)
                                )
                            }
                        }
                    }

                    HorizontalDivider(color = Cloud200.copy(alpha = 0.7f))

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(EduLinkSpacing.small)
                    ) {
                        items.forEach { item ->
                            MenuItemRow(
                                item = item,
                                onClick = {
                                    if (item.enabled) {
                                        item.onClick()
                                    }
                                }
                            )
                        }
                    }

                    logoutItem?.let {
                        MenuItemRow(
                            item = it,
                            onClick = it.onClick
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MenuItemRow(
    item: EduLinkNavigationMenuItem,
    onClick: () -> Unit
) {
    val contentColor = when {
        !item.enabled -> Slate500
        item.isSelected -> Slate900
        else -> Slate500
    }
    val contentAlpha = if (item.enabled) 1f else 0.55f
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val pressScale by animateFloatAsState(
        targetValue = if (isPressed && item.enabled) 0.98f else 1f,
        animationSpec = tween(durationMillis = 90),
        label = "menuItemPressScale"
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
            .alpha(contentAlpha)
            .scale(pressScale)
            .clickable(
                enabled = item.enabled,
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .padding(vertical = EduLinkSpacing.small),
        horizontalArrangement = Arrangement.spacedBy(EduLinkSpacing.medium),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = item.icon,
            contentDescription = null,
            modifier = Modifier.size(22.dp),
            tint = contentColor
        )
        Text(
            text = item.label,
            style = MaterialTheme.typography.titleMedium,
            color = contentColor,
            fontWeight = if (item.isSelected) FontWeight.SemiBold else FontWeight.Medium
        )
        if (item.isSelected) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .background(
                        color = Slate900,
                        shape = RoundedCornerShape(percent = 50)
                    )
            )
        }
    }
}
