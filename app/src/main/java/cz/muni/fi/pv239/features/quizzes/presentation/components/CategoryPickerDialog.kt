package cz.muni.fi.pv239.features.quizzes.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import cz.muni.fi.pv239.R
import cz.muni.fi.pv239.features.quizzes.data.model.QuizCategory
import cz.muni.fi.pv239.ui.theme.Blue500
import cz.muni.fi.pv239.ui.theme.Blue700
import cz.muni.fi.pv239.ui.theme.EduLinkSpacing
import cz.muni.fi.pv239.ui.theme.Purple500
import cz.muni.fi.pv239.ui.theme.Slate500
import cz.muni.fi.pv239.ui.theme.Slate900
import cz.muni.fi.pv239.ui.theme.White

@Composable
fun CategoryPickerDialog(
    categories: List<QuizCategory>,
    selectedCategoryIds: Set<String>,
    onCategoryToggle: (String) -> Unit,
    onDismiss: () -> Unit,
    onCreateCategory: ((String) -> Unit)? = null,
    onClearCategories: (() -> Unit)? = null,
    title: String = stringResource(R.string.quiz_create_category_label)
) {
    var searchQuery by remember { mutableStateOf("") }
    var showAddDialog by remember { mutableStateOf(false) }
    var newCategoryName by remember { mutableStateOf("") }

    val filteredCategories = categories.filter {
        it.name.contains(searchQuery, ignoreCase = true)
    }

    val isSearching = searchQuery.isNotBlank()
    val hasResults = filteredCategories.isNotEmpty()
    val canCreateCategory = onCreateCategory != null
    val showNotFoundEmptyState = canCreateCategory && isSearching && !hasResults

    if (showAddDialog && onCreateCategory != null) {
        CreateCategoryDialog(
            categoryName = newCategoryName,
            onCategoryNameChange = { newCategoryName = it },
            onConfirm = {
                onCreateCategory(newCategoryName)
                showAddDialog = false
            },
            onDismiss = { showAddDialog = false }
        )
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .fillMaxHeight(0.7f),
            shape = RoundedCornerShape(24.dp),
            color = White
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(EduLinkSpacing.medium)
            ) {
                Text(
                    text = title.split("(")[0].trim(),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = EduLinkSpacing.medium)
                )

                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text(stringResource(R.string.quizzes_search_placeholder)) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(EduLinkSpacing.medium))

                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (onClearCategories != null) {
                        item {
                            CategoryDialogItem(
                                text = stringResource(R.string.quizzes_filter_all),
                                isSelected = selectedCategoryIds.isEmpty(),
                                onClick = onClearCategories
                            )
                        }
                    }

                    itemsIndexed(filteredCategories) { _, cat ->
                        CategoryDialogItem(
                            text = cat.name,
                            isSelected = cat.id in selectedCategoryIds,
                            onClick = { onCategoryToggle(cat.id) }
                        )
                    }

                    if (showNotFoundEmptyState) {
                        item {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = EduLinkSpacing.large),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(EduLinkSpacing.small)
                            ) {
                                Text(
                                    stringResource(R.string.quiz_create_no_category_found),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Slate500
                                )
                                Button(
                                    onClick = {
                                        newCategoryName = searchQuery
                                        showAddDialog = true
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = Purple500)
                                ) {
                                    Icon(Icons.Default.Add, contentDescription = null)
                                    Spacer(Modifier.width(8.dp))
                                    Text(stringResource(R.string.quiz_create_add_category))
                                }
                            }
                        }
                    }
                }

                if (canCreateCategory && !showNotFoundEmptyState) {
                    TextButton(
                        onClick = {
                            newCategoryName = ""
                            showAddDialog = true
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.textButtonColors(contentColor = Purple500)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(stringResource(R.string.quiz_create_add_category))
                    }
                }

                Button(
                    onClick = onDismiss,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = EduLinkSpacing.medium),
                    colors = ButtonDefaults.buttonColors(containerColor = Slate900),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(stringResource(R.string.common_close))
                }
            }
        }
    }
}

@Composable
private fun CreateCategoryDialog(
    categoryName: String,
    onCategoryNameChange: (String) -> Unit,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.quiz_create_new_category_title)) },
        text = {
            OutlinedTextField(
                value = categoryName,
                onValueChange = onCategoryNameChange,
                label = { Text(stringResource(R.string.quiz_create_category_name_label)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )
        },
        confirmButton = {
            Button(
                onClick = {
                    if (categoryName.isNotBlank()) {
                        onConfirm()
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = Slate900)
            ) {
                Text(stringResource(R.string.common_add))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.common_cancel))
            }
        },
        shape = RoundedCornerShape(16.dp),
        containerColor = White
    )
}

@Composable
fun CategoryDialogItem(
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = if (isSelected) Blue500.copy(alpha = 0.1f) else Color.Transparent
    ) {
        Row(
            modifier = Modifier.padding(horizontal = EduLinkSpacing.medium, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(EduLinkSpacing.medium)
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .background(
                        if (isSelected) Blue500 else Slate500.copy(alpha = 0.3f),
                        CircleShape
                    )
            )
            Text(
                text = text,
                style = MaterialTheme.typography.bodyLarge,
                color = if (isSelected) Blue700 else Slate900,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                modifier = Modifier.weight(1f)
            )
            if (isSelected) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = null,
                    tint = Blue700,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}
