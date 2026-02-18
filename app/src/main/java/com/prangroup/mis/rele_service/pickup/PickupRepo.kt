package com.prangroup.mis.rele_service.pickup

import com.google.gson.JsonObject
import com.prgmis.libservice.models.PickupPendingResponse
import com.prgmis.libservice.models.PickupResponse
import com.prgmis.libservice.utils.ServiceClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn

object PickupRepo {
    suspend fun pkuPending(
        userId: String,
        orgCode: String
    ): kotlinx.coroutines.flow.Flow<PickupPendingResponse> = flow {
        emit(ServiceClient.api.pickupPending(userId, orgCode))
    }.flowOn(Dispatchers.IO)

    suspend fun pickups(
        ticketId: String,
        orgCode: String
    ): kotlinx.coroutines.flow.Flow<PickupResponse> = flow {
        emit(ServiceClient.api.pickups(ticketId, orgCode))
    }.flowOn(Dispatchers.IO)

    suspend fun sendPickup(
        map: Map<String, String>, orgCode: String, userId: String
    ): kotlinx.coroutines.flow.Flow<JsonObject> = flow {
        emit(ServiceClient.api.pickupApply(map, orgCode, userId))
    }.flowOn(Dispatchers.IO)

}