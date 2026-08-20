package cz.muni.fi.pv239.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import kotlinx.coroutines.launch

@Stable
class EduLinkSubmissionState internal constructor(
    private val submittingProvider: () -> Boolean,
    private val activeActionProvider: () -> String?,
    private val submitAction: (String?, suspend () -> Unit) -> Unit
) {
    val isSubmitting: Boolean
        get() = submittingProvider()

    val activeAction: String?
        get() = activeActionProvider()

    fun isSubmitting(action: String): Boolean = isSubmitting && activeAction == action

    fun submit(block: suspend () -> Unit) {
        submit(action = null, block = block)
    }

    fun submit(action: String?, block: suspend () -> Unit) {
        submitAction(action, block)
    }
}

@Composable
fun rememberEduLinkSubmissionState(): EduLinkSubmissionState {
    var isSubmitting by remember { mutableStateOf(false) }
    var activeAction by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    return remember(scope) {
        EduLinkSubmissionState(
            submittingProvider = { isSubmitting },
            activeActionProvider = { activeAction },
            submitAction = { action, block ->
                if (!isSubmitting) {
                    scope.launch {
                        isSubmitting = true
                        activeAction = action
                        try {
                            block()
                        } finally {
                            activeAction = null
                            isSubmitting = false
                        }
                    }
                }
            }
        )
    }
}
