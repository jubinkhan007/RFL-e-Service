package com.prangroup.mis.rele_service.task.list

import android.app.Activity
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.gson.JsonObject
import com.prangroup.mis.rele_service.R
import com.prangroup.mis.rele_service.common.toast
import com.prgmis.libservice.models.BaseResponse
import com.prgmis.libservice.models.FeedbackData
import com.prgmis.libservice.models.InitResponse
import com.prgmis.libservice.models.ProblemResponse
import com.prgmis.libservice.models.ScanDataResponse
import com.prgmis.libservice.models.SparePartResponse
import com.prgmis.libservice.models.SubProblemResponse
import com.prgmis.libservice.utils.ApiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

class TaskVM : ViewModel() {

    private val initDataResponseSF: MutableStateFlow<ApiState<InitResponse>> =
        MutableStateFlow(ApiState.empty(null))
    val mInitDataResponseSF: StateFlow<ApiState<InitResponse>> = initDataResponseSF

    private val scanDataResponseSF: MutableStateFlow<ApiState<ScanDataResponse>> =
        MutableStateFlow(ApiState.empty(null))
    val mScanDataResponseSF: StateFlow<ApiState<ScanDataResponse>> = scanDataResponseSF

    private val groupNameResponseSF: MutableStateFlow<ApiState<ScanDataResponse>> =
        MutableStateFlow(ApiState.empty(null))
    val mGroupNameResponseSF: StateFlow<ApiState<ScanDataResponse>> = groupNameResponseSF

    private val productNameResponseSF: MutableStateFlow<ApiState<ScanDataResponse>> =
        MutableStateFlow(ApiState.empty(null))
    val mProductNameResponseSF: StateFlow<ApiState<ScanDataResponse>> = productNameResponseSF

    ///TODO:: RMIL
    private val baseResponseSF: MutableStateFlow<ApiState<BaseResponse>> =
        MutableStateFlow(ApiState.empty(null))
    val mBaseResponseSF: StateFlow<ApiState<BaseResponse>> = baseResponseSF

    private val rmilProductModelResponseSF: MutableStateFlow<ApiState<ScanDataResponse>> =
        MutableStateFlow(ApiState.empty(null))
    val mRmilProductModelResponseSF: StateFlow<ApiState<ScanDataResponse>> =
        rmilProductModelResponseSF

    private val productCodeResponseSF: MutableStateFlow<ApiState<ScanDataResponse>> =
        MutableStateFlow(ApiState.empty(null))
    val mProductCodeResponseSF: StateFlow<ApiState<ScanDataResponse>> = productCodeResponseSF

    private val problemResponseSF: MutableStateFlow<ApiState<ProblemResponse>> =
        MutableStateFlow(ApiState.empty(null))
    val mProblemResponseSF: StateFlow<ApiState<ProblemResponse>> = problemResponseSF

    private val subProblemResponseSF: MutableStateFlow<ApiState<SubProblemResponse>> =
        MutableStateFlow(ApiState.empty(null))
    val mSubProblemResponseSF: StateFlow<ApiState<SubProblemResponse>> = subProblemResponseSF

    private val sparePartsResponseSF: MutableStateFlow<ApiState<SparePartResponse>> =
        MutableStateFlow(ApiState.empty(null))
    val mSparePartsResponseSF: StateFlow<ApiState<SparePartResponse>> = sparePartsResponseSF

    private val feedbackDataResponseSF: MutableStateFlow<ApiState<JsonObject>> =
        MutableStateFlow(ApiState.empty(null))
    val mFeedbackDataResponseSF: StateFlow<ApiState<JsonObject>> = feedbackDataResponseSF

    // --- normal value declaration and method start --- \\
    val totalPage = 4
    private val _pageCount = MutableLiveData<Int>()
    val pageCount: LiveData<Int> = _pageCount

    private val _isDataExist = MutableLiveData<Boolean>()
    val isDataExist: LiveData<Boolean> = _isDataExist

    private val _isInUpdateState = MutableLiveData<Boolean>()
    val isInUpdateState: LiveData<Boolean> = _isInUpdateState
    private val _feedBackId = MutableLiveData<String>()
    val feedBackId: LiveData<String> = _feedBackId

    private val _selectedIndexBrandName = MutableLiveData<Int>()
    val selectedIndexBrandName: LiveData<Int> = _selectedIndexBrandName
    private val _selectedIndexGroupName = MutableLiveData<Int>()
    val selectedIndexGroupName: LiveData<Int> = _selectedIndexGroupName
    private val _selectedIndexFGName = MutableLiveData<Int>()
    val selectedIndexFGName: LiveData<Int> = _selectedIndexFGName
    private val _selectedIndexFGCode = MutableLiveData<Int>()
    val selectedIndexFGCode: LiveData<Int> = _selectedIndexFGCode

    private val _selectedIndexWStatus = MutableLiveData<Int>()
    val selectedIndexWStatus: LiveData<Int> = _selectedIndexWStatus
    private var _selectedIndexProblem = MutableLiveData<Int>()
    val selectedIndexProblem: LiveData<Int> = _selectedIndexProblem

    private var _selectedIndexStatus = MutableLiveData<Int>()
    val selectedIndexStatus: LiveData<Int> = _selectedIndexStatus
    private var _selectedIndexCTypes = MutableLiveData<Int>()
    val selectedIndexCTypes: LiveData<Int> = _selectedIndexCTypes
    private var _zoneId = MutableLiveData<Int>()
    //val zoneId: LiveData<Int> = _zoneId

    // RMIL
    private val _selectedIndexZone = MutableLiveData<Int>()
    val selectedIndexZone: LiveData<Int> = _selectedIndexZone

    private val _selectedIndexBase = MutableLiveData<Int>()
    val selectedIndexBase: LiveData<Int> = _selectedIndexBase

    /*private val _selectedIndexCompany = MutableLiveData<Int>()
    val selectedIndexCompany: LiveData<Int> = _selectedIndexCompany*/

    init {
        resetData()
    }

    fun isInUpdateState(value: Boolean) {
        _isInUpdateState.value = value
    }

    fun isDataExist(value: Boolean) {
        _isDataExist.value = value
    }

    fun setFeedbackId(value: String) {
        _feedBackId.value = value
    }

    fun setPageCount(count: Int) {
        _pageCount.value = count
    }

    fun setIndexBrandName(index: Int) {
        _selectedIndexBrandName.value = index
    }

    fun setIndexGroupName(index: Int) {
        _selectedIndexGroupName.value = index
    }

    fun setIndexFGName(index: Int) {
        _selectedIndexFGName.value = index
    }

    fun setIndexFGCode(index: Int) {
        _selectedIndexFGCode.value = index
    }

    fun setIndexWStatus(index: Int) {
        _selectedIndexWStatus.value = index
    }

    fun setIndexProblem(index: Int) {
        _selectedIndexProblem.value = index
    }

    fun setIndexStatus(index: Int) {
        _selectedIndexStatus.value = index
    }

    fun setIndexCTypes(index: Int) {
        _selectedIndexCTypes.value = index
    }

    /*fun setZoneId(id: Int) {
        _zoneId.value = id
    }*/

    ///TODO:: RMIL
    fun setIndexZone(index: Int) {
        _selectedIndexZone.value = index
    }

    fun setIndexBase(index: Int) {
        _selectedIndexBase.value = index
    }

    /*fun setIndexCompany(index: Int) {
        _selectedIndexCompany.value = index
    }*/

    fun checkPageValidation(
        activity: Activity,
        //pageCount: Int,
        salesDate: String? = null,
        amount: String? = null,
    ): Boolean {
        when (_pageCount.value) {
            1 -> {
                if (_selectedIndexBrandName.value!! <= -1 || _selectedIndexGroupName.value!! <= -1 || _selectedIndexFGName.value!! <= -1 || _selectedIndexFGCode.value!! <= -1) {
                    activity.getString(R.string.barcode_scan_item_error).toast(activity)
                    return false
                }
            }

            2 -> {
                /**
                 * If the warranty status is 'new', the user
                 * cannot select a date but can proceed to
                 * the next page */
                //if (salesDate.isNullOrEmpty() || salesDate == activity.getString(R.string.select_date) || _selectedIndexWStatus.value!! <= -1 || _selectedIndexProblem.value!! <= -1) {
                if (((salesDate.isNullOrEmpty() || salesDate == activity.getString(R.string.select_date)) && _selectedIndexWStatus.value!! != 0) || _selectedIndexWStatus.value!! <= -1 || _selectedIndexProblem.value!! <= -1) {
                    activity.getString(R.string.sales_info_and_problem_error).toast(activity)
                    return false
                } else {
                    /**
                     * if warranty status is 'warranty not available' then
                     * user must enter transaction amount*/
                    if (_selectedIndexWStatus.value == 2 && amount.isNullOrEmpty()) {
                        activity.getString(R.string.transaction_error).toast(activity)
                        return false
                    }
                }
            }

            3 -> {
                if (salesDate.isNullOrEmpty() || _selectedIndexStatus.value!! <= -1 || _selectedIndexCTypes.value!! <= -1) {
                    activity.getString(R.string.complain_status_type_error).toast(activity)
                    return false
                }
            }
        }
        return true
    }

    fun checkPageValidationRMIL(
        activity: Activity,
        staffId: String? = null,
        modelQty: String? = null,
        isActionTaken: Boolean = false,
        salesDate: String? = null,
    ): Boolean {
        when (_pageCount.value) {
            1 -> {
                if (staffId.isNullOrEmpty() || modelQty.isNullOrEmpty() || _selectedIndexZone.value!! <= -1 || _selectedIndexBase.value!! <= -1 || _selectedIndexBrandName.value!! <= -1 || _selectedIndexGroupName.value!! <= -1 || _selectedIndexFGName.value!! <= -1 || _selectedIndexFGCode.value!! <= -1) {
                    activity.getString(R.string.barcode_scan_item_error_rmil).toast(activity)
                    return false
                }
            }

            2 -> {
                if (((salesDate.isNullOrEmpty() || salesDate == activity.getString(R.string.select_date))) || _selectedIndexWStatus.value!! <= -1 || _selectedIndexProblem.value!! <= -1 || !isActionTaken) {
                    activity.getString(R.string.sales_info_and_problem_error_rmil).toast(activity)
                    return false
                }
            }

            3 -> {
                if (_selectedIndexStatus.value!! <= -1) {
                    activity.getString(R.string.complain_status_type_error_rmil).toast(activity)
                    return false
                }
            }
        }
        return true
    }

    private fun resetData() {
        _pageCount.value = 1

        _isDataExist.value = false

        _feedBackId.value = "0"

        _selectedIndexBase.value = -1
        _selectedIndexZone.value = -1

        _selectedIndexBrandName.value = -1
        _selectedIndexGroupName.value = -1
        _selectedIndexFGName.value = -1
        _selectedIndexFGCode.value = -1

        _selectedIndexWStatus.value = -1
        _selectedIndexProblem.value = -1

        _selectedIndexStatus.value = -1
        _selectedIndexCTypes.value = -1
        _zoneId.value = -1
    }
    // --- normal value declaration and method end --- \\

    fun getInitData(
        ticketId: String, zoneId: String, orgCode: String
    ) = viewModelScope.launch {
        initDataResponseSF.value = ApiState.loading(null)
        TaskRepo.initCall(ticketId, zoneId, orgCode).catch { e ->
            initDataResponseSF.value = ApiState.error(e.toString(), null)
        }.collect {
            initDataResponseSF.value = ApiState.success(it)
        }
    }

    fun barcodeScanData(
        barcode: String, orgCode: String
    ) = viewModelScope.launch {
        scanDataResponseSF.value = ApiState.loading(null)
        TaskRepo.barcodeScanData(barcode, orgCode).catch { e ->
            scanDataResponseSF.value = ApiState.error(e.toString(), null)
        }.collect {
            scanDataResponseSF.value = ApiState.success(it)
        }
    }

    fun groupNames(
        brandId: String, orgCode: String
    ) = viewModelScope.launch {
        groupNameResponseSF.value = ApiState.loading(null)
        TaskRepo.groupNames(brandId, orgCode).catch { e ->
            groupNameResponseSF.value = ApiState.error(e.toString(), null)
        }.collect {
            groupNameResponseSF.value = ApiState.success(it)
        }
    }

    fun productNames(
        itemId: String, orgCode: String
    ) = viewModelScope.launch {
        productNameResponseSF.value = ApiState.loading(null)
        TaskRepo.productNames(itemId, orgCode).catch { e ->
            productNameResponseSF.value = ApiState.error(e.toString(), null)
        }.collect {
            productNameResponseSF.value = ApiState.success(it)
        }
    }

    ///TODO:: RMIL
    fun bases(zoneId: String, orgCode: String) = viewModelScope.launch {
        baseResponseSF.value = ApiState.loading(null)
        TaskRepo.bases(zoneId, orgCode).catch { e ->
            baseResponseSF.value = ApiState.error(e.toString(), null)
        }.collect {
            baseResponseSF.value = ApiState.success(it)
        }
    }

    fun rmilProductModels(
        brandId: String, orgCode: String
    ) = viewModelScope.launch {
        rmilProductModelResponseSF.value = ApiState.loading(null)
        TaskRepo.rmilProductModels(brandId, orgCode).catch { e ->
            rmilProductModelResponseSF.value = ApiState.error(e.toString(), null)
        }.collect {
            rmilProductModelResponseSF.value = ApiState.success(it)
        }
    }

    fun productCodes(
        productId: String, orgCode: String
    ) = viewModelScope.launch {
        productCodeResponseSF.value = ApiState.loading(null)
        TaskRepo.productCodes(productId, orgCode).catch { e ->
            productCodeResponseSF.value = ApiState.error(e.toString(), null)
        }.collect {
            productCodeResponseSF.value = ApiState.success(it)
        }
    }

    fun problems(
        productId: String = "12", orgCode: String
    ) = viewModelScope.launch {
        problemResponseSF.value = ApiState.loading(null)
        TaskRepo.problems(productId, orgCode).catch { e ->
            problemResponseSF.value = ApiState.error(e.toString(), null)
        }.collect {
            problemResponseSF.value = ApiState.success(it)
        }
    }

    fun subProblems(
        productId: String = "12", orgCode: String
    ) = viewModelScope.launch {
        subProblemResponseSF.value = ApiState.loading(null)
        TaskRepo.subProblems(productId, orgCode).catch { e ->
            subProblemResponseSF.value = ApiState.error(e.toString(), null)
        }.collect {
            subProblemResponseSF.value = ApiState.success(it)
        }
    }

    fun spareParts(
        productId: String = "12", orgCode: String
    ) = viewModelScope.launch {
        sparePartsResponseSF.value = ApiState.loading(null)
        TaskRepo.spareParts(productId, orgCode).catch { e ->
            sparePartsResponseSF.value = ApiState.error(e.toString(), null)
        }.collect {
            sparePartsResponseSF.value = ApiState.success(it)
        }
    }

    // save feedback
    fun saveFeedback(feedbackData: FeedbackData, orgCode: String) = viewModelScope.launch {
        feedbackDataResponseSF.value = ApiState.loading(null)
        TaskRepo.sendFeedback(feedbackData, orgCode).catch { e ->
            feedbackDataResponseSF.value = ApiState.error(e.toString(), null)
        }.collect {
            feedbackDataResponseSF.value = ApiState.success(it)
        }
    }

    fun updateFeedback(feedbackData: FeedbackData, orgCode: String) = viewModelScope.launch {
        feedbackDataResponseSF.value = ApiState.loading(null)
        TaskRepo.updateFeedback(feedbackData, orgCode).catch { e ->
            feedbackDataResponseSF.value = ApiState.error(e.toString(), null)
        }.collect {
            feedbackDataResponseSF.value = ApiState.success(it)
        }
    }


}