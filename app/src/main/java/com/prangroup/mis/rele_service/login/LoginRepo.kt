package com.prangroup.mis.rele_service.login

import com.prgmis.libservice.models.UserResponse
import com.prgmis.libservice.utils.ServiceClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn

object LoginRepo {
    /*suspend fun login(
        common: Common
    ): kotlinx.coroutines.flow.Flow<UserResponse> = flow {
        emit(ServiceClient2.api.login(common))
    }.flowOn(Dispatchers.IO)*/

    suspend fun login(
        map: Map<String, String>
    ): kotlinx.coroutines.flow.Flow<UserResponse> = flow {
        emit(ServiceClient.api.login(map))
    }.flowOn(Dispatchers.IO)

}