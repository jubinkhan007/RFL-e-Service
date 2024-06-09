package com.prangroup.mis.rele_service.task.assigned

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
        if (!isSolved) emit(
            ServiceClient.api.assigned(
                staffId, isSendFeedback, statusId, orgCode, zoneId
            )
        ) else emit(ServiceClient.api.assignedSolved(staffId, isSendFeedback, statusId, orgCode, zoneId))
    }.flowOn(Dispatchers.IO)
}