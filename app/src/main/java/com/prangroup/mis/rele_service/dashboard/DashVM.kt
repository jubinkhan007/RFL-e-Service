package com.prangroup.mis.rele_service.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.prgmis.libservice.models.BillInfoResponse
import com.prgmis.libservice.models.DepotResponse
import com.prgmis.libservice.utils.ApiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

class DashVM : ViewModel() {
    private val depotResponseSF: MutableStateFlow<ApiState<DepotResponse>> =
        MutableStateFlow(ApiState.empty(null))
    val mDepotResponseSF: StateFlow<ApiState<DepotResponse>> = depotResponseSF

    private val billInfoResponseSF: MutableStateFlow<ApiState<BillInfoResponse>> =
        MutableStateFlow(ApiState.empty(null))
    val mBillInfoResponseSF: StateFlow<ApiState<BillInfoResponse>> = billInfoResponseSF

    fun counter(
        userId: String
    ) = viewModelScope.launch {
        depotResponseSF.value = ApiState.loading(null)
        DashRepo.counter(userId).catch { e ->
            depotResponseSF.value = ApiState.error(e.toString(), null)
        }.collect {
            depotResponseSF.value = ApiState.success(it)
        }
    }

    fun billInfo(
        ticketId: String,
        orgCode: String,
    ) = viewModelScope.launch {
        billInfoResponseSF.value = ApiState.loading(null)
        DashRepo.billInfo(ticketId, orgCode).catch { e ->
            billInfoResponseSF.value = ApiState.error(e.toString(), null)
        }.collect {
            billInfoResponseSF.value = ApiState.success(it)
        }
    }

}