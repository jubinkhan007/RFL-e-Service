package com.prangroup.mis.rele_service.task.assigned

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.prgmis.libservice.models.AssignedResponse
import com.prgmis.libservice.utils.ApiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

class AssignedVM : ViewModel() {

    private val assignedResponseSF: MutableStateFlow<ApiState<AssignedResponse>> =
        MutableStateFlow(ApiState.empty(null))
    val mAssignedResponseSF: StateFlow<ApiState<AssignedResponse>> = assignedResponseSF

    fun assign(
        id: String,
        isSendFeedback: Boolean,
        statusId: Int,
        orgCode: String,
        isSolved: Boolean = false,
        zoneId: String = "0",
    ) = viewModelScope.launch {
        assignedResponseSF.value = ApiState.loading(null)
        AssignedRepo.assign(id, isSendFeedback, statusId, isSolved, orgCode, zoneId).catch { e ->
            assignedResponseSF.value = ApiState.error(e.toString(), null)
        }.collect {
            assignedResponseSF.value = ApiState.success(it)
        }
    }
}