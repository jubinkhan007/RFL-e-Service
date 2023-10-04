package com.prangroup.mis.rele_service.pickup

import android.app.Activity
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
        activity: Activity, ticketId: String = "5403893"
    ) = viewModelScope.launch {
        pickupResponseSF.value = ApiState.loading(null)
        PickupRepo.pickups(ticketId).catch { e ->
            pickupResponseSF.value = ApiState.error(e.toString(), null)
        }.collect {
            pickupResponseSF.value = ApiState.success(it)
        }
    }

    fun pickupApply(
        activity: Activity, map: Map<String, String>
    ) = viewModelScope.launch {
        pickupApplyResponseSF.value = ApiState.loading(null)
        PickupRepo.sendPickup(map).catch { e ->
            pickupApplyResponseSF.value = ApiState.error(e.toString(), null)
        }.collect {
            pickupApplyResponseSF.value = ApiState.success(it)
        }
    }

    fun pickupPending(
        userId: String
    ) = viewModelScope.launch {
        pickupPendingResponseSF.value = ApiState.loading(null)
        PickupRepo.pkuPending(userId).catch { e ->
            pickupPendingResponseSF.value = ApiState.error(e.toString(), null)
        }.collect {
            pickupPendingResponseSF.value = ApiState.success(it)
        }
    }

}