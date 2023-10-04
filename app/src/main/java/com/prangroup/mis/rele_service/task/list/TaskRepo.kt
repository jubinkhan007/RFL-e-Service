package com.prangroup.mis.rele_service.task.list

import com.google.gson.JsonObject
import com.prgmis.libservice.models.FeedbackData
import com.prgmis.libservice.models.InitResponse
import com.prgmis.libservice.models.ProblemResponse
import com.prgmis.libservice.models.ScanDataResponse
import com.prgmis.libservice.models.SparePartResponse
import com.prgmis.libservice.models.SubProblemResponse
import com.prgmis.libservice.utils.ServiceClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn

object TaskRepo {
    suspend fun initCall(
        ticketId: String, zoneId: String
    ): kotlinx.coroutines.flow.Flow<InitResponse> = flow {
        emit(ServiceClient.api.initCall(ticketId, zoneId))
    }.flowOn(Dispatchers.IO)

    suspend fun barcodeScanData(
        barcode: String
    ): kotlinx.coroutines.flow.Flow<ScanDataResponse> = flow {
        emit(ServiceClient.api.barcodeScanData(barcode))
    }.flowOn(Dispatchers.IO)

    suspend fun groupNames(
        brandId: String
    ): kotlinx.coroutines.flow.Flow<ScanDataResponse> = flow {
        emit(ServiceClient.api.groupNames(brandId))
    }.flowOn(Dispatchers.IO)

    suspend fun productNames(
        itemId: String
    ): kotlinx.coroutines.flow.Flow<ScanDataResponse> = flow {
        emit(ServiceClient.api.productNames(itemId))
    }.flowOn(Dispatchers.IO)

    suspend fun productCodes(
        productId: String
    ): kotlinx.coroutines.flow.Flow<ScanDataResponse> = flow {
        emit(ServiceClient.api.productCodes(productId))
    }.flowOn(Dispatchers.IO)

    suspend fun problems(
        code: String
    ): kotlinx.coroutines.flow.Flow<ProblemResponse> = flow {
        emit(ServiceClient.api.problems(code))
    }.flowOn(Dispatchers.IO)

    suspend fun subProblems(
        problemId: String
    ): kotlinx.coroutines.flow.Flow<SubProblemResponse> = flow {
        emit(ServiceClient.api.subProblems(problemId))
    }.flowOn(Dispatchers.IO)

    suspend fun spareParts(
        code: String
    ): kotlinx.coroutines.flow.Flow<SparePartResponse> = flow {
        emit(ServiceClient.api.spareParts(code))
    }.flowOn(Dispatchers.IO)

    suspend fun sendFeedback(
        feedbackData: FeedbackData
    ): kotlinx.coroutines.flow.Flow<JsonObject> = flow {
        emit(ServiceClient.api.saveFeedback(feedbackData))
    }.flowOn(Dispatchers.IO)

    suspend fun updateFeedback(
        feedbackData: FeedbackData
    ): kotlinx.coroutines.flow.Flow<JsonObject> = flow {
        emit(ServiceClient.api.updateFeedback(feedbackData))
    }.flowOn(Dispatchers.IO)

}