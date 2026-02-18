package com.prangroup.mis.rele_service.warranty

import com.google.gson.JsonObject
import com.prgmis.libservice.models.WarrantyItemResponse
import com.prgmis.libservice.utils.ServiceClient
import com.prgmis.libservice.utils.ServiceClientMain
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn

object WarrantyRepo {
    suspend fun checkWarranty(
        barcode: String,
        orgCode: String,
    ): kotlinx.coroutines.flow.Flow<WarrantyItemResponse> = flow {
        emit(ServiceClient.api.checkWarranty(barcode, orgCode))
    }.flowOn(Dispatchers.IO)

    suspend fun activateWarranty(
        hashMap: HashMap<String, String>,
        orgCode: String
    ): kotlinx.coroutines.flow.Flow<JsonObject> = flow {
        emit(ServiceClient.api.activateWarranty(hashMap, orgCode))
    }.flowOn(Dispatchers.IO)
}