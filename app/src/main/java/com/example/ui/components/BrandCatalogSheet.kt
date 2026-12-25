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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.BrandTier
import com.example.data.model.CigaretteBrand
import com.example.ui.localization.LocalAppStrings
import com.example.ui.theme.LocalQuitSmokeColors
import com.example.ui.util.FormatUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BrandCatalogSheet(
    brands: List<CigaretteBrand>,
    defaultBrandId: Long,
    onDismiss: () -> Unit,
    onSelectDefault: (Long) -> Unit,
    onUpdatePrice: (CigaretteBrand, Double) -> Unit,
    onAddCustom: (name: String, variant: String, pricePerStick: Double, sticksPerPack: Int, tier: BrandTier) -> Unit,
    onDeleteCustom: (CigaretteBrand) -> Unit
) {
    val colors = LocalQuitSmokeColors.current
    val strings = LocalAppStrings.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var searchQuery by remember { mutableStateOf("") }
    var editingBrand by remember { mutableStateOf<CigaretteBrand?>(null) }
    var showAddDialog by remember { mutableStateOf(false) }

    val filtered = remember(brands, searchQuery) {
        if (searchQuery.isBlank()) brands
        else brands.filter {
            it.displayName.contains(searchQuery, ignoreCase = true) ||
                it.tierEnum.labelEn.contains(searchQuery, ignoreCase = true)
        }
    }

    val grouped = remember(filtered) {
        filtered.groupBy { it.tierEnum }.toSortedMap(compareBy { it.sortOrder })
    }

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
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = strings.manageBrands,
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.ink
                )
                OutlinedButton(
                    onClick = { showAddDialog = true },
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, colors.emerald.copy(alpha = 0.5f)),
                    modifier = Modifier.testTag("add_custom_brand_button")
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp), tint = colors.emerald)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Custom", color = colors.emerald, style = MaterialTheme.typography.labelLarge)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text(strings.searchBrands, color = colors.muted) },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = colors.muted) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("brand_search_input")
            )

            Spacer(modifier = Modifier.height(14.dp))

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 420.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                grouped.forEach { (tier, tierBrands) ->
                    item(key = "header_${tier.name}") {
                        Text(
                            text = if (strings.isBengali) tier.labelBn else tier.labelEn,
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.muted,
                            modifier = Modifier.padding(top = 8.dp, bottom = 2.dp, start = 4.dp)
                        )
                    }
                    items(tierBrands, key = { it.id }) { brand ->
                        val isDefault = brand.id == defaultBrandId || (defaultBrandId == 0L && brand.isDefault)
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onSelectDefault(brand.id) },
                            shape = RoundedCornerShape(14.dp),
                            color = if (isDefault) colors.emeraldSoft else colors.card,
                            border = BorderStroke(
                                1.dp,
                                if (isDefault) colors.emerald.copy(alpha = 0.5f) else colors.border
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 14.dp, end = 6.dp, top = 10.dp, bottom = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = brand.displayName,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = colors.ink
                                        )
                                        if (isDefault) {
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Icon(
                                                imageVector = Icons.Rounded.CheckCircle,
                                                contentDescription = "Default brand",
                                                tint = colors.emerald,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                    Text(
                                        text = "${FormatUtils.formatBdt(brand.pricePerStickBdt, brand.pricePerStickBdt % 1.0 != 0.0)}/${strings.perStick} · ${FormatUtils.formatBdt(brand.packPriceBdt, false)}/${strings.perPack} (${brand.sticksPerPack})",
                                        style = MaterialTheme.typography.bodyMedium.copy(fontFeatureSettings = "tnum"),
                                        color = colors.muted
                                    )
                                }
                                IconButton(onClick = { editingBrand = brand }) {
                                    Icon(
                                        imageVector = Icons.Rounded.Edit,
                                        contentDescription = strings.editPrice,
                                        tint = colors.slate,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                if (brand.isCustom) {
                                    IconButton(onClick = { onDeleteCustom(brand) }) {
                                        Icon(
                                            imageVector = Icons.Rounded.DeleteOutline,
                                            contentDescription = "Delete custom brand",
                                            tint = colors.terracotta,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    editingBrand?.let { brand ->
        var stickInput by remember(brand) { mutableStateOf(brand.pricePerStickBdt.toString()) }
        var packInput by remember(brand) { mutableStateOf(brand.packPriceBdt.toInt().toString()) }
        AlertDialog(
            onDismissRequest = { editingBrand = null },
            containerColor = colors.card,
            title = { Text("${strings.editPrice} · ${brand.name}", color = colors.ink) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = stickInput,
                        onValueChange = {
                            stickInput = it
                            it.toDoubleOrNull()?.let { s ->
                                packInput = (s * brand.sticksPerPack).toInt().toString()
                            }
                        },
                        label = { Text("Price per stick (৳)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = packInput,
                        onValueChange = {
                            packInput = it
                            it.toDoubleOrNull()?.let { p ->
                                stickInput = String.format(java.util.Locale.US, "%.2f", p / brand.sticksPerPack)
                            }
                        },
                        label = { Text("Pack price (${brand.sticksPerPack} sticks, ৳)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val updated = stickInput.toDoubleOrNull()
                        if (updated != null && updated > 0) {
                            onUpdatePrice(brand, updated)
                            editingBrand = null
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = colors.emerald, contentColor = Color.White)
                ) {
                    Text(strings.save)
                }
            },
            dismissButton = {
                TextButton(onClick = { editingBrand = null }) {
                    Text(strings.cancel, color = colors.muted)
                }
            }
        )
    }

    if (showAddDialog) {
        var name by remember { mutableStateOf("") }
        var variant by remember { mutableStateOf("") }
        var price by remember { mutableStateOf("16") }
        var packSize by remember { mutableStateOf("20") }
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            containerColor = colors.card,
            title = { Text(strings.addCustomBrand, color = colors.ink) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Brand Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = variant,
                        onValueChange = { variant = it },
                        label = { Text("Variant / Flavor (optional)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = price,
                            onValueChange = { price = it },
                            label = { Text("৳ / stick") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = packSize,
                            onValueChange = { packSize = it },
                            label = { Text("Pack size") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val p = price.toDoubleOrNull()
                        val s = packSize.toIntOrNull() ?: 20
                        if (name.isNotBlank() && p != null && p > 0) {
                            onAddCustom(name, variant, p, s, BrandTier.CUSTOM)
                            showAddDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = colors.emerald, contentColor = Color.White)
                ) {
                    Text(strings.save)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) {
                    Text(strings.cancel, color = colors.muted)
                }
            }
        )
    }
}
