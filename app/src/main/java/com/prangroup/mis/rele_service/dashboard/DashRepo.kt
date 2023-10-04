package com.prangroup.mis.rele_service.dashboard

import com.prgmis.libservice.models.DepotResponse
import com.prgmis.libservice.utils.ServiceClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn

object DashRepo {
    suspend fun counter(
        userId: String
    ): kotlinx.coroutines.flow.Flow<DepotResponse> = flow {
        emit(ServiceClient.api.counter(userId))
    }.flowOn(Dispatchers.IO)

}