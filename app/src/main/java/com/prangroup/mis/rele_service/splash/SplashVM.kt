package com.prangroup.mis.rele_service.splash

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.prgmis.libservice.models.ErrorStatus
import com.prgmis.libservice.utils.ApiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

class SplashVM : ViewModel() {
    private val statusResponseSF: MutableStateFlow<ApiState<ErrorStatus>> =
        MutableStateFlow(ApiState.empty(null))
    val mStatusResponseSF: StateFlow<ApiState<ErrorStatus>> = statusResponseSF

    fun checkAppVersion(
        versionCode: String
    ) = viewModelScope.launch {
        statusResponseSF.value = ApiState.loading(null)
        SplashRepo.checkAppVersion(versionCode).catch { e ->
            statusResponseSF.value = ApiState.error(e.toString(), null)
        }.collect {
            statusResponseSF.value = ApiState.success(it)
        }
    }
}