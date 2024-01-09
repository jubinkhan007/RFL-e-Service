package com.prangroup.mis.rele_service.dashboard

import android.Manifest
import android.annotation.SuppressLint
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.PopupMenu
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import com.google.android.material.snackbar.Snackbar
import com.prangroup.mis.rele_service.R
import com.prangroup.mis.rele_service.common.Constant
import com.prangroup.mis.rele_service.common.Constant.IT_IS_SEND_FEEDBACK
import com.prangroup.mis.rele_service.common.Constant.IT_IS_SOLVED_UNSOLVED
import com.prangroup.mis.rele_service.common.Constant.PERMISSION_REQUEST_STORAGE
import com.prangroup.mis.rele_service.common.Constant.SOLVED
import com.prangroup.mis.rele_service.common.Constant.SP_DEPOT_RESPONSE
import com.prangroup.mis.rele_service.common.Constant.SP_IS_FROM_MENU_TO_PICKUP
import com.prangroup.mis.rele_service.common.Constant.SP_UPDATE_LINK
import com.prangroup.mis.rele_service.common.Constant.SP_USER_INFO
import com.prangroup.mis.rele_service.common.Constant.UNSOLVED
import com.prangroup.mis.rele_service.common.DialogBillInfo
import com.prangroup.mis.rele_service.common.DownloadController
import com.prangroup.mis.rele_service.common.SP
import com.prangroup.mis.rele_service.common.Utils.Companion.customSnackBar
import com.prangroup.mis.rele_service.common.Utils.Companion.getOrgCode
import com.prangroup.mis.rele_service.common.Utils.Companion.oTsDepot
import com.prangroup.mis.rele_service.common.Utils.Companion.sTo
import com.prangroup.mis.rele_service.common.checkSelfPermissionCompat
import com.prangroup.mis.rele_service.common.requestPermissionsCompat
import com.prangroup.mis.rele_service.common.shouldShowRequestPermissionRationaleCompat
import com.prangroup.mis.rele_service.common.showSnackBar
import com.prangroup.mis.rele_service.databinding.ActivityHomeBinding
import com.prangroup.mis.rele_service.login.LoginActivity
import com.prangroup.mis.rele_service.pickup.view.PickupActivity
import com.prangroup.mis.rele_service.pickup.view.PickupPendingActivity
import com.prangroup.mis.rele_service.task.assigned.AssignedActivity
import com.prangroup.mis.rele_service.warranty.WarrantyHolderActivity
import com.prgmis.libservice.utils.Status
import kotlinx.coroutines.launch

class HomeActivity : AppCompatActivity(), View.OnClickListener {
    private val binding by lazy { ActivityHomeBinding.inflate(layoutInflater) }
    private val sp by lazy { SP(this) }
    private val userResponse by lazy { sTo(sp.getStringData(SP_USER_INFO)) }

    private val dashVM by lazy { ViewModelProvider(this)[DashVM::class.java] }
    private val checkedItem by lazy { sp.getIntData(Constant.SP_ORG_SELECTION_SHOWCASE_COUNT) }

    //private val loadingDialog by lazy { LoadingDialog(this) }
    private val downloadController by lazy { DownloadController(this, sp) }
    private val dialogBillInfo by lazy {
        DialogBillInfo({
            if (checkedItem > -1) dashVM.billInfo(it, getOrgCode(checkedItem))
        }, { it1, it2 ->

        })
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(binding.root)
        setupDemoData()
        observeData()
        //loadInit()
        // click listener
        binding.ivMenu.setOnClickListener(this)
        binding.mcvAssignedContainer.setOnClickListener(this)
        binding.mcvPendingContainer.setOnClickListener(this)
        binding.mcvCompletedContainer.setOnClickListener(this)
        binding.mcvIssueContainer.setOnClickListener(this)
        binding.mcvWarrantyContainer.setOnClickListener(this)
        binding.mcvBillInfoContainer.setOnClickListener(this)
        binding.swipe.setOnRefreshListener {
            //loadInit()
        }
    }

    override fun onClick(p0: View?) {
        // new feedback = isFeedback = false
        // submitted feedback = isFeedback = true
        when (p0?.id) {
            R.id.iv_menu -> {
                showPopupMenu(p0)
            }

            R.id.mcv_assigned_container -> {
                startActivity(
                    Intent(this, AssignedActivity::class.java).putExtra(
                        IT_IS_SEND_FEEDBACK, false
                    ).putExtra(IT_IS_SOLVED_UNSOLVED, UNSOLVED)
                )
            }

            R.id.mcv_pending_container -> {
                startActivity(
                    Intent(this, AssignedActivity::class.java).putExtra(
                        IT_IS_SEND_FEEDBACK, true
                    ).putExtra(IT_IS_SOLVED_UNSOLVED, UNSOLVED)
                )
            }

            R.id.mcv_completed_container -> {
                startActivity(
                    Intent(this, AssignedActivity::class.java).putExtra(
                        IT_IS_SEND_FEEDBACK, true
                    ).putExtra(IT_IS_SOLVED_UNSOLVED, SOLVED)
                )
            }

            R.id.mcv_issue_container -> {
                startActivity(
                    Intent(this, PickupPendingActivity::class.java)
                )
            }

            R.id.mcv_warranty_container -> {
                startActivity(Intent(this, WarrantyHolderActivity::class.java))
            }

            R.id.mcv_bill_info_container -> {
                dialogBillInfo.show(supportFragmentManager, dialogBillInfo.tag)
            }
        }
    }

    private fun observeData() {
        lifecycleScope.launch {
            dashVM.mDepotResponseSF.collect {
                when (it.status) {
                    Status.SUCCESS -> {
                        //loadingDialog.dismiss()
                        binding.swipe.isRefreshing = false
                        try {
                            if (it.data != null) {
                                sp.saveStringValue(SP_DEPOT_RESPONSE, oTsDepot(it.data!!))
                                if (it.data?.link != null) sp.saveStringValue(
                                    SP_UPDATE_LINK, it.data!!.link!!
                                )
                                setupCountData(
                                    it.data!!.unSolveCount,
                                    it.data!!.pendingCount,
                                    it.data!!.solveCount,
                                    it.data!!.pickupPendingCount,
                                )
                            }
                        } catch (e: Exception) {
                            customSnackBar(
                                this@HomeActivity,
                                getString(R.string.network_error),
                                R.color.error_color,
                                0
                            )
                        }
                    }

                    Status.LOADING -> {
                        //loadingDialog.show()
                        binding.swipe.isRefreshing = true
                    }

                    Status.ERROR -> {
                        //loadingDialog.dismiss()
                        binding.swipe.isRefreshing = false
                        customSnackBar(
                            this@HomeActivity,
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

        lifecycleScope.launch {
            dashVM.mBillInfoResponseSF.collect {
                when (it.status) {
                    Status.SUCCESS -> {
                        dialogBillInfo.shPB(false)
                        try {
                            if (it.data != null) {
                                if (it.data!!.billInfo != null) {
                                    dialogBillInfo.setData(
                                        isEmpty = false, billInfoResponse = it.data!!
                                    )
                                } else {
                                    dialogBillInfo.setData(
                                        isEmpty = true,
                                        message = getString(R.string.no_data_available)
                                    )
                                }
                            } else {
                                dialogBillInfo.setData(
                                    isEmpty = true, message = getString(R.string.no_data_available)
                                )
                            }
                        } catch (e: Exception) {
                            dialogBillInfo.setData(
                                isEmpty = true, message = getString(R.string.network_error)
                            )
                        }
                    }

                    Status.LOADING -> {
                        dialogBillInfo.shPB(true)
                    }

                    Status.ERROR -> {
                        dialogBillInfo.shPB(false)
                        dialogBillInfo.setData(
                            isEmpty = true, message = getString(R.string.network_error)
                        )
                    }

                    Status.EMPTY -> {

                    }
                }
            }
        }
    }

    private fun counter() {
        if (userResponse.users != null) dashVM.counter(userResponse.users!!.userId)
    }

    private fun showPopupMenu(view: View) {
        val popupMenu = PopupMenu(this, view)
        popupMenu.menuInflater.inflate(R.menu.popup, popupMenu.menu)
        popupMenu.setOnMenuItemClickListener { item ->
            when (item.itemId) {
                R.id.pickup -> {
                    startActivity(
                        Intent(this, PickupActivity::class.java).putExtra(
                            SP_IS_FROM_MENU_TO_PICKUP, true
                        )
                    )
                }

                R.id.update -> {
                    //sp.saveStringValue(SP_UPDATE_LINK, "http://alpha.prangroup.com:56135/AlphaPOSv2/Home/GetFiles/apost3_apk")
                    if (sp.getStringData(SP_UPDATE_LINK) != "") {
                        checkStoragePermission()
                    } else {
                        customSnackBar(
                            this,
                            getString(R.string.no_link_found),
                            R.color.error_color,
                            Snackbar.LENGTH_SHORT
                        )
                    }
                }

                R.id.logout -> {
                    startActivity(
                        Intent(
                            this, LoginActivity::class.java
                        ).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
                            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    )
                    finish()
                }
            }
            true
        }
        popupMenu.show()
    }

    @SuppressLint("SetTextI18n")
    private fun setupDemoData() {
        if (userResponse.users != null) {
            binding.tvStaffId.text = userResponse.users!!.userId
            binding.tvStaffName.text = userResponse.users!!.userName
        }
    }

    private fun setupCountData(
        unsolvedCount: Int, pendingCount: Int, solvedCount: Int, pickupPendingCount: Int
    ) {
        binding.tvCompletedCount.text = if (solvedCount <= 999) solvedCount.toString() else "999+"
        binding.tvAssignedCount.text =
            if (unsolvedCount <= 999) unsolvedCount.toString() else "999+"
        binding.tvPendingCount.text = if (pendingCount <= 999) pendingCount.toString() else "999+"
        binding.tvPickupCount.text =
            if (pickupPendingCount <= 999) pickupPendingCount.toString() else "999+"
    }

    /**
     * APP UPDATE*/
    override fun onRequestPermissionsResult(
        requestCode: Int, permissions: Array<out String>, grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == PERMISSION_REQUEST_STORAGE) {
            // Request for permission.
            if (grantResults.size == 1 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                // start downloading
                downloadController.enqueueDownload()
            } else {
                // Permission request was denied.
                binding.clMainContainer.showSnackBar(
                    R.string.storage_permission_denied, Snackbar.LENGTH_SHORT
                )
            }
        }
    }

    private fun checkStoragePermission() {
        // Check if the storage permission has been granted
        if (checkSelfPermissionCompat(Manifest.permission.WRITE_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED) {
            // start downloading
            downloadController.enqueueDownload()
        } else {
            // Permission is missing and must be requested.
            requestStoragePermission()
        }
    }

    private fun requestStoragePermission() {
        if (shouldShowRequestPermissionRationaleCompat(Manifest.permission.WRITE_EXTERNAL_STORAGE)) {
            binding.clMainContainer.showSnackBar(
                R.string.storage_access_required, Snackbar.LENGTH_INDEFINITE, R.string.ok
            ) {
                requestPermissionsCompat(
                    arrayOf(Manifest.permission.WRITE_EXTERNAL_STORAGE), PERMISSION_REQUEST_STORAGE
                )
            }
        } else {
            requestPermissionsCompat(
                arrayOf(Manifest.permission.WRITE_EXTERNAL_STORAGE), PERMISSION_REQUEST_STORAGE
            )
        }
    }

}