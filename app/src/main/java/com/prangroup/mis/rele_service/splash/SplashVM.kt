package com.prangroup.mis.rele_service.splash

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.prgmis.libservice.models.AppVersionResponse
import com.prgmis.libservice.utils.ApiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

class SplashVM : ViewModel() {
    private val appVersionsResponseSF: MutableStateFlow<ApiState<AppVersionResponse>> =
        MutableStateFlow(ApiState.empty(null))
    val mAppVersionsResponseSF: StateFlow<ApiState<AppVersionResponse>> = appVersionsResponseSF

    fun checkAppVersion(
    ) = viewModelScope.launch {
        appVersionsResponseSF.value = ApiState.loading(null)
        SplashRepo.checkAppVersion().catch { e ->
            appVersionsResponseSF.value = ApiState.error(e.toString(), null)
        }.collect {
            appVersionsResponseSF.value = ApiState.success(it)
        }
    }
}