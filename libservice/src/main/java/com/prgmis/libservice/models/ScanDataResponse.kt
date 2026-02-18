package com.prgmis.libservice.models

import com.google.gson.annotations.SerializedName

data class ScanDataResponse(
    @SerializedName("IsDataExist") val isDataExist: Int,
    @SerializedName("brand_name") val brandName: MutableList<BrandName>,
    @SerializedName("class_name") val className: List<ClassName>,
    /*@SerializedName("model_code")
    val modelCode: MutableList<ModelCode>,*/
    @SerializedName("product_model") val modelCode: MutableList<ModelCode>,
    @SerializedName("product_name") val productName: List<ProductName>,
    @SerializedName("sales_date") val salesDate: String?,
    // for RMIL
    @SerializedName("tech_list") val techResponse: TechResponse,
    @SerializedName("problem_list") val problemResponse: UProblemResponse,
    @SerializedName("subproblem_list") val subProblemResponse: USubProblemResponse,
    @SerializedName("op_list") val otherPartsResponse: UOtherPartResponse,
    @SerializedName("sp_list") val sparePartsResponse: USparePartResponse,
)

data class BrandName(
    @SerializedName("BrandId") val id: String, @SerializedName("Name") val name: String
)

data class ClassName(
    @SerializedName("Name") val name: String, @SerializedName("PgId") val id: String
)

/*data class ModelCode(
    @SerializedName("FgCode")
    val id: String
)*/

data class ModelCode(
    @SerializedName("PrModelId") val id: String,
    @SerializedName("PrModelName") val name: String,
    @SerializedName("PrFgCode") val fgCode: String
)

data class ProductName(
    @SerializedName("FgId") val id: String, @SerializedName("Name") val name: String
)