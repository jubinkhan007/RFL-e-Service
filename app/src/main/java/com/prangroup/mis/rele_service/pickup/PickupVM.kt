package com.prangroup.mis.rele_service.pickup

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.gson.JsonObject
import com.prgmis.libservice.models.PickupPendingResponse
import com.prgmis.libservice.models.PickupResponse
import com.prgmis.libservice.utils.ApiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

class PickupVM : ViewModel() {

    private val pickupResponseSF: MutableStateFlow<ApiState<PickupResponse>> =
        MutableStateFlow(ApiState.empty(null))
    val mPickupResponseSF: StateFlow<ApiState<PickupResponse>> = pickupResponseSF

    private val pickupApplyResponseSF: MutableStateFlow<ApiState<JsonObject>> =
        MutableStateFlow(ApiState.empty(null))
    val mPickupApplyResponseSF: StateFlow<ApiState<JsonObject>> = pickupApplyResponseSF

    private val pickupPendingResponseSF: MutableStateFlow<ApiState<PickupPendingResponse>> =
        MutableStateFlow(ApiState.empty(null))
    val mPickupPendingResponseSF: StateFlow<ApiState<PickupPendingResponse>> =
        pickupPendingResponseSF

    fun pickups(
        ticketId: String, orgCode: String
    ) = viewModelScope.launch {
        pickupResponseSF.value = ApiState.loading(null)
        PickupRepo.pickups(ticketId, orgCode).catch { e ->
            pickupResponseSF.value = ApiState.error(e.toString(), null)
        }.collect {
            pickupResponseSF.value = ApiState.success(it)
        }
    }

    fun pickupApply(
        map: Map<String, String>, orgCode: String, userId: String
    ) = viewModelScope.launch {
        pickupApplyResponseSF.value = ApiState.loading(null)
        PickupRepo.sendPickup(map, orgCode, userId).catch { e ->
            pickupApplyResponseSF.value = ApiState.error(e.toString(), null)
        }.collect {
            pickupApplyResponseSF.value = ApiState.success(it)
        }
    }

    fun pickupPending(
        userId: String,
        orgCode: String
    ) = viewModelScope.launch {
        pickupPendingResponseSF.value = ApiState.loading(null)
        PickupRepo.pkuPending(userId, orgCode).catch { e ->
            pickupPendingResponseSF.value = ApiState.error(e.toString(), null)
        }.collect {
            pickupPendingResponseSF.value = ApiState.success(it)
        }
    }

}