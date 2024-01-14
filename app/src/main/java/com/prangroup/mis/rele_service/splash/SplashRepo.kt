package com.prangroup.mis.rele_service.splash

import com.prgmis.libservice.models.ErrorStatus
import com.prgmis.libservice.utils.ServiceClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn

object SplashRepo {
    suspend fun checkAppVersion(
        versionCode: String
    ): kotlinx.coroutines.flow.Flow<ErrorStatus> = flow {
        emit(ServiceClient.api.checkAppVersion(versionCode))
    }.flowOn(Dispatchers.IO)
}