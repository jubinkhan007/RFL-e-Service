package com.prangroup.mis.rele_service.task.assigned

import android.annotation.SuppressLint
import android.app.Dialog
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SearchView
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.prangroup.mis.rele_service.R
import com.prangroup.mis.rele_service.common.Constant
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
import com.prangroup.mis.rele_service.common.LoadingDialog
import com.prangroup.mis.rele_service.common.SP
import com.prangroup.mis.rele_service.common.Utils.Companion.copyText
import com.prangroup.mis.rele_service.common.Utils.Companion.customerCall
import com.prangroup.mis.rele_service.common.Utils.Companion.getOrgCode
import com.prangroup.mis.rele_service.common.Utils.Companion.sTo
import com.prangroup.mis.rele_service.common.Utils.Companion.showErrorContainer
import com.prangroup.mis.rele_service.common.toast
import com.prangroup.mis.rele_service.databinding.ActivityAssignedBinding
import com.prangroup.mis.rele_service.task.list.TaskActivity
import com.prgmis.libservice.models.Assigned
import com.prgmis.libservice.utils.Status
import kotlinx.coroutines.launch

class AssignedActivity : AppCompatActivity(), AssignedItemClick,
    DialogTaskDetail.DetailDialogListener {
    private val binding by lazy { ActivityAssignedBinding.inflate(layoutInflater) }
    private val loadingDialog by lazy { LoadingDialog(this) }
    private val assignedVM by lazy { ViewModelProvider(this)[AssignedVM::class.java] }
    private val sp by lazy { SP(this) }
    private val userResponse by lazy { sTo(sp.getStringData(SP_USER_INFO)) }

    private var isSendFeedBack: Boolean = false
    private var statusId: Int = UNSOLVED

    private val assignedList: MutableList<Assigned> = mutableListOf()
    private val assignedAdapter by lazy { AssignedAdapter(assignedList, this) }
    private val dialog by lazy {
        Dialog(
            this,
            android.R.style.Theme_DeviceDefault_Light_NoActionBar_Fullscreen
        )
    }
    private val checkedItem by lazy { sp.getIntData(Constant.SP_ORG_SELECTION_SHOWCASE_COUNT) }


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
        // date time
        /*val sdf = SimpleDateFormat("MM/dd/yyyy", Locale.getDefault())
        val parser = SimpleDateFormat("yyyy-MM-dd")
        val formatter = SimpleDateFormat("MM/dd/yyyy")*/
        /*val output = SimpleDateFormat(
            "MM/dd/yyyy",
            Locale.getDefault()
        ).format(SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).parse("2023-07-16"))
        Log.i(
            "TAG",
            "compareDate: ${
                compareDate(
                    SimpleDateFormat("MM/dd/yyyy", Locale.getDefault()).format(Date()),
                    output
                )
            }"
        )*/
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
    }

    private fun setupToolbar() {
        // Set toolbar
        if (isSendFeedBack && statusId == 2)
            binding.toolbar.tvTitle.text = getString(R.string.pending_task)
        else if (!isSendFeedBack && statusId == 2)
            binding.toolbar.tvTitle.text = getString(R.string.assigned_task)
        else
            binding.toolbar.tvTitle.text = getString(R.string.completed_feedback)
    }

    private fun setupCountRow(count: Int) {
        // Set toolbar
        if (isSendFeedBack && statusId == 2)
            binding.tvTotalRow.text = getString(
                R.string.total_row_found,
                count.toString(),
                getString(R.string.pending_task)
            )
        else if (!isSendFeedBack && statusId == 2)
            binding.tvTotalRow.text = getString(
                R.string.total_row_found,
                count.toString(),
                getString(R.string.assigned_task)
            )
        else
            binding.tvTotalRow.text = getString(
                R.string.total_row_found,
                count.toString(),
                getString(R.string.completed_feedback)
            )
    }

    private fun loadData() {
        if (userResponse.users != null) {
            if (statusId == 2)
                assignedVM.assign(userResponse.users!!.userId, isSendFeedBack, statusId)
            else
                assignedVM.assign(userResponse.users!!.userId, isSendFeedBack, statusId, true)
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
                            if (it.data!!.list.isNotEmpty()) {
                                showErrorContainer(
                                    cl = binding.error.clEmptyView,
                                    tv = binding.error.tvEmpty,
                                    clMain = binding.clMainContainer
                                )
                                if (assignedList.isNotEmpty()) {
                                    assignedList.clear()
                                }
                                assignedList.addAll(it.data!!.list)
                                assignedAdapter.notifyDataSetChanged()
                                // show row count
                                setupCountRow(assignedList.size)
                                //Log.i("TAG", "observerData: ${assignedAdapter.itemCount}")
                            } else {
                                showErrorContainer(
                                    isError = true,
                                    cl = binding.error.clEmptyView,
                                    tv = binding.error.tvEmpty,
                                    clMain = binding.clMainContainer,
                                    errorMessage = getString(R.string.no_data_available)
                                )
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
    }

    private fun filter(text: String) {
        val filteredList: ArrayList<Assigned> = ArrayList()
        for (item in assignedList) {
            if (item.ticketID.lowercase().contains(text.lowercase())
                || item.productName.lowercase().contains(text.lowercase())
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

    override fun onPause() {
        super.onPause()
        //loadingDialog.dismiss()
    }

    /**
     * ACTIVITY LIFE CYCLE*/
    override fun onResume() {
        super.onResume()
        if (sp.getBooleanData(SP_IS_RL_ASSIGNED_ACT)) {
            loadData()
            sp.saveBooleanValue(SP_IS_RL_ASSIGNED_ACT, false)
        }
        //Log.i("TAG", "onResume: ${sp.getBooleanData(SP_IS_RL_ASSIGNED_ACT)}")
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
        //loadingDialog.show()
        startActivity(
            Intent(this, TaskActivity::class.java)
                .putExtra(IT_TICKET_ID, assigned.ticketID)
                .putExtra(IT_NAME, assigned.customerName)
                .putExtra(IT_CONTACT_NO, assigned.customerContactNo)
                .putExtra(IT_LOCATION, assigned.customerAddress)
                .putExtra(IT_ZONE_ID, assigned.assignZoneId)
        )
    }

    override fun onCall(position: Int, assigned: Assigned) {
        customerCall(this@AssignedActivity, assigned.customerContactNo)
    }

    override fun onBill(position: Int, assigned: Assigned) {
        val dialogBillInfo =
            DialogBillInfo(
                this,
                userResponse.users!!.userId,
                getOrgCode(checkedItem),
                ticketId = assigned.ticketID
            )
        dialogBillInfo.show(supportFragmentManager, dialogBillInfo.tag)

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

}