package com.prangroup.mis.rele_service.common

import android.app.Activity
import android.graphics.drawable.ColorDrawable
import android.view.LayoutInflater
import android.widget.ArrayAdapter
import androidx.appcompat.app.AlertDialog
import com.prangroup.mis.rele_service.R
import com.prangroup.mis.rele_service.databinding.DlPickupEntryBinding
import com.prgmis.libservice.models.DepotName


class PickupEntryDialog(
    private var activity: Activity,
    entryDialogListener: EntryDialogListener,
    private val depots: List<DepotName>,
    private val feedbackId: String = "",
    private val userId: String
) {

    private val binding by lazy { DlPickupEntryBinding.inflate(LayoutInflater.from(activity)) }
    private val builder by lazy { AlertDialog.Builder(activity) }
    private var alertDialog: AlertDialog
    private var selectedIndex = -1

    init {
        builder.setView(binding.root)
        alertDialog = builder.create()
        alertDialog.setCancelable(false)
        if (alertDialog.window != null) {
            alertDialog.window!!.setBackgroundDrawable(ColorDrawable(0))
            // added style with animation
            // alertDialog.window!!.attributes.windowAnimations = R.style.AlertDialogTheme
        }
        // setup depot
        setDepotACT()
        // click event
        binding.ibBack.setOnClickListener {
            alertDialog.dismiss()
        }
        binding.mbSave.setOnClickListener {
            if (selectedIndex > -1) {
                entryDialogListener.clickOnSaveButton(
                    feedbackId,
                    binding.edtNote.text.toString(),
                    depots[selectedIndex].id.toString(),
                    userId
                )
                alertDialog.dismiss()
            } else {
                activity.getString(R.string.select_depot_name).toast(activity)
            }
        }
        // item selection
        binding.actDepot.setOnItemClickListener { _, _, position, _ ->
            selectedIndex = position
        }
    }

    private fun setDepotACT() {
        val depotAdapter = ArrayAdapter(activity, R.layout.item_sp_option, depots.map { it.name })
        binding.actDepot.setAdapter(depotAdapter)
    }

    fun showDialog() {
        alertDialog.show()
    }

}

interface EntryDialogListener {
    fun clickOnSaveButton(feedbackId: String, note: String, depotId: String, userId: String)
}