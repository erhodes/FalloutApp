package com.erhodes.falloutapp.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.erhodes.falloutapp.model.ItemTemplate
import com.erhodes.falloutapp.ui.theme.Dimens

/** How many search matches the picker lists, so the whole catalog can't fill a dialog. */
private const val MAX_TEMPLATE_MATCHES = 40

/**
 * Searches the item catalog and lets the user pick one template, for any dialog that adds items -
 * a store's stock, a vehicle's cargo.
 *
 * The search text is the picker's own business; the selection is hoisted so the dialog can enable
 * its confirm button and read the choice.
 */
@Composable
internal fun ItemTemplatePicker(
    templates: Collection<ItemTemplate>,
    selected: ItemTemplate?,
    onSelect: (ItemTemplate) -> Unit,
) {
    var search by remember { mutableStateOf("") }
    val matches = templates
        .filter { it.name.contains(search, ignoreCase = true) }
        .sortedBy { it.name }
        .take(MAX_TEMPLATE_MATCHES)

    OutlinedTextField(
        value = search,
        onValueChange = { search = it },
        label = { Text("Search items") }
    )
    Column(
        modifier = Modifier
            .heightIn(max = 160.dp)
            .verticalScroll(rememberScrollState())
    ) {
        if (matches.isEmpty()) {
            Text(
                text = "No matching items.",
                style = MaterialTheme.typography.bodyMedium
            )
        }
        matches.forEach { candidate ->
            val isSelected = candidate.id == selected?.id
            Text(
                text = candidate.name,
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        if (isSelected) MaterialTheme.colorScheme.primaryContainer
                        else Color.Transparent
                    )
                    .clickable { onSelect(candidate) }
                    .padding(Dimens.paddingSmall)
            )
        }
    }
}
