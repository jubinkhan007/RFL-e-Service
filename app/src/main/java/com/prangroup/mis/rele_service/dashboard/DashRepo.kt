package com.prangroup.mis.rele_service.dashboard

import com.prgmis.libservice.models.BillInfoResponse
import com.prgmis.libservice.models.DepotResponse
import com.prgmis.libservice.models.Status2
import com.prgmis.libservice.utils.ServiceClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn

object DashRepo {
    suspend fun counter(
        userId: String,
        type: String,
        orgCode: String,
    ): kotlinx.coroutines.flow.Flow<DepotResponse> = flow {
        emit(ServiceClient.api.counter(userId, type, orgCode))
    }.flowOn(Dispatchers.IO)

    suspend fun billInfo(
        ticketId: String, orgCode: String
    ): kotlinx.coroutines.flow.Flow<BillInfoResponse> = flow {
        emit(ServiceClient.api.billInfo(ticketId, orgCode))
    }.flowOn(Dispatchers.IO)

    suspend fun saveBillInfo(
        hashMap: HashMap<String, String>
    ): kotlinx.coroutines.flow.Flow<Status2> = flow {
        emit(ServiceClient.api.saveBillInfo(hashMap))
    }.flowOn(Dispatchers.IO)


}