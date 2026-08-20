package cz.muni.fi.pv239.features.materials.presentation.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import cz.muni.fi.pv239.ui.theme.Cloud100
import cz.muni.fi.pv239.ui.theme.Cloud200
import cz.muni.fi.pv239.ui.theme.Cloud300
import cz.muni.fi.pv239.ui.theme.EduLinkSpacing

@Composable
fun MaterialsLoadingSkeleton(
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(EduLinkSpacing.medium)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(EduLinkSpacing.small)
        ) {
            repeat(3) {
                MaterialStatSkeletonCard(modifier = Modifier.weight(1f))
            }
        }

        repeat(3) {
            StudyMaterialSkeletonCard()
        }
    }
}

@Composable
private fun MaterialStatSkeletonCard(
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, Cloud200.copy(alpha = 0.7f))
    ) {
        Column(
            modifier = Modifier.padding(EduLinkSpacing.large),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(EduLinkSpacing.small)
        ) {
            SkeletonBlock(modifier = Modifier.size(28.dp))
            SkeletonBlock(
                modifier = Modifier
                    .width(42.dp)
                    .height(16.dp)
            )
            SkeletonBlock(
                modifier = Modifier
                    .fillMaxWidth(0.82f)
                    .height(12.dp)
            )
        }
    }
}

@Composable
fun StudyMaterialSkeletonCard(
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, Cloud200.copy(alpha = 0.7f))
    ) {
        Column(
            modifier = Modifier.padding(EduLinkSpacing.large),
            verticalArrangement = Arrangement.spacedBy(EduLinkSpacing.medium)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(EduLinkSpacing.medium)
            ) {
                SkeletonBlock(modifier = Modifier.size(42.dp))

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(EduLinkSpacing.small)
                ) {
                    SkeletonBlock(
                        modifier = Modifier
                            .fillMaxWidth(0.82f)
                            .height(18.dp)
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(EduLinkSpacing.small),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SkeletonBlock(
                            modifier = Modifier
                                .width(72.dp)
                                .height(14.dp)
                        )
                        SkeletonBlock(
                            modifier = Modifier
                                .width(44.dp)
                                .height(14.dp)
                        )
                    }
                    SkeletonBlock(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(12.dp)
                    )
                    SkeletonBlock(
                        modifier = Modifier
                            .fillMaxWidth(0.72f)
                            .height(12.dp)
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(EduLinkSpacing.medium),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SkeletonBlock(
                            modifier = Modifier
                                .width(56.dp)
                                .height(14.dp)
                        )
                        SkeletonBlock(
                            modifier = Modifier
                                .width(72.dp)
                                .height(14.dp)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(EduLinkSpacing.medium)
                    ) {
                        SkeletonBlock(
                            modifier = Modifier
                                .weight(1f)
                                .height(40.dp)
                        )
                        SkeletonBlock(
                            modifier = Modifier
                                .weight(1f)
                                .height(40.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SkeletonBlock(
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.background(
            color = Cloud100,
            shape = MaterialTheme.shapes.small
        )
    ) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(
                    color = Cloud300.copy(alpha = 0.22f),
                    shape = MaterialTheme.shapes.small
                )
        )
    }
}
