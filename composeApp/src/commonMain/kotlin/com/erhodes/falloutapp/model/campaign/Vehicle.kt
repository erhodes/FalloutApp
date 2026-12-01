package com.erhodes.falloutapp.model.campaign

import com.erhodes.falloutapp.model.ItemContainer
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

/**
 * A feature that can travel: unlike any other [Feature], the GM can move a vehicle from one
 * [Location] to another, taking whatever is in its [storage] along with it.
 */
@OptIn(ExperimentalUuidApi::class)
@Serializable
@SerialName("vehicle")
class Vehicle(
    override var name: String,
    override var description: String = "",
    override val id: String = Uuid.random().toString(),
    /** Cargo. Defaulted so vehicles saved before storage existed load with an empty hold. */
    val storage: ItemContainer = ItemContainer(maxLoad = DEFAULT_STORAGE_LOAD),
) : Feature() {

    companion object {
        /** How much a new vehicle can carry until the GM changes it. */
        const val DEFAULT_STORAGE_LOAD = 20
    }

    /**
     * Takes this vehicle out of [from]'s features and adds it to [to]'s.
     *
     * Returns false without changing anything when the vehicle isn't actually in [from], or when
     * [from] and [to] are the same location - removing and re-adding would only shuffle it to the
     * end of the list.
     */
    fun moveTo(from: Location, to: Location): Boolean {
        if (from.id == to.id) return false
        if (!from.features.remove(this)) return false
        to.features.add(this)
        return true
    }
}
