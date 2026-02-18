package com.prangroup.mis.rele_service.common

import android.app.Activity
import android.graphics.drawable.ColorDrawable
import android.view.LayoutInflater
import androidx.appcompat.app.AlertDialog
import androidx.core.content.ContextCompat
import com.prangroup.mis.rele_service.R
import com.prangroup.mis.rele_service.databinding.DlPickupPendingBinding
import com.prgmis.libservice.models.Pickup

class DialogPickupPendingDetail(
    val pickup: Pickup,
    val activity: Activity,
) {
    private var binding: DlPickupPendingBinding =
        DlPickupPendingBinding.inflate(LayoutInflater.from(activity))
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
        // on click
        binding.ibBack.setOnClickListener { alertDialog.dismiss() }
    }

    fun setupColor(mode: String) {
        val code = if (mode.lowercase() == "f") // first approve
            1
        else if (mode.lowercase() == "n" || mode.lowercase() == "r") // first apply
            0
        else
            2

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
        val purchaseDate = if (pickup.purchaseDate == null)
            "T"
        else
            pickup.purchaseDate
        // complain
        binding.tvComplain.text = activity.getString(R.string.complain)
        try {
            binding.tvComplainDetails.text = activity.getString(
                R.string.pku_pending_complain_detail,
                pickup.serialNo,
                pickup.ticketId,
                pickup.productName,
                pickup.prModelName,
                pickup.problemName,
                pickup.entryDate.split("T")[0],
                purchaseDate.split("T")[0],
            ).fromHtml()
        } catch (e: Exception) {
            binding.tvComplainDetails.text = activity.getString(
                R.string.pku_pending_complain_detail,
                pickup.serialNo,
                pickup.ticketId,
                pickup.productName,
                pickup.prModelName,
                pickup.problemName,
                pickup.entryDate,
                pickup.purchaseDate
            ).fromHtml()
        }
        // depot info
        try {
            binding.tvDepotDetail.text = activity.getString(
                R.string.pku_pending_depot_detail,
                pickup.depotName,
                pickup.psApplyDate.split("T")[0],
                pickup.pSNote
            ).fromHtml()
        } catch (e: Exception) {
            binding.tvDepotDetail.text = activity.getString(
                R.string.pku_pending_depot_detail,
                pickup.depotName,
                pickup.psApplyDate,
                pickup.pSNote
            ).fromHtml()
        }
        // customer info
        binding.tvCustomerDetail.text = activity.getString(
            R.string.dl_customer_detail,
            pickup.customerName,
            pickup.contactNo,
            pickup.location
        ).fromHtml()

    }

    fun show() {
        alertDialog.show()
    }

}