package cz.muni.fi.pv239.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import cz.muni.fi.pv239.ui.theme.Cloud100
import cz.muni.fi.pv239.ui.theme.EduLinkSpacing

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EduLinkLazyTopBarScreen(
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier,
    backgroundColor: Color = MaterialTheme.colorScheme.background,
    horizontalPadding: Dp = EduLinkSpacing.large,
    topPadding: Dp = EduLinkSpacing.small,
    bottomPadding: Dp = EduLinkSpacing.xxxLarge,
    verticalArrangement: Arrangement.Vertical = Arrangement.spacedBy(EduLinkSpacing.medium),
    isRefreshing: Boolean = false,
    onRefresh: (() -> Unit)? = null,
    onProfileClick: (() -> Unit)? = LocalEduLinkProfileClick.current,
    onMenuClick: () -> Unit = {},
    content: LazyListScope.() -> Unit
) {
    val lazyList: @Composable () -> Unit = {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = horizontalPadding,
                top = contentPadding.calculateTopPadding() + topPadding,
                end = horizontalPadding,
                bottom = contentPadding.calculateBottomPadding() + bottomPadding
            ),
            verticalArrangement = verticalArrangement
        ) {
            item {
                EduLinkTopBar(
                    onProfileClick = onProfileClick,
                    onMenuClick = onMenuClick
                )
            }
            content()
        }
    }

    val screenModifier = modifier
        .fillMaxSize()
        .background(backgroundColor)

    if (onRefresh != null) {
        PullToRefreshBox(
            isRefreshing = isRefreshing,
            onRefresh = onRefresh,
            modifier = screenModifier
        ) {
            lazyList()
        }
    } else {
        LazyColumn(
            modifier = screenModifier,
            contentPadding = PaddingValues(
                start = horizontalPadding,
                top = contentPadding.calculateTopPadding() + topPadding,
                end = horizontalPadding,
                bottom = contentPadding.calculateBottomPadding() + bottomPadding
            ),
            verticalArrangement = verticalArrangement
        ) {
            item {
                EduLinkTopBar(
                    onProfileClick = onProfileClick,
                    onMenuClick = onMenuClick
                )
            }
            content()
        }
    }
}

@Composable
fun EduLinkTopBarScreen(
    contentPadding: PaddingValues = PaddingValues(),
    modifier: Modifier = Modifier,
    backgroundColor: Color = MaterialTheme.colorScheme.background,
    horizontalPadding: Dp = EduLinkSpacing.medium,
    topBarTopPadding: Dp = EduLinkSpacing.small,
    topBarBottomPadding: Dp = EduLinkSpacing.medium,
    bodyTopPadding: Dp = EduLinkSpacing.medium,
    bodyBottomPadding: Dp = EduLinkSpacing.medium,
    showDivider: Boolean = false,
    dividerColor: Color = Cloud100,
    onProfileClick: (() -> Unit)? = LocalEduLinkProfileClick.current,
    onMenuClick: () -> Unit = {},
    content: @Composable ColumnScope.(PaddingValues) -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(backgroundColor)
    ) {
        EduLinkTopBar(
            modifier = Modifier.padding(
                start = horizontalPadding,
                top = contentPadding.calculateTopPadding() + topBarTopPadding,
                end = horizontalPadding,
                bottom = topBarBottomPadding
            ),
            onProfileClick = onProfileClick,
            onMenuClick = onMenuClick
        )

        if (showDivider) {
            HorizontalDivider(color = dividerColor)
        }

        content(
            PaddingValues(
                start = horizontalPadding,
                top = bodyTopPadding,
                end = horizontalPadding,
                bottom = contentPadding.calculateBottomPadding() + bodyBottomPadding
            )
        )
    }
}
