package com.prangroup.mis.rele_service.task.list

import android.Manifest
import android.annotation.SuppressLint
import android.content.DialogInterface
import android.content.pm.PackageManager
import android.os.Bundle
import android.text.SpannableStringBuilder
import android.text.TextUtils
import android.transition.AutoTransition
import android.transition.TransitionManager
import android.util.Log
import android.view.View
import android.view.animation.Animation
import android.view.animation.AnimationUtils
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.ImageButton
import android.widget.Spinner
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.text.color
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.flexbox.AlignItems
import com.google.android.flexbox.FlexDirection
import com.google.android.flexbox.FlexboxLayoutManager
import com.google.android.flexbox.JustifyContent
import com.google.android.material.snackbar.Snackbar
import com.google.android.material.textfield.TextInputLayout
import com.google.gson.JsonObject
import com.journeyapps.barcodescanner.ScanContract
import com.journeyapps.barcodescanner.ScanIntentResult
import com.journeyapps.barcodescanner.ScanOptions
import com.prangroup.mis.rele_service.R
import com.prangroup.mis.rele_service.common.AdapterAssistantACT
import com.prangroup.mis.rele_service.common.AdapterOtherACT
import com.prangroup.mis.rele_service.common.AdapterSpareACT
import com.prangroup.mis.rele_service.common.Constant
import com.prangroup.mis.rele_service.common.Constant.IT_CONTACT_NO
import com.prangroup.mis.rele_service.common.Constant.IT_LOCATION
import com.prangroup.mis.rele_service.common.Constant.IT_NAME
import com.prangroup.mis.rele_service.common.Constant.IT_TICKET_ID
import com.prangroup.mis.rele_service.common.Constant.SP_IS_RL_ASSIGNED_ACT
import com.prangroup.mis.rele_service.common.DialogCommon
import com.prangroup.mis.rele_service.common.DialogCommon2
import com.prangroup.mis.rele_service.common.DialogCommonListener
import com.prangroup.mis.rele_service.common.DialogImageToTextDetection
import com.prangroup.mis.rele_service.common.DialogMultipleSelection
import com.prangroup.mis.rele_service.common.DialogMultipleSelectionListener
import com.prangroup.mis.rele_service.common.FgCodeDialogItemListener
import com.prangroup.mis.rele_service.common.LoadingDialog
import com.prangroup.mis.rele_service.common.SP
import com.prangroup.mis.rele_service.common.SearchDialog
import com.prangroup.mis.rele_service.common.Utils.Companion.customSnackBar
import com.prangroup.mis.rele_service.common.Utils.Companion.datePickerDialog
import com.prangroup.mis.rele_service.common.Utils.Companion.getOrgCode
import com.prangroup.mis.rele_service.common.Utils.Companion.hideKeyboard
import com.prangroup.mis.rele_service.common.Utils.Companion.nextAnimation
import com.prangroup.mis.rele_service.common.Utils.Companion.previousAnimation
import com.prangroup.mis.rele_service.common.Utils.Companion.sTo
import com.prangroup.mis.rele_service.common.toast
import com.prangroup.mis.rele_service.databinding.ActivityAssignedTaskBinding
import com.prangroup.mis.rele_service.task.list.adapter.AssistantAdapter
import com.prangroup.mis.rele_service.task.list.adapter.OtherAdapter
import com.prangroup.mis.rele_service.task.list.adapter.OtherItemClick
import com.prangroup.mis.rele_service.task.list.adapter.SpareAdapter
import com.prangroup.mis.rele_service.task.list.adapter.SpareOtherItemClick
import com.prangroup.mis.rele_service.task.list.adapter.SubProblemAdapter
import com.prgmis.libservice.models.Assistant
import com.prgmis.libservice.models.AssistantResponse
import com.prgmis.libservice.models.BrandName
import com.prgmis.libservice.models.ClassName
import com.prgmis.libservice.models.ComplainType
import com.prgmis.libservice.models.ComplainTypeResponse1
import com.prgmis.libservice.models.FeedbackData
import com.prgmis.libservice.models.ModelCode
import com.prgmis.libservice.models.OtherPart
import com.prgmis.libservice.models.Problem
import com.prgmis.libservice.models.ProductName
import com.prgmis.libservice.models.ScanDataResponse
import com.prgmis.libservice.models.SparePart
import com.prgmis.libservice.models.SubProblem
import com.prgmis.libservice.models.TaskResponse
import com.prgmis.libservice.models.TaskStatus
import com.prgmis.libservice.models.UOtherPartResponse
import com.prgmis.libservice.models.UProblemResponse
import com.prgmis.libservice.models.USparePartResponse
import com.prgmis.libservice.models.USubProblemResponse
import com.prgmis.libservice.models.WarrantyStatus
import com.prgmis.libservice.models.WarrantyStatusResponse1
import com.prgmis.libservice.utils.Status
import kotlinx.coroutines.launch


class TaskActivity : AppCompatActivity(), View.OnClickListener, AssistantAdapter.TechItemClick,
    DialogCommonListener, DialogMultipleSelectionListener, SubProblemAdapter.ItemClick,
    SpareOtherItemClick, OtherItemClick, FgCodeDialogItemListener,
    DialogImageToTextDetection.ImageToTextDialogListener {

    private val binding by lazy { ActivityAssignedTaskBinding.inflate(layoutInflater) }
    private val loadingDialog by lazy { LoadingDialog(this) }
    private val taskVM by lazy { ViewModelProvider(this)[TaskVM::class.java] }

    private val sp by lazy { SP(this) }
    private val userResponse by lazy { sTo(sp.getStringData(Constant.SP_USER_INFO)) }

    private var ticketId: String? = null
    private var customerName: String? = null
    private var customerMobileNo: String? = null
    private var customerAddress: String = ""

    private val assistantAdapter by lazy { AssistantAdapter(selectedAssistants, this) }
    private val subProblemAdapter by lazy { SubProblemAdapter(checkedSubProblems, this) }
    private val spareAdapter by lazy { SpareAdapter(selectedSpareParts, this) }
    private val otherAdapter by lazy { OtherAdapter(selectedOtherParts, this) }

    private val brandNames = mutableListOf<BrandName>()
    private val groupNames = mutableListOf<ClassName>()
    private val codes = mutableListOf<ModelCode>()
    private val productNames = mutableListOf<ProductName>()

    private val taskStatus = mutableListOf<TaskStatus>()
    private val wStatus = mutableListOf<WarrantyStatus>()
    private val problems = mutableListOf<Problem>()
    private val subProblems = mutableListOf<SubProblem>()
    private val checkedSubProblems = mutableListOf<SubProblem>()
    private val cTypes = mutableListOf<ComplainType>()

    private val assistants = mutableListOf<Assistant>()
    private val selectedAssistants = mutableListOf<Assistant>()
    private var assistant: Assistant? = null

    private val spareParts = mutableListOf<SparePart>()
    private val selectedSpareParts = mutableListOf<SparePart>()
    private val otherParts = mutableListOf<OtherPart>()
    private val selectedOtherParts = mutableListOf<OtherPart>()

    //private var tech: Tech? = null
    private var sparePart: SparePart? = null
    private var otherPart: OtherPart? = null

    // animation
    private val rotateOpen: Animation by lazy {
        AnimationUtils.loadAnimation(
            this, R.anim.rotate_open
        )
    }

    /*private val rotateClose: Animation by lazy {
        AnimationUtils.loadAnimation(
            this, R.anim.rotate_close
        )
    }*/
    private val fromBottom: Animation by lazy {
        AnimationUtils.loadAnimation(
            this, R.anim.bottom_from
        )
    }
    private val toBottom: Animation by lazy { AnimationUtils.loadAnimation(this, R.anim.bottom_to) }

    //private var detailDialog: DialogImageToTextDetection? = null
    //private lateinit var imageCaptureLauncher: ActivityResultLauncher<Intent>
    //private lateinit var cameraPermissionLauncher: ActivityResultLauncher<String>
    private val checkedItem by lazy { sp.getIntData(Constant.SP_ORG_SELECTION_SHOWCASE_COUNT) }

    @SuppressLint("NotifyDataSetChanged")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(binding.root)
        setToolbar()
        getIntentData()
        setupRV()
        observeData()
        askForCameraPermission()

        binding.apply {
            // click listener
            toolbar.ibBack.setOnClickListener(this@TaskActivity)
            fabNext.setOnClickListener(this@TaskActivity)
            fabPrevious.setOnClickListener(this@TaskActivity)
            page4.ibEc.setOnClickListener(this@TaskActivity)
            page1.tilBarCode.setEndIconOnClickListener { scanOptions() }
            page1.tilBarCode.setEndIconOnLongClickListener {
                //openCamera()
                //showSerialEntryDialog()
                false
            }
            page2.tvValueSalesDate.setOnClickListener(this@TaskActivity)
            page1.tvValueFgCode.setOnClickListener {
                if (codes.size > 0) {
                    val searchDialog = SearchDialog(this@TaskActivity, codes, this@TaskActivity)
                    searchDialog.showDialog()
                }
            }
            // spinner item click listener
            page1.spValueBrandName.onItemSelectedListener =
                object : AdapterView.OnItemSelectedListener {
                    override fun onNothingSelected(parent: AdapterView<*>?) {
                    }

                    override fun onItemSelected(
                        parent: AdapterView<*>?, view: View?, position: Int, id: Long
                    ) {
                        // get group name according to brand id
                        if (position > 0) taskVM.setIndexBrandName(position - 1)
                        if (!taskVM.isDataExist.value!! && position > 0) {
                            // reset, level 1
                            resetBarcodeScannerData(1)
                            //taskVM.setIndexBrandName(position - 1)
                            taskVM.groupNames(
                                brandNames[taskVM.selectedIndexBrandName.value!!].id,
                                getOrgCode(checkedItem)
                            )
                        }
                    }

                }
            page1.spValueGroupName.onItemSelectedListener =
                object : AdapterView.OnItemSelectedListener {
                    override fun onNothingSelected(parent: AdapterView<*>?) {
                    }

                    override fun onItemSelected(
                        parent: AdapterView<*>?, view: View?, position: Int, id: Long
                    ) {
                        // get product name according to item id
                        if (position > 0) taskVM.setIndexGroupName(position - 1)
                        if (!taskVM.isDataExist.value!! && position > 0) {
                            // reset, level 2
                            resetBarcodeScannerData(2)
                            //taskVM.setIndexGroupName(position - 1)
                            taskVM.productNames(
                                groupNames[taskVM.selectedIndexGroupName.value!!].id,
                                getOrgCode(checkedItem)
                            )
                        }
                    }

                }
            page1.spValueFgName.onItemSelectedListener =
                object : AdapterView.OnItemSelectedListener {
                    override fun onNothingSelected(parent: AdapterView<*>?) {
                    }

                    override fun onItemSelected(
                        parent: AdapterView<*>?, view: View?, position: Int, id: Long
                    ) {
                        // get product code according to item id
                        if (position > 0) taskVM.setIndexFGName(position - 1)
                        Log.i("TAG", "observeData: ${taskVM.selectedIndexFGName.value}")
                        if (!taskVM.isDataExist.value!! && position > 0) {
                            // reset, level 3
                            resetBarcodeScannerData(3)
                            //taskVM.setIndexFGName(position - 1)
                            taskVM.productCodes(
                                productNames[taskVM.selectedIndexFGName.value!!].id,
                                getOrgCode(checkedItem)
                            )
                        }
                    }
                }/*page1.spValueFgCode.onItemSelectedListener =
                object : AdapterView.OnItemSelectedListener {
                    override fun onNothingSelected(parent: AdapterView<*>?) {
                    }

                    override fun onItemSelected(
                        parent: AdapterView<*>?, view: View?, position: Int, id: Long
                    ) {
                        //taskVM.setIndexFGCode(position)
                        */
            /**
             * FG name -> load problems
             * FG code -> spare parts*//*
                        if (position > 0) taskVM.setIndexFGCode(position - 1)
                        // load problems, spare parts according to product id
                        //if (!taskVM.isDataExist.value!! && position > 0) {
                        if (!taskVM.isInUpdateState.value!! && position > 0) {
                            //taskVM.setIndexFGCode(position - 1)
                            taskVM.problems(
                                this@TaskActivity,
                                productNames[taskVM.selectedIndexFGName.value!!].id
                            )
                            taskVM.spareParts(
                                this@TaskActivity, codes[taskVM.selectedIndexFGCode.value!!].id
                            )
                        }
                    }

                }*/
            // act click listener
            page2.actActual.setOnItemClickListener { _, _, position, _ ->
                taskVM.setIndexProblem(position)
                if (taskVM.selectedIndexProblem.value!! > -1) taskVM.subProblems(
                    problems[taskVM.selectedIndexProblem.value!!].id, getOrgCode(checkedItem)
                )
                // remove previous sub problems
                //resetRVSubProblem()
            }
            page2.actSub.setOnClickListener {
                // if problems has data & any individual problem is
                // selected then only user can view the dialog box
                if (problems.isNotEmpty() && taskVM.selectedIndexProblem.value!! > -1) {
                    DialogMultipleSelection(
                        activity = this@TaskActivity,
                        title = getString(R.string.select_sub_problems),
                        items = subProblems.map { it.name },
                        checked = subProblems.map { it.isChecked },
                        listener = this@TaskActivity
                    )
                    // remove previous sub problems
                    resetRVSubProblem()
                }
            }
            page2.actWStatus.setOnItemClickListener { _, _, position, _ ->
                taskVM.setIndexWStatus(position)
                Log.i("TAG", "onCreate: ${wStatus[position]}")
                // if wStatus is not available,
                // show the transaction container
                if (position == 2) shTransactionContainer(true)
                else shTransactionContainer(false)

            }

            page3.actStatus.setOnItemClickListener { _, _, position, _ ->
                taskVM.setIndexStatus(position)
            }
            page3.actType.setOnItemClickListener { _, _, position, _ ->
                taskVM.setIndexCTypes(position)
            }
            page3.actSolvedBy.setOnItemClickListener { _, _, i, _ ->
                assistant = page3.actSolvedBy.adapter.getItem(i) as Assistant
                if (assistant != null) {
                    if (!isAssistantIdExist(assistant!!.id.toInt())) {
                        selectedAssistants.add(assistant!!)
                        assistantAdapter.notifyDataSetChanged()
                    }
                }
                binding.page3.actSolvedBy.setText("")
                hideKeyboard(this@TaskActivity)
            }
            page4.actParts.setOnItemClickListener { _, _, position, _ ->
                sparePart = page4.actParts.adapter.getItem(position) as SparePart
                if (sparePart != null) {
                    if (!checkIdExisted(sparePart!!.id.toInt(), false)) {
                        // set qty default value is 1
                        // if previously it add/subtract
                        sparePart!!.qty = 1
                        selectedSpareParts.add(sparePart!!)
                        updateSelectedSpareParts()
                    }
                }
                page4.actParts.setText("")
                hideKeyboard(this@TaskActivity)
            }
            page4.actOthers.setOnItemClickListener { _, _, position, _ ->
                otherPart = page4.actOthers.adapter.getItem(position) as OtherPart
                if (otherPart != null) {
                    if (!checkIdExisted(otherPart!!.id.toInt(), true)) {
                        // set qty default value is 1
                        // if previously it add/subtract
                        otherPart!!.qty = 1
                        selectedOtherParts.add(otherPart!!)
                        updateSelectedOtherParts()
                    }
                }
                page4.actOthers.setText("")
                hideKeyboard(this@TaskActivity)
            }
            // save
            fabSave.setOnClickListener {
                if (userResponse.users != null) {
                    Log.d("TASK_DEBUG", "fabSave clicked → isUpdate=${taskVM.isInUpdateState.value} | problemIdx=${taskVM.selectedIndexProblem.value} | statusIdx=${taskVM.selectedIndexStatus.value} | cTypeIdx=${taskVM.selectedIndexCTypes.value}")
                    if (taskVM.isInUpdateState.value!!) taskVM.updateFeedback(
                        setupFeedbackData(), getOrgCode(checkedItem)
                    )
                    else taskVM.saveFeedback(setupFeedbackData(), getOrgCode(checkedItem))
                }
                //val gson = Gson()
                //Log.i("TAG", "onCreate: ${gson.toJson(setupFeedbackData())}")
            }

        }
        //  serial id: entry or scan image through camera
        // showcase: let user know the entry part
        //setupCameraPermissionLauncher()
        //setupImageCaptureLauncher()
        //showShowcaseForSerialId()
    }

    private fun getIntentData() {
        val bundle: Bundle? = intent.extras
        if (bundle != null) {
            ticketId = bundle.getString(IT_TICKET_ID).toString()
            customerName = bundle.getString(IT_NAME).toString()
            customerMobileNo = bundle.getString(IT_CONTACT_NO).toString()
            customerAddress = bundle.getString(IT_LOCATION).toString()
            try {
                //taskVM.setZoneId(bundle.getInt(IT_ZONE_ID))
                //Log.i("TAG", "okhttp: ${bundle.getInt(IT_ZONE_ID).toString()}")
                if (userResponse.users != null) {
                    loadCommonData(
                        bundle.getString(IT_TICKET_ID).toString(),
                        userResponse.users!!.zoneId.toString()
                    )
                }
            } catch (e: Exception) {
                Toast.makeText(
                    this@TaskActivity,
                    getString(R.string.zone) + " " + getString(R.string.data_not_found),
                    Toast.LENGTH_SHORT
                ).show()
            }
            // customer info, if it's not null
            if (ticketId != null && customerName != null && customerMobileNo != null) setCustomerInfo(
                ticketId!!, customerName!!, customerMobileNo!!, customerAddress
            )
            // change act hint text
            binding.page2.actSub.hint = getString(R.string.sub)
            // barcode not editable
            binding.page1.tilBarCode.editText!!.isFocusable = false
            binding.page1.tilBarCode.editText!!.isClickable = false
            binding.page1.tilBarCode.editText!!.isCursorVisible = false
            binding.page1.tilBarCode.editText!!.keyListener = null
            // set main solved by tech name
            setMainAssistantName()
        }
    }

    override fun onClick(p0: View?) {
        when (p0?.id) {
            R.id.ib_back -> {
                //finish()
                DialogCommon(
                    activity = this,
                    title = getString(R.string.exit),
                    message = getString(R.string.warning_exit),
                    dialogCommonListener = this
                )
            }

            R.id.fab_next -> {
                Log.d("TASK_DEBUG", "fabNext page=${taskVM.pageCount.value} | brandIdx=${taskVM.selectedIndexBrandName.value} | groupIdx=${taskVM.selectedIndexGroupName.value} | fgIdx=${taskVM.selectedIndexFGName.value} | codeIdx=${taskVM.selectedIndexFGCode.value} | wStatusIdx=${taskVM.selectedIndexWStatus.value} | problemIdx=${taskVM.selectedIndexProblem.value} | statusIdx=${taskVM.selectedIndexStatus.value} | cTypeIdx=${taskVM.selectedIndexCTypes.value} | salesDate=${binding.page2.tvValueSalesDate.text}")
                if (taskVM.checkPageValidation(
                        this,
                        binding.page2.tvValueSalesDate.text.toString(),
                        binding.page2.edtAmount.text.toString()
                    )
                ) {
                    nextAnimation(binding.viewFlipper, this)
                    binding.viewFlipper.showNext()
                    // if warranty status is not 'warranty not available'
                    // then clear the field
                    shTranWarrantyCheck()
                    taskVM.setPageCount(taskVM.pageCount.value!! + 1)
                    setToolbar()
                    shNextPreviousFab()
                    // if page count is 4 then visible save button
                    shSaveButton()
                } else {
                    Log.w("TASK_DEBUG", "fabNext BLOCKED at page=${taskVM.pageCount.value}")
                }
            }

            R.id.fab_previous -> {
                previousAnimation(binding.viewFlipper, this)
                binding.viewFlipper.showPrevious()
                taskVM.setPageCount(taskVM.pageCount.value!! - 1)
                setToolbar()
                shNextPreviousFab()
                // if page count is 4 then visible save button
                shSaveButton()
            }

            R.id.ib_ec -> {
                ecCL(binding.page4.clOtherContainer, binding.page4.ibEc)
            }

            R.id.tv_value_sales_date -> {
                if (!taskVM.isDataExist.value!!) {
                    datePickerDialog(this@TaskActivity, binding.page2.tvValueSalesDate) {}
                }
            }
        }
    }

    private fun loadCommonData(ticketId: String, zoneId: String) {
        loadingDialog.show()
        Log.d("TASK_DEBUG", "loadCommonData → ticketId=$ticketId | zoneId=$zoneId | orgCode=${getOrgCode(checkedItem)} | checkedItem=$checkedItem")
        //taskVM.getCommonData(this, zoneId)
        taskVM.getInitData(ticketId, zoneId, getOrgCode(checkedItem))
    }

    private fun observeData() {
        // INIT FETCH:
        // TODO: in this section, get a flag that
        //  consider is it in update mode or normal mode
        lifecycleScope.launch {
            taskVM.mInitDataResponseSF.collect {
                when (it.status) {
                    Status.SUCCESS -> {
                        loadingDialog.dismiss()
                        Log.d("TASK_DEBUG", "initCall SUCCESS → data=${if (it.data == null) "NULL" else "not null"}")
                        try {
                            if (it.data != null) {
                                Log.d("TASK_DEBUG", "isUpdate=${it.data!!.isUpdate} | feedbackId=${it.data!!.feedbackId}")
                                taskVM.isInUpdateState(it.data!!.isUpdate)
                                taskVM.setFeedbackId(it.data!!.feedbackId)

                                Log.d("TASK_DEBUG", "→ setTaskStatusACT")
                                setTaskStatusACT(it.data!!.taskResponse, it.data!!.isUpdate)
                                Log.d("TASK_DEBUG", "→ setWarrantyStatusACT")
                                setWarrantyStatusACT(
                                    it.data!!.warrantyStatusResponse, it.data!!.isUpdate
                                )
                                Log.d("TASK_DEBUG", "→ setComplainTypeACT")
                                setComplainTypeACT(
                                    it.data!!.complainTypeResponse, it.data!!.isUpdate
                                )
                                Log.d("TASK_DEBUG", "→ setAssistant")
                                setAssistant(it.data!!.assistantResponse, it.data!!.isUpdate)
                                Log.d("TASK_DEBUG", "→ setOtherParts")
                                setOtherParts(it.data!!.uOtherPartResponse, it.data!!.isUpdate)
                                // if is update state not enabled, then no need to
                                // execute below code
                                if (it.data!!.isUpdate) {
                                    Log.d("TASK_DEBUG", "→ setSpareParts")
                                    setSpareParts(it.data!!.uSparePartResponse, it.data!!.isUpdate)
                                    Log.d("TASK_DEBUG", "→ setUDataList")
                                    setUDataList(it.data!!.uScanDataResponse)
                                    Log.d("TASK_DEBUG", "→ setProblems")
                                    setProblems(it.data!!.uProblemResponse, it.data!!.isUpdate)
                                    Log.d("TASK_DEBUG", "→ setSubProblems")
                                    setSubProblems(
                                        it.data!!.uSubProblemResponse, it.data!!.isUpdate
                                    )
                                    // set remarks
                                    Log.d("TASK_DEBUG", "→ setting remarks/discount/barcode fields")
                                    binding.page3.edtRemark.setText(it.data!!.remarks)
                                    binding.page4.edtDiscount.setText(it.data!!.discount)
                                    binding.page4.edtDiscountReason.setText(it.data!!.discountReason)
                                    // disable barcode icon
                                    binding.page1.tilBarCode.endIconMode =
                                        TextInputLayout.END_ICON_NONE
                                    binding.page1.tilBarCode.editText!!.setText(it.data!!.barcode)
                                    // check if its from update state
                                    // then set the data
                                    binding.page2.edtAmount.setText(it.data!!.tranAmount)
                                    if (!TextUtils.isEmpty(it.data!!.tranId)) binding.page2.edtId.setText(
                                        it.data!!.tranId
                                    )
                                } /*else {
                                    // showcase: let user know the entry part
                                    if (sp.getIntData(SP_SERIAL_NO_SHOWCASE_COUNT) < 3) showShowcaseForSerialId()
                                }*/
                                Log.d("TASK_DEBUG", "initCall SUCCESS → all steps completed OK")
                            }
                        } catch (e: Exception) {
                            Log.e("TASK_DEBUG", "initCall SUCCESS → EXCEPTION caught: ${e.javaClass.simpleName}: ${e.message}")
                            Log.e("TASK_DEBUG", "initCall SUCCESS → stacktrace: ${Log.getStackTraceString(e)}")
                            customSnackBar(
                                this@TaskActivity,
                                getString(R.string.network_error),
                                R.color.error_color,
                                0
                            )
                            Log.i("TAG", "observeData:1 ${e.message}")
                        }
                    }

                    Status.LOADING -> {
                        loadingDialog.show()
                    }

                    Status.ERROR -> {
                        loadingDialog.dismiss()
                        Log.e("TASK_DEBUG", "initCall ERROR → ${it.message}")
                        customSnackBar(
                            this@TaskActivity,
                            getString(R.string.network_error),
                            R.color.error_color,
                            0
                        )
                        Log.i("TAG", "observeData:2 ${it.message}")
                    }

                    Status.EMPTY -> {

                    }
                }
            }
        }
        // barcode scan result
        lifecycleScope.launch {
            taskVM.mScanDataResponseSF.collect {
                when (it.status) {
                    Status.SUCCESS -> {
                        loadingDialog.dismiss()
                        try {
                            if (it.data != null) {
                                // before fetch data from barcode
                                // reset all value and then scan
                                resetBarcodeOption()
                                if (it.data!!.isDataExist != 0) {
                                    taskVM.isDataExist(true)
                                    // set barcode list value
                                    brandNames.addAll(it.data!!.brandName)
                                    groupNames.addAll(it.data!!.className)
                                    productNames.addAll(it.data!!.productName)
                                    codes.addAll(it.data!!.modelCode)
                                    // setup spinner
                                    setupSpinner(
                                        it.data!!.brandName.map { it1 -> it1.name },
                                        binding.page1.spValueBrandName
                                    )
                                    setupSpinner(
                                        it.data!!.className.map { it1 -> it1.name },
                                        binding.page1.spValueGroupName
                                    )
                                    setupSpinner(
                                        it.data!!.productName.map { it1 -> it1.name },
                                        binding.page1.spValueFgName
                                    )/*setupSpinner(
                                        //it.data.modelCode.map { it1 -> it1.name },
                                        formatModelCodeWithName(it.data.modelCode),
                                        binding.page1.spValueFgCode
                                    )*/
                                    setupFgCodeView(it.data!!.modelCode)
                                    // set sales date
                                    if (it.data!!.salesDate != null) binding.page2.tvValueSalesDate.text =
                                        it.data!!.salesDate!!.replace("T00:00:00", "")
                                } else {
                                    taskVM.isDataExist(false)
                                    val list: List<String> = mutableListOf()
                                    brandNames.addAll(it.data!!.brandName)
                                    // reset, level 1
                                    resetBarcodeScannerData(1)
                                    // set spinner
                                    setupSpinner(
                                        it.data!!.brandName.map { it1 -> it1.name },
                                        binding.page1.spValueBrandName
                                    )
                                    setupSpinner(
                                        list, binding.page1.spValueGroupName
                                    )
                                    setupSpinner(
                                        list, binding.page1.spValueFgName
                                    )
                                    setupSpinner(
                                        list, binding.page1.spValueFgCode
                                    )
                                    // set sales date
                                    binding.page2.tvValueSalesDate.text =
                                        getString(R.string.select_date)
                                    // show dialog that manual entry is enable
                                    DialogCommon2(
                                        activity = this@TaskActivity,
                                        title = getString(R.string.message),
                                        message = getString(R.string.no_data_found_for_this_barcode),
                                        setCancelable = true,
                                        positiveBtnTitle = "OK",
                                        negativeBtnTitle = ""
                                    )
                                }
                            } else {
                                customSnackBar(
                                    this@TaskActivity,
                                    getString(R.string.no_data_available),
                                    R.color.error_color,
                                    0
                                )
                            }
                        } catch (e: Exception) {
                            customSnackBar(
                                this@TaskActivity,
                                getString(R.string.network_error) + "1",
                                R.color.error_color,
                                0
                            )
                            Log.i("TAG", "observeData: $e")
                        }
                    }

                    Status.LOADING -> {
                        loadingDialog.show()
                    }

                    Status.ERROR -> {
                        loadingDialog.dismiss()
                        customSnackBar(
                            this@TaskActivity,
                            getString(R.string.network_error),
                            R.color.error_color,
                            0
                        )
                    }

                    Status.EMPTY -> {

                    }
                }
            }
        }
        // class/group names
        lifecycleScope.launch {
            taskVM.mGroupNameResponseSF.collect {
                when (it.status) {
                    Status.SUCCESS -> {
                        loadingDialog.dismiss()
                        try {
                            if (it.data != null) {
                                if (it.data!!.className.isNotEmpty()) {
                                    // reset previous data
                                    if (groupNames.isNotEmpty()) groupNames.clear()
                                    groupNames.addAll(it.data!!.className)
                                    // set into spinner
                                    setupSpinner(
                                        it.data!!.className.map { it1 -> it1.name },
                                        binding.page1.spValueGroupName
                                    )
                                }
                            } else {
                                customSnackBar(
                                    this@TaskActivity,
                                    getString(R.string.no_data_available),
                                    R.color.error_color,
                                    0
                                )
                            }
                        } catch (e: Exception) {
                            customSnackBar(
                                this@TaskActivity,
                                getString(R.string.network_error),
                                R.color.error_color,
                                0
                            )
                        }
                    }

                    Status.LOADING -> {
                        loadingDialog.show()
                    }

                    Status.ERROR -> {
                        loadingDialog.dismiss()
                        customSnackBar(
                            this@TaskActivity,
                            getString(R.string.network_error),
                            R.color.error_color,
                            0
                        )
                    }

                    Status.EMPTY -> {

                    }
                }
            }
        }
        // product names
        lifecycleScope.launch {
            taskVM.mProductNameResponseSF.collect {
                when (it.status) {
                    Status.SUCCESS -> {
                        loadingDialog.dismiss()
                        try {
                            if (it.data != null) {
                                // reset previous data
                                if (productNames.isNotEmpty()) productNames.clear()
                                productNames.addAll(it.data!!.productName)
                                // set into spinner
                                setupSpinner(
                                    it.data!!.productName.map { it1 -> it1.name },
                                    binding.page1.spValueFgName
                                )

                            } else {
                                customSnackBar(
                                    this@TaskActivity,
                                    getString(R.string.no_data_available),
                                    R.color.error_color,
                                    0
                                )
                            }
                        } catch (e: Exception) {
                            customSnackBar(
                                this@TaskActivity,
                                getString(R.string.network_error),
                                R.color.error_color,
                                0
                            )
                        }
                    }

                    Status.LOADING -> {
                        loadingDialog.show()
                    }

                    Status.ERROR -> {
                        loadingDialog.dismiss()
                        customSnackBar(
                            this@TaskActivity,
                            getString(R.string.network_error),
                            R.color.error_color,
                            0
                        )
                    }

                    Status.EMPTY -> {

                    }
                }
            }
        }
        // product models/codes
        lifecycleScope.launch {
            taskVM.mProductCodeResponseSF.collect {
                when (it.status) {
                    Status.SUCCESS -> {
                        loadingDialog.dismiss()
                        try {
                            if (it.data != null) {
                                if (it.data!!.modelCode.isNotEmpty()) {
                                    // reset previous data
                                    if (codes.isNotEmpty()) codes.clear()
                                    codes.addAll(it.data!!.modelCode)
                                    // set into spinner
                                    /*setupSpinner(
                                        formatModelCodeWithName(it.data.modelCode),
                                        binding.page1.spValueFgCode
                                    )*/
                                    setupFgCodeView(it.data!!.modelCode)
                                }
                            } else {
                                customSnackBar(
                                    this@TaskActivity,
                                    getString(R.string.no_data_available),
                                    R.color.error_color,
                                    0
                                )
                            }
                        } catch (e: Exception) {
                            customSnackBar(
                                this@TaskActivity,
                                getString(R.string.network_error),
                                R.color.error_color,
                                0
                            )
                        }
                    }

                    Status.LOADING -> {
                        loadingDialog.show()
                    }

                    Status.ERROR -> {
                        loadingDialog.dismiss()
                        customSnackBar(
                            this@TaskActivity,
                            getString(R.string.network_error),
                            R.color.error_color,
                            0
                        )
                    }

                    Status.EMPTY -> {

                    }
                }
            }
        }

        // problem result
        lifecycleScope.launch {
            taskVM.mProblemResponseSF.collect {
                when (it.status) {
                    Status.SUCCESS -> {
                        loadingDialog.dismiss()
                        try {
                            if (it.data != null) {
                                binding.page2.actActual.setText("")
                                taskVM.setIndexProblem(-1)
                                resetRVSubProblem()
                                // clear list
                                if (problems.isNotEmpty()) {
                                    problems.clear()
                                }
                                problems.addAll(it.data!!.problems)
                                // set into adapter
                                binding.page2.actActual.setAdapter(
                                    ArrayAdapter(this@TaskActivity,
                                        R.layout.item_sp_option,
                                        it.data!!.problems.map { it1 -> it1.name })
                                )
                            } else {
                                customSnackBar(
                                    this@TaskActivity,
                                    getString(R.string.no_data_available),
                                    R.color.error_color,
                                    0
                                )
                            }
                        } catch (e: Exception) {
                            customSnackBar(
                                this@TaskActivity,
                                getString(R.string.network_error),
                                R.color.error_color,
                                0
                            )
                        }
                    }

                    Status.LOADING -> {
                        loadingDialog.show()
                    }

                    Status.ERROR -> {
                        loadingDialog.dismiss()
                        customSnackBar(
                            this@TaskActivity,
                            getString(R.string.network_error),
                            R.color.error_color,
                            0
                        )
                    }

                    Status.EMPTY -> {

                    }
                }
            }
        }
        // sub problem result
        lifecycleScope.launch {
            taskVM.mSubProblemResponseSF.collect {
                when (it.status) {
                    Status.SUCCESS -> {
                        loadingDialog.dismiss()
                        try {
                            if (it.data != null) {
                                if (subProblems.isNotEmpty()) {
                                    subProblems.clear()
                                }
                                subProblems.addAll(it.data!!.subProblems)
                            } else {
                                customSnackBar(
                                    this@TaskActivity,
                                    getString(R.string.no_data_available),
                                    R.color.error_color,
                                    0
                                )
                            }
                        } catch (e: Exception) {
                            customSnackBar(
                                this@TaskActivity,
                                getString(R.string.network_error),
                                R.color.error_color,
                                0
                            )
                        }
                    }

                    Status.LOADING -> {
                        loadingDialog.show()
                    }

                    Status.ERROR -> {
                        loadingDialog.dismiss()
                        customSnackBar(
                            this@TaskActivity,
                            getString(R.string.network_error),
                            R.color.error_color,
                            0
                        )
                    }

                    Status.EMPTY -> {

                    }
                }
            }
        }
        // spare parts result
        lifecycleScope.launch {
            taskVM.mSparePartsResponseSF.collect {
                when (it.status) {
                    Status.SUCCESS -> {
                        loadingDialog.dismiss()
                        try {
                            if (it.data != null) {
                                //if (it.data.spareParts.isNotEmpty()) {
                                if (spareParts.isNotEmpty()) {
                                    spareParts.clear()
                                }
                                spareParts.addAll(it.data!!.spareParts)
                                // set into adapter
                                val adapterSpareACT = AdapterSpareACT(
                                    this@TaskActivity, spareParts
                                )
                                binding.page4.actParts.setAdapter(adapterSpareACT)
                                //}
                            } else {
                                customSnackBar(
                                    this@TaskActivity,
                                    getString(R.string.no_data_available),
                                    R.color.error_color,
                                    0
                                )
                            }
                        } catch (e: Exception) {
                            customSnackBar(
                                this@TaskActivity,
                                getString(R.string.network_error),
                                R.color.error_color,
                                0
                            )
                        }
                    }

                    Status.LOADING -> {
                        loadingDialog.show()
                    }

                    Status.ERROR -> {
                        loadingDialog.dismiss()
                        customSnackBar(
                            this@TaskActivity,
                            getString(R.string.network_error),
                            R.color.error_color,
                            0
                        )
                    }

                    Status.EMPTY -> {

                    }
                }
            }
        }

        // save & update result
        lifecycleScope.launch {
            taskVM.mFeedbackDataResponseSF.collect {
                when (it.status) {
                    Status.SUCCESS -> {
                        loadingDialog.dismiss()
                        Log.d("TASK_DEBUG", "saveFeedback SUCCESS → raw response: ${it.data}")
                        try {
                            if (it.data != null) {
                                val result: JsonObject = it.data!!
                                if (result.has("Status")) {
                                    val statusOk = result.get("Status").asBoolean
                                    val message = result.get("Message")?.toString()
                                    Log.d("TASK_DEBUG", "saveFeedback → Status=$statusOk | Message=$message")
                                    if (statusOk) {
                                        Log.d("DEBUG_PENDING", "=== TaskActivity SAVE SUCCESS === message=$message, selectedStatusIndex=${taskVM.selectedIndexStatus.value}, complainStatusId=${if (taskStatus.isNotEmpty() && taskVM.selectedIndexStatus.value!! >= 0) taskStatus[taskVM.selectedIndexStatus.value!!].id else "N/A"}")
                                        result.get("Message").toString().replace("\"", "")
                                            .toast(this@TaskActivity)
                                        // close the activity and flag value true for reload
                                        sp.saveBooleanValue(SP_IS_RL_ASSIGNED_ACT, true)
                                        finish()
                                    } else {
                                        Log.w("TASK_DEBUG", "saveFeedback → server returned Status=false | Message=$message")
                                        customSnackBar(
                                            this@TaskActivity,
                                            result.get("Message").toString(),
                                            R.color.error_color,
                                            0
                                        )
                                    }
                                } else {
                                    Log.w("TASK_DEBUG", "saveFeedback → response has no 'Status' field: $result")
                                    customSnackBar(
                                        this@TaskActivity,
                                        getString(R.string.no_data_available),
                                        R.color.error_color,
                                        0
                                    )
                                }
                            } else {
                                Log.w("TASK_DEBUG", "saveFeedback → data is null")
                                customSnackBar(
                                    this@TaskActivity,
                                    getString(R.string.no_data_available),
                                    R.color.error_color,
                                    0
                                )
                            }

                        } catch (e: Exception) {
                            Log.e("TASK_DEBUG", "saveFeedback SUCCESS → EXCEPTION: ${e.javaClass.simpleName}: ${e.message}")
                            Log.e("TASK_DEBUG", "saveFeedback SUCCESS → stacktrace: ${Log.getStackTraceString(e)}")
                            customSnackBar(
                                this@TaskActivity,
                                getString(R.string.network_error),
                                R.color.error_color,
                                0
                            )
                        }
                    }

                    Status.LOADING -> {
                        loadingDialog.show()
                    }

                    Status.ERROR -> {
                        loadingDialog.dismiss()
                        Log.e("TASK_DEBUG", "saveFeedback ERROR → ${it.message}")
                        customSnackBar(
                            this@TaskActivity,
                            getString(R.string.network_error),
                            R.color.error_color,
                            0
                        )
                    }

                    Status.EMPTY -> {

                    }
                }
            }
        }
    }

    // update state
    private fun setTaskStatusACT(taskResponse: TaskResponse, isUpdateEnable: Boolean) {
        if (taskStatus.isNotEmpty()) taskStatus.clear()
        taskStatus.addAll(taskResponse.taskStatus)
        Log.d("TASK_DEBUG", "setTaskStatusACT → list size=${taskStatus.size} | ids=${taskStatus.map { it.id }}")
        // set into adapter
        val taskStatusAdapter =
            ArrayAdapter(this@TaskActivity, R.layout.item_sp_option, taskStatus.map { it.name })
        binding.page3.actStatus.setAdapter(taskStatusAdapter)
        // check if its updated id exist
        if (isUpdateEnable) {
            if (taskResponse.selected.isNotEmpty()) {
                val selectedId = taskResponse.selected[0].id
                val index =
                    taskStatus.indexOf(taskStatus.find { it.id == selectedId })
                //taskStatus.indexOf(taskStatus.find { it.id.toInt() == taskResponse.selected[0].id })
                Log.d("TASK_DEBUG", "setTaskStatusACT → selectedId=$selectedId | index=$index")
                if (index >= 0) {
                    binding.page3.actStatus.setText(taskStatus[index].name, false)
                    // set index
                    taskVM.setIndexStatus(index)
                } else {
                    Log.w("TASK_DEBUG", "setTaskStatusACT → selectedId=$selectedId NOT FOUND in list")
                }
            } else {
                Log.d("TASK_DEBUG", "setTaskStatusACT → selected list is empty, skipping pre-fill")
            }
        }
    }

    private fun setWarrantyStatusACT(
        warrantyStatusResponse: WarrantyStatusResponse1, isUpdateEnable: Boolean
    ) {
        if (wStatus.isNotEmpty()) wStatus.clear()
        wStatus.addAll(warrantyStatusResponse.warrantyStatus)
        Log.d("TASK_DEBUG", "setWarrantyStatusACT → list size=${wStatus.size} | ids=${wStatus.map { it.id }}")
        // set into adapter
        val wStatusAdapter =
            ArrayAdapter(this@TaskActivity, R.layout.item_sp_option, wStatus.map { it.name })
        binding.page2.actWStatus.setAdapter(wStatusAdapter)
        // check if its updated id exist
        if (isUpdateEnable) {
            if (warrantyStatusResponse.selected.isNotEmpty()) {
                val selectedId = warrantyStatusResponse.selected[0].id
                val index =
                    wStatus.indexOf(wStatus.find { it.id == selectedId })
                //wStatus.indexOf(wStatus.find { it.id.toInt() == warrantyStatusResponse.selected[0].id })
                Log.d("TASK_DEBUG", "setWarrantyStatusACT → selectedId=$selectedId | index=$index")
                if (index >= 0) {
                    binding.page2.actWStatus.setText(wStatus[index].name, false)
                    // set index
                    taskVM.setIndexWStatus(index)
                    // set tran info
                    shTransactionContainer(index == 2)
                } else {
                    Log.w("TASK_DEBUG", "setWarrantyStatusACT → selectedId=$selectedId NOT FOUND in list")
                }
            } else {
                Log.d("TASK_DEBUG", "setWarrantyStatusACT → selected list is empty, skipping pre-fill")
            }
        }
    }

    private fun setComplainTypeACT(
        complainTypeResponse: ComplainTypeResponse1, isUpdateEnable: Boolean
    ) {
        if (cTypes.isNotEmpty()) cTypes.clear()
        cTypes.addAll(complainTypeResponse.complainType)
        Log.d("TASK_DEBUG", "setComplainTypeACT → list size=${cTypes.size} | ids=${cTypes.map { it.id }}")
        // set into adapter
        val wStatusAdapter =
            ArrayAdapter(this@TaskActivity, R.layout.item_sp_option, cTypes.map { it.name })
        binding.page3.actType.setAdapter(wStatusAdapter)
        // check if its updated id exist
        if (isUpdateEnable) {
            if (complainTypeResponse.selected.isNotEmpty()) {
                val selectedId = complainTypeResponse.selected[0].id
                val index =
                    cTypes.indexOf(cTypes.find { it.id == selectedId })
                //cTypes.indexOf(cTypes.find { it.id.toInt() == complainTypeResponse.selected[0].id })
                Log.d("TASK_DEBUG", "setComplainTypeACT → selectedId=$selectedId | index=$index")
                if (index >= 0) {
                    binding.page3.actType.setText(cTypes[index].name, false)
                    // set index
                    taskVM.setIndexCTypes(index)
                } else {
                    Log.w("TASK_DEBUG", "setComplainTypeACT → selectedId=$selectedId NOT FOUND in list")
                }
            } else {
                Log.d("TASK_DEBUG", "setComplainTypeACT → selected list is empty, skipping pre-fill")
            }
        }
    }

    @SuppressLint("NotifyDataSetChanged")
    private fun setAssistant(assistantResponse: AssistantResponse, isUpdateEnable: Boolean) {
        if (assistantResponse.assistants.isNotEmpty()) {
            if (assistants.isNotEmpty()) {
                assistants.clear()
            }
            assistants.addAll(assistantResponse.assistants)
            val adapterAssistantACT = AdapterAssistantACT(
                this, assistants
            )
            binding.page3.actSolvedBy.setAdapter(adapterAssistantACT)
            // check if its updated id exist
            if (isUpdateEnable) {
                if (assistantResponse.selected.isNotEmpty()) {
                    for (i in assistantResponse.selected) {
                        for (j in assistants) {
                            //if (i.id == j.id.toInt()) selectedAssistants.add(j)
                            if (i.id == j.id) selectedAssistants.add(j)
                        }
                    }
                    assistantAdapter.notifyDataSetChanged()
                }
            }
        }
    }

    @SuppressLint("NotifyDataSetChanged")
    private fun setOtherParts(uOtherPartResponse: UOtherPartResponse, isUpdateEnable: Boolean) {
        if (uOtherPartResponse.otherParts.isNotEmpty()) {
            if (otherParts.isNotEmpty()) {
                otherParts.clear()
            }
            otherParts.addAll(uOtherPartResponse.otherParts)
            // set into adapter
            val adapterOtherACT = AdapterOtherACT(
                this@TaskActivity, otherParts
            )
            binding.page4.actOthers.setAdapter(adapterOtherACT)
            // check if its updated id exist
            if (isUpdateEnable) {
                if (uOtherPartResponse.selected.isNotEmpty()) {
                    selectedOtherParts.addAll(uOtherPartResponse.selected)
                    updateSelectedOtherParts()
                }
            }
        }
    }

    @SuppressLint("NotifyDataSetChanged")
    private fun setSpareParts(uSparePartResponse: USparePartResponse, isUpdateEnable: Boolean) {
        if (uSparePartResponse.spareParts.isNotEmpty()) {
            if (spareParts.isNotEmpty()) {
                spareParts.clear()
            }
            spareParts.addAll(uSparePartResponse.spareParts)
            // set into adapter
            val adapterSpareACT = AdapterSpareACT(
                this@TaskActivity, spareParts
            )
            binding.page4.actParts.setAdapter(adapterSpareACT)
            // check if its updated id exist
            if (isUpdateEnable) {
                if (uSparePartResponse.selected.isNotEmpty()) {
                    selectedSpareParts.addAll(uSparePartResponse.selected)
                    updateSelectedSpareParts()
                }
            }
        }
    }

    private fun setUDataList(it: ScanDataResponse) {
        Log.d("TASK_DEBUG", "setUDataList → brandName size=${it.brandName?.size} | className size=${it.className?.size} | productName size=${it.productName?.size} | modelCode size=${it.modelCode?.size}")
        taskVM.isDataExist(true)
        setupSpinner(
            it.brandName.map { it1 -> it1.name }, binding.page1.spValueBrandName
        )
        setupSpinner(
            it.className.map { it1 -> it1.name }, binding.page1.spValueGroupName
        )
        setupSpinner(
            it.productName.map { it1 -> it1.name }, binding.page1.spValueFgName
        )/*setupSpinner(
            formatModelCodeWithName(it.modelCode), binding.page1.spValueFgCode
        )*/
        setupFgCodeView(it.modelCode)
        // set barcode list value
        brandNames.addAll(it.brandName)
        groupNames.addAll(it.className)
        productNames.addAll(it.productName)
        codes.addAll(it.modelCode)
        // set sales date
        if (it.salesDate != null) binding.page2.tvValueSalesDate.text =
            it.salesDate!!.replace("T00:00:00", "")
    }

    private fun setProblems(uProblemResponse: UProblemResponse, isUpdateEnable: Boolean) {
        // clear list
        if (problems.isNotEmpty()) {
            problems.clear()
        }
        problems.addAll(uProblemResponse.problems)
        Log.d("TASK_DEBUG", "setProblems → list size=${problems.size} | ids=${problems.map { it.id }}")
        // set into adapter
        binding.page2.actActual.setAdapter(
            ArrayAdapter(this@TaskActivity,
                R.layout.item_sp_option,
                uProblemResponse.problems.map { it1 -> it1.name })
        )
        // check if its updated id exist
        if (isUpdateEnable) {
            if (uProblemResponse.selected.isNotEmpty()) {
                val selectedId = uProblemResponse.selected[0].id
                val index =
                    problems.indexOf(problems.find { it.id == selectedId })
                //problems.indexOf(problems.find { it.id.toInt() == uProblemResponse.selected[0].id })
                Log.d("TASK_DEBUG", "setProblems → selectedId=$selectedId | index=$index")
                if (index >= 0) {
                    binding.page2.actActual.setText(problems[index].name, false)
                    // set index
                    taskVM.setIndexProblem(index)
                } else {
                    Log.w("TASK_DEBUG", "setProblems → selectedId=$selectedId NOT FOUND in list")
                }
            } else {
                Log.d("TASK_DEBUG", "setProblems → selected list is empty, skipping pre-fill")
            }
        }
    }

    private fun setSubProblems(uSubProblemResponse: USubProblemResponse, isUpdateEnable: Boolean) {
        if (subProblems.isNotEmpty()) {
            subProblems.clear()
        }
        Log.d("TASK_DEBUG", "setSubProblems → subProblems=${uSubProblemResponse.subProblems?.size} | selected=${uSubProblemResponse.selected?.size}")
        if (!uSubProblemResponse.subProblems.isNullOrEmpty()) {
            subProblems.addAll(uSubProblemResponse.subProblems)
        }
        // check if its updated id exist
        if (isUpdateEnable) {
            if (!uSubProblemResponse.selected.isNullOrEmpty()) {
                for (i in uSubProblemResponse.selected) {
                    for (j in subProblems) {
                        if (i.id.lowercase().trim() == j.name.lowercase()
                                .trim()
                        ) checkedSubProblems.add(j)
                    }
                }
                // setup sub problems
                setupRVSubProblem()
                subProblemAdapter.notifyItemRangeInserted(0, checkedSubProblems.size)
            }
        }
    }

    /*private fun formatModelCodeWithName(lists: MutableList<ModelCode>): List<String> {
        return lists.map { it1 -> "[${it1.id}]\n${it1.name}" }
    }*/

    private fun isAssistantIdExist(id: Int): Boolean {
        for (i in selectedAssistants) {
            if (i.id.toInt() == id) {
                return true
            }
        }
        return false
    }

    private fun checkIdExisted(id: Int, isOthers: Boolean = false): Boolean {
        if (isOthers) {
            for (i in selectedOtherParts) {
                if (i.id.toInt() == id) {
                    return true
                }
            }
        } else {
            for (i in selectedSpareParts) {
                if (i.id.toInt() == id) {
                    return true
                }
            }
        }
        return false
    }

    private fun setToolbar() {
        if (taskVM.pageCount.value!! > taskVM.totalPage) taskVM.setPageCount(1)
        binding.toolbar.tvTitle.text =
            getString(R.string.page, "(${taskVM.pageCount.value!!}\\${taskVM.totalPage})")
        //Log.i("TAG", "setToolbar: $pageCount")
        hideKeyboard(this)
    }

    private fun setupRV() {
        // technician
        binding.page3.rvTechnician.layoutManager = FlexboxLayoutManager(this)
        (binding.page3.rvTechnician.layoutManager as FlexboxLayoutManager).flexDirection =
            FlexDirection.ROW
        (binding.page3.rvTechnician.layoutManager as FlexboxLayoutManager).justifyContent =
            JustifyContent.CENTER
        (binding.page3.rvTechnician.layoutManager as FlexboxLayoutManager).alignItems =
            AlignItems.CENTER
        binding.page3.rvTechnician.adapter = assistantAdapter
        // spare parts
        binding.page4.rvParts.layoutManager = LinearLayoutManager(this)
        binding.page4.rvParts.adapter = spareAdapter
        // other parts
        binding.page4.rvOthers.layoutManager = LinearLayoutManager(this)
        binding.page4.rvOthers.adapter = otherAdapter
    }

    private fun setupRVSubProblem() {
        // sub problem
        binding.page2.rvSubProblem.layoutManager = FlexboxLayoutManager(this)
        (binding.page2.rvSubProblem.layoutManager as FlexboxLayoutManager).flexDirection =
            FlexDirection.ROW
        (binding.page2.rvSubProblem.layoutManager as FlexboxLayoutManager).justifyContent =
            JustifyContent.CENTER
        (binding.page2.rvSubProblem.layoutManager as FlexboxLayoutManager).alignItems =
            AlignItems.CENTER
        binding.page2.rvSubProblem.adapter = subProblemAdapter
    }

    private fun resetBarcodeScannerData(level: Int) {
        when (level) {
            1 -> {
                // class/group name
                groupNames.clear()
                binding.page1.spValueGroupName.setSelection(-1)
                taskVM.setIndexGroupName(-1)
                // product name
                productNames.clear()
                binding.page1.spValueFgName.setSelection(-1)
                taskVM.setIndexFGName(-1)
                // product model
                codes.clear()
                binding.page1.spValueFgCode.setSelection(-1)
                binding.page1.tvValueFgCode.text = ""
                taskVM.setIndexFGCode(-1)
            }

            2 -> {
                // product name
                productNames.clear()
                binding.page1.spValueFgName.setSelection(-1)
                taskVM.setIndexFGName(-1)
                // product model
                codes.clear()
                binding.page1.spValueFgCode.setSelection(-1)
                binding.page1.tvValueFgCode.text = ""
                taskVM.setIndexFGCode(-1)
            }

            3 -> {
                // product model
                codes.clear()
                binding.page1.spValueFgCode.setSelection(-1)
                binding.page1.tvValueFgCode.text = ""
                taskVM.setIndexFGCode(-1)
            }
        }
    }

    @SuppressLint("NotifyDataSetChanged")
    private fun resetRVSubProblem() {
        // remove previous sub problems
        if (checkedSubProblems.isNotEmpty()) checkedSubProblems.clear()
        subProblemAdapter.notifyDataSetChanged()
    }

    @SuppressLint("NotifyDataSetChanged")
    private fun resetAllRV() {
        // remove previous sub problems
        if (checkedSubProblems.isNotEmpty()) checkedSubProblems.clear()
        subProblemAdapter.notifyDataSetChanged()
        // remove previous spare parts
        if (selectedSpareParts.isNotEmpty()) selectedSpareParts.clear()
        spareAdapter.notifyDataSetChanged()
        updateSelectedSpareParts()
        // remove previous other parts
        if (selectedOtherParts.isNotEmpty()) selectedOtherParts.clear()
        otherAdapter.notifyDataSetChanged()
        updateSelectedOtherParts()
    }

    private fun shNextPreviousFab() {
        if (taskVM.pageCount.value!! > 1) {
            binding.fabPrevious.visibility = View.VISIBLE
        } else {
            binding.fabPrevious.visibility = View.INVISIBLE
        }
        //Log.i("TAG", "shNextPreviousFab: $pageCount")
    }

    private fun setCustomerInfo(
        ticketId: String, name: String, mobileNo: String, location: String
    ) {
        binding.page1.tvValueTicketId.text = ticketId
        binding.page1.tvValueName.text = name
        binding.page1.tvValueContactNo.text = mobileNo
        binding.page1.tvValueLocation.text = location
    }

    private fun ecCL(cl: ConstraintLayout, ib: ImageButton) {
        // if already expanded
        if (cl.visibility == View.VISIBLE) {
            cl.visibility = View.GONE
            ib.setImageResource(R.drawable.ic_arrow_down_24)
        } else {
            TransitionManager.beginDelayedTransition(cl, AutoTransition())
            cl.visibility = View.VISIBLE
            ib.setImageResource(R.drawable.ic_arrow_up_24)
        }
    }

    private fun setMainAssistantName() {
        val color = ContextCompat.getColor(this, R.color.text_color)
        if (userResponse.users != null) {
            val text = SpannableStringBuilder().append(getString(R.string.solved_by))
                .color(color) { append(" " + userResponse.users!!.userName + " ") }
                .append(getString(R.string.have_any_assistant))
            binding.page3.tvSolvedByMain.text = text
        }
    }

    /**
     * TRANSACTION*/
    private fun shTransactionContainer(isShowed: Boolean) {
        if (isShowed) {
            binding.page2.tvBillInfo.visibility = View.VISIBLE
            binding.page2.clTransactionContainer.visibility = View.VISIBLE
        } else {
            binding.page2.tvBillInfo.visibility = View.GONE
            binding.page2.clTransactionContainer.visibility = View.GONE
        }
    }


    /**
     * SETUP SPINNER DATA*/
    private fun setupSpinner(lists: List<String>, spinner: Spinner) {
        val tempList = mutableListOf<String>()
        if (lists.isNotEmpty()) {
            tempList.addAll(lists)
            tempList.add(0, getString(R.string.select))
        }
        //val dataAdapter: ArrayAdapter<String> = ArrayAdapter<String>(this, android.R.layout.simple_spinner_item, lists)
        val dataAdapter: ArrayAdapter<String> =
            ArrayAdapter<String>(this, android.R.layout.simple_spinner_item, tempList)
        dataAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinner.adapter = dataAdapter
        // select 1st value, if barcode found
        if (taskVM.isDataExist.value!! && tempList.size > 0) spinner.setSelection(1)
    }

    @SuppressLint("SetTextI18n")
    private fun setupFgCodeView(lists: MutableList<ModelCode>) {
        if (lists.isNotEmpty()) {
            binding.page1.tvValueFgCode.text = getString(R.string.select)
        }
        // select 1st value, if barcode found
        if (taskVM.isDataExist.value!! && lists.size == 1) {
            binding.page1.tvValueFgCode.text = lists[0].fgCode + "\n" + lists[0].name
            // set first position for fg code & name
            taskVM.setIndexFGCode(0)
            taskVM.setIndexFGName(0)
            // get main problems and spare parts
            if (!taskVM.isInUpdateState.value!!) {
                //taskVM.setIndexFGCode(position - 1)
                if (productNames.size > 0) taskVM.problems(
                    productNames[taskVM.selectedIndexFGName.value!!].id, getOrgCode(checkedItem)
                )
                if (codes.size > 0) taskVM.spareParts(
                    codes[taskVM.selectedIndexFGCode.value!!].id, getOrgCode(checkedItem)
                )
            }
        } else {
            val searchDialog = SearchDialog(this@TaskActivity, lists, this@TaskActivity)
            searchDialog.showDialog()
        }
    }

    /**
     * FROM ADAPTER*/
    @SuppressLint("NotifyDataSetChanged")
    override fun onTechDeleteButtonClick(position: Int) {
        selectedAssistants.removeAt(position)
        assistantAdapter.notifyDataSetChanged()
    }

    /**
     * FROM DIALOG COMMON*/
    override fun onPositiveButton(dialogInterface: DialogInterface) {
        finish()
    }

    override fun onNegativeButton(dialogInterface: DialogInterface) {
        dialogInterface.dismiss()
    }

    /**
     * BARCODE SCAN*/
    // TODO: If the camera permission is accepted through
    //  the activity result, move to the QR scan page.
    private val requestPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted: Boolean ->
            if (!isGranted) {
                customSnackBar(
                    this,
                    getString(R.string.without_camera_permission_error),
                    R.color.error_color,
                    Snackbar.LENGTH_LONG
                )
            }
        }

    // TODO: Register the launcher for QR scan and result handler
    private val barcodeLauncher = registerForActivityResult(
        ScanContract()
    ) { result: ScanIntentResult ->
        if (result.contents != null) {
            binding.page1.tilBarCode.editText!!.setText(result.contents)
            taskVM.barcodeScanData(result.contents, getOrgCode(checkedItem))
            //taskVM.barcodeScanData(this)
        } else {
            Toast.makeText(this, getString(R.string.no_data_available), Toast.LENGTH_SHORT).show()
        }
    }

    private fun askForCameraPermission() {
        when {
            this.let {
                ContextCompat.checkSelfPermission(
                    it, Manifest.permission.CAMERA
                )
            } == PackageManager.PERMISSION_GRANTED -> {
            }

            ActivityCompat.shouldShowRequestPermissionRationale(
                this, Manifest.permission.CAMERA
            ) -> {
                requestPermissionLauncher.launch(Manifest.permission.CAMERA)
            }

            else -> {
                requestPermissionLauncher.launch(Manifest.permission.CAMERA)
            }
        }
    }

    private fun scanOptions() {
        val options = ScanOptions()
        options.setDesiredBarcodeFormats(ScanOptions.CODE_128)
        options.setPrompt("Scan BAR Code")
        //options.setCameraId(0) // Use a specific camera of the device

        options.setBeepEnabled(true) // Set true if want to beep sound
        options.setBarcodeImageEnabled(true)
        options.setOrientationLocked(true)
        barcodeLauncher.launch(options)
    }

    @SuppressLint("NotifyDataSetChanged")
    private fun resetBarcodeOption() {
        taskVM.setIndexBrandName(-1)
        taskVM.setIndexGroupName(-1)
        taskVM.setIndexFGName(-1)
        taskVM.setIndexFGCode(-1)

        brandNames.clear()
        groupNames.clear()
        codes.clear()
        productNames.clear()

        problems.clear()
        subProblems.clear()
        resetAllRV()

        spareParts.clear()
        selectedSpareParts.clear()
        spareAdapter.notifyDataSetChanged()

        otherParts.clear()
        selectedOtherParts.clear()
        otherAdapter.notifyDataSetChanged()

        binding.apply {
            page1.spValueBrandName.setSelection(-1)
            page1.spValueGroupName.setSelection(-1)
            page1.spValueFgName.setSelection(-1)
            page1.spValueFgCode.setSelection(-1)
            //page2.actActual.setSelection(-1)
            page2.actActual.setText("")
            page4.actParts.setText("")
            page4.actOthers.setText("")
            page4.tvSpareValue.text = ""
            page4.tvOtherValue.text = ""
        }
    }


    /**
     * FROM DIALOG SEARCH*/
    @SuppressLint("SetTextI18n")
    override fun clickOnItem(modelCode: ModelCode?, position: Int) {
        val i = codes.indexOf(modelCode)
        if (i >= 0) {
            taskVM.setIndexFGCode(i)
            binding.page1.tvValueFgCode.text = "${codes[i].fgCode}\n${codes[i].name}"
            //Log.i("TAG", "clickOnItem: ${codes[i].id}\n" + "${codes[i].name}")
        }
        /**
         * FG name -> load problems
         * FG code -> spare parts*/
        // load problems, spare parts according to product id
        if (!taskVM.isInUpdateState.value!! && i >= 0) {
            //taskVM.setIndexFGCode(position - 1)
            taskVM.problems(
                productNames[taskVM.selectedIndexFGName.value!!].id, getOrgCode(checkedItem)
            )
            taskVM.spareParts(
                codes[taskVM.selectedIndexFGCode.value!!].id, getOrgCode(checkedItem)
            )
        }
        //Log.i("TAG", "clickOnItem: $i ${taskVM.isInUpdateState.value}")
    }

    /**
     * FROM DIALOG SUB PROBLEM*/
    override fun onPositiveButton(dialogInterface: DialogInterface, position: Int) {
        // remove previous selected sub items
        setupRVSubProblem()
        subProblemAdapter.notifyItemRangeInserted(0, checkedSubProblems.size)
    }

    override fun onNegativeButton(dialogInterface: DialogInterface, position: Int) {

    }

    override fun onCheckedListener(
        dialogInterface: DialogInterface, position: Int, isChecked: Boolean
    ) {
        if (isChecked) {
            checkedSubProblems.add(subProblems[position])
        } else {
            checkedSubProblems.remove(subProblems[position])
        }
        //Log.i("TAG", "onCheckedListener: ${checkedSubProblems.size}")
    }

    /**
     * FROM ADAPTER SUB PROBLEM*/
    @SuppressLint("NotifyDataSetChanged")
    override fun onButtonClick(position: Int) {
        checkedSubProblems.removeAt(position)
        subProblemAdapter.notifyDataSetChanged()
    }

    /**
     * FROM SPARE PARTS
     */
    override fun onAddition(position: Int) {
        if (selectedSpareParts[position].qty > 0) {
            // set qty into by one
            selectedSpareParts[position].qty += 1
        }
        updateSelectedSpareParts()
    }

    override fun onSubtraction(position: Int) {
        if (selectedSpareParts[position].qty > 1) selectedSpareParts[position].qty -= 1
        updateSelectedSpareParts()
    }

    override fun onDelete(position: Int) {
        selectedSpareParts.removeAt(position)
        updateSelectedSpareParts()
    }

    override fun onEditable(position: Int) {

    }

    @SuppressLint("NotifyDataSetChanged")
    private fun updateSelectedSpareParts() {
        spareAdapter.notifyDataSetChanged()
        if (spareAdapter.getTotalAmount() != null) {
            binding.page4.tvSpareValue.text = spareAdapter.getTotalAmount()
            // discount section
            binding.page4.edtDiscount.visibility = View.VISIBLE
            binding.page4.edtDiscountReason.visibility = View.VISIBLE
        } else {
            binding.page4.tvSpareValue.text = ""
            // discount section
            binding.page4.edtDiscount.setText("")
            binding.page4.edtDiscount.visibility = View.INVISIBLE
            binding.page4.edtDiscountReason.setText("")
            binding.page4.edtDiscountReason.visibility = View.INVISIBLE
        }
    }

    /**
     * FROM OTHER PARTS
     */
    override fun onOtherAddition(position: Int) {
        if (selectedOtherParts[position].qty > 0) {
            // set qty into by one
            selectedOtherParts[position].qty += 1
        }
        updateSelectedOtherParts()
    }

    override fun onOtherSubtraction(position: Int) {
        if (selectedOtherParts[position].qty > 1) selectedOtherParts[position].qty -= 1
        updateSelectedOtherParts()
    }

    override fun onOtherDelete(position: Int) {
        selectedOtherParts.removeAt(position)
        updateSelectedOtherParts()
    }

    override fun onOtherEditable(position: Int) {

    }

    @SuppressLint("NotifyDataSetChanged")
    private fun updateSelectedOtherParts() {
        otherAdapter.notifyDataSetChanged()
        if (otherAdapter.getTotalAmount() != null) binding.page4.tvOtherValue.text =
            otherAdapter.getTotalAmount()
        else binding.page4.tvOtherValue.text = ""
    }

    /**
     * SETUP DATA*/
    private fun setupFeedbackData(): FeedbackData {
        val data = FeedbackData(
            ticketId!!,
            customerName!!,
            customerMobileNo!!,
            customerAddress,

            binding.page1.tilBarCode.editText!!.text.toString(),
            brandNames[taskVM.selectedIndexBrandName.value!!].id,
            groupNames[taskVM.selectedIndexGroupName.value!!].id,
            productNames[taskVM.selectedIndexFGName.value!!].id,
            codes[taskVM.selectedIndexFGCode.value!!].id,

            binding.page2.tvValueSalesDate.text.toString(),
            wStatus[taskVM.selectedIndexWStatus.value!!].id,
            problems[taskVM.selectedIndexProblem.value!!].id,
            checkedSubProblems,
            taskStatus[taskVM.selectedIndexStatus.value!!].id.toInt(),
            cTypes[taskVM.selectedIndexCTypes.value!!].id.toInt(),
            userResponse.users!!.userId,
            selectedAssistants.map { it.id },
            selectedSpareParts,
            selectedOtherParts,
            binding.page3.edtRemark.text.toString(),
            binding.page4.edtDiscount.text.toString(),
            binding.page4.edtDiscountReason.text.toString(),
            taskVM.feedBackId.value!!,

            binding.page2.edtAmount.text.toString(),
            binding.page2.edtId.text.toString(),
        )
        Log.d("TASK_DEBUG", "setupFeedbackData → feedbackId=${data.feedbackId} | ticketId=${data.ticketId} | mainProblemId=${data.mainProblemId} | warrantyStatusId=${data.warrantyStatusId} | complainStatusId=${data.complainStatusId} | complainTypeId=${data.complainTypeId} | brandName=${data.brandName} | groupName=${data.groupName} | productName=${data.productName} | productCode=${data.productCode} | salesDate=${data.salesDate}")
        Log.d("DEBUG_PENDING", "=== setupFeedbackData === ticketId=${data.ticketId}, complainStatusId=${data.complainStatusId}, isUpdate=${taskVM.isInUpdateState.value}")
        return data
    }

    /**
     * SAVE BUTTON
     * ANIMATION & VISIBILITY*/
    private fun shSaveButton() {
        val value =
            if (taskVM.isInUpdateState.value == true) getString(R.string.update) else getString(R.string.save)
        if (taskVM.pageCount.value!! == 4) {
            binding.fabSave.startAnimation(fromBottom)
            binding.fabNext.startAnimation(rotateOpen)
            //binding.fabSave.visibility = View.VISIBLE
            binding.rlFabSave.visibility = View.VISIBLE
            binding.tvFabLevel.text = value
            //binding.tvFabLevel.startAnimation(fromBottom)
        } else {
            //binding.fabSave.visibility = View.INVISIBLE
            binding.rlFabSave.visibility = View.INVISIBLE
            binding.fabSave.startAnimation(toBottom)
            //binding.tvFabLevel.startAnimation(toBottom)
        }
    }

    private fun shTranWarrantyCheck() {
        // if warranty status is not 'warranty not available'
        // then clear the field
        if (taskVM.pageCount.value == 2) {
            if (taskVM.selectedIndexWStatus.value != 2) {
                binding.page2.edtAmount.setText("")
                binding.page2.edtId.setText("")
            }
        }
    }

    /**
     * IMAGE PERMISSION & CAPTURE*//*private fun setupCameraPermissionLauncher() {
        cameraPermissionLauncher =
            registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
                if (isGranted) {
                    openCamera()
                } else {
                    Log.e("TAG", "Camera permission denied")
                }
            }
    }*/

    /*private fun openCamera() {
        val permission = Manifest.permission.CAMERA
        if (ContextCompat.checkSelfPermission(
                this, permission
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            val takePictureIntent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
            if (takePictureIntent.resolveActivity(packageManager) != null) {
                imageCaptureLauncher.launch(takePictureIntent)
            }
        } else {
            cameraPermissionLauncher.launch(permission)
        }
    }*/

    /*private fun setupImageCaptureLauncher() {
        imageCaptureLauncher =
            registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
                if (result.resultCode == RESULT_OK) {
                    val imageBitmap = result.data?.extras?.get("data") as? Bitmap
                    //val imageBitmap = result.data?.extras?.getParcelable<Bitmap>("data")
                    if (imageBitmap != null) {
                        detectImg(imageBitmap)
                        //Log.d("TAG", "Image captured successfully")
                    } else {
                        customSnackBar(
                            this@TaskActivity,
                            getString(R.string.image_capture_error),
                            R.color.error_color,
                            0
                        )
                    }
                }
            }
    }*/

    /**
     * IMAGE DETECTION*//*private fun detectImg(bitmap: Bitmap) {
        // create a FirebaseVisionImage object from the Bitmap
        val image = FirebaseVisionImage.fromBitmap(bitmap)
        // get an instance of the text recognizer
        val textRecognizer: FirebaseVisionTextRecognizer =
            FirebaseVision.getInstance().onDeviceTextRecognizer
        // process the image and extract text
        textRecognizer.processImage(image).addOnSuccessListener { result ->
            processTextRecognitionResult(result)
            //Log.i("TAG", "detectImg: $result")
        }.addOnFailureListener { e ->
            customSnackBar(
                this@TaskActivity, e.message.toString(), R.color.error_color, 0
            )
        }
    }

    private fun processTextRecognitionResult(result: FirebaseVisionText) {
        // process the text blocks and lines here
        for (block in result.textBlocks) {
            for (line in block.lines) {
                val lineText = line.text
                if (detailDialog != null) detailDialog!!.setupTilField(lineText)
                //Log.d("TAG", "detectImg: $lineText")
            }
        }
    }*/

    /**
     * SERIAL DIALOG*//*private fun showSerialEntryDialog() {
        detailDialog = DialogImageToTextDetection(this, this)
        if (detailDialog != null) detailDialog!!.show()
        hideKeyboard(this)
    }*/

    override fun clickOnScanButton() {
        //openCamera()
    }

    override fun clickOnOkButton(text: String) {
        binding.page1.tilBarCode.editText!!.setText(text)
        taskVM.barcodeScanData(text, getOrgCode(checkedItem))
        //text.toast(this)
    }

    /**
     * SHOWCASE*//*private fun showShowcaseForSerialId() {
        GuideView.Builder(this).setTitle(getString(R.string.serial_no_entry))
            .setContentText(getString(R.string.serial_no_entry_details))
            .setDismissType(DismissType.anywhere) //optional - default DismissType.targetView
            .setTargetView(binding.page1.ivShowcase).setContentTextSize(10) //optional
            .setTitleTextSize(12) //optional
            .setGuideListener {
                sp.saveIntValue(
                    SP_SERIAL_NO_SHOWCASE_COUNT, sp.getIntData(SP_SERIAL_NO_SHOWCASE_COUNT) + 1
                )*//*Toast.makeText(
                    this,
                    sp.getIntData(SP_SERIAL_NO_SHOWCASE_COUNT).toString(),
                    Toast.LENGTH_SHORT
                ).show()*//*
            }.build().show()
    }*/

}
