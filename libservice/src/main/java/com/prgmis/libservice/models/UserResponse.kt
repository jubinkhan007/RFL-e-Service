package com.prgmis.libservice.models

import com.google.gson.annotations.SerializedName


data class UserResponse(
    @SerializedName("Result")
    val result: Result,
    @SerializedName("Table")
    val users: List<User>
)

data class User(
    @SerializedName("SESSION_MKS")
    val session: String,
    @SerializedName("USER_DATA")
    val userData: List<UserData>,
    @SerializedName("USER_ID")
    val userId: String,
    @SerializedName("USER_NAME")
    val userName: String,
    @SerializedName("VERSION_MKS")
    val version: String,
    @SerializedName("VERSION_SMS")
    val versionSms: String
)

data class UserData(
    @SerializedName("Address")
    val address: String,
    @SerializedName("BU_Code")
    val buCode: Any?,
    @SerializedName("CompanyId")
    val companyId: Int,
    @SerializedName("ContactNo")
    val contactNo: String,
    @SerializedName("DepartmentId")
    val departmentId: Int,
    @SerializedName("DepoAct")
    val depotAct: Any?,
    @SerializedName("DepotId")
    val depotId: Int,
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
    @SerializedName("IsActive")
    val isActive: Boolean,
    @SerializedName("IsNew")
    val isNew: Any?,
    @SerializedName("MailPermission")
    val mailPermission: Any?,
    @SerializedName("MenuPer")
    val menuPer: Any?,
    @SerializedName("ModifiedBy")
    val modifiedBy: Any?,
    @SerializedName("ModifiedDate")
    val modifiedDate: Any?,
    @SerializedName("ModifiedPC")
    val modifiedPC: Any?,
    @SerializedName("OfferPer")
    val offerPer: Any?,
    @SerializedName("Password")
    val password: String,
    @SerializedName("ServiceUser")
    val serviceUser: String,
    @SerializedName("StaffID")
    val staffID: Int,
    @SerializedName("USER_ID")
    val userId: String,
    @SerializedName("USER_NAME")
    val userName: String,
    @SerializedName("UserCode")
    val userCode: Int,
    @SerializedName("UserId")
    val uId: String,
    @SerializedName("UserName")
    val uName: String,
    @SerializedName("UserTypeId")
    val userTypeId: Int,
    @SerializedName("VERSION_MKS")
    val version: String,
    @SerializedName("VERSION_SMS")
    val versionSms: String,
    @SerializedName("VigoPer")
    val vigoPer: Any?,
    @SerializedName("ZoneId")
    val zoneId: Int
)


