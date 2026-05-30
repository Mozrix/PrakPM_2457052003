package data.network

import data.model.GameGearResponse
import retrofit2.http.GET

interface Service {
    @GET("brand.json")
    suspend fun getInventory(): GameGearResponse
}
