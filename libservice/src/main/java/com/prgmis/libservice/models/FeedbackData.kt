package com.prgmis.libservice.models

import com.google.gson.annotations.SerializedName


data class FeedbackData(
    val ticketId: String,
    val customerName: String,
    val customerMobileNo: String,
    val customerAddress: String,

    val barcode: String,
    val brandName: String,
    val groupName: String,
    val productName: String,
    val productCode: String,

    val salesDate: String,
    val warrantyStatusId: String,
    val mainProblemId: String,
    val subProblemIds: List<SubProblem>,

    val complainStatusId: Int,
    val complainTypeId: Int,

    val userId: String,
    val assistantIds: List<String>,

    val spareParts: List<SparePart>,
    val otherParts: List<OtherPart>,

    val remark: String = "",
    val discount: String = "0.0",
    val discountReason: String = "",
    val feedbackId: String = "0",

    @SerializedName("BillAmount")
    val tranAmount: String = "",
    @SerializedName("TransactionId")
    val tranId: String = "",
    // for RMIL
    val staffId: String = "",
    val zoneId: String = "",
    val baseId: String = "",
    val complainDate: String = "",
    val attendDate: String = "",
)