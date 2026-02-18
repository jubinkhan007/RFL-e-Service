package com.prangroup.mis.rele_service.common

import android.app.Activity
import android.app.Dialog
import android.graphics.drawable.ColorDrawable
import android.view.LayoutInflater
import androidx.appcompat.app.AlertDialog
import androidx.core.content.ContextCompat
import com.prangroup.mis.rele_service.R
import com.prangroup.mis.rele_service.databinding.DlTaskDetail2Binding
import com.prgmis.libservice.models.Assigned


class DialogTaskDetail(
    private val assigned: Assigned,
    private val dialog: Dialog,
    val activity: Activity,
    ddl: DetailDialogListener
) {
    private var binding: DlTaskDetail2Binding =
        DlTaskDetail2Binding.inflate(LayoutInflater.from(activity))
    private val builder by lazy { AlertDialog.Builder(activity) }
    private var alertDialog: AlertDialog

    init {
        builder.setView(binding.root)
        alertDialog = builder.create()
        //alertDialog.setCancelable(false)
        if (alertDialog.window != null) {
            alertDialog.window!!.setBackgroundDrawable(ColorDrawable(0))
            // added style with animation
            //alertDialog.window!!.attributes.windowAnimations = R.style.AlertDialogTheme
        }
        //dialog.setContentView(binding.root)
        binding.ibBack.setOnClickListener { alertDialog.dismiss() }
        binding.mbCall.setOnClickListener { ddl.clickOnCallButton(assigned) }
    }


    fun setupColor(code: Int) {
        // 0 = new, 1 = solved, 2 = pending
        when (code) {
            0 -> {
                binding.mcvHead.setCardBackgroundColor(
                    ContextCompat.getColor(
                        activity,
                        R.color.new_dark_color
                    )
                )
                binding.mcvMainContainer.setCardBackgroundColor(
                    ContextCompat.getColor(
                        activity,
                        R.color.new_light_color
                    )
                )
            }

            1 -> {
                binding.mcvHead.setCardBackgroundColor(
                    ContextCompat.getColor(
                        activity,
                        R.color.solved_dark_color
                    )
                )
                binding.mcvMainContainer.setCardBackgroundColor(
                    ContextCompat.getColor(
                        activity,
                        R.color.solved_light_color
                    )
                )
            }

            else -> {
                binding.mcvHead.setCardBackgroundColor(
                    ContextCompat.getColor(
                        activity,
                        R.color.pending_dark_color
                    )
                )
                binding.mcvMainContainer.setCardBackgroundColor(
                    ContextCompat.getColor(
                        activity,
                        R.color.pending_light_color
                    )
                )
            }
        }
    }

    fun setupBody(code: Int ) {
        // 0 = new, 1 = solved, 2 = pending
        // complain detail
        // pending
        if (code == 2) {
            try {
                binding.tvComplainDetails.text = activity.getString(
                    R.string.dl_complain_pending_detail,
                    assigned.ticketID,
                    assigned.productName,
                    if (assigned.problemName  != null)  assigned.problemName.trim() else assigned.problemName,
                    assigned.warrantyStatus,
                    assigned.usedSpareParts,
                    if (assigned.entryDate != null) assigned.entryDate.split("T")[0] else assigned.entryDate,
                    if (assigned.purchaseDate  != null) assigned.purchaseDate.split("T")[0] else assigned.purchaseDate,
                    assigned.remarks,
                    assigned.statusName
                ).fromHtml()

            } catch (e: Exception) {
                binding.tvComplain.text = activity.getString(
                    R.string.dl_complain_pending_detail,
                    assigned.ticketID,
                    assigned.productName,
                    assigned.problemName,
                    assigned.warrantyStatus,
                    assigned.usedSpareParts,
                    assigned.entryDate,
                    assigned.purchaseDate,
                    assigned.remarks,
                    assigned.statusName
                ).fromHtml()
            }
        }
        else {
            try {
                binding.tvComplainDetails.text = activity.getString(
                    R.string.dl_complain_detail,
                    assigned.ticketID,
                    assigned.productName,
                    if (code == 1) assigned.problemName else assigned.assignProblemName,
                    //assigned.problemName.trim(),
                    assigned.entryDate.split("T")[0],
                    assigned.statusName
                ).fromHtml()

            } catch (e: Exception) {
                binding.tvComplain.text = activity.getString(
                    R.string.dl_complain_detail,
                    assigned.ticketID,
                    assigned.productName,
                    if (code == 1) assigned.problemName else assigned.assignProblemName,
                    assigned.entryDate,
                    assigned.statusName
                ).fromHtml()
            }
        }
        // assign details
        binding.tvAssignDetail.text = activity.getString(
            R.string.dl_assign_detail, assigned.technicianName, assigned.zoneName
        ).fromHtml()
        // customer details
        binding.tvCustomerDetail.text = activity.getString(
            R.string.dl_customer_detail,
            assigned.customerName,
            assigned.customerContactNo,
            assigned.customerAddress
        ).fromHtml()
    }


    fun show() {
        alertDialog.show()
    }

    interface DetailDialogListener {
        fun clickOnCloseButton()
        fun clickOnCallButton(assigned: Assigned)
    }

}