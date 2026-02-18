package com.prangroup.mis.rele_service.warranty

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.gson.JsonObject
import com.prgmis.libservice.models.WarrantyItemResponse
import com.prgmis.libservice.utils.ApiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

class WarrantyVM : ViewModel() {

    private val warrantyItemResponseSF: MutableStateFlow<ApiState<WarrantyItemResponse>> =
        MutableStateFlow(ApiState.empty(null))
    val mWarrantyItemResponseSF: StateFlow<ApiState<WarrantyItemResponse>> = warrantyItemResponseSF

    private val warrantyItemResponseSF1: MutableStateFlow<ApiState<WarrantyItemResponse>> =
        MutableStateFlow(ApiState.empty(null))
    val mWarrantyItemResponseSF1: StateFlow<ApiState<WarrantyItemResponse>> =
        warrantyItemResponseSF1

    private val activateWarrantyResponseSF: MutableStateFlow<ApiState<JsonObject>> =
        MutableStateFlow(ApiState.empty(null))
    val mActivateWarrantyResponseSF: StateFlow<ApiState<JsonObject>> = activateWarrantyResponseSF

    private val _toolbarTitle = MutableLiveData<String>()
    val toolbarTitle: LiveData<String> = _toolbarTitle

    fun setToolbarTitle(text: String) {
        _toolbarTitle.value = text
    }

    fun checkWarranty(barcode: String, orgCode: String) = viewModelScope.launch {
        warrantyItemResponseSF.value = ApiState.loading(null)
        WarrantyRepo.checkWarranty(barcode, orgCode).catch { e ->
            warrantyItemResponseSF.value = ApiState.error(e.toString(), null)
        }.collect {
            warrantyItemResponseSF.value = ApiState.success(it)
        }
    }

    fun checkWarranty1(barcode: String, orgCode: String) = viewModelScope.launch {
        warrantyItemResponseSF1.value = ApiState.loading(null)
        WarrantyRepo.checkWarranty(barcode, orgCode).catch { e ->
            warrantyItemResponseSF1.value = ApiState.error(e.toString(), null)
        }.collect {
            warrantyItemResponseSF1.value = ApiState.success(it)
        }
    }

    fun activateWarranty(hashMap: HashMap<String, String>, orgCode: String) = viewModelScope.launch {
        activateWarrantyResponseSF.value = ApiState.loading(null)
        WarrantyRepo.activateWarranty(hashMap, orgCode).catch { e ->
            activateWarrantyResponseSF.value = ApiState.error(e.toString(), null)
        }.collect {
            activateWarrantyResponseSF.value = ApiState.success(it)
        }
    }

    /**
     * RESET DATA:
     * we are using shared view model for that
     * reason need to reset data onDestroy call
     * else previous data will store*/
    fun resetWarrantyItemResponseSF() {
        warrantyItemResponseSF.value = ApiState.empty(null)
    }

    fun resetWarrantyItemResponseSF1() {
        warrantyItemResponseSF1.value = ApiState.empty(null)
        activateWarrantyResponseSF.value = ApiState.empty(null)
    }

}