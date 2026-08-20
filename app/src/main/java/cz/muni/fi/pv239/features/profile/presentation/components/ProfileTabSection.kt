package cz.muni.fi.pv239.features.profile.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import cz.muni.fi.pv239.R
import cz.muni.fi.pv239.ui.theme.Cloud100
import cz.muni.fi.pv239.ui.theme.Cloud200
import cz.muni.fi.pv239.ui.theme.EduLinkSpacing


@Composable
fun ProfileTabsSection(
    selectedIndex: Int,
    onTabSelected: (Int) -> Unit
) {
    val tabs = listOf(
        stringResource(R.string.profile_activity),
        stringResource(R.string.profile_tutoring),
        stringResource(R.string.profile_materials),
        stringResource(R.string.profile_quizzes)
    )

    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(EduLinkSpacing.small)
    ) {
        items(tabs.size) { index ->
            val isSelected = selectedIndex == index
            Surface(
                onClick = { onTabSelected(index) },
                shape = RoundedCornerShape(12.dp),
                color = if (isSelected) Color.White else Cloud100,
                border = if (isSelected) androidx.compose.foundation.BorderStroke(
                    1.dp,
                    Cloud200
                ) else null
            ) {
                Text(
                    text = tabs[index],
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                        color = if (isSelected) Color.Black else Color.Gray
                    )
                )
            }
        }
    }
}