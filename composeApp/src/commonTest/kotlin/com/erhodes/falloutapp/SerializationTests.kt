package com.erhodes.falloutapp

import com.erhodes.falloutapp.data.DataManager
import com.erhodes.falloutapp.data.EnemyDataSource
import com.erhodes.falloutapp.data.ItemDataSource
import com.erhodes.falloutapp.model.BasicItem
import com.erhodes.falloutapp.model.Character
import com.erhodes.falloutapp.model.Encounter
import com.erhodes.falloutapp.model.Enemy
import com.erhodes.falloutapp.model.ItemContainer
import com.erhodes.falloutapp.model.PlayerCharacter
import com.erhodes.falloutapp.model.StackableItem
import com.erhodes.falloutapp.model.Weapon
import com.erhodes.falloutapp.model.condition.Condition
import com.erhodes.falloutapp.model.condition.ConditionTemplate
import com.erhodes.falloutapp.model.condition.ScalableCondition
import com.erhodes.falloutapp.model.campaign.BasicFeature
import com.erhodes.falloutapp.model.campaign.Location
import com.erhodes.falloutapp.model.campaign.Settlement
import com.erhodes.falloutapp.model.campaign.StockEntry
import com.erhodes.falloutapp.model.campaign.Store
import com.erhodes.falloutapp.model.campaign.Vehicle
import com.erhodes.falloutapp.network.StorePurchaseOutcome
import com.erhodes.falloutapp.network.StorePurchaseRequest
import com.erhodes.falloutapp.network.StorePurchaseResponse
import com.erhodes.falloutapp.network.VehicleAddItemRequest
import com.erhodes.falloutapp.network.VehicleAddItemResponse
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNotEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class SerializationTests {
    val json: Json = Json {
        serializersModule = DataManager.serializerModule
        ignoreUnknownKeys = true
        classDiscriminator = "type"
    }

    @Test
    fun serializeCondition() {
        val cond = Condition.buildNewCondition(ConditionTemplate.Burning)
        val jsonString = json.encodeToString<Condition>(cond)
        println(jsonString)

        val deserialized = json.decodeFromString<Condition>(jsonString) as ScalableCondition
        println("${deserialized.count}")
    }

    @Test
    fun serializeEncounter() {
        val encounter = Encounter("Battle")
        val psycho = EnemyDataSource.RAIDER_PSYCHO.create()
        val bob = PlayerCharacter("Bob")
        encounter.addCharacter(psycho)
        encounter.addCharacter(bob)

        val jsonString = json.encodeToString<Encounter>(encounter)
        println(jsonString)

        val deserialized = json.decodeFromString<Encounter>(jsonString)
        println(deserialized.name)
    }

    /**
     * Locations are stored as a JSON blob encoded against the sealed base, so a Settlement has to
     * come back as a Settlement with its own fields intact.
     */
    @Test
    fun serializeSettlement() {
        val settlement = Settlement(
            name = "Honeywell",
            description = "A walled farming town.",
            food = 4,
            population = 12
        )

        val jsonString = json.encodeToString<Location>(settlement)
        println(jsonString)

        val deserialized = json.decodeFromString<Location>(jsonString)
        assertIs<Settlement>(deserialized)
        assertEquals(settlement.id, deserialized.id)
        assertEquals("Honeywell", deserialized.name)
        assertEquals("A walled farming town.", deserialized.description)
        assertEquals(4, deserialized.food)
        assertEquals(12, deserialized.population)
    }

    /**
     * Features live inside the location blob, so each one has to carry its own "type" discriminator
     * and come back as its own subclass.
     */
    @Test
    fun serializeLocationFeatures() {
        val well = BasicFeature(name = "Water Well", description = "Hand-cranked, brackish.")
        val trader = Store(name = "Mo's Trading Post", description = "Buys scrap, sells ammo.")
        val vertibird = Vehicle(name = "Vertibird", description = "Patched rotors.")
        vertibird.storage.add(
            StackableItem(ItemDataSource.getItemTemplateById(ItemDataSource.ID_CAPS), 40)
        )
        val settlement = Settlement(
            name = "Honeywell",
            description = "A walled farming town.",
            features = mutableListOf(well, trader, vertibird)
        )

        val jsonString = json.encodeToString<Location>(settlement)
        println(jsonString)

        val deserialized = json.decodeFromString<Location>(jsonString)
        assertIs<Settlement>(deserialized)
        assertEquals(3, deserialized.features.size)

        val deserializedWell = deserialized.features[0]
        assertIs<BasicFeature>(deserializedWell)
        assertEquals(well.id, deserializedWell.id)
        assertEquals("Water Well", deserializedWell.name)
        assertEquals("Hand-cranked, brackish.", deserializedWell.description)

        val deserializedTrader = deserialized.features[1]
        assertIs<Store>(deserializedTrader)
        assertEquals(trader.id, deserializedTrader.id)
        assertEquals("Mo's Trading Post", deserializedTrader.name)

        val deserializedVertibird = deserialized.features[2]
        assertIs<Vehicle>(deserializedVertibird)
        assertEquals(vertibird.id, deserializedVertibird.id)
        assertEquals("Vertibird", deserializedVertibird.name)
        assertEquals("Patched rotors.", deserializedVertibird.description)
        assertEquals(Vehicle.DEFAULT_STORAGE_LOAD, deserializedVertibird.storage.maxLoad)
        val cargo = deserializedVertibird.storage.items.single()
        assertIs<StackableItem>(cargo)
        assertEquals(ItemDataSource.ID_CAPS, cargo.template.id)
        assertEquals(40, cargo.count)
    }

    /**
     * An ItemContainer holds Items through the polymorphic Item interface, so each one has to come
     * back as its own subtype with its own state.
     */
    @Test
    fun serializeItemContainer() {
        val container = ItemContainer(maxLoad = 12)
        container.add(BasicItem(ItemDataSource.getItemTemplateById(ItemDataSource.ID_BATTLE_STANDARD)))
        container.add(Weapon(ItemDataSource.getItemTemplateById(ItemDataSource.ID_ASSAULT_RIFLE), 7))
        container.add(StackableItem(ItemDataSource.getItemTemplateById(ItemDataSource.ID_PARTS), 13))

        val jsonString = json.encodeToString(container)
        println(jsonString)

        val deserialized = json.decodeFromString<ItemContainer>(jsonString)
        assertEquals(12, deserialized.maxLoad)
        assertEquals(3, deserialized.items.size)
        assertEquals(container.currentLoad, deserialized.currentLoad)

        val standard = deserialized.items[0]
        assertIs<BasicItem>(standard)
        assertEquals(ItemDataSource.ID_BATTLE_STANDARD, standard.template.id)

        val rifle = deserialized.items[1]
        assertIs<Weapon>(rifle)
        assertEquals(ItemDataSource.ID_ASSAULT_RIFLE, rifle.template.id)
        assertEquals(7, rifle.ammo)

        val parts = deserialized.items[2]
        assertIs<StackableItem>(parts)
        assertEquals(ItemDataSource.ID_PARTS, parts.template.id)
        assertEquals(13, parts.count)
    }

    /** A player's vehicle add and the server's reply cross the wire, the reply carrying a location. */
    @Test
    fun serializeVehicleAddItemMessages() {
        val request = VehicleAddItemRequest(vehicleId = "truck", templateId = ItemDataSource.ID_CAPS, quantity = 30)
        val decodedRequest = json.decodeFromString<VehicleAddItemRequest>(json.encodeToString(request))
        assertEquals("truck", decodedRequest.vehicleId)
        assertEquals(ItemDataSource.ID_CAPS, decodedRequest.templateId)
        assertEquals(30, decodedRequest.quantity)

        val truck = Vehicle(name = "Truck")
        truck.storage.add(StackableItem(ItemDataSource.getItemTemplateById(ItemDataSource.ID_CAPS), 30))
        val response = VehicleAddItemResponse(
            success = true,
            message = "Added 30 Caps.",
            location = Settlement(name = "Honeywell", features = mutableListOf(truck))
        )
        val decodedResponse = json.decodeFromString<VehicleAddItemResponse>(json.encodeToString(response))
        assertTrue(decodedResponse.success)
        assertEquals("Added 30 Caps.", decodedResponse.message)
        val decodedTruck = decodedResponse.location?.features?.single()
        assertIs<Vehicle>(decodedTruck)
        val cargo = decodedTruck.storage.items.single()
        assertIs<StackableItem>(cargo)
        assertEquals(30, cargo.count)

        // A refusal carries no location.
        val refusal = VehicleAddItemResponse(success = false, message = "Not enough room for Caps.")
        assertNull(json.decodeFromString<VehicleAddItemResponse>(json.encodeToString(refusal)).location)
    }

    /** Vehicles saved before storage existed have no "storage" key; they get an empty default hold. */
    @Test
    fun deserializeVehicleWithoutStorage() {
        val legacy = """{"type":"basic_location","name":"Wastes","id":"legacy-wastes","features":[{"type":"vehicle","name":"Truck","id":"legacy-truck"}]}"""

        val deserialized = json.decodeFromString<Location>(legacy)
        val truck = deserialized.features.single()
        assertIs<Vehicle>(truck)
        assertEquals(Vehicle.DEFAULT_STORAGE_LOAD, truck.storage.maxLoad)
        assertTrue(truck.storage.items.isEmpty())
    }

    /** Rows written before features existed have no "features" key; they must still decode. */
    @Test
    fun deserializeLocationWithoutFeatures() {
        val legacy = """{"type":"settlement","name":"Stillwater","description":"","food":2,"population":3,"id":"legacy-stillwater"}"""

        val deserialized = json.decodeFromString<Location>(legacy)
        assertIs<Settlement>(deserialized)
        assertEquals("Stillwater", deserialized.name)
        assertEquals(0, deserialized.features.size)
    }

    /**
     * A Store's stock is persisted inside the location blob, and an ItemTemplate serializes as its
     * catalog id, so the stock has to come back pointing at the same templates with its numbers
     * intact.
     */
    @Test
    fun serializeStoreStock() {
        val store = Store(name = "Mo's Trading Post")
        store.stock.add(
            StockEntry(
                template = ItemDataSource.getItemTemplateById(ItemDataSource.ID_ASSAULT_RIFLE),
                quantity = 3,
                price = 120
            )
        )
        store.stock.add(
            StockEntry(
                template = ItemDataSource.getItemTemplateById(ItemDataSource.ID_CAPS),
                quantity = 0,
                price = 1
            )
        )
        val settlement = Settlement(name = "Honeywell", features = mutableListOf(store))

        val jsonString = json.encodeToString<Location>(settlement)
        println(jsonString)

        val deserialized = json.decodeFromString<Location>(jsonString)
        assertIs<Settlement>(deserialized)
        val deserializedStore = deserialized.features.single()
        assertIs<Store>(deserializedStore)
        assertEquals(2, deserializedStore.stock.size)

        val rifle = deserializedStore.stock[0]
        assertEquals(ItemDataSource.ID_ASSAULT_RIFLE, rifle.template.id)
        assertEquals(3, rifle.quantity)
        assertEquals(120, rifle.price)

        // An entry sold out to zero is kept, so the store still lists what it carries.
        val caps = deserializedStore.stock[1]
        assertEquals(ItemDataSource.ID_CAPS, caps.template.id)
        assertEquals(0, caps.quantity)
        assertEquals(1, caps.price)
    }

    /**
     * A character's id has to survive the trip, not be re-minted on arrival. The default is
     * `Uuid.random()`, so a decode that failed to read the stored value would still produce a
     * perfectly valid-looking id - just a different one every load. Asserting equality with the
     * original is the only thing that catches that.
     */
    @Test
    fun serializeCharacterId() {
        val bob = PlayerCharacter("Bob")
        val psycho = EnemyDataSource.RAIDER_PSYCHO.create()

        val bobJson = json.encodeToString<Character>(bob)
        println(bobJson)
        val decodedBob = json.decodeFromString<Character>(bobJson)
        assertIs<PlayerCharacter>(decodedBob)
        assertEquals(bob.id, decodedBob.id)

        // Enemies are the case the id exists for: ownerId is blank for every one of them.
        val psychoJson = json.encodeToString<Character>(psycho)
        val decodedPsycho = json.decodeFromString<Character>(psychoJson)
        assertIs<Enemy>(decodedPsycho)
        assertEquals(psycho.id, decodedPsycho.id)
        assertEquals("", decodedPsycho.ownerId)
    }

    /**
     * Two enemies built from the same factory are identical in every other field, so distinct ids
     * are the whole point - and they have to stay distinct through an encounter round trip.
     */
    @Test
    fun identicalEnemiesKeepDistinctIds() {
        val first = EnemyDataSource.RAIDER_PSYCHO.create()
        val second = EnemyDataSource.RAIDER_PSYCHO.create()
        assertNotEquals(first.id, second.id)
        assertEquals(first.name, second.name)

        val encounter = Encounter("Ambush")
        encounter.addCharacter(first)
        encounter.addCharacter(second)

        val deserialized = json.decodeFromString<Encounter>(json.encodeToString(encounter))
        assertEquals(2, deserialized.characters.size)
        assertEquals(first.id, deserialized.characters[0].id)
        assertEquals(second.id, deserialized.characters[1].id)
        assertNotEquals(deserialized.characters[0].id, deserialized.characters[1].id)
    }

    /**
     * A player's purchase request carries their whole character over the wire, so the character has
     * to survive the trip - including the caps stack the server is about to spend from.
     */
    @Test
    fun serializeStorePurchaseRequest() {
        val bob = PlayerCharacter("Bob")
        bob.addItemToInventory(
            StackableItem(ItemDataSource.getItemTemplateById(ItemDataSource.ID_CAPS), 40)
        )
        val request = StorePurchaseRequest(
            storeId = "store-mo",
            entryIndex = 2,
            character = bob
        )

        val jsonString = json.encodeToString(request)
        println(jsonString)

        val deserialized = json.decodeFromString<StorePurchaseRequest>(jsonString)
        assertEquals("store-mo", deserialized.storeId)
        assertEquals(2, deserialized.entryIndex)
        assertEquals("Bob", deserialized.character.name)
        assertEquals(40, deserialized.character.countStackable(ItemDataSource.ID_CAPS))
    }

    /**
     * The response carries the location back so the player sees the decremented stock. It is typed
     * as the sealed base, so it needs its "type" discriminator the same way a stored location does.
     */
    @Test
    fun serializeStorePurchaseResponse() {
        val store = Store(name = "Mo's Trading Post")
        store.stock.add(
            StockEntry(
                template = ItemDataSource.getItemTemplateById(ItemDataSource.ID_ASSAULT_RIFLE),
                quantity = 2,
                price = 120
            )
        )
        val response = StorePurchaseResponse(
            outcome = StorePurchaseOutcome.SUCCESS,
            message = "Bought Assault Rifle for 120 caps.",
            templateId = ItemDataSource.ID_ASSAULT_RIFLE,
            price = 120,
            location = Settlement(name = "Honeywell", features = mutableListOf(store))
        )

        val jsonString = json.encodeToString(response)
        println(jsonString)

        val deserialized = json.decodeFromString<StorePurchaseResponse>(jsonString)
        assertEquals(StorePurchaseOutcome.SUCCESS, deserialized.outcome)
        assertEquals("Bought Assault Rifle for 120 caps.", deserialized.message)
        assertEquals(ItemDataSource.ID_ASSAULT_RIFLE, deserialized.templateId)
        assertEquals(120, deserialized.price)

        val location = deserialized.location
        assertIs<Settlement>(location)
        val deserializedStore = location.features.single()
        assertIs<Store>(deserializedStore)
        assertEquals(2, deserializedStore.stock.single().quantity)
    }

    /** A refusal carries no item and no location, so the optional fields must decode as absent. */
    @Test
    fun serializeStorePurchaseRefusal() {
        val response = StorePurchaseResponse(
            outcome = StorePurchaseOutcome.INSUFFICIENT_CAPS,
            message = "Assault Rifle costs 120 caps, and you have 40."
        )

        val jsonString = json.encodeToString(response)
        println(jsonString)

        val deserialized = json.decodeFromString<StorePurchaseResponse>(jsonString)
        assertEquals(StorePurchaseOutcome.INSUFFICIENT_CAPS, deserialized.outcome)
        assertEquals("Assault Rifle costs 120 caps, and you have 40.", deserialized.message)
        assertNull(deserialized.location)
    }
}
