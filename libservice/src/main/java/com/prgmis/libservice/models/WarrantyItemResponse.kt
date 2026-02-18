package com.prgmis.libservice.models


import com.google.gson.annotations.SerializedName
import java.text.ParseException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class WarrantyItemResponse(
    @SerializedName("error_status") val errorStatus: ErrorStatus,
    @SerializedName("item_info") val itemInfo: ItemInfo
)

class ItemInfo(
    @SerializedName("Barcode") val barcode: String,
    @SerializedName("BrandName") val brandName: String,
    @SerializedName("Color") val color: String,
    @SerializedName("CustomerAddress") val customerAddress: Any,
    @SerializedName("CustomerEmail") val customerEmail: Any,
    @SerializedName("CustomerMobileNo") val customerMobileNo: Any,
    @SerializedName("CustomerName") val customerName: Any,
    @SerializedName("FgPartsName") val fgPartsName: Any,
    @SerializedName("Grade") val grade: String?,
    @SerializedName("ModelName") val modelName: String,
    @SerializedName("ProductionDate") val productionDate: String?,
    @SerializedName("OCSendDate") val ocSendDate: String?,
    @SerializedName("SalesCode") val salesCode: String,
    @SerializedName("SalesDate") val salesDate: String?,
    @SerializedName("Specification") val specification: String,
    @SerializedName("WarrantyDate") val warrantyDate: String?,
    @SerializedName("Weight") val weight: String
) {
    fun convertProductionDateIntoLong(): Long {
        if (productionDate != null) {
            val format = "yyyy-MM-dd"
            val sdf = SimpleDateFormat(format, Locale.US)
            return try {
                val date: Date = sdf.parse(productionDate)
                date.time
            } catch (e: ParseException) {
                0
            }
        }
        return 0
    }
}