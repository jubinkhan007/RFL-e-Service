package com.prangroup.mis.rele_service.common

import android.app.Activity
import android.graphics.drawable.ColorDrawable
import android.text.TextUtils
import android.view.LayoutInflater
import androidx.appcompat.app.AlertDialog
import com.prangroup.mis.rele_service.R
import com.prangroup.mis.rele_service.databinding.DlImageToTextDetectionBinding

class DialogImageToTextDetection(
    val activity: Activity,
    ittDL: ImageToTextDialogListener
) {
    private var binding: DlImageToTextDetectionBinding =
        DlImageToTextDetectionBinding.inflate(LayoutInflater.from(activity))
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
        binding.tilBarCode.setEndIconOnClickListener {
            ittDL.clickOnScanButton()
        }
        binding.mbOk.setOnClickListener {
            if (!TextUtils.isEmpty(binding.tilBarCode.editText!!.text.toString())) {
                binding.tilBarCode.isErrorEnabled = false
                ittDL.clickOnOkButton(binding.tilBarCode.editText!!.text.toString())
                alertDialog.dismiss()
            } else
                binding.tilBarCode.error = activity.getString(R.string.required)
        }
    }


    fun setupTilField(text: String) {
        binding.tilBarCode.editText!!.setText(text)
    }


    fun show() {
        alertDialog.show()
    }

    /*fun dismiss() {
        dialog.dismiss()
    }*/

    interface ImageToTextDialogListener {
        fun clickOnScanButton()
        fun clickOnOkButton(text: String)
    }


}