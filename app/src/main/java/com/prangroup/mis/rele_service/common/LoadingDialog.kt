package com.prangroup.mis.rele_service.common

import android.app.Activity
import android.app.Dialog
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.view.LayoutInflater
import com.prangroup.mis.rele_service.databinding.DlLoadingBinding

class LoadingDialog(activity: Activity) {
    private var binding: DlLoadingBinding = DlLoadingBinding.inflate(LayoutInflater.from(activity))
    private var dialog: Dialog = Dialog(activity)

    fun show() {
        dialog.setContentView(binding.root)
        dialog.window!!.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        dialog.setCancelable(false)
        //dialog.create()
        dialog.show()
    }

    fun dismiss() {
        dialog.dismiss()
    }

}