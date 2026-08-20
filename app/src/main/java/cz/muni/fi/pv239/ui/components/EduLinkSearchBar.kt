package cz.muni.fi.pv239.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cz.muni.fi.pv239.ui.theme.Blue500
import cz.muni.fi.pv239.ui.theme.Blue700
import cz.muni.fi.pv239.ui.theme.Cloud200
import cz.muni.fi.pv239.ui.theme.EduLinkSpacing
import cz.muni.fi.pv239.ui.theme.White

@Composable
fun EduLinkSearchBar(
    placeholder: String,
    modifier: Modifier = Modifier,
    value: String? = null,
    onValueChange: ((String) -> Unit)? = null,
    activeFilterCount: Int = 0,
    filterContentDescription: String? = null,
    onFilterClick: () -> Unit = {}
) {
    val isEditable = value != null && onValueChange != null
    val hasActiveFilters = activeFilterCount > 0

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(EduLinkSpacing.small)
    ) {
        Row(
            modifier = Modifier
                .weight(1f)
                .border(1.dp, Cloud200.copy(alpha = 0.65f), MaterialTheme.shapes.medium)
                .background(White, MaterialTheme.shapes.medium)
                .padding(horizontal = EduLinkSpacing.medium, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(EduLinkSpacing.small),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.Search,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (isEditable) {
                BasicTextField(
                    value = value.orEmpty(),
                    onValueChange = onValueChange,
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyLarge.copy(
                        color = MaterialTheme.colorScheme.onSurface
                    ),
                    decorationBox = { innerTextField ->
                        Box(contentAlignment = Alignment.CenterStart) {
                            if (value.isNullOrEmpty()) {
                                Text(
                                    text = placeholder,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            innerTextField()
                        }
                    }
                )
            } else {
                Text(
                    text = placeholder,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Surface(
            modifier = Modifier.size(44.dp),
            shape = MaterialTheme.shapes.medium,
            color = White,
            border = androidx.compose.foundation.BorderStroke(
                width = 1.dp,
                color = if (hasActiveFilters) Blue500.copy(alpha = 0.55f) else Cloud200.copy(alpha = 0.65f)
            ),
            onClick = onFilterClick
        ) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.Tune,
                    contentDescription = filterContentDescription,
                    tint = if (hasActiveFilters) Blue700 else MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (hasActiveFilters) {
                    Surface(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(top = 2.dp, end = 2.dp)
                            .size(20.dp),
                        shape = CircleShape,
                        color = Blue500
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = if (activeFilterCount > 9) "9+" else activeFilterCount.toString(),
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontSize = 10.sp,
                                    lineHeight = 10.sp
                                ),
                                color = White
                            )
                        }
                    }
                }
            }
        }
    }
}
