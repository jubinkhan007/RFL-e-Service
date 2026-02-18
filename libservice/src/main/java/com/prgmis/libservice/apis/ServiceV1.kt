package com.prgmis.libservice.apis

import com.google.gson.JsonObject
import com.prgmis.libservice.models.AppVersionResponse
import com.prgmis.libservice.models.AssignedResponse
import com.prgmis.libservice.models.BaseResponse
import com.prgmis.libservice.models.BillInfoResponse
import com.prgmis.libservice.models.DepotResponse
import com.prgmis.libservice.models.FeedbackData
import com.prgmis.libservice.models.InitResponse
import com.prgmis.libservice.models.PickupPendingResponse
import com.prgmis.libservice.models.PickupResponse
import com.prgmis.libservice.models.ProblemResponse
import com.prgmis.libservice.models.ScanDataResponse
import com.prgmis.libservice.models.SparePartResponse
import com.prgmis.libservice.models.Status2
import com.prgmis.libservice.models.SubProblemResponse
import com.prgmis.libservice.models.UserResponse
import com.prgmis.libservice.models.WarrantyItemResponse
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Query

interface ServiceV1 {
    // TODO: APP VERSION CHECK
    @POST("GetData")
    suspend fun checkAppVersion(
        @Body map: Map<String, String> = mapOf("VMENU" to "appversion")
    ): AppVersionResponse

    // TODO: USER AUTH
    @POST("Auth/Login")
    suspend fun login(
        @Body map: Map<String, String>
    ): UserResponse

    // TODO: DASHBOARD
    //@GET("Feedback/GetDepotAndDashboardCount")
    @GET("Feedback/GetDepotAndDashboardCountAsyncrous")
    suspend fun counter(
        @Query("userId") userId: String,
        @Query("type") type: String,
        @Query("groupId") orgCode: String,
    ): DepotResponse

    // TODO: ASSIGNED NEW & PENDING
    @GET("Feedback/GetUnsolveComplainListForTechnician")
    suspend fun assigned(
        @Query("staffId") staffId: String,
        @Query("IsSendFeedback") isSendFeedBack: Boolean,
        @Query("statusId") statusId: Int,
        @Query("groupId") orgCode: String,
        @Query("zoneId") zoneId: String,
    ): AssignedResponse

    @GET("Feedback/GetSolveComplainListForTechnicianCurrentMonth")
    suspend fun assignedSolved(
        @Query("staffId") staffId: String,
        @Query("IsSendFeedback") isSendFeedBack: Boolean,
        @Query("statusId") statusId: Int,
        @Query("groupId") orgCode: String,
        @Query("zoneId") zoneId: String,
    ): AssignedResponse

    // TODO: PICKUP
    @GET("Feedback/GetDataForPickupApply")
    suspend fun pickups(
        @Query("ticketId") ticketId: String,
        @Query("groupId") orgCode: String,
    ): PickupResponse

    @PUT("Feedback/PickApply") // need to add  @Query("groupId") orgCode: String,
    suspend fun pickupApply(
        @Body map: Map<String, String>,
        @Query("groupId") orgCode: String,
        @Query("userId") userId: String,
    ): JsonObject

    @GET("Feedback/GetPickupListAndCount")
    suspend fun pickupPending(
        @Query("userId") userId: String,
        @Query("groupId") orgCode: String,
    ): PickupPendingResponse

    /**
     * TODO: TASK */
    // update or insert
    @GET("Feedback/GetDataForUpdateAndSave")
    suspend fun initCall(
        @Query("ticketId") ticketId: String,
        @Query("zoneId") zoneId: String,
        @Query("groupId") orgCode: String,
    ): InitResponse

    // scan result
    //@GET("Feedback/GetProductByBarcode")
    @GET("Feedback/GetProductByBarcodeNew")
    suspend fun barcodeScanData(
        @Query("barcode") barcode: String,
        @Query("groupId") orgCode: String,
    ): ScanDataResponse

    @GET("Feedback/GetClassNameByBrandId")
    suspend fun groupNames(
        @Query("brandId") brandId: String,
        @Query("groupId") orgCode: String,
    ): ScanDataResponse

    @GET("Feedback/GetProductNameByItemId")
    suspend fun productNames(
        @Query("itemId") itemId: String,
        @Query("groupId") orgCode: String,
    ): ScanDataResponse

    ///TODO:: RMIL
    @GET("Feedback/GetBaseByZoneIdRmil")
    suspend fun bases(
        @Query("zoneId") zoneId: String,
        @Query("groupId") orgCode: String,
    ): BaseResponse

    @GET("Feedback/GetClassNameByBrandIdRmil")
    suspend fun rmilProductModels(
        @Query("brandId") itemId: String,
        @Query("groupId") orgCode: String,
    ): ScanDataResponse

    @GET("Feedback/GetProductModelByProductId")
    suspend fun productCodes(
        @Query("productId") productId: String,
        @Query("groupId") orgCode: String,
    ): ScanDataResponse

    // problem
    @GET("Feedback/GetProblemByProductId")
    suspend fun problems(
        @Query("productId") productId: String,
        @Query("groupId") orgCode: String,
    ): ProblemResponse

    // sub problem
    @GET("Feedback/GetSubproblemByProblemId")
    suspend fun subProblems(
        @Query("problemId") problemId: String,
        @Query("groupId") orgCode: String,
    ): SubProblemResponse

    // spare parts
    @GET("Feedback/GetSparePartsListByProductId")
    suspend fun spareParts(
        @Query("productModelId") problemId: String,
        @Query("groupId") orgCode: String,
    ): SparePartResponse

    // other parts
    /*@GET("Feedback/GetOtherSpareParts")
    suspend fun otherParts(): Response<OtherPartResponse>*/

    // save & update feedback
    @POST("Feedback/SaveData")
    suspend fun saveFeedback(
        @Body feedbackData: FeedbackData,
        @Query("groupId") orgCode: String
    ): JsonObject

    @PUT("Feedback/UpdataData")
    suspend fun updateFeedback(
        @Body feedbackData: FeedbackData,
        @Query("groupId") orgCode: String
    ): JsonObject

    /**
     * TODO: WARRANTY */

    // check warranty
    @GET("Warranty/GetWarrantyRegistrationInfo")
    suspend fun checkWarranty(
        @Query("barcodeNo") barcode: String,
        @Query("groupId") orgCode: String,
    ): WarrantyItemResponse

    // activate warranty
    @POST("Warranty/ActivateWarranty")
    suspend fun activateWarranty(
        @Body hashMap: HashMap<String, String>,
        @Query("groupId") orgCode: String
    ): JsonObject

    /**
     * TODO: BILL INFO */
    @GET("BillSms/GetDataForSendSmsToCustomer")
    suspend fun billInfo(
        @Query("ticketId") ticketId: String, @Query("groupId") orgCode: String
    ): BillInfoResponse

    @PUT("BillSms/AddBillAmountAndSendSms")
    suspend fun saveBillInfo(
        @Body hashMap: HashMap<String, String>
    ): Status2

}