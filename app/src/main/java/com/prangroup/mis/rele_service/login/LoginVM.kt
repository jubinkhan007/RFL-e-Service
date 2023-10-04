package com.prangroup.mis.rele_service.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.prgmis.libservice.models.Common
import com.prgmis.libservice.models.Data
import com.prgmis.libservice.models.UserResponse
import com.prgmis.libservice.utils.ApiState
import com.prgmis.libservice.utils.Constant.USER_LOGIN
import com.prgmis.libservice.utils.Constant.VERSION_NO
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

class LoginVM : ViewModel() {

    private val userResponseSF: MutableStateFlow<ApiState<UserResponse>> =
        MutableStateFlow(ApiState.empty(null))
    val mUserResponseSF: StateFlow<ApiState<UserResponse>> = userResponseSF


    fun login(id: String, password: String) = viewModelScope.launch {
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
    }

}