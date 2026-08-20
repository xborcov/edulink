package cz.muni.fi.pv239.features.tutoring.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import cz.muni.fi.pv239.R
import cz.muni.fi.pv239.features.tutoring.data.model.TutoringPostType
import cz.muni.fi.pv239.ui.theme.EduLinkSpacing
import cz.muni.fi.pv239.ui.theme.Indigo600
import cz.muni.fi.pv239.ui.theme.Purple500

@Composable
fun PriceSlider(
    priceValue: Float,
    onValueChange: (Float) -> Unit,
    type: TutoringPostType
) {
    Column(verticalArrangement = Arrangement.spacedBy(EduLinkSpacing.xSmall)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = when (type) {
                    TutoringPostType.OFFER -> stringResource(R.string.tutoring_price_label)
                    TutoringPostType.REQUEST -> stringResource(R.string.tutoring_budget_label)
                },
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "${priceValue.toInt()} €/hod",
                style = MaterialTheme.typography.titleMedium,
                color = Purple500,
                fontWeight = FontWeight.Bold
            )
        }
        Slider(
            value = priceValue,
            onValueChange = onValueChange,
            valueRange = 5f..25f,
            steps = 20,
            colors = SliderDefaults.colors(
                thumbColor = Purple500,
                activeTrackColor = Indigo600,
                inactiveTrackColor = Purple500.copy(alpha = 0.1f),
                inactiveTickColor = Indigo600,
            )
        )
    }
}