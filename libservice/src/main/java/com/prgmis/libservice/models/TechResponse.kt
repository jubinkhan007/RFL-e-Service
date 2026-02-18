package com.prgmis.libservice.models

import com.google.gson.annotations.SerializedName

/*data class TechResponse(
    @SerializedName("Result")
    val result: Result,
    @SerializedName("Table")
    val techs: List<Tech>
)*/

data class Tech(
    @SerializedName("Active")
    val active: Boolean,
    @SerializedName("Address")
    val address: String,
    @SerializedName("CompanyId")
    val companyId: Int,
    @SerializedName("ContactNo")
    val contactNo: String,
    @SerializedName("DepartmentId")
    val departmentId: Any?,
    @SerializedName("DesignationId")
    val designationId: Int,
    @SerializedName("Email")
    val email: String,
    @SerializedName("EntryBy")
    val entryBy: String,
    @SerializedName("EntryDate")
    val entryDate: String,
    @SerializedName("EntryPC")
    val entryPC: String,
    @SerializedName("GroupId")
    val groupId: Int,
    @SerializedName("ModifiedBy")
    val modifiedBy: String,
    @SerializedName("ModifiedDate")
    val modifiedDate: String,
    @SerializedName("ModifiedPC")
    val modifiedPC: String,
    @SerializedName("StaffID")
    val staffID: Int,
    @SerializedName("SupervisorId")
    val supervisorId: Int,
    @SerializedName("TechnicianCode")
    val technicianCode: Any?,
    @SerializedName("TechnicianId")
    val technicianId: String,
    @SerializedName("TechnicianId1")
    val technicianId1: Int,
    @SerializedName("TechnicianName")
    val technicianName: String,
    @SerializedName("TechnicianName1")
    val technicianName1: String,
    @SerializedName("ZoneId")
    val zoneId: Int
)