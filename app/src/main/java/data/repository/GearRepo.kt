package data.repository

import data.model.GameGearResponse
import data.network.RetrofitClient

class GearRepo {
    suspend fun getInventory(): GameGearResponse? {
        return try {
            RetrofitClient.instance.getInventory()
        } catch (e: Exception) {
            null
        }
    }
}
