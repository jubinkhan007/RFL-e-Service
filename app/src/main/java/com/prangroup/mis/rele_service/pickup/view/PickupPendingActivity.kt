package com.prangroup.mis.rele_service.pickup.view

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.prangroup.mis.rele_service.R
import com.prangroup.mis.rele_service.common.Constant
import com.prangroup.mis.rele_service.common.Constant.SP_USER_INFO
import com.prangroup.mis.rele_service.common.DialogPickupPendingDetail
import com.prangroup.mis.rele_service.common.SP
import com.prangroup.mis.rele_service.common.Utils
import com.prangroup.mis.rele_service.common.Utils.Companion.getOrgCode
import com.prangroup.mis.rele_service.common.Utils.Companion.sTo
import com.prangroup.mis.rele_service.databinding.ActivityPickupPendingBinding
import com.prangroup.mis.rele_service.pickup.PickupAdapter2
import com.prangroup.mis.rele_service.pickup.PickupVM
import com.prangroup.mis.rele_service.pickup.PkuItemClick
import com.prangroup.mis.rele_service.task.assigned.OrgMenu
import com.prgmis.libservice.models.Pickup
import com.prgmis.libservice.utils.Status
import kotlinx.coroutines.launch

class PickupPendingActivity : AppCompatActivity(), PkuItemClick {

    private val binding by lazy { ActivityPickupPendingBinding.inflate(layoutInflater) }
    private val pickupVM by lazy { ViewModelProvider(this)[PickupVM::class.java] }

    //private val loadingDialog by lazy { LoadingDialog(this) }
    private val sp by lazy { SP(this) }
    private val checkedItem by lazy { sp.getIntData(Constant.SP_ORG_SELECTION_SHOWCASE_COUNT) }
    private val orgCode by lazy { getOrgCode(checkedItem).toInt() }

    private val user by lazy { sTo(sp.getStringData(SP_USER_INFO)) }
    private val pickups: MutableList<Pickup> = mutableListOf()
    private val pickupAdapter by lazy { PickupAdapter2(this, pickups, this) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(binding.root)
        init()
        observeData()
        if (user.users != null) pickupVM.pickupPending(user.users!!.userId, getOrgCode(checkedItem))
        // click event
        binding.apply {
            toolbar.ibBack.setOnClickListener { finish() }
            extendedFab.setOnClickListener {
                startActivity(
                    Intent(this@PickupPendingActivity, PickupActivity::class.java).putExtra(
                        Constant.SP_IS_FROM_MENU_TO_PICKUP, false
                    )
                )
            }
        }

    }

    override fun onResume() {
        super.onResume()
        if (sp.getBooleanData(Constant.SP_IS_RL_PICKUP_ACT)) {
            if (user.users != null) pickupVM.pickupPending(
                user.users!!.userId, getOrgCode(checkedItem)
            )
            sp.saveBooleanValue(Constant.SP_IS_RL_PICKUP_ACT, false)
        }
    }

    private fun init() {
        binding.apply {
            toolbar.tvTitle.text = getString(R.string.pending_pickup)
            setupRV(binding)
            // if RMIL then disable,
            // apply button
            if(orgCode == OrgMenu.RMIL.orgCode) binding.extendedFab.visibility = View.GONE
        }
    }

    private fun setupRV(binding: ActivityPickupPendingBinding) {
        binding.apply {
            rvPkuPending.layoutManager = LinearLayoutManager(this@PickupPendingActivity)
            rvPkuPending.adapter = pickupAdapter
        }
    }

    private fun observeData() {
        lifecycleScope.launch {
            pickupVM.mPickupPendingResponseSF.collect {
                when (it.status) {
                    Status.SUCCESS -> {
                        //loadingDialog.dismiss()
                        shShimmer(false)
                        try {
                            if (it.data != null) {
                                showData(
                                    it.data!!.errorStatus.status,
                                    it.data!!.errorStatus.message,
                                    it.data!!.pickups
                                )
                            } else {
                                showData(
                                    false, getString(R.string.no_data_available)
                                )
                            }
                        } catch (e: Exception) {
                            Utils.customSnackBar(
                                this@PickupPendingActivity,
                                getString(R.string.network_error),
                                R.color.error_color,
                                0
                            )
                            //Log.i("TAG", "observeData: $e")
                        }
                    }

                    Status.LOADING -> {
                        //loadingDialog.show()
                        shShimmer(true)
                    }

                    Status.ERROR -> {
                        //loadingDialog.dismiss()
                        shShimmer(false)
                        Utils.customSnackBar(
                            this@PickupPendingActivity,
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

    @SuppressLint("NotifyDataSetChanged")
    private fun showData(
        hasData: Boolean, message: String = "", lists: MutableList<Pickup>? = null
    ) {
        // clean previous data
        if (pickups.isNotEmpty()) {
            pickups.clear()
        }
        // check if pickup has data
        if (hasData) {
            binding.rvPkuPending.visibility = View.VISIBLE
            binding.error.clEmptyView.visibility = View.INVISIBLE
            // set pickup list
            if (lists != null) {
                pickups.addAll(lists)
            }
        } else {
            binding.rvPkuPending.visibility = View.INVISIBLE
            binding.error.clEmptyView.visibility = View.VISIBLE
            if (lists != null && lists.isEmpty()) binding.error.tvEmpty.text = message
            else binding.error.tvEmpty.text = message
        }
        pickupAdapter.notifyDataSetChanged()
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

    /** FROM ADAPTER*/
    override fun onView(position: Int, pickup: Pickup) {
        val detailDialog = DialogPickupPendingDetail(pickup, this)
        try {
            detailDialog.setupColor(pickup.pSMode.split(",")[1])
        } catch (e: Exception) {
            detailDialog.setupColor("N")
        }
        detailDialog.setupBody()
        detailDialog.show()
    }

}