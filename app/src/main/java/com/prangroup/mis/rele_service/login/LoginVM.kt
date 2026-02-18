package com.prangroup.mis.rele_service.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.prgmis.libservice.models.UserResponse
import com.prgmis.libservice.utils.ApiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

class LoginVM : ViewModel() {

    private val userResponseSF: MutableStateFlow<ApiState<UserResponse>> =
        MutableStateFlow(ApiState.empty(null))
    val mUserResponseSF: StateFlow<ApiState<UserResponse>> = userResponseSF


    /*fun login(id: String, password: String) = viewModelScope.launch {
        // setup data
        val param = mutableListOf(
            Data("UserId", id), Data("Paswd", password)
        )
        val common = Common(id, VERSION_NO, USER_LOGIN, "Y", param)
        // call data
        userResponseSF.value = ApiState.loading(null)
        LoginRepo.login(common).catch { e ->
            userResponseSF.value = ApiState.error(e.toString(), null)
        }.collect {
            userResponseSF.value = ApiState.success(it)
        }
    }*/

    fun login(id: String, password: String, orgCode: String) = viewModelScope.launch {
        val param = mapOf(
            "GroupName" to orgCode,
            "UserId" to id,
            "Password" to password,
        )
        userResponseSF.value = ApiState.loading(null)
        LoginRepo.login(param).catch { e ->
            userResponseSF.value = ApiState.error(e.toString(), null)
        }.collect {
            userResponseSF.value = ApiState.success(it)
        }
    }

}