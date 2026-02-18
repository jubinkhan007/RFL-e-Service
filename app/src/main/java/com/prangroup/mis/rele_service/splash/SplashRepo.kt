package com.prangroup.mis.rele_service.splash

import com.prgmis.libservice.models.AppVersionResponse
import com.prgmis.libservice.utils.Constant.PLUMBER_BASE_URL
import com.prgmis.libservice.utils.ServiceClientMain
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn

object SplashRepo {
    suspend fun checkAppVersion(): kotlinx.coroutines.flow.Flow<AppVersionResponse> = flow {
        emit(ServiceClientMain.create(PLUMBER_BASE_URL).api.checkAppVersion())
    }.flowOn(Dispatchers.IO)
}