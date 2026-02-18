package com.prangroup.mis.rele_service.task.list

import android.Manifest
import android.annotation.SuppressLint
import android.content.DialogInterface
import android.content.pm.PackageManager
import android.os.Bundle
import android.text.InputType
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
import com.prangroup.mis.rele_service.common.Constant.IT_COMPLAIN_DATE
import com.prangroup.mis.rele_service.common.Constant.IT_CONTACT_NO
import com.prangroup.mis.rele_service.common.Constant.IT_LOCATION
import com.prangroup.mis.rele_service.common.Constant.IT_NAME
import com.prangroup.mis.rele_service.common.Constant.IT_TICKET_ID
import com.prangroup.mis.rele_service.common.Constant.IT_ZONE_ID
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
import com.prangroup.mis.rele_service.common.Utils.Companion.calculateWarrantyMonth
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
import com.prgmis.libservice.models.Base
import com.prgmis.libservice.models.BrandName
import com.prgmis.libservice.models.ClassName
import com.prgmis.libservice.models.Company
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
import com.prgmis.libservice.models.Tech
import com.prgmis.libservice.models.UOtherPartResponse
import com.prgmis.libservice.models.UProblemResponse
import com.prgmis.libservice.models.USparePartResponse
import com.prgmis.libservice.models.USubProblemResponse
import com.prgmis.libservice.models.WarrantyStatus
import com.prgmis.libservice.models.WarrantyStatusResponse1
import com.prgmis.libservice.models.Zone
import com.prgmis.libservice.utils.Status
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date


class TaskRmilActivity : AppCompatActivity(), View.OnClickListener, AssistantAdapter.TechItemClick,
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
    private var complainDate: String = ""
    private var assignZoneId: String = ""
    private var attendDate: String = SimpleDateFormat("yyyy-MM-dd").format(Date())

    private val assistantAdapter by lazy { AssistantAdapter(selectedAssistants, this) }
    private val subProblemAdapter by lazy { SubProblemAdapter(checkedSubProblems, this) }
    private val spareAdapter by lazy { SpareAdapter(selectedSpareParts, this) }
    private val otherAdapter by lazy { OtherAdapter(selectedOtherParts, this) }

    private val brandNames = mutableListOf<BrandName>()
    private val groupNames = mutableListOf<ClassName>()
    private val codes = mutableListOf<ModelCode>()
    private val productNames = mutableListOf<ProductName>()

    // TODO::RMIL
    private val techs = mutableListOf<Tech>()

    private val taskStatus = mutableListOf<TaskStatus>()
    private val wStatus = mutableListOf<WarrantyStatus>()
    private val problems = mutableListOf<Problem>()
    private val subProblems = mutableListOf<SubProblem>()
    private val checkedSubProblems = mutableListOf<SubProblem>()
    private val cTypes = mutableListOf<ComplainType>()

    private val companies = mutableListOf<Company>()
    private val zones = mutableListOf<Zone>()
    private val bases = mutableListOf<Base>()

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
            toolbar.ibBack.setOnClickListener(this@TaskRmilActivity)
            fabNext.setOnClickListener(this@TaskRmilActivity)
            fabPrevious.setOnClickListener(this@TaskRmilActivity)
            page4.ibEc.setOnClickListener(this@TaskRmilActivity)
            page1.tilBarCode.setEndIconOnClickListener { scanOptions() }
            page1.tilBarCode.setEndIconOnLongClickListener {
                //openCamera()
                //showSerialEntryDialog()
                false
            }
            page2.tvValueSalesDate.setOnClickListener(this@TaskRmilActivity)
            page1.tvValueFgCode.setOnClickListener {
                if (codes.size > 0) {
                    val searchDialog =
                        SearchDialog(this@TaskRmilActivity, codes, this@TaskRmilActivity)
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
                        if (position > 0) {
                            taskVM.setIndexBrandName(position - 1)/*Log.i(
                                "TAG",
                                "onItemSelected: ${companies[taskVM.selectedIndexBrandName.value!!]}"
                            )*/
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
                        if (position > 0) {
                            taskVM.setIndexGroupName(position - 1)/*Log.i(
                                "TAG",
                                "onItemSelected: ${brandNames[taskVM.selectedIndexGroupName.value!!]}"
                            )*/
                        }
                        if (!taskVM.isDataExist.value!! && position > 0) {
                            // reset, level 2
                            resetBarcodeScannerData(2)
                            //taskVM.setIndexBrandName(position - 1)
                            taskVM.rmilProductModels(
                                brandNames[taskVM.selectedIndexGroupName.value!!].id,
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
                        if (position > 0) {
                            taskVM.setIndexFGName(position - 1)/*Log.i(
                                "TAG",
                                "onItemSelected: ${techs[taskVM.selectedIndexFGName.value!!].technicianId} ${techs[taskVM.selectedIndexFGName.value!!].technicianName}"
                            )*/
                        }
                        if (!taskVM.isDataExist.value!! && position > 0) {
                            // reset, level 3
                            resetBarcodeScannerData(3)
                            //taskVM.setIndexFGName(position - 1)
                            taskVM.productCodes(
                                techs[taskVM.selectedIndexFGName.value!!].technicianId,
                                getOrgCode(checkedItem)
                            )
                        }
                    }
                }
            page1.spValueFgCode.onItemSelectedListener =
                object : AdapterView.OnItemSelectedListener {
                    override fun onNothingSelected(parent: AdapterView<*>?) {
                    }

                    override fun onItemSelected(
                        parent: AdapterView<*>?, view: View?, position: Int, id: Long
                    ) {
                        // get product code according to item id
                        if (position > 0) {
                            taskVM.setIndexFGCode(position - 1)/*Log.i(
                                "TAG",
                                "onItemSelected: ${codes[taskVM.selectedIndexFGCode.value!!]}"
                            )*/
                        }
                    }
                }
            // RMIL
            page1.spValueZone.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
                override fun onNothingSelected(parent: AdapterView<*>?) {
                }

                override fun onItemSelected(
                    parent: AdapterView<*>?, view: View?, position: Int, id: Long
                ) {
                    if (position > 0) {
                        taskVM.setIndexZone(position - 1)
                        taskVM.bases(zones[position - 1].zoneId, getOrgCode(checkedItem))
                        //Log.i("TAG", "onItemSelected: ${zones[taskVM.selectedIndexZone.value!!]}")
                        //Log.i("TAG", "onItemSelected: ${zones[position - 1].zoneId}  ${zones[position - 1].zoneName}")
                    }
                }

            }
            page1.spValueBase.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
                override fun onNothingSelected(parent: AdapterView<*>?) {
                }

                override fun onItemSelected(
                    parent: AdapterView<*>?, view: View?, position: Int, id: Long
                ) {
                    if (position > 0) {
                        taskVM.setIndexBase(position - 1)/*Log.i(
                            "TAG", "onItemSelected: ${bases[taskVM.selectedIndexBase.value!!]}"
                        )*/
                    }
                }

            }

            // act click listener
            page2.actActual.setOnItemClickListener { _, _, position, _ ->
                taskVM.setIndexProblem(position)/*Log.i(
                    "TAG", "onItemSelected: ${problems[taskVM.selectedIndexProblem.value!!]}"
                )*/
                // remove previous sub problems
                //resetRVSubProblem()
            }
            page2.actSub.setOnClickListener {
                // if problems has data & any individual problem is
                // selected then only user can view the dialog box
                if (problems.isNotEmpty() && taskVM.selectedIndexProblem.value!! > -1) {
                    DialogMultipleSelection(
                        activity = this@TaskRmilActivity,
                        title = getString(R.string.action_taken),
                        items = subProblems.map { it.name },
                        checked = subProblems.map { it.isChecked },
                        listener = this@TaskRmilActivity
                    )
                    // remove previous sub problems
                    resetRVSubProblem()
                }
            }
            page2.actWStatus.setOnItemClickListener { _, _, position, _ ->
                taskVM.setIndexWStatus(position)/*Log.i(
                    "TAG", "onItemSelected: ${wStatus[position]}"
                )*/
                // if wStatus is not available,
                // show the transaction container
                // comment out for RMIL
                //if (position == 2) shTransactionContainer(true)
                //else shTransactionContainer(false)

            }

            page3.actStatus.setOnItemClickListener { _, _, position, _ ->
                taskVM.setIndexStatus(position)/*Log.i(
                    "TAG", "onItemSelected: ${taskStatus[position]}"
                )*/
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
                hideKeyboard(this@TaskRmilActivity)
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
                hideKeyboard(this@TaskRmilActivity)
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
                hideKeyboard(this@TaskRmilActivity)
            }
            // save
            fabSave.setOnClickListener {
                if (userResponse.users != null) {
                    if (taskVM.isInUpdateState.value!!) taskVM.updateFeedback(
                        setupFeedbackData(), getOrgCode(checkedItem)
                    )
                    else taskVM.saveFeedback(setupFeedbackData(), getOrgCode(checkedItem))
                }
                //val gson = Gson()
                //Log.i("TAG", "onCreate: ${gson.toJson(setupFeedbackData())}")
            }

        }

    }

    private fun getIntentData() {
        val bundle: Bundle? = intent.extras
        if (bundle != null) {
            ticketId = bundle.getString(IT_TICKET_ID).toString()
            customerName = bundle.getString(IT_NAME).toString()
            customerMobileNo = bundle.getString(IT_CONTACT_NO).toString()
            customerAddress = bundle.getString(IT_LOCATION).toString()
            complainDate = bundle.getString(IT_COMPLAIN_DATE).toString()
            assignZoneId = bundle.getInt(IT_ZONE_ID).toString()

            // init setup for RMIL
            binding.page1.clStaffInfoContainer.visibility = View.VISIBLE
            binding.page1.tvBrandName.text = getString(R.string.company)
            binding.page1.tvGroupName.text = getString(R.string.product_name)
            binding.page1.tvFgName.text = getString(R.string.product_model)
            binding.page1.tvFgCode.text = getString(R.string.model_code)
            binding.page1.clModelQtyContainer.visibility = View.VISIBLE
            binding.page1.edtModelQty.setText("1")
            binding.page2.tvBillInfo.visibility = View.VISIBLE
            binding.page2.clRmilDateInfo.visibility = View.VISIBLE
            binding.page2.clTransactionContainer.visibility = View.VISIBLE
            binding.page2.edtAmount.hint = getString(R.string.service_charge)
            binding.page2.edtId.hint = getString(R.string.money_receive_no)
            binding.page2.actSub.hint = getString(R.string.action_taken)
            binding.page2.tvValueComplainDate.text = complainDate
            binding.page2.tvValueAttendDate.text = attendDate
            binding.page3.tilType.visibility = View.GONE
            binding.page4.tvSpare.text = getString(R.string.main_part)
            binding.page4.tvOtherCost.text = getString(R.string.sub_part)
            binding.page2.edtId.inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_VARIATION_NORMAL
            // get init data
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
                    this@TaskRmilActivity,
                    getString(R.string.zone) + " " + getString(R.string.data_not_found),
                    Toast.LENGTH_SHORT
                ).show()
            }
            // customer info, if it's not null
            if (ticketId != null && customerName != null && customerMobileNo != null) setCustomerInfo(
                ticketId!!, customerName!!, customerMobileNo!!, customerAddress
            )
            // barcode not editable
            binding.page1.tilBarCode.editText!!.isFocusable = false
            binding.page1.tilBarCode.editText!!.isClickable = false
            binding.page1.tilBarCode.editText!!.isCursorVisible = false
            binding.page1.tilBarCode.editText!!.keyListener = null
            // set main solved by tech name
            //setMainAssistantName()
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
                if (taskVM.checkPageValidationRMIL(
                        activity = this,
                        modelQty = binding.page1.edtModelQty.text.toString(),
                        staffId = binding.page1.tvValueStaffId.text.toString(),
                        isActionTaken = checkedSubProblems.size > 0,
                        salesDate = binding.page2.tvValueSalesDate.text.toString()
                    )
                ) {
                    nextAnimation(binding.viewFlipper, this)
                    binding.viewFlipper.showNext()
                    // if warranty status is not 'warranty not available'
                    // then clear the field
                    //shTranWarrantyCheck()
                    taskVM.setPageCount(taskVM.pageCount.value!! + 1)
                    setToolbar()
                    shNextPreviousFab()
                    // if page count is 4 then visible save button
                    shSaveButton()
                }
                //Log.i("TAG", "onClick: ${binding.page2.edtAmount.text.toString()} ${taskVM.pageCount.value}")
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
                    datePickerDialog(this@TaskRmilActivity, binding.page2.tvValueSalesDate) {
                        val pair = calculateWarrantyMonth(
                            binding.page2.tvValueSalesDate.text.toString(),
                            binding.page2.tvValueComplainDate.text.toString()
                        )
                        if (pair.first) {
                            binding.page2.tilWarrantyStatus.helperText = getString(
                                R.string.duration_between_sales_complaint,
                                pair.second.toString()
                            )
                        } else {
                            binding.page2.tvValueSalesDate.text = ""
                            binding.page2.tilWarrantyStatus.helperText =
                                getString(R.string.must_come_before_complaint_date)
                        }
                        //Log.i("TAG", "onClick: called date ${pair.first} ${pair.second}")
                    }
                }
            }
        }
    }

    private fun loadCommonData(ticketId: String, zoneId: String) {
        loadingDialog.show()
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
                        //loadingDialog.dismiss()
                        try {
                            if (it.data != null) {
                                taskVM.isInUpdateState(it.data!!.isUpdate)
                                taskVM.setFeedbackId(it.data!!.feedbackId)

                                setTaskStatusACT(it.data!!.taskResponse, it.data!!.isUpdate)
                                setWarrantyStatusACT(
                                    it.data!!.warrantyStatusResponse, it.data!!.isUpdate
                                )
                                setComplainTypeACT(
                                    it.data!!.complainTypeResponse, it.data!!.isUpdate
                                )
                                setAssistant(it.data!!.assistantResponse, it.data!!.isUpdate)
                                setOtherParts(it.data!!.uOtherPartResponse, it.data!!.isUpdate)
                                // RMIL
                                if (bases.isNotEmpty()) bases.clear()
                                bases.addAll(it.data!!.baseResponse.bases)
                                setupSpinner(
                                    it.data!!.baseResponse.bases.map { it1 -> it1.baseName },
                                    binding.page1.spValueBase
                                )
                                // zone list
                                if (zones.isNotEmpty()) zones.clear()
                                zones.addAll(it.data!!.zoneResponse.zones)
                                setupSpinner(
                                    it.data!!.zoneResponse.zones.map { it1 -> it1.zoneName },
                                    binding.page1.spValueZone,
                                    isNeedAutoSelection = true,
                                    autoSelectionIndex = zones.indexOfFirst { zone -> zone.zoneId == assignZoneId } + 1
                                )
                                if (companies.isNotEmpty()) companies.clear()
                                companies.addAll(it.data!!.companyResponse.companies)
                                setupSpinner(
                                    it.data!!.companyResponse.companies.map { it1 -> it1.companyName },
                                    binding.page1.spValueBrandName
                                )
                                // set star into toolbar
                                setupStar(it.data!!.discountReason)
                                // if is update state not enabled, then no need to
                                // execute below code
                                if (it.data!!.isUpdate) {
                                    setSpareParts(it.data!!.uSparePartResponse, it.data!!.isUpdate)
                                    setUDataList(it.data!!.uScanDataResponse)
                                    setProblems(it.data!!.uProblemResponse, it.data!!.isUpdate)
                                    setSubProblems(
                                        it.data!!.uSubProblemResponse, it.data!!.isUpdate
                                    )
                                    // set remarks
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
                                }/*else {
                                    // showcase: let user know the entry part
                                    if (sp.getIntData(SP_SERIAL_NO_SHOWCASE_COUNT) < 3) showShowcaseForSerialId()
                                }*/
                            } else {
                                loadingDialog.dismiss()
                            }
                        } catch (e: Exception) {
                            loadingDialog.dismiss()
                            customSnackBar(
                                this@TaskRmilActivity,
                                getString(R.string.network_error),
                                R.color.error_color,
                                0
                            )
                            //Log.i("TAG", "observeData: ${e.message}")
                        }
                    }

                    Status.LOADING -> {
                        loadingDialog.show()
                    }

                    Status.ERROR -> {
                        loadingDialog.dismiss()
                        customSnackBar(
                            this@TaskRmilActivity,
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
                                    //resetBarcodeScannerData(1)
                                    resetBarcodeScannerData(2)
                                    // set spinner
                                    /*setupSpinner(
                                        it.data!!.brandName.map { it1 -> it1.name },
                                        binding.page1.spValueBrandName
                                    )*/
                                    setupSpinner(
                                        it.data!!.brandName.map { it1 -> it1.name },
                                        binding.page1.spValueGroupName
                                    )/*setupSpinner(
                                        list, binding.page1.spValueGroupName
                                    )*/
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
                                        activity = this@TaskRmilActivity,
                                        title = getString(R.string.message),
                                        message = getString(R.string.no_data_found_for_this_barcode),
                                        setCancelable = true,
                                        positiveBtnTitle = "OK",
                                        negativeBtnTitle = ""
                                    )
                                }
                            } else {
                                customSnackBar(
                                    this@TaskRmilActivity,
                                    getString(R.string.no_data_available),
                                    R.color.error_color,
                                    0
                                )
                            }
                        } catch (e: Exception) {
                            customSnackBar(
                                this@TaskRmilActivity,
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
                            this@TaskRmilActivity,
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
                                    this@TaskRmilActivity,
                                    getString(R.string.no_data_available),
                                    R.color.error_color,
                                    0
                                )
                            }
                        } catch (e: Exception) {
                            customSnackBar(
                                this@TaskRmilActivity,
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
                            this@TaskRmilActivity,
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
                                    this@TaskRmilActivity,
                                    getString(R.string.no_data_available),
                                    R.color.error_color,
                                    0
                                )
                            }
                        } catch (e: Exception) {
                            customSnackBar(
                                this@TaskRmilActivity,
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
                            this@TaskRmilActivity,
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
        ///TODO::RMIL
        // base by zone id
        lifecycleScope.launch {
            taskVM.mBaseResponseSF.collect {
                when (it.status) {
                    Status.SUCCESS -> {
                        loadingDialog.dismiss()
                        try {
                            if (it.data != null) {
                                if (bases.isNotEmpty()) bases.clear()
                                bases.addAll(it.data!!.bases)
                                setupSpinner(
                                    it.data!!.bases.map { it1 -> it1.baseName },
                                    binding.page1.spValueBase
                                )
                            } else {
                                customSnackBar(
                                    this@TaskRmilActivity,
                                    getString(R.string.no_data_available),
                                    R.color.error_color,
                                    0
                                )
                            }
                        } catch (e: Exception) {
                            customSnackBar(
                                this@TaskRmilActivity,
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
                            this@TaskRmilActivity,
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
        lifecycleScope.launch {
            taskVM.mRmilProductModelResponseSF.collect {
                when (it.status) {
                    Status.SUCCESS -> {
                        loadingDialog.dismiss()
                        try {
                            if (it.data != null) {
                                // reset previous data
                                if (techs.isNotEmpty()) techs.clear()
                                techs.addAll(it.data!!.techResponse.techs)
                                // set into spinner
                                setupSpinner(
                                    it.data!!.techResponse.techs.map { it1 -> it1.technicianName },
                                    binding.page1.spValueFgName
                                )
                                // set other values
                                setOtherParts(it.data!!.otherPartsResponse, false) // sub parts
                                setSpareParts(it.data!!.sparePartsResponse, false) // main parts
                                setProblems(it.data!!.problemResponse, false) // main problem
                                setSubProblems(it.data!!.subProblemResponse, false) // action taken

                            } else {
                                customSnackBar(
                                    this@TaskRmilActivity,
                                    getString(R.string.no_data_available),
                                    R.color.error_color,
                                    0
                                )
                            }
                        } catch (e: Exception) {
                            customSnackBar(
                                this@TaskRmilActivity,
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
                            this@TaskRmilActivity,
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
            taskVM.mProductCodeResponseSF.collect { it ->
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
                                    binding.page1.spValueFgCode.visibility = View.VISIBLE
                                    binding.page1.tvValueFgCode.visibility = View.INVISIBLE
                                    setupSpinner(
                                        it.data!!.modelCode.map { it.fgCode },
                                        binding.page1.spValueFgCode,
                                        isNeedAutoSelection = true
                                    )
                                    //setupFgCodeView(it.data!!.modelCode)
                                }
                            } else {
                                customSnackBar(
                                    this@TaskRmilActivity,
                                    getString(R.string.no_data_available),
                                    R.color.error_color,
                                    0
                                )
                            }
                        } catch (e: Exception) {
                            customSnackBar(
                                this@TaskRmilActivity,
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
                            this@TaskRmilActivity,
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
                                    ArrayAdapter(this@TaskRmilActivity,
                                        R.layout.item_sp_option,
                                        it.data!!.problems.map { it1 -> it1.name })
                                )
                            } else {
                                customSnackBar(
                                    this@TaskRmilActivity,
                                    getString(R.string.no_data_available),
                                    R.color.error_color,
                                    0
                                )
                            }
                        } catch (e: Exception) {
                            customSnackBar(
                                this@TaskRmilActivity,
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
                            this@TaskRmilActivity,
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
                                    this@TaskRmilActivity,
                                    getString(R.string.no_data_available),
                                    R.color.error_color,
                                    0
                                )
                            }
                        } catch (e: Exception) {
                            customSnackBar(
                                this@TaskRmilActivity,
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
                            this@TaskRmilActivity,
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
                                    this@TaskRmilActivity, spareParts
                                )
                                binding.page4.actParts.setAdapter(adapterSpareACT)
                                //}
                            } else {
                                customSnackBar(
                                    this@TaskRmilActivity,
                                    getString(R.string.no_data_available),
                                    R.color.error_color,
                                    0
                                )
                            }
                        } catch (e: Exception) {
                            customSnackBar(
                                this@TaskRmilActivity,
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
                            this@TaskRmilActivity,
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
                        try {
                            if (it.data != null) {
                                //Log.i("TAG", "observeData: ${it.data}")
                                val result: JsonObject = it.data!!
                                if (result.has("Status")) {
                                    if (result.get("Status").asBoolean) {/*customSnackBar(
                                            this@TaskActivity,
                                            result.get("Message").toString().replace("\"", ""),
                                            R.color.success_color,
                                            0
                                        )*/
                                        Log.d("DEBUG_PENDING", "=== TaskRmilActivity SAVE SUCCESS === message=${result.get("Message")}, selectedStatusIndex=${taskVM.selectedIndexStatus.value}, complainStatusId=${if (taskStatus.isNotEmpty() && taskVM.selectedIndexStatus.value!! >= 0) taskStatus[taskVM.selectedIndexStatus.value!!].id else "N/A"}")
                                        result.get("Message").toString().replace("\"", "")
                                            .toast(this@TaskRmilActivity)
                                        // close the activity and flag value true for reload
                                        sp.saveBooleanValue(SP_IS_RL_ASSIGNED_ACT, true)
                                        finish()
                                    } else {
                                        customSnackBar(
                                            this@TaskRmilActivity,
                                            result.get("Message").toString(),
                                            R.color.error_color,
                                            0
                                        )
                                    }
                                } else {
                                    customSnackBar(
                                        this@TaskRmilActivity,
                                        getString(R.string.no_data_available),
                                        R.color.error_color,
                                        0
                                    )
                                }
                            } else {
                                customSnackBar(
                                    this@TaskRmilActivity,
                                    getString(R.string.no_data_available),
                                    R.color.error_color,
                                    0
                                )
                            }

                        } catch (e: Exception) {
                            customSnackBar(
                                this@TaskRmilActivity,
                                getString(R.string.network_error),
                                R.color.error_color,
                                0
                            )
                            //Log.i("TAG", "observeData: ${it.message}")
                        }
                    }

                    Status.LOADING -> {
                        loadingDialog.show()
                    }

                    Status.ERROR -> {
                        loadingDialog.dismiss()
                        customSnackBar(
                            this@TaskRmilActivity,
                            getString(R.string.network_error),
                            R.color.error_color,
                            0
                        )
                        //Log.i("TAG", "observeData: ${it.message}")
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
        // set into adapter
        val taskStatusAdapter =
            ArrayAdapter(this@TaskRmilActivity, R.layout.item_sp_option, taskStatus.map { it.name })
        binding.page3.actStatus.setAdapter(taskStatusAdapter)
        // check if its updated id exist
        if (isUpdateEnable) {
            if (taskResponse.selected.isNotEmpty()) {
                val index =
                    taskStatus.indexOf(taskStatus.find { it.id == taskResponse.selected[0].id })
                //taskStatus.indexOf(taskStatus.find { it.id.toInt() == taskResponse.selected[0].id })
                binding.page3.actStatus.setText(taskStatus[index].name, false)
                // set index
                taskVM.setIndexStatus(index)
            }
        }
    }

    private fun setWarrantyStatusACT(
        warrantyStatusResponse: WarrantyStatusResponse1, isUpdateEnable: Boolean
    ) {
        if (wStatus.isNotEmpty()) wStatus.clear()
        wStatus.addAll(warrantyStatusResponse.warrantyStatus)
        // set into adapter
        val wStatusAdapter =
            ArrayAdapter(this@TaskRmilActivity, R.layout.item_sp_option, wStatus.map { it.name })
        binding.page2.actWStatus.setAdapter(wStatusAdapter)
        // check if its updated id exist
        if (isUpdateEnable) {
            if (warrantyStatusResponse.selected.isNotEmpty()) {
                val index =
                    wStatus.indexOf(wStatus.find { it.id == warrantyStatusResponse.selected[0].id })
                //wStatus.indexOf(wStatus.find { it.id.toInt() == warrantyStatusResponse.selected[0].id })
                binding.page2.actWStatus.setText(wStatus[index].name, false)
                // set index
                taskVM.setIndexWStatus(index)
                // set tran info
                shTransactionContainer(index == 2)
            }
        }
    }

    private fun setComplainTypeACT(
        complainTypeResponse: ComplainTypeResponse1, isUpdateEnable: Boolean
    ) {
        if (cTypes.isNotEmpty()) cTypes.clear()
        cTypes.addAll(complainTypeResponse.complainType)
        // set into adapter
        val wStatusAdapter =
            ArrayAdapter(this@TaskRmilActivity, R.layout.item_sp_option, cTypes.map { it.name })
        binding.page3.actType.setAdapter(wStatusAdapter)
        // check if its updated id exist
        if (isUpdateEnable) {
            if (complainTypeResponse.selected.isNotEmpty()) {
                val index =
                    cTypes.indexOf(cTypes.find { it.id == complainTypeResponse.selected[0].id })
                //cTypes.indexOf(cTypes.find { it.id.toInt() == complainTypeResponse.selected[0].id })
                binding.page3.actType.setText(cTypes[index].name, false)
                // set index
                taskVM.setIndexCTypes(index)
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
                this@TaskRmilActivity, otherParts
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
                this@TaskRmilActivity, spareParts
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
        // set into adapter
        binding.page2.actActual.setAdapter(
            ArrayAdapter(this@TaskRmilActivity,
                R.layout.item_sp_option,
                uProblemResponse.problems.map { it1 -> it1.name })
        )
        // check if its updated id exist
        if (isUpdateEnable) {
            if (uProblemResponse.selected.isNotEmpty()) {
                val index =
                    problems.indexOf(problems.find { it.id == uProblemResponse.selected[0].id })
                //problems.indexOf(problems.find { it.id.toInt() == uProblemResponse.selected[0].id })
                binding.page2.actActual.setText(problems[index].name, false)
                // set index
                taskVM.setIndexProblem(index)
            }
        }
    }

    private fun setSubProblems(uSubProblemResponse: USubProblemResponse, isUpdateEnable: Boolean) {
        if (subProblems.isNotEmpty()) {
            subProblems.clear()
        }
        subProblems.addAll(uSubProblemResponse.subProblems)
        // check if its updated id exist
        if (isUpdateEnable) {
            if (uSubProblemResponse.selected.isNotEmpty()) {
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

    /**
     * SETUP STAR*/
    private fun setupStar(count: String) {
        binding.toolbar.llStarContainer.visibility = View.VISIBLE
        val drawable = ContextCompat.getDrawable(this, R.drawable.ic_star)
        when (count) {
            "1" -> {
                binding.toolbar.star1.setImageDrawable(drawable)
            }

            "2" -> {
                binding.toolbar.star1.setImageDrawable(drawable)
                binding.toolbar.star2.setImageDrawable(drawable)
            }

            "3" -> {
                binding.toolbar.star1.setImageDrawable(drawable)
                binding.toolbar.star2.setImageDrawable(drawable)
                binding.toolbar.star3.setImageDrawable(drawable)
            }

            "4" -> {
                binding.toolbar.star1.setImageDrawable(drawable)
                binding.toolbar.star2.setImageDrawable(drawable)
                binding.toolbar.star3.setImageDrawable(drawable)
                binding.toolbar.star4.setImageDrawable(drawable)
            }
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
    private fun setupSpinner(
        lists: List<String>,
        spinner: Spinner,
        isNeedAutoSelection: Boolean = false,
        autoSelectionIndex: Int = 1
    ) {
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
        if ((taskVM.isDataExist.value!! && tempList.size > 0) || isNeedAutoSelection) spinner.setSelection(
            autoSelectionIndex
        )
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
            val searchDialog = SearchDialog(this@TaskRmilActivity, lists, this@TaskRmilActivity)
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
        //taskVM.setIndexBrandName(-1) // comment out for RMIL
        taskVM.setIndexGroupName(-1)
        taskVM.setIndexFGName(-1)
        taskVM.setIndexFGCode(-1)

        //brandNames.clear() // comment out for RMIL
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
            //page1.spValueBrandName.setSelection(-1) // comment out for RMIL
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
            // for RMIL
            setupRVSubProblem()
            subProblemAdapter.notifyItemRangeInserted(0, checkedSubProblems.size)
            dialogInterface.dismiss()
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
        Log.d("DEBUG_PENDING", "=== RMIL setupFeedbackData === ticketId=$ticketId, complainStatusId=${taskStatus[taskVM.selectedIndexStatus.value!!].id}, statusName=${taskStatus[taskVM.selectedIndexStatus.value!!].name}, isUpdate=${taskVM.isInUpdateState.value}")
        return FeedbackData(
            ticketId!!,
            customerName!!,
            customerMobileNo!!,
            customerAddress,

            binding.page1.tilBarCode.editText!!.text.toString(),
            //brandNames[taskVM.selectedIndexBrandName.value!!].id,
            companies[taskVM.selectedIndexBrandName.value!!].companyId,
            brandNames[taskVM.selectedIndexGroupName.value!!].id,
            techs[taskVM.selectedIndexFGName.value!!].technicianId,
            codes[taskVM.selectedIndexFGCode.value!!].fgCode,

            binding.page2.tvValueSalesDate.text.toString(),
            wStatus[taskVM.selectedIndexWStatus.value!!].id,
            problems[taskVM.selectedIndexProblem.value!!].id,
            checkedSubProblems,
            taskStatus[taskVM.selectedIndexStatus.value!!].id.toInt(),
            //cTypes[taskVM.selectedIndexCTypes.value!!].id.toInt(),
            0,
            userResponse.users!!.userId,
            selectedAssistants.map { it.id },
            selectedSpareParts,
            selectedOtherParts,
            binding.page3.edtRemark.text.toString(),
            binding.page4.edtDiscount.text.toString(),
            //binding.page4.edtDiscountReason.text.toString(),
            binding.page1.edtModelQty.text.toString(),
            taskVM.feedBackId.value!!,

            tranAmount = binding.page2.edtAmount.text.toString(),
            tranId = binding.page2.edtId.text.toString(),
            staffId = binding.page1.tvValueStaffId.text.toString(),
            zoneId = zones[taskVM.selectedIndexZone.value!!].zoneId,
            baseId = bases[taskVM.selectedIndexBase.value!!].baseId,
            complainDate = binding.page2.tvValueComplainDate.text.toString(),
            attendDate = binding.page2.tvValueAttendDate.text.toString(),
        )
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
