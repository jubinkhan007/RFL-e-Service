package com.prangroup.mis.rele_service.task.assigned

import android.util.Log
import com.prgmis.libservice.models.AssignedResponse
import com.prgmis.libservice.utils.ServiceClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn

object AssignedRepo {
    suspend fun assign(
        staffId: String,
        isSendFeedback: Boolean,
        statusId: Int,
        isSolved: Boolean,
        orgCode: String,
        zoneId: String
    ): kotlinx.coroutines.flow.Flow<AssignedResponse> = flow {
        Log.d("DEBUG_PENDING", "=== AssignedRepo.assign === staffId=$staffId, isSendFeedback=$isSendFeedback, statusId=$statusId, isSolved=$isSolved, orgCode=$orgCode, zoneId=$zoneId")
        if (!isSolved) {
            Log.d("DEBUG_PENDING", "  -> Calling GetUnsolveComplainListForTechnician")
            emit(
                ServiceClient.api.assigned(
                    staffId, isSendFeedback, statusId, orgCode, zoneId
                )
            )
        } else {
            Log.d("DEBUG_PENDING", "  -> Calling GetSolveComplainListForTechnicianCurrentMonth")
            emit(ServiceClient.api.assignedSolved(staffId, isSendFeedback, statusId, orgCode, zoneId))
        }
    }.flowOn(Dispatchers.IO)
}