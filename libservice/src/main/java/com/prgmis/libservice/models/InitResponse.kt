package com.prgmis.libservice.models

import com.google.gson.annotations.SerializedName

data class InitResponse(
    @SerializedName("c_status") val taskResponse: TaskResponse,
    @SerializedName("c_type") val complainTypeResponse: ComplainTypeResponse1,
    @SerializedName("isUpdate") val isUpdate: Boolean,
    @SerializedName("Remarks") val remarks: String,
    @SerializedName("Discount") val discount: String,
    @SerializedName("DiscountReason") val discountReason: String,
    @SerializedName("FeedbackId") val feedbackId: String,
    //@SerializedName("Barcode")
    val barcode: String = "",// new
    @SerializedName("tech_list") val assistantResponse: AssistantResponse,
    @SerializedName("w_status") val warrantyStatusResponse: WarrantyStatusResponse1,
    @SerializedName("op_list") val uOtherPartResponse: UOtherPartResponse,
    @SerializedName("sp_list") val uSparePartResponse: USparePartResponse,
    @SerializedName("data_list") val uScanDataResponse: ScanDataResponse,
    @SerializedName("problem_list") val uProblemResponse: UProblemResponse,
    @SerializedName("subproblem_list") val uSubProblemResponse: USubProblemResponse,
    // RMIL
    @SerializedName("company_list") val companyResponse: CompanyResponse,
    @SerializedName("base_list") val baseResponse: BaseResponse,
    @SerializedName("zone_list") val zoneResponse: ZoneResponse,

    @SerializedName("BillAmount") val tranAmount: String = "",
    @SerializedName("TransactionId") val tranId: String = ""
)

data class TaskResponse(
    @SerializedName("Complainstatus") val taskStatus: List<TaskStatus>,
    @SerializedName("Selected") val selected: List<Selected>,
)

// ----------------
data class ComplainTypeResponse1(
    @SerializedName("Selected") val selected: List<Selected>,
    @SerializedName("Type") val complainType: List<ComplainType>
)

// ----------------
data class AssistantResponse(
    @SerializedName("Selected") val selected: List<Selected>,
    @SerializedName("Tech") val assistants: List<Assistant>
)

data class Assistant(
    @SerializedName("TechnicianId") val id: String,
    @SerializedName("TechnicianName") val name: String
)

// ----------------
data class WarrantyStatusResponse1(
    @SerializedName("Selected") val selected: List<Selected>,
    @SerializedName("Status") val warrantyStatus: List<WarrantyStatus>
)

// ----------------
data class UOtherPartResponse(
    @SerializedName("otherspare_parts") val otherParts: MutableList<OtherPart>,
    @SerializedName("SelectedOtherParts") val selected: List<OtherPart>
)

// ----------------
data class USparePartResponse(
    @SerializedName("spare_parts") val spareParts: MutableList<SparePart>,
    @SerializedName("SelectedSpare") val selected: List<SparePart>
)

// ----------------
data class UProblemResponse(
    @SerializedName("problem_name") val problems: MutableList<Problem>,
    @SerializedName("selected") val selected: List<Selected>
)

// ----------------
data class USubProblemResponse(
    @SerializedName("subproblem_name") val subProblems: List<SubProblem>,
    @SerializedName("Selected") val selected: List<Selected>
)

// ----------------
data class Company(
    @SerializedName("CompanyId") val companyId: String,
    @SerializedName("CompanyName") val companyName: String,
)

data class CompanyResponse(
    @SerializedName("Company") val companies: List<Company>,
    @SerializedName("Selected") val selected: List<Selected>
)

// ----------------
data class Base(
    @SerializedName("BaseId") val baseId: String,
    @SerializedName("BaseName") val baseName: String,
)

data class BaseResponse(
    @SerializedName("Bases") val bases: List<Base>,
    @SerializedName("Selected") val selected: List<Selected>
)

// ----------------

data class ZoneResponse(
    @SerializedName("Zone") val zones: List<Zone>,
    @SerializedName("Selected") val selected: List<Selected>
)

// ----------------
data class TechResponse(
    @SerializedName("Tech") val techs: List<Tech>,
    @SerializedName("Selected") val selected: List<Selected>
)

// ----------------
data class Selected(
    @SerializedName("Id") val id: String
    //val id: Int
)







