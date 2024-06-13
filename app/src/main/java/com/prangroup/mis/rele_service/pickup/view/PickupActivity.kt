package com.prangroup.mis.rele_service.pickup.view

import android.annotation.SuppressLint
import android.os.Bundle
import android.text.TextUtils
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.gson.JsonObject
import com.prangroup.mis.rele_service.R
import com.prangroup.mis.rele_service.common.Constant
import com.prangroup.mis.rele_service.common.Constant.SP_IS_FROM_MENU_TO_PICKUP
import com.prangroup.mis.rele_service.common.Constant.SP_IS_RL_PICKUP_ACT
import com.prangroup.mis.rele_service.common.Constant.SP_USER_INFO
import com.prangroup.mis.rele_service.common.DialogPickupDetail
import com.prangroup.mis.rele_service.common.EntryDialogListener
import com.prangroup.mis.rele_service.common.LoadingDialog
import com.prangroup.mis.rele_service.common.PickupEntryDialog
import com.prangroup.mis.rele_service.common.SP
import com.prangroup.mis.rele_service.common.Utils.Companion.customSnackBar
import com.prangroup.mis.rele_service.common.Utils.Companion.getOrgCode
import com.prangroup.mis.rele_service.common.Utils.Companion.hideKeyboard
import com.prangroup.mis.rele_service.common.Utils.Companion.sTo
import com.prangroup.mis.rele_service.databinding.ActivityPickupBinding
import com.prangroup.mis.rele_service.pickup.PickupAdapter
import com.prangroup.mis.rele_service.pickup.PickupItemClick
import com.prangroup.mis.rele_service.pickup.PickupVM
import com.prgmis.libservice.models.Pickup2
import com.prgmis.libservice.utils.Status
import kotlinx.coroutines.launch


class PickupActivity : AppCompatActivity(), View.OnClickListener, PickupItemClick,
    EntryDialogListener, DialogPickupDetail.DetailDialogListener {
    private val binding by lazy { ActivityPickupBinding.inflate(layoutInflater) }
    private val loadingDialog by lazy { LoadingDialog(this) }
    private val sp by lazy { SP(this) }
    private val userResponse by lazy { sTo(sp.getStringData(SP_USER_INFO)) }

    private val checkedItem by lazy { sp.getIntData(Constant.SP_ORG_SELECTION_SHOWCASE_COUNT) }

    //private val depotResponse by lazy { sToDepot(sp.getStringData(SP_DEPOT_RESPONSE)) }
    private val depotResponse by lazy { sTo(sp.getStringData(SP_USER_INFO)).depotName }
    private val pickupVM by lazy { ViewModelProvider(this)[PickupVM::class.java] }

    private val pickups: MutableList<Pickup2> = mutableListOf()
    private val pickupAdapter by lazy { PickupAdapter(pickups, this) }

    //private val pickupEntryDialog by lazy { PickupEntryDialog(this, this, depotResponse.depots) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(binding.root)
        init()
        setupRV()
        observeData()
        // click event
        binding.apply {
            ibSearch.setOnClickListener(this@PickupActivity)
            toolbar.ibBack.setOnClickListener(this@PickupActivity)
        }
    }

    private fun init() {
        binding.toolbar.tvTitle.text = getString(R.string.pickup_service_info)
        binding.error.tvEmpty.text = getString(R.string.put_ticket_id_into_searchbox)
    }

    override fun onClick(p0: View?) {
        when (p0?.id) {
            R.id.ib_search -> {
                searchByTicket()
            }

            R.id.ib_back -> {
                finish()
            }
        }
    }

    private fun isFromMenu(): Boolean {
        val bundle: Bundle? = intent.extras
        if (bundle != null) {
            return bundle.getBoolean(SP_IS_FROM_MENU_TO_PICKUP)
        }
        return false
    }

    private fun observeData() {
        lifecycleScope.launch {
            pickupVM.mPickupResponseSF.collect {
                when (it.status) {
                    Status.SUCCESS -> {
                        loadingDialog.dismiss()
                        try {
                            if (it.data != null) {
                                showData(
                                    it.data!!.errorStatus.status,
                                    it.data!!.errorStatus.message,
                                    it.data!!.pickups
                                )
                            }
                        } catch (e: Exception) {
                            customSnackBar(
                                this@PickupActivity,
                                getString(R.string.network_error),
                                R.color.error_color,
                                0
                            )
                            //Log.i("TAG", "observeData: $e")
                        }
                    }

                    Status.LOADING -> {
                        loadingDialog.show()
                    }

                    Status.ERROR -> {
                        loadingDialog.dismiss()
                        customSnackBar(
                            this@PickupActivity,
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
        // update depot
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
                                        customSnackBar(
                                            this@PickupActivity,
                                            getString(R.string.successfully_send_for_approval),
                                            R.color.success_color,
                                            0
                                        )
                                        // check if is from menu then not need to set
                                        // true for reload
                                        if (!isFromMenu()) sp.saveBooleanValue(
                                            SP_IS_RL_PICKUP_ACT, true
                                        )
                                        else sp.saveBooleanValue(SP_IS_RL_PICKUP_ACT, false)
                                    } else {
                                        customSnackBar(
                                            this@PickupActivity,
                                            result.get("Message").toString(),
                                            R.color.error_color,
                                            0
                                        )
                                    }
                                } else {
                                    customSnackBar(
                                        this@PickupActivity,
                                        getString(R.string.no_data_available),
                                        R.color.error_color,
                                        0
                                    )
                                }
                            } else {
                                customSnackBar(
                                    this@PickupActivity,
                                    getString(R.string.no_data_available),
                                    R.color.error_color,
                                    0
                                )
                            }

                        } catch (e: Exception) {
                            customSnackBar(
                                this@PickupActivity,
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
                            this@PickupActivity,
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

    private fun setupRV() {
        binding.rvAll.layoutManager = LinearLayoutManager(this)
        binding.rvAll.adapter = pickupAdapter
    }

    private fun searchByTicket() {
        hideKeyboard(this)
        if (!TextUtils.isEmpty(binding.svAll.query.toString())) {
            pickupVM.pickups(binding.svAll.query.toString(), getOrgCode(checkedItem))
        } else {
            Toast.makeText(this, getString(R.string.search_field_not_empty), Toast.LENGTH_SHORT)
                .show()
        }
    }

    @SuppressLint("NotifyDataSetChanged")
    private fun showData(
        hasData: Boolean, message: String = "", lists: MutableList<Pickup2>? = null
    ) {
        // clean previous data
        if (pickups.isNotEmpty()) {
            pickups.clear()
        }
        // check if pickup has data
        if (hasData) {
            binding.rvAll.visibility = View.VISIBLE
            binding.error.clEmptyView.visibility = View.INVISIBLE
            // set pickup list
            if (lists != null) {
                pickups.addAll(lists)
            }
            // reset search query
            binding.svAll.setQuery("", false)
        } else {
            binding.rvAll.visibility = View.INVISIBLE
            binding.error.clEmptyView.visibility = View.VISIBLE
            if (lists != null && lists.isEmpty()) binding.error.tvEmpty.text = message
            else binding.error.tvEmpty.text = message
        }
        pickupAdapter.notifyDataSetChanged()
    }

    /**
     * FROM PICKUP ADAPTER*/
    override fun onView(position: Int, pickup: Pickup2) {
        val detailDialog = DialogPickupDetail(pickup, this, this)
        detailDialog.setupColor(2)
        detailDialog.setupBody()
        detailDialog.show()
        hideKeyboard(this)
    }

    override fun onPickup(position: Int, pickup: Pickup2) {
        val pickupEntryDialog = PickupEntryDialog(
            this@PickupActivity,
            this@PickupActivity,
            depotResponse,
            if (getOrgCode(checkedItem) == "0") pickup.ticketId else pickup.feedbackId,
            userResponse.users!!.userId
        )
        pickupEntryDialog.showDialog()
        //Log.i("TAG", "onPickup: ${pickup.feedbackId} ${pickup.ticketId}")
    }

    /**
     * FROM PICKUP DETAIL DIALOG*/
    override fun clickOnCloseButton() {

    }

    /**
     * FROM PICKUP ENTRY DIALOG*/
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