package cz.muni.fi.pv239.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import kotlinx.coroutines.launch

@Stable
class EduLinkRefreshState internal constructor(
    private val refreshingProvider: () -> Boolean,
    private val refreshAction: () -> Unit
) {
    val isRefreshing: Boolean
        get() = refreshingProvider()

    fun refresh() {
        refreshAction()
    }
}

@Composable
fun rememberEduLinkRefreshState(
    onRefresh: suspend () -> Unit
): EduLinkRefreshState {
    var isRefreshing by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val latestOnRefresh by rememberUpdatedState(onRefresh)

    return remember(scope) {
        EduLinkRefreshState(
            refreshingProvider = { isRefreshing },
            refreshAction = {
                if (!isRefreshing) {
                    scope.launch {
                        isRefreshing = true
                        try {
                            latestOnRefresh()
                        } finally {
                            isRefreshing = false
                        }
                    }
                }
            }
        )
    }
}
