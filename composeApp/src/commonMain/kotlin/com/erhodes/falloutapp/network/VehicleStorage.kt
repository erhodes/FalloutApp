package com.erhodes.falloutapp.network

import com.erhodes.falloutapp.model.campaign.Location
import kotlinx.serialization.Serializable

/**
 * A player's request to put [quantity] new items made from [templateId] into a vehicle at the
 * campaign's current location. The server owns the location, so it decides whether they fit.
 */
@Serializable
class VehicleAddItemRequest(
    val vehicleId: String,
    val templateId: Int,
    val quantity: Int,
)

/**
 * What the server did about a [VehicleAddItemRequest].
 *
 * [success] is true when at least one item went in - a partial fit still changed the vehicle, and
 * [message] says how much made it. [location] is the location as the server now holds it, so the
 * player's screen shows the new cargo without a second round trip.
 */
@Serializable
class VehicleAddItemResponse(
    val success: Boolean,
    val message: String,
    val location: Location? = null,
)

/**
 * Describes how an add to a container went, so the GM's screen and the server's reply to a player
 * word it the same way.
 */
fun describeItemsAdded(itemName: String, requested: Int, added: Int): String = when {
    added == 0 -> "Not enough room for $itemName."
    added < requested -> "Only $added of $requested $itemName fit."
    else -> "Added $added $itemName."
}
