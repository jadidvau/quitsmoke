package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.model.CigaretteBrand
import com.example.ui.localization.LocalAppStrings
import com.example.ui.theme.LocalQuitSmokeColors
import com.example.ui.util.FormatUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LogCigaretteSheet(
    brands: List<CigaretteBrand>,
    defaultBrand: CigaretteBrand?,
    hapticsEnabled: Boolean,
    onDismiss: () -> Unit,
    onConfirmLog: (CigaretteBrand, Int) -> Unit
) {
    val colors = LocalQuitSmokeColors.current
    val strings = LocalAppStrings.current
    val haptics = LocalHapticFeedback.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var selectedBrand by remember(defaultBrand, brands) {
        mutableStateOf(defaultBrand ?: brands.firstOrNull())
    }
    var quantity by remember { mutableIntStateOf(1) }

    val deduction = (selectedBrand?.pricePerStickBdt ?: 0.0) * quantity

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.background,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp)
        ) {
            Text(
                text = strings.logCigarette,
                style = MaterialTheme.typography.headlineMedium,
                color = colors.ink
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Logging honestly keeps your net savings accurate.",
                style = MaterialTheme.typography.bodyMedium,
                color = colors.muted
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Quantity stepper card
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = colors.card,
                border = BorderStroke(1.dp, colors.border)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = if (strings.isBengali) "পরিমাণ" else "Sticks Smoked",
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.muted
                        )
                        Text(
                            text = "-${FormatUtils.formatBdt(deduction, false)}",
                            style = MaterialTheme.typography.titleLarge.copy(fontFeatureSettings = "tnum"),
                            color = colors.terracotta
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        FilledTonalIconButton(
                            onClick = { if (quantity > 1) quantity -= 1 },
                            colors = IconButtonDefaults.filledTonalIconButtonColors(
                                containerColor = colors.subtleSurface,
                                contentColor = colors.ink
                            ),
                            modifier = Modifier.testTag("log_qty_minus")
                        ) {
                            Icon(Icons.Rounded.Remove, contentDescription = "Decrease quantity")
                        }
                        Text(
                            text = "$quantity",
                            style = MaterialTheme.typography.headlineMedium.copy(fontFeatureSettings = "tnum"),
                            color = colors.ink
                        )
                        FilledTonalIconButton(
                            onClick = { if (quantity < 40) quantity += 1 },
                            colors = IconButtonDefaults.filledTonalIconButtonColors(
                                containerColor = colors.subtleSurface,
                                contentColor = colors.ink
                            ),
                            modifier = Modifier.testTag("log_qty_plus")
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = "Increase quantity")
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = if (strings.isBengali) "ব্র্যান্ড নির্বাচন করুন" else "Select Brand",
                style = MaterialTheme.typography.labelMedium,
                color = colors.muted
            )
            Spacer(modifier = Modifier.height(8.dp))

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 260.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(brands, key = { it.id }) { brand ->
                    val isSelected = selectedBrand?.id == brand.id
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selectedBrand = brand },
                        shape = RoundedCornerShape(14.dp),
                        color = if (isSelected) colors.terracottaSoft else colors.card,
                        border = BorderStroke(
                            1.dp,
                            if (isSelected) colors.terracotta.copy(alpha = 0.5f) else colors.border
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = brand.displayName,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = colors.ink
                                )
                                Text(
                                    text = "${FormatUtils.formatBdt(brand.pricePerStickBdt, brand.pricePerStickBdt % 1.0 != 0.0)} / ${strings.perStick}",
                                    style = MaterialTheme.typography.bodyMedium.copy(fontFeatureSettings = "tnum"),
                                    color = colors.muted
                                )
                            }
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = "Selected",
                                    tint = colors.terracotta,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Button(
                onClick = {
                    val chosen = selectedBrand ?: return@Button
                    if (hapticsEnabled) {
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    }
                    onConfirmLog(chosen, quantity)
                },
                enabled = selectedBrand != null,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("confirm_log_cigarette_button"),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.terracotta,
                    contentColor = Color.White
                )
            ) {
                Text(
                    text = "${strings.logCigarette} · -${FormatUtils.formatBdt(deduction, false)}",
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}
