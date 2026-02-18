package com.prangroup.mis.rele_service.common

import android.app.Activity
import android.graphics.drawable.ColorDrawable
import android.view.LayoutInflater
import android.view.View
import androidx.appcompat.app.AlertDialog
import androidx.core.content.ContextCompat
import com.prangroup.mis.rele_service.R
import com.prangroup.mis.rele_service.databinding.DlTaskDetail2Binding
import com.prgmis.libservice.models.Pickup2

class DialogPickupDetail(
    private val pickup: Pickup2,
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
        // hide view
        binding.tvAssign.visibility = View.GONE
        binding.tvAssignDetail.visibility = View.GONE
        // on click
        binding.ibBack.setOnClickListener { alertDialog.dismiss() }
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

    fun setupBody() {
        // sales info
        binding.tvComplain.text = activity.getString(R.string.sales_info)
        try {
            binding.tvComplainDetails.text = activity.getString(
                R.string.dl_pending_detail,
                pickup.ticketId,
                pickup.productName,
                pickup.problemName,
                pickup.purchaseDate.split(" ")[0],
                ""
            ).fromHtml()
        } catch (e: Exception) {
            binding.tvComplainDetails.text = activity.getString(
                R.string.dl_pending_detail,
                pickup.ticketId,
                pickup.productName,
                pickup.problemName,
                pickup.purchaseDate,
                ""
            ).fromHtml()
        }
        // customer info
        binding.tvCustomerDetail.text = activity.getString(
            R.string.dl_customer_detail,
            pickup.customerName,
            pickup.contactNo,
            pickup.address
        ).fromHtml()

    }

    fun show() {
        alertDialog.show()
    }

    /*fun dismiss() {
        dialog.dismiss()
    }*/

    interface DetailDialogListener {
        fun clickOnCloseButton()
    }


}