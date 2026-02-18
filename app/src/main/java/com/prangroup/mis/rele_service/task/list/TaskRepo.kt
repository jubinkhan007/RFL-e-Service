package com.prangroup.mis.rele_service.task.list

import com.google.gson.JsonObject
import com.prgmis.libservice.models.BaseResponse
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
import retrofit2.http.Query

object TaskRepo {
    suspend fun initCall(
        ticketId: String, zoneId: String, orgCode: String
    ): kotlinx.coroutines.flow.Flow<InitResponse> = flow {
        emit(ServiceClient.api.initCall(ticketId, zoneId, orgCode))
    }.flowOn(Dispatchers.IO)

    suspend fun barcodeScanData(
        barcode: String,
        orgCode: String
    ): kotlinx.coroutines.flow.Flow<ScanDataResponse> = flow {
        emit(ServiceClient.api.barcodeScanData(barcode, orgCode))
    }.flowOn(Dispatchers.IO)

    suspend fun groupNames(
        brandId: String,
        orgCode: String
    ): kotlinx.coroutines.flow.Flow<ScanDataResponse> = flow {
        emit(ServiceClient.api.groupNames(brandId, orgCode))
    }.flowOn(Dispatchers.IO)

    suspend fun productNames(
        itemId: String,
        orgCode: String
    ): kotlinx.coroutines.flow.Flow<ScanDataResponse> = flow {
        emit(ServiceClient.api.productNames(itemId, orgCode))
    }.flowOn(Dispatchers.IO)

    ///TODO:: RMIL
    suspend fun bases(
        zoneId: String,
        orgCode: String
    ): kotlinx.coroutines.flow.Flow<BaseResponse> = flow {
        emit(ServiceClient.api.bases(zoneId, orgCode))
    }.flowOn(Dispatchers.IO)

    suspend fun rmilProductModels(
        brandId: String,
        orgCode: String
    ): kotlinx.coroutines.flow.Flow<ScanDataResponse> = flow {
        emit(ServiceClient.api.rmilProductModels(brandId, orgCode))
    }.flowOn(Dispatchers.IO)

    suspend fun productCodes(
        productId: String,
        orgCode: String
    ): kotlinx.coroutines.flow.Flow<ScanDataResponse> = flow {
        emit(ServiceClient.api.productCodes(productId, orgCode))
    }.flowOn(Dispatchers.IO)

    suspend fun problems(
        code: String,
        orgCode: String
    ): kotlinx.coroutines.flow.Flow<ProblemResponse> = flow {
        emit(ServiceClient.api.problems(code, orgCode))
    }.flowOn(Dispatchers.IO)

    suspend fun subProblems(
        problemId: String,
        orgCode: String
    ): kotlinx.coroutines.flow.Flow<SubProblemResponse> = flow {
        emit(ServiceClient.api.subProblems(problemId, orgCode))
    }.flowOn(Dispatchers.IO)

    suspend fun spareParts(
        code: String,
        orgCode: String
    ): kotlinx.coroutines.flow.Flow<SparePartResponse> = flow {
        emit(ServiceClient.api.spareParts(code, orgCode))
    }.flowOn(Dispatchers.IO)

    suspend fun sendFeedback(
        feedbackData: FeedbackData,
        orgCode: String
    ): kotlinx.coroutines.flow.Flow<JsonObject> = flow {
        emit(ServiceClient.api.saveFeedback(feedbackData, orgCode))
    }.flowOn(Dispatchers.IO)

    suspend fun updateFeedback(
        feedbackData: FeedbackData,
        orgCode: String
    ): kotlinx.coroutines.flow.Flow<JsonObject> = flow {
        emit(ServiceClient.api.updateFeedback(feedbackData, orgCode))
    }.flowOn(Dispatchers.IO)

}