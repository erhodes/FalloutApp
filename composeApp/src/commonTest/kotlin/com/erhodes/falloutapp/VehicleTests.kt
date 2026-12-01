package com.erhodes.falloutapp

import com.erhodes.falloutapp.model.campaign.BasicFeature
import com.erhodes.falloutapp.model.campaign.BasicLocation
import com.erhodes.falloutapp.model.campaign.Settlement
import com.erhodes.falloutapp.model.campaign.Vehicle
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertSame
import kotlin.test.assertTrue

class VehicleTests {

    @Test
    fun moveToTransfersVehicleBetweenLocations() {
        val well = BasicFeature("Water Well")
        val vertibird = Vehicle("Vertibird")
        val from = Settlement("Honeywell", features = mutableListOf(well, vertibird))
        val to = BasicLocation("The Wastes")

        assertTrue(vertibird.moveTo(from, to))

        assertEquals(listOf(well), from.features.toList())
        assertEquals(1, to.features.size)
        assertSame(vertibird, to.features[0])
    }

    @Test
    fun moveToAppendsToExistingFeatures() {
        val vertibird = Vehicle("Vertibird")
        val existing = BasicFeature("Crater")
        val from = BasicLocation("Honeywell", features = mutableListOf(vertibird))
        val to = BasicLocation("The Wastes", features = mutableListOf(existing))

        assertTrue(vertibird.moveTo(from, to))

        assertEquals(listOf(existing, vertibird), to.features.toList())
    }

    @Test
    fun moveToFailsWhenVehicleIsNotInSource() {
        val vertibird = Vehicle("Vertibird")
        val from = BasicLocation("Honeywell")
        val to = BasicLocation("The Wastes")

        assertFalse(vertibird.moveTo(from, to))

        assertTrue(from.features.isEmpty())
        assertTrue(to.features.isEmpty())
    }

    @Test
    fun moveToSameLocationChangesNothing() {
        val vertibird = Vehicle("Vertibird")
        val well = BasicFeature("Water Well")
        val location = BasicLocation("Honeywell", features = mutableListOf(vertibird, well))

        assertFalse(vertibird.moveTo(location, location))

        assertEquals(listOf(vertibird, well), location.features.toList())
    }
}
