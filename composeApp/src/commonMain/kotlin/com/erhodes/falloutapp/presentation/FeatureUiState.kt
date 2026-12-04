package com.erhodes.falloutapp.presentation

import com.erhodes.falloutapp.model.StackableItem
import com.erhodes.falloutapp.model.campaign.BasicFeature
import com.erhodes.falloutapp.model.campaign.Feature
import com.erhodes.falloutapp.model.campaign.Store
import com.erhodes.falloutapp.model.campaign.Vehicle

/**
 * Mirrors the [Feature] hierarchy the way [LocationUiState] mirrors
 * [com.erhodes.falloutapp.model.campaign.Location], so a screen only sees the fields it displays.
 * Subclasses that grow their own fields get their own state class here.
 */
sealed interface FeatureUiState {
    val id: String
    val name: String
    val description: String

    /** Which subclass this came from, so a row can label itself without a `when`. */
    val type: FeatureType

    companion object {
        fun from(feature: Feature): FeatureUiState = when (feature) {
            is Store -> StoreUiState.from(feature)
            is Vehicle -> VehicleUiState.from(feature)
            is BasicFeature -> BasicFeatureUiState(
                id = feature.id,
                name = feature.name,
                description = feature.description
            )
        }
    }
}

/**
 * The [Feature] subclasses that can be created from the UI. The screen offers these as choices and
 * the ViewModel maps the chosen one back to a model class, so adding a subclass means adding an
 * entry here rather than teaching the screen about the model.
 */
enum class FeatureType(val label: String) {
    BASIC("Feature"),
    STORE("Store"),
    VEHICLE("Vehicle"),
}

data class BasicFeatureUiState(
    override val id: String,
    override val name: String,
    override val description: String,
) : FeatureUiState {
    override val type = FeatureType.BASIC
}

/**
 * A [Vehicle]: the GM's location screen offers to move it, and anyone can open it to see its cargo.
 */
data class VehicleUiState(
    override val id: String,
    override val name: String,
    override val description: String,
    val currentLoad: Int = 0,
    val maxLoad: Int = 0,
    val items: List<StoredItemUiState> = emptyList(),
) : FeatureUiState {
    override val type = FeatureType.VEHICLE

    companion object {
        fun from(vehicle: Vehicle): VehicleUiState = VehicleUiState(
            id = vehicle.id,
            name = vehicle.name,
            description = vehicle.description,
            currentLoad = vehicle.storage.currentLoad,
            maxLoad = vehicle.storage.maxLoad,
            items = vehicle.storage.items.map {
                StoredItemUiState(
                    name = it.name,
                    count = (it as? StackableItem)?.count,
                    load = it.load
                )
            }
        )
    }
}

/**
 * One item in a container, flattened for display. Addressed by its position in the list, the same
 * index-as-handle convention as [StockEntryUiState]; the indices match the model's because this is
 * rebuilt from it after every change.
 *
 * @param count how many are in the stack, or null for an item that isn't stackable.
 */
data class StoredItemUiState(
    val name: String,
    val count: Int?,
    val load: Int,
)

data class StoreUiState(
    override val id: String,
    override val name: String,
    override val description: String,
    val stock: List<StockEntryUiState> = emptyList(),
) : FeatureUiState {
    override val type = FeatureType.STORE

    companion object {
        fun from(store: Store): StoreUiState = StoreUiState(
            id = store.id,
            name = store.name,
            description = store.description,
            stock = store.stock.map {
                StockEntryUiState(
                    templateId = it.template.id,
                    name = it.template.name,
                    quantity = it.quantity,
                    price = it.price
                )
            }
        )
    }
}

/**
 * One line of a store's stock, flattened for display.
 *
 * A [com.erhodes.falloutapp.model.campaign.StockEntry] has no id of its own, so the screen addresses
 * an entry by its position in [StoreUiState.stock] - the same index-as-handle convention
 * `EncounterScreen` uses for enemies. The indices line up with the model list because this state is
 * rebuilt from it after every mutation.
 */
data class StockEntryUiState(
    val templateId: Int,
    val name: String,
    val quantity: Int,
    val price: Int,
)

/**
 * A character who can buy from a store, addressed by position the same way stock entries are.
 * [caps] is what they currently hold, so the screen can disable a purchase it knows will fail.
 */
data class BuyerUiState(
    val name: String,
    val caps: Int,
)
