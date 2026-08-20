package cz.muni.fi.pv239.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import cz.muni.fi.pv239.R
import cz.muni.fi.pv239.ui.theme.EduLinkSpacing
import cz.muni.fi.pv239.ui.theme.Indigo600
import cz.muni.fi.pv239.ui.theme.Purple500
import cz.muni.fi.pv239.ui.theme.Purple600
import cz.muni.fi.pv239.ui.theme.White

val LocalEduLinkLogoClick = staticCompositionLocalOf<(() -> Unit)?> { null }
val LocalEduLinkProfileClick = staticCompositionLocalOf<(() -> Unit)?> { null }

@Composable
fun EduLinkTopBar(
    modifier: Modifier = Modifier,
    onProfileClick: (() -> Unit)? = LocalEduLinkProfileClick.current,
    onMenuClick: () -> Unit = {}
) {
    val onLogoClick = LocalEduLinkLogoClick.current
    val logoModifier = if (onLogoClick != null) {
        Modifier.clickable(
            role = Role.Button,
            onClick = onLogoClick
        )
    } else {
        Modifier
    }

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = logoModifier
                .heightIn(min = 44.dp)
                .padding(end = EduLinkSpacing.small),
            horizontalArrangement = Arrangement.spacedBy(EduLinkSpacing.small),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = MaterialTheme.shapes.medium,
                color = Purple600
            ) {
                Box(
                    modifier = Modifier
                        .background(
                            brush = Brush.linearGradient(
                                colors = listOf(Purple500, Indigo600)
                            )
                        )
                        .padding(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.School,
                        contentDescription = null,
                        tint = White,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            Column(
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.titleMedium
                )
            }
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(EduLinkSpacing.xSmall),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = { onProfileClick?.invoke() },
                enabled = onProfileClick != null
            ) {
                Icon(
                    imageVector = Icons.Outlined.PersonOutline,
                    contentDescription = stringResource(R.string.menu_profile)
                )
            }
            IconButton(onClick = onMenuClick) {
                Icon(
                    imageVector = Icons.Rounded.Menu,
                    contentDescription = stringResource(R.string.menu_title)
                )
            }
        }
    }
}
