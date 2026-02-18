package com.prangroup.mis.rele_service.task.assigned

import android.annotation.SuppressLint
import android.app.Dialog
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SearchView
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.gson.JsonObject
import com.prangroup.mis.rele_service.R
import com.prangroup.mis.rele_service.common.Constant
import com.prangroup.mis.rele_service.common.Constant.IT_COMPLAIN_DATE
import com.prangroup.mis.rele_service.common.Constant.IT_CONTACT_NO
import com.prangroup.mis.rele_service.common.Constant.IT_IS_SEND_FEEDBACK
import com.prangroup.mis.rele_service.common.Constant.IT_IS_SOLVED_UNSOLVED
import com.prangroup.mis.rele_service.common.Constant.IT_LOCATION
import com.prangroup.mis.rele_service.common.Constant.IT_NAME
import com.prangroup.mis.rele_service.common.Constant.IT_TICKET_ID
import com.prangroup.mis.rele_service.common.Constant.IT_ZONE_ID
import com.prangroup.mis.rele_service.common.Constant.SP_IS_RL_ASSIGNED_ACT
import com.prangroup.mis.rele_service.common.Constant.SP_USER_INFO
import com.prangroup.mis.rele_service.common.Constant.UNSOLVED
import com.prangroup.mis.rele_service.common.DialogBillInfo
import com.prangroup.mis.rele_service.common.DialogTaskDetail
import com.prangroup.mis.rele_service.common.EntryDialogListener
import com.prangroup.mis.rele_service.common.LoadingDialog
import com.prangroup.mis.rele_service.common.PickupEntryDialog
import com.prangroup.mis.rele_service.common.SP
import com.prangroup.mis.rele_service.common.Utils
import com.prangroup.mis.rele_service.common.Utils.Companion.copyText
import com.prangroup.mis.rele_service.common.Utils.Companion.customerCall
import com.prangroup.mis.rele_service.common.Utils.Companion.getOrgCode
import com.prangroup.mis.rele_service.common.Utils.Companion.hideKeyboard
import com.prangroup.mis.rele_service.common.Utils.Companion.sTo
import com.prangroup.mis.rele_service.common.Utils.Companion.showErrorContainer
import com.prangroup.mis.rele_service.common.toast
import com.prangroup.mis.rele_service.databinding.ActivityAssignedBinding
import com.prangroup.mis.rele_service.pickup.PickupVM
import com.prangroup.mis.rele_service.task.assigned.adapter.EngineerDropDownAdapter
import com.prangroup.mis.rele_service.task.assigned.adapter.ZoneDropDownAdapter
import com.prangroup.mis.rele_service.task.list.TaskActivity
import com.prangroup.mis.rele_service.task.list.TaskRmilActivity
import com.prgmis.libservice.models.Assigned
import com.prgmis.libservice.models.Engineer
import com.prgmis.libservice.models.Zone
import com.prgmis.libservice.utils.Status
import kotlinx.coroutines.launch

class AssignedActivity : AppCompatActivity(), AssignedItemClick,
    DialogTaskDetail.DetailDialogListener, EntryDialogListener {
    private val binding by lazy { ActivityAssignedBinding.inflate(layoutInflater) }

    private val loadingDialog by lazy { LoadingDialog(this) }
    private val assignedVM by lazy { ViewModelProvider(this)[AssignedVM::class.java] }
    private val pickupVM by lazy { ViewModelProvider(this)[PickupVM::class.java] }
    private val sp by lazy { SP(this) }
    private val userResponse by lazy { sTo(sp.getStringData(SP_USER_INFO)) }
    private val depotResponse by lazy { sTo(sp.getStringData(SP_USER_INFO)).depotName }

    private var isSendFeedBack: Boolean = false
    private var statusId: Int = UNSOLVED

    private val assignedList: MutableList<Assigned> = mutableListOf()
    private val assignedAdapter by lazy {
        AssignedAdapter(
            assignedList, this, orgCode
        )
    }

    private val dialog by lazy {
        Dialog(
            this, android.R.style.Theme_DeviceDefault_Light_NoActionBar_Fullscreen
        )
    }
    private val checkedItem by lazy { sp.getIntData(Constant.SP_ORG_SELECTION_SHOWCASE_COUNT) }
    private val orgCode by lazy { getOrgCode(checkedItem).toInt() }

    private val engineers = mutableListOf<Engineer>()
    private var engineer: Engineer? = null
    private val zones = mutableListOf<Zone>()
    private var zone: Zone? = null

    private var engineerSelectionIndex: Int = -1
    private var zoneSelectionIndex: Int = -1


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(binding.root)
        init()
        setupToolbar()
        setupRV()
        observerData()
        loadData()
        // filter
        binding.svAll.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String): Boolean {
                return false
            }

            override fun onQueryTextChange(newText: String): Boolean {
                filter(newText)
                return false
            }
        })
        // click listener
        binding.toolbar.ibBack.setOnClickListener { finish() }
        // engineer spinner change listener
        binding.actEngineer.setOnItemClickListener { _, _, position, _ ->
            hideKeyboard(this)
            engineerSelectionIndex = position
            engineer = binding.actEngineer.adapter.getItem(position) as Engineer
            Log.i("TAG", "onCreate: ${engineer!!.staffId}")
            // reset til view
            //binding.actEngineer.setText("")
            // load data according engineer
            if (engineer != null) loadData(
                engineer!!.engineerName,
                if (zone != null) zone!!.zoneId else userResponse.users!!.zoneId.toString()
            )
        }

        // zone spinner change listener
        binding.actZone.setOnItemClickListener { _, _, position, _ ->
            hideKeyboard(this)
            zoneSelectionIndex = position
            zone = binding.actZone.adapter.getItem(position) as Zone
            Log.i("TAG", "onCreate: ${zone!!.zoneName}")
            // reset til view
            //binding.actZone.setText("")
            // reset value
            binding.actEngineer.setText("")
            // load data according zone
            if (zone != null) loadData("", zone!!.zoneId)
        }
    }

    private fun init() {
        // init reload option disable,
        // if resume called but onCreate called before
        sp.saveBooleanValue(SP_IS_RL_ASSIGNED_ACT, false)
        // new feedback = isFeedback = false
        // submitted feedback = isFeedback = true
        // get intent value
        val bundle = intent.extras
        if (bundle != null) {
            isSendFeedBack = bundle.getBoolean(IT_IS_SEND_FEEDBACK)
            statusId = bundle.getInt(IT_IS_SOLVED_UNSOLVED)
        }
        Log.d("DEBUG_PENDING", "=== init === isSendFeedBack=$isSendFeedBack, statusId=$statusId, orgCode=$orgCode")
        // hide search view if RAC & THA
        if (orgCode == OrgMenu.RAC.orgCode || orgCode == OrgMenu.THA.orgCode) {
            binding.searchContainer.visibility = View.GONE
        } else {
            if (OrgMenu.RMIL.solveCode == statusId) binding.searchContainer.visibility = View.GONE
            else binding.searchContainer.visibility = View.VISIBLE
            if (userResponse.users != null) {
                // if RMIL and admin
                if (userResponse.users!!.userTypeId == 1) binding.tilZone.visibility = View.VISIBLE
                else binding.tilZone.visibility = View.GONE
            }
        }

    }

    private fun setupToolbar() {
        // Set toolbar
        if (isSendFeedBack && (statusId == OrgMenu.THA.unSolveCode || statusId == OrgMenu.RMIL.unSolveCode)) binding.toolbar.tvTitle.text =
            getString(R.string.pending_task)
        else if (!isSendFeedBack && (statusId == OrgMenu.THA.unSolveCode || statusId == OrgMenu.RMIL.unSolveCode)) binding.toolbar.tvTitle.text =
            getString(R.string.assigned_task)
        else binding.toolbar.tvTitle.text = getString(R.string.completed_feedback)
    }

    private fun setupCountRow(count: Int) {
        // Set toolbar
        if (isSendFeedBack && (statusId == OrgMenu.THA.unSolveCode || statusId == OrgMenu.RMIL.unSolveCode)) binding.tvTotalRow.text =
            getString(
                R.string.total_row_found, count.toString(), getString(R.string.pending_task)
            )
        else if (!isSendFeedBack && (statusId == OrgMenu.THA.unSolveCode || statusId == OrgMenu.RMIL.unSolveCode)) binding.tvTotalRow.text =
            getString(
                R.string.total_row_found, count.toString(), getString(R.string.assigned_task)
            )
        else binding.tvTotalRow.text = getString(
            R.string.total_row_found, count.toString(), getString(R.string.completed_feedback)
        )
    }

    private fun loadData(
        engineerId: String = "", zoneId: String = userResponse.users!!.zoneId.toString()
    ) {
        Log.d("DEBUG_PENDING", "=== loadData === orgCode=$orgCode, statusId=$statusId, isSendFeedBack=$isSendFeedBack, engineerId=$engineerId, zoneId=$zoneId")
        if (userResponse.users != null) {
            if (orgCode == OrgMenu.RMIL.orgCode) {
                if (statusId == OrgMenu.RMIL.unSolveCode) assignedVM.assign(
                    engineerId,
                    isSendFeedBack,
                    statusId,
                    getOrgCode(checkedItem),
                    isSolved = false,
                    zoneId = zoneId
                )
                else assignedVM.assign(
                    //engineerId,
                    zoneId, isSendFeedBack, statusId, getOrgCode(checkedItem), true,
                    //zoneId = zoneId
                    zoneId = engineerId
                )
            } else {
                if (statusId == OrgMenu.THA.unSolveCode) assignedVM.assign(
                    userResponse.users!!.userId, isSendFeedBack, statusId, getOrgCode(checkedItem)
                )
                else assignedVM.assign(
                    userResponse.users!!.userId,
                    isSendFeedBack,
                    statusId,
                    getOrgCode(checkedItem),
                    true
                )
            }
        }
    }


    private fun setupRV() {
        binding.rvAll.layoutManager = LinearLayoutManager(this)
        binding.rvAll.adapter = assignedAdapter
    }

    @SuppressLint("NotifyDataSetChanged")
    private fun observerData() {
        lifecycleScope.launch {
            assignedVM.mAssignedResponseSF.collect {
                when (it.status) {
                    Status.SUCCESS -> {
                        //loadingDialog.dismiss()
                        shShimmer(false)
                        if (it.data != null) {
                            Log.d("DEBUG_PENDING", "=== API SUCCESS === total items returned: ${it.data!!.list.size}")
                            Log.d("TASK_DEBUG", "AssignedActivity list reloaded → ${it.data!!.list.size} items | ticket 12795352 still present=${it.data!!.list.any { t -> t.ticketID == "12795352" }}")
                            // Log each item's statusId and sendFeedback
                            for ((index, item) in it.data!!.list.withIndex()) {
                                Log.d("DEBUG_PENDING", "  item[$index] ticketID=${item.ticketID}, statusId=${item.statusId}, sendFeedback=${item.sendFeedback}, statusName=${item.statusName}")
                                if (item.ticketID == "12795352") Log.d("TASK_DEBUG", "  ticket 12795352 → statusId=${item.statusId} | statusName=${item.statusName} | sendFeedback=${item.sendFeedback}")
                            }
                            showErrorContainer(
                                cl = binding.error.clEmptyView,
                                tv = binding.error.tvEmpty,
                                clMain = binding.clMainContainer
                            )
                            showErrorContainer(
                                cl = binding.errorRmil.clEmptyView,
                                tv = binding.errorRmil.tvEmpty,
                                clMain = binding.clSubContainer
                            )
                            // setup engineers dropdown
                            if (it.data!!.engineers != null) if (it.data!!.engineers.isNotEmpty()) setEngineerSpinnerData(
                                it.data!!.engineers
                            )
                            // setup zones dropdown
                            if (it.data!!.zones != null) if (it.data!!.zones.isNotEmpty()) setZoneSpinnerData(
                                it.data!!.zones
                            )
                            if (it.data!!.list.isNotEmpty()) {/*showErrorContainer(
                                    cl = binding.error.clEmptyView,
                                    tv = binding.error.tvEmpty,
                                    clMain = binding.clMainContainer
                                )
                                showErrorContainer(
                                    cl = binding.errorRmil.clEmptyView,
                                    tv = binding.errorRmil.tvEmpty,
                                    clMain = binding.clSubContainer
                                )*/
                                if (assignedList.isNotEmpty()) {
                                    assignedList.clear()
                                }
                                assignedList.addAll(it.data!!.list)
                                assignedAdapter.notifyDataSetChanged()
                                // show row count
                                setupCountRow(assignedList.size)
                                //Log.i("TAG", "observerData: ${assignedAdapter.itemCount}")
                                /*// setup engineers dropdown
                                if (it.data!!.engineers != null) if (it.data!!.engineers.isNotEmpty()) setEngineerSpinnerData(
                                    it.data!!.engineers
                                )
                                // setup zones dropdown
                                if (it.data!!.zones != null) if (it.data!!.zones.isNotEmpty()) setZoneSpinnerData(
                                    it.data!!.zones
                                )*/
                            } else {
                                if (orgCode == OrgMenu.RMIL.orgCode) {
                                    showErrorContainer(
                                        isError = true,
                                        cl = binding.errorRmil.clEmptyView,
                                        tv = binding.errorRmil.tvEmpty,
                                        clMain = binding.clSubContainer,
                                        errorMessage = getString(R.string.no_data_available)
                                    )
                                } else {
                                    showErrorContainer(
                                        isError = true,
                                        cl = binding.error.clEmptyView,
                                        tv = binding.error.tvEmpty,
                                        clMain = binding.clMainContainer,
                                        errorMessage = getString(R.string.no_data_available)
                                    )
                                }
                            }
                        } else {
                            showErrorContainer(
                                isError = true,
                                cl = binding.error.clEmptyView,
                                tv = binding.error.tvEmpty,
                                clMain = binding.clMainContainer,
                                errorMessage = getString(R.string.server_error)
                            )
                        }
                    }

                    Status.LOADING -> {
                        //loadingDialog.show()
                        shShimmer(true)
                    }

                    Status.ERROR -> {
                        //loadingDialog.dismiss()
                        shShimmer(false)
                        showErrorContainer(
                            isError = true,
                            cl = binding.error.clEmptyView,
                            tv = binding.error.tvEmpty,
                            clMain = binding.clMainContainer,
                            errorMessage = getString(R.string.network_error)
                        )
                        //Log.i("TAG", "observerData: $it")
                    }

                    Status.EMPTY -> {
                        //loadingDialog.dismiss()
                    }
                }
            }
        }
        // pickup apply response
        lifecycleScope.launch {
            pickupVM.mPickupApplyResponseSF.collect {
                when (it.status) {
                    Status.SUCCESS -> {
                        loadingDialog.dismiss()
                        try {
                            if (it.data != null) {
                                //Log.i("TAG", "observeData: ${it.data}")
                                val result: JsonObject = it.data!!
                                if (result.has("Status")) {
                                    if (result.get("Status").asBoolean) {
                                        Utils.customSnackBar(
                                            this@AssignedActivity,
                                            getString(R.string.successfully_send_for_approval),
                                            R.color.success_color,
                                            0
                                        )
                                    } else {
                                        Utils.customSnackBar(
                                            this@AssignedActivity,
                                            result.get("Message").toString(),
                                            R.color.error_color,
                                            0
                                        )
                                    }
                                } else {
                                    Utils.customSnackBar(
                                        this@AssignedActivity,
                                        getString(R.string.no_data_available),
                                        R.color.error_color,
                                        0
                                    )
                                }
                            } else {
                                Utils.customSnackBar(
                                    this@AssignedActivity,
                                    getString(R.string.no_data_available),
                                    R.color.error_color,
                                    0
                                )
                            }

                        } catch (e: Exception) {
                            Utils.customSnackBar(
                                this@AssignedActivity,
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
                        Utils.customSnackBar(
                            this@AssignedActivity,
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

    private fun filter(text: String) {
        val filteredList: ArrayList<Assigned> = ArrayList()
        for (item in assignedList) {
            if (item.ticketID.lowercase().contains(text.lowercase()) || item.productName.lowercase()
                    .contains(text.lowercase())
            ) {
                filteredList.add(item)
            }
        }
        if (filteredList.isEmpty()) {
            //Toast.makeText(this, "No Data Found..", Toast.LENGTH_SHORT).show()
        } else {
            assignedAdapter.filterList(filteredList)
        }
    }

    private fun shShimmer(isShowed: Boolean) {
        if (isShowed) {
            binding.shimmer.shimmer.visibility = View.VISIBLE
            binding.shimmer.shimmer.startShimmer()
        } else {
            binding.shimmer.shimmer.stopShimmer()
            binding.shimmer.shimmer.visibility = View.GONE
        }
    }

    /*override fun onPause() {
        super.onPause()
        //loadingDialog.dismiss()
    }*/

    /**
     * ACTIVITY LIFE CYCLE*/
    override fun onResume() {
        super.onResume()
        val shouldReload = sp.getBooleanData(SP_IS_RL_ASSIGNED_ACT)
        Log.d("DEBUG_PENDING", "=== onResume === shouldReload=$shouldReload, statusId=$statusId, isSendFeedBack=$isSendFeedBack, orgCode=$orgCode")
        Log.d("TASK_DEBUG", "AssignedActivity.onResume → shouldReload=$shouldReload | statusId=$statusId | isSendFeedBack=$isSendFeedBack")
        if (shouldReload) {
            loadData()
            sp.saveBooleanValue(SP_IS_RL_ASSIGNED_ACT, false)
        }
    }

    /**
     * FROM ADAPTER */
    override fun onView(position: Int, assigned: Assigned) {
        //val detailDialog = TaskDialog(assigned, dialog, this, this)
        val detailDialog = DialogTaskDetail(assigned, dialog, this, this)
        if (!isSendFeedBack && statusId == 2) {// assigned task
            detailDialog.setupColor(0)
            detailDialog.setupBody(0)
        } else if (isSendFeedBack && statusId == 2) {// pending
            detailDialog.setupColor(2)
            detailDialog.setupBody(2)
        } else {// solved
            detailDialog.setupColor(1)
            detailDialog.setupBody(1)
        }
        detailDialog.show()
    }

    override fun onFeedback(position: Int, assigned: Assigned) {
        // clear search box
        binding.svAll.setQuery("", true)
        //loadingDialog.show()
        if (orgCode == OrgMenu.RAC.orgCode || orgCode == OrgMenu.THA.orgCode) {
            startActivity(
                Intent(this, TaskActivity::class.java).putExtra(IT_TICKET_ID, assigned.ticketID)
                    .putExtra(IT_NAME, assigned.customerName)
                    .putExtra(IT_CONTACT_NO, assigned.customerContactNo)
                    .putExtra(IT_LOCATION, assigned.customerAddress)
                    .putExtra(IT_ZONE_ID, assigned.assignZoneId)
            )
        } else {
            startActivity(
                Intent(this, TaskRmilActivity::class.java).putExtra(IT_TICKET_ID, assigned.ticketID)
                    .putExtra(IT_NAME, assigned.customerName)
                    .putExtra(IT_CONTACT_NO, assigned.customerContactNo)
                    .putExtra(IT_LOCATION, assigned.customerAddress)
                    .putExtra(IT_ZONE_ID, assigned.assignZoneId)
                    .putExtra(IT_COMPLAIN_DATE, assigned.entryDate.split("T")[0])
            )
        }
    }

    override fun onCall(position: Int, assigned: Assigned) {
        customerCall(this@AssignedActivity, assigned.customerContactNo)
    }

    override fun onBill(position: Int, assigned: Assigned) {
        val dialogBillInfo = DialogBillInfo(
            this, userResponse.users!!.userId, getOrgCode(checkedItem), ticketId = assigned.ticketID
        )
        dialogBillInfo.show(supportFragmentManager, dialogBillInfo.tag)

    }

    override fun onPickUp(position: Int, assigned: Assigned) {
        val pickupEntryDialog = PickupEntryDialog(
            this@AssignedActivity,
            this@AssignedActivity,
            depotResponse,
            assigned.ticketID,
            userResponse.users!!.userId
        )
        pickupEntryDialog.showDialog()
    }

    override fun onTicketId(ticketId: String) {
        copyText(this, ticketId)
        "Copied $ticketId".toast(this, Toast.LENGTH_SHORT)
    }

    /**
     * FROM DIALOG*/
    override fun clickOnCloseButton() {

    }

    override fun clickOnCallButton(assigned: Assigned) {
        customerCall(this, assigned.customerContactNo)
    }

    /**
     * FROM DROPDOWN*/
    private fun setEngineerSpinnerData(engineers: List<Engineer>) {
        if (this.engineers.isNotEmpty()) this.engineers.clear()
        this.engineers.addAll(engineers)
        val engineerDropDownAdapter = EngineerDropDownAdapter(this, this.engineers)
        binding.actEngineer.setAdapter(engineerDropDownAdapter)
    }

    private fun setZoneSpinnerData(zones: List<Zone>) {
        if (this.zones.isNotEmpty()) this.zones.clear()
        this.zones.addAll(zones)
        val zoneDropDownAdapter = ZoneDropDownAdapter(this, this.zones)
        binding.actZone.setAdapter(zoneDropDownAdapter)
    }

    /**
     * PICKUP APPLY*/
    override fun clickOnSaveButton(
        feedbackId: String, note: String, depotId: String, userId: String
    ) {
        pickupVM.pickupApply(
            mapOf(
                "FeedbackId" to feedbackId, "DepotId" to depotId, "PsNote" to note
            ), getOrgCode(checkedItem), userId
        )
    }


}