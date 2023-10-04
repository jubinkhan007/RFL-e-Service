package com.prangroup.mis.rele_service.warranty

import com.google.gson.JsonObject
import com.prgmis.libservice.models.WarrantyItemResponse
import com.prgmis.libservice.utils.ServiceClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn

object WarrantyRepo {
    suspend fun checkWarranty(
        barcode: String
    ): kotlinx.coroutines.flow.Flow<WarrantyItemResponse> = flow {
        emit(ServiceClient.api.checkWarranty(barcode))
    }.flowOn(Dispatchers.IO)

    suspend fun activateWarranty(
       hashMap: HashMap<String, String>
    ): kotlinx.coroutines.flow.Flow<JsonObject> = flow {
        emit(ServiceClient.api.activateWarranty(hashMap))
    }.flowOn(Dispatchers.IO)
}