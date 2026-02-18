package com.prgmis.libservice.models

import com.google.gson.annotations.SerializedName

data class AssignedResponse(
    @SerializedName("Result")
    val result: Result,
    @SerializedName("Table")
    val list: List<Assigned>,
    @SerializedName("Engineer")
    val engineers: List<Engineer>,
    @SerializedName("Zone")
    val zones: List<Zone>,
)

data class Assigned(
    @SerializedName("AssignDate")
    val assignDate: String,
    @SerializedName("AssignId")
    val assignId: Int,
    @SerializedName("AssignZoneId")
    val assignZoneId: Int,
    @SerializedName("CustomerAddress")
    val customerAddress: String,
    @SerializedName("CustomerContactNo")
    val customerContactNo: String,
    @SerializedName("CustomerName")
    val customerName: String,
    @SerializedName("EntryDate")
    val entryDate: String,
    @SerializedName("FinishDate")
    val finishDate: Any?,
    @SerializedName("IsAssign")
    val isAssign: Boolean,
    @SerializedName("ProblemName")
    val problemName: String = "",
    @SerializedName("ComplainProblem")
    val assignProblemName: String = "",
    @SerializedName("ProductName")
    val productName: String,
    @SerializedName("Remarks")
    val remarks: Any?,
    @SerializedName("SendFeedback")
    val sendFeedback: Boolean,
    @SerializedName("StaffID")
    val staffID: Int,
    @SerializedName("StatusId")
    val statusId: Int,
    @SerializedName("StatusName")
    val statusName: String,
    @SerializedName("SupervisorId")
    val supervisorId: Int,
    @SerializedName("SupervisorName")
    val supervisorName: String,
    @SerializedName("TechnicianId")
    val technicianId: Int,
    @SerializedName("TechnicianName")
    val technicianName: String,
    @SerializedName("TicketID")
    val ticketID: String,
    @SerializedName("ZoneName")
    val zoneName: String,
    @SerializedName("WaName")
    val warrantyStatus: String,
    @SerializedName("UsedSpareParts")
    val usedSpareParts: String,
    @SerializedName("PurchaseDate")
    val purchaseDate: String
)

data class Engineer(
    @SerializedName("EngineerName")
    val engineerName: String,
    @SerializedName("StaffId")
    val staffId: String,
    @SerializedName("ZoneId")
    val zoneId: String,
)

data class Zone(
    @SerializedName("ZoneId")
    val zoneId: String,
    @SerializedName("ZoneName")
    val zoneName: String,
    @SerializedName("ZoneCode")
    val zoneCode: String?,
)