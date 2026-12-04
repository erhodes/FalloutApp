package com.erhodes.falloutapp.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.erhodes.falloutapp.model.ItemTemplate
import com.erhodes.falloutapp.presentation.StoredItemUiState
import com.erhodes.falloutapp.presentation.VehicleUiState
import com.erhodes.falloutapp.ui.theme.Dimens
import com.erhodes.falloutapp.ui.theme.FalloutAppTheme
import org.jetbrains.compose.ui.tooling.preview.Preview

/**
 * A vehicle's cargo: how full it is, what's in it, and the controls to change that.
 *
 * Stored items are addressed by index - see [StoredItemUiState] - and every control commits
 * immediately through its callback, the same way [StoreScreen]'s do. Both permissions default to
 * false, so a caller that passes neither gets a display-only vehicle.
 *
 * @param canAddItems whether the Add button is shown.
 * @param canRemoveItems whether each stored item has a delete button.
 */
@Composable
fun VehicleScreen(
    state: VehicleUiState,
    templates: Collection<ItemTemplate> = emptyList(),
    message: String? = null,
    onDismissMessage: () -> Unit = {},
    onAddItem: (templateId: Int, quantity: Int) -> Unit = { _, _ -> },
    onRemoveItem: (index: Int) -> Unit = {},
    canAddItems: Boolean = false,
    canRemoveItems: Boolean = false,
) {
    var showAddDialog by remember { mutableStateOf(false) }

    Column(modifier = Modifier.padding(horizontal = Dimens.paddingMedium)) {
        Text(
            text = state.name,
            style = MaterialTheme.typography.displaySmall
        )
        if (state.description.isNotBlank()) {
            Text(
                text = state.description,
                style = MaterialTheme.typography.bodyMedium
            )
        }
        Text(
            text = "Load ${state.currentLoad} / ${state.maxLoad}",
            style = MaterialTheme.typography.titleMedium
        )
        if (message != null) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = onDismissMessage) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = "Dismiss message"
                    )
                }
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "Cargo",
                style = MaterialTheme.typography.titleLarge
            )
            if (canAddItems) {
                IconButton(onClick = { showAddDialog = true }) {
                    Icon(
                        imageVector = Icons.Filled.Add,
                        contentDescription = "Add item"
                    )
                }
            }
        }
        if (state.items.isEmpty()) {
            Text(
                text = "Nothing stored.",
                style = MaterialTheme.typography.bodyMedium
            )
        }
        Column(verticalArrangement = Arrangement.spacedBy(Dimens.paddingSmall)) {
            state.items.forEachIndexed { index, item ->
                StoredItemRow(
                    item = item,
                    onRemove = { onRemoveItem(index) },
                    canRemove = canRemoveItems
                )
            }
        }
    }
    if (showAddDialog) {
        AddVehicleItemDialog(
            templates = templates,
            onDismiss = { showAddDialog = false },
            onConfirm = { templateId, quantity ->
                onAddItem(templateId, quantity)
                showAddDialog = false
            }
        )
    }
}

@Composable
private fun StoredItemRow(
    item: StoredItemUiState,
    onRemove: () -> Unit,
    canRemove: Boolean,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceDim)
            .padding(horizontal = Dimens.paddingSmall),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(vertical = Dimens.paddingSmall)
        ) {
            Text(
                text = item.name,
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = if (item.count != null) "x${item.count} - load ${item.load}" else "load ${item.load}",
                style = MaterialTheme.typography.bodyMedium
            )
        }
        if (canRemove) {
            IconButton(onClick = onRemove) {
                Icon(
                    imageVector = Icons.Filled.Delete,
                    contentDescription = "Remove ${item.name}"
                )
            }
        }
    }
}

/** Picks an item out of the catalog and how many of it to put in the vehicle. */
@Composable
private fun AddVehicleItemDialog(
    templates: Collection<ItemTemplate>,
    onDismiss: () -> Unit,
    onConfirm: (templateId: Int, quantity: Int) -> Unit,
) {
    var selected by remember { mutableStateOf<ItemTemplate?>(null) }
    var quantity by remember { mutableStateOf("1") }

    val template = selected
    val quantityValue = quantity.toIntOrNull()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Item") },
        text = {
            Column {
                ItemTemplatePicker(
                    templates = templates,
                    selected = template,
                    onSelect = { selected = it }
                )
                OutlinedTextField(
                    value = quantity,
                    onValueChange = { quantity = it },
                    label = { Text("Quantity") }
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    // Guarded by `enabled`, but re-checked so the smart casts hold without `!!`.
                    if (template != null && quantityValue != null) {
                        onConfirm(template.id, quantityValue)
                    }
                },
                enabled = template != null && quantityValue != null && quantityValue >= 1
            ) {
                Text("Add")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Preview
@Composable
fun VehicleScreenPreview() {
    FalloutAppTheme {
        VehicleScreen(
            state = VehicleUiState(
                id = "preview-truck",
                name = "Rusty Truck",
                description = "One working headlight.",
                currentLoad = 7,
                maxLoad = 20,
                items = listOf(
                    StoredItemUiState(name = "Computer", count = null, load = 3),
                    StoredItemUiState(name = "Caps", count = 80, load = 2),
                    StoredItemUiState(name = "Doctor's Bag", count = null, load = 2)
                )
            ),
            message = "Added 80 Caps.",
            canAddItems = true,
            canRemoveItems = true
        )
    }
}
