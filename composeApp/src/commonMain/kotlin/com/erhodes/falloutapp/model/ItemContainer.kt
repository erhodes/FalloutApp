package com.erhodes.falloutapp.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Holds [Item]s up to a maximum total load - a vehicle's cargo, and anything else that stores items
 * later on.
 *
 * Load is always summed from the contents rather than tracked alongside them, so it can't drift
 * out of step the way a separately maintained weight total can. That also keeps it out of the
 * serialized form: only [maxLoad] and the items are persisted.
 *
 * Every mutation either happens in full or returns a failure without changing anything.
 */
@Serializable
class ItemContainer(
    /** The most total load this container will accept. Lowering it never evicts anything. */
    var maxLoad: Int,
    @SerialName("items")
    private val contents: MutableList<Item> = mutableListOf(),
) {
    /** What the container holds, read-only - go through [add] and [remove] to change it. */
    val items: List<Item> get() = contents

    val currentLoad: Int get() = contents.sumOf { it.load }

    val remainingLoad: Int get() = maxLoad - currentLoad

    /** Whether [add] would accept [item], without adding it. */
    fun canAdd(item: Item): Boolean = loadAfterAdding(item)?.let { it <= maxLoad } ?: false

    /**
     * Puts [item] in the container. Returns false, changing nothing, if it wouldn't fit.
     *
     * A [StackableItem] whose template is already here is merged into the existing stack rather
     * than added alongside it, so the container never holds two stacks of the same thing. In that
     * case [item] itself is not stored; only its count is taken.
     */
    fun add(item: Item): Boolean {
        if (!canAdd(item)) return false
        val existing = existingStackFor(item)
        if (existing != null) {
            existing.count += (item as StackableItem).count
        } else {
            contents.add(item)
        }
        return true
    }

    /**
     * Adds [quantity] brand-new items made from [template], and returns how many went in.
     *
     * A stackable goes in as a single stack, so it's all or nothing. Anything else goes in one item
     * at a time and stops at the first that doesn't fit, keeping the ones that did - the return
     * value tells the caller whether that happened. Nothing is added when [quantity] is below 1.
     */
    fun addNew(template: ItemTemplate, quantity: Int): Int {
        if (quantity < 1) return 0
        if (template is StackableItemTemplate) {
            return if (add(StackableItem(template, quantity))) quantity else 0
        }
        var added = 0
        while (added < quantity && add(template.createItem())) {
            added++
        }
        return added
    }

    /** Takes [item] out of the container. Returns false if it wasn't in here. */
    fun remove(item: Item): Boolean {
        // By identity, like Character's inventory: two items of the same template are still
        // different items.
        val index = contents.indexOfFirst { it === item }
        if (index < 0) return false
        contents.removeAt(index)
        return true
    }

    /**
     * Takes [quantity] out of [stack] and returns them as their own stack, for handing to whoever
     * is taking them.
     *
     * Taking the whole stack removes and returns [stack] itself. Returns null, changing nothing, if
     * [stack] isn't in this container or [quantity] isn't between 1 and its count.
     */
    fun removeQuantity(stack: StackableItem, quantity: Int): StackableItem? {
        if (contents.none { it === stack }) return null
        if (quantity < 1 || quantity > stack.count) return null
        if (quantity == stack.count) {
            remove(stack)
            return stack
        }
        stack.count -= quantity
        return StackableItem(stack.template, quantity)
    }

    /**
     * The container's load if [item] were added, or null if it can't be added at all (it's
     * already in here). Shared by [canAdd] and [add] so the check and the change can't disagree.
     */
    private fun loadAfterAdding(item: Item): Int? {
        if (contents.any { it === item }) return null
        val existing = existingStackFor(item)
        if (existing != null) {
            // Stack load is rounded up per stack, so the merged load isn't simply the sum of the
            // two loads - work it out from the combined count.
            val merged = StackableItem(existing.template, existing.count + (item as StackableItem).count)
            return currentLoad - existing.load + merged.load
        }
        return currentLoad + item.load
    }

    private fun existingStackFor(item: Item): StackableItem? {
        if (item !is StackableItem) return null
        return contents
            .filterIsInstance<StackableItem>()
            .firstOrNull { it.template.id == item.template.id }
    }
}
