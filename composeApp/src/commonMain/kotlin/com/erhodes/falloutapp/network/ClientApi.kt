package com.erhodes.falloutapp.network

import com.erhodes.falloutapp.data.EnemyDataSource
import com.erhodes.falloutapp.model.Encounter
import com.erhodes.falloutapp.model.PlayerCharacter
import com.erhodes.falloutapp.model.User
import com.erhodes.falloutapp.model.campaign.Campaign
import com.erhodes.falloutapp.model.campaign.CampaignSummary
import com.erhodes.falloutapp.model.campaign.BasicLocation
import com.erhodes.falloutapp.model.campaign.Location
import com.erhodes.falloutapp.util.AppLogger
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType

/**
 * This class actually sends the data to the server and processes the response.
 */
class ClientApi(private val httpClient: HttpClient) {

    suspend fun login(user: User): Boolean {
        AppLogger.d("Eric","sending login $user")
        val httpResponse = httpClient.post("/users") {
            contentType(ContentType.Application.Json)
            setBody(user)
        }
        AppLogger.d("Eric"," got response $httpResponse")
        return httpResponse.status.value in 200..299
    }

    suspend fun syncCharacters(characters: List<PlayerCharacter>): List<PlayerCharacter> {
        AppLogger.d("Eric","sending characters ${characters.size}")

        val httpResponse = httpClient.post("/characters") {
            contentType(ContentType.Application.Json)
            setBody(characters)
        }
        AppLogger.d("Eric"," got response $httpResponse")
        if (httpResponse.status.value in 200..299) {
            val characters = httpResponse.body<List<PlayerCharacter>>()

            return characters
        } else {
            return ArrayList()
        }
    }

    suspend fun joinCampaign(character: PlayerCharacter): Boolean {
        AppLogger.d("Eric","joining campaign with ${character.name}")

        val httpResponse = httpClient.post("/campaign") {
            contentType(ContentType.Application.Json)
            setBody(character)
        }
        AppLogger.d("Eric"," got response $httpResponse")
        return httpResponse.status.value in 200..299
    }

    suspend fun getCampaignData(): Campaign {
        val httpResponse = httpClient.get("/campaign") {
            contentType(ContentType.Application.Json)
        }
        AppLogger.d("Eric"," got response $httpResponse")
        if (httpResponse.status.value in 200..299) {
            val campaign = httpResponse.body<CampaignSummary>()

            return Campaign(campaign.name, campaign.id)
        } else {
            return Campaign("ERROR", "")
        }
    }

    suspend fun getActiveEncounter(): Encounter {
        AppLogger.d("Eric","getting active encounter")

        val httpResponse = httpClient.get("/encounters") {
            contentType(ContentType.Application.Json)
        }

        AppLogger.d("Eric", "got response $httpResponse")
        if (httpResponse.status.value in 200..299) {
            val encounter = httpResponse.body<Encounter>()
            EnemyDataSource.restore(encounter) // actions aren't serialized; rebuild them

            return encounter
        } else {
            return Encounter("ERROR")
        }
    }

    /**
     * Asks the server to sell the player one of a store's stock entries.
     *
     * Anything short of a 2xx is reported as [StorePurchaseOutcome.ERROR] rather than thrown: the
     * player hasn't been charged in that case, since the server only persists a sale it completed.
     */
    suspend fun purchaseFromStore(request: StorePurchaseRequest): StorePurchaseResponse {
        AppLogger.d("Eric", "buying entry ${request.entryIndex} from store ${request.storeId}")

        val httpResponse = httpClient.post("/campaign/store/purchase") {
            contentType(ContentType.Application.Json)
            setBody(request)
        }

        AppLogger.d("Eric", "got response $httpResponse")
        return if (httpResponse.status.value in 200..299) {
            httpResponse.body<StorePurchaseResponse>()
        } else {
            StorePurchaseResponse(
                outcome = StorePurchaseOutcome.ERROR,
                message = "The store didn't answer."
            )
        }
    }

    /**
     * Asks the server to put new items into a vehicle at the campaign's current location. Anything
     * short of a 2xx is reported as an unsuccessful response rather than thrown.
     */
    suspend fun addItemToVehicle(request: VehicleAddItemRequest): VehicleAddItemResponse {
        AppLogger.d("Eric", "adding ${request.quantity} of ${request.templateId} to vehicle ${request.vehicleId}")

        val httpResponse = httpClient.post("/campaign/vehicle/add") {
            contentType(ContentType.Application.Json)
            setBody(request)
        }

        AppLogger.d("Eric", "got response $httpResponse")
        return if (httpResponse.status.value in 200..299) {
            httpResponse.body<VehicleAddItemResponse>()
        } else {
            VehicleAddItemResponse(success = false, message = "The server didn't answer.")
        }
    }

    suspend fun getActiveLocation(): Location {
        AppLogger.d("Eric","getting active location")

        val httpResponse = httpClient.get("/campaign/location") {
            contentType(ContentType.Application.Json)
        }

        AppLogger.d("Eric", "got response $httpResponse")
        if (httpResponse.status.value in 200..299) {
            val location = httpResponse.body<Location>()

            return location
        } else {
            return BasicLocation("ERROR")
        }
    }
}
