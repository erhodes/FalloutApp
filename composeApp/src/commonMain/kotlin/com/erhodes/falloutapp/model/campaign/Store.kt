package com.erhodes.falloutapp.model.campaign

import com.erhodes.falloutapp.data.ItemDataSource
import com.erhodes.falloutapp.model.PlayerCharacter
import com.erhodes.falloutapp.model.createItem
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@OptIn(ExperimentalUuidApi::class)
@Serializable
@SerialName("store")
class Store(
    override var name: String,
    override var description: String = "",
    override val id: String = Uuid.random().toString(),
    /**
     * What this store sells. A `val` holding a mutable list: entries are added, removed and
     * restocked in place, the property itself is never reassigned.
     */
    val stock: MutableList<StockEntry> = mutableListOf(),
) : Feature() {

    /**
     * Sells one of [entry] to [character]: caps out of their inventory, the item into it, and the
     * entry's quantity down by one.
     *
     * Named for the direction of the transaction so `store.sellTo(buyer, entry)` can't be misread.
     * Both failures return before anything is mutated, so a refused sale leaves the character and
     * the store exactly as they were. An entry that runs out stays in [stock] at zero, so the store
     * still lists what it carries and raising the number restocks it.
     */
    fun sellTo(character: PlayerCharacter, entry: StockEntry): PurchaseResult {
        // Guard membership too: an entry from another store would decrement stock we don't own.
        if (entry !in stock || entry.quantity <= 0) return PurchaseResult.OutOfStock

        val available = character.countStackable(ItemDataSource.ID_CAPS)
        if (available < entry.price) {
            return PurchaseResult.InsufficientCaps(required = entry.price, available = available)
        }

        character.consumeStackable(ItemDataSource.ID_CAPS, entry.price)
        val item = entry.template.createItem()
        character.addItemToInventory(item)
        entry.quantity--
        return PurchaseResult.Success(item)
    }

    /**
     * Stocks the store with [defaultStock], so a GM setting up a new store doesn't have to add the
     * staples one at a time.
     *
     * An item the store already carries is topped up rather than listed twice, and keeps the price
     * the GM gave it; anything else is added at the default quantity and price.
     */
    fun addDefaultStock() {
        defaultStock().forEach { default ->
            val existing = stock.firstOrNull { it.template.id == default.template.id }
            if (existing != null) {
                existing.quantity += default.quantity
            } else {
                stock.add(default)
            }
        }
    }

    /** Puts [stock] in alphabetical order by item name, ignoring case. */
    fun sortStockByName() {
        stock.sortBy { it.template.name.lowercase() }
    }

    companion object {
        /**
         * What [addDefaultStock] adds. A function rather than a list so every call builds its own
         * entries: [StockEntry] is mutable, and a shared instance would let a sale in one store
         * drain the stock of every other.
         */
        fun defaultStock() = listOf(
            StockEntry(ItemDataSource.getItemTemplateById(ItemDataSource.ID_BULLETS), quantity = 40, price = 1),
            StockEntry(ItemDataSource.getItemTemplateById(ItemDataSource.ID_SHELLS), quantity = 40, price = 1),
            StockEntry(ItemDataSource.getItemTemplateById(ItemDataSource.ID_CELLS), quantity = 40, price = 1),
            StockEntry(ItemDataSource.getItemTemplateById(ItemDataSource.ID_RATIONS), quantity = 40, price = 4),
            StockEntry(ItemDataSource.getItemTemplateById(ItemDataSource.ID_RATIONS_IRRADIATED), quantity = 50, price = 2),
            StockEntry(ItemDataSource.getItemTemplateById(ItemDataSource.ID_PARTS), quantity = 50, price = 2),
            StockEntry(ItemDataSource.getItemTemplateById(ItemDataSource.ID_MEDICAL_SUPPLIES), quantity = 50, price = 2),
        )
    }
}
