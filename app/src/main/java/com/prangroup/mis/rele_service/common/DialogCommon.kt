package com.prangroup.mis.rele_service.common

import android.app.Activity
import android.content.DialogInterface
import android.widget.Toast
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class DialogCommon(
    val activity: Activity,
    title: String,
    message: String,
    positiveBtnTitle: String = "YES",
    negativeBtnTitle: String = "NO",
    setCancelable: Boolean = false,
    private val dialogCommonListener: DialogCommonListener
) {
    init {
        try {
            MaterialAlertDialogBuilder(activity)
                .setTitle(title)
                .setMessage(message)
                .setCancelable(setCancelable)
                .setPositiveButton(
                    positiveBtnTitle
                ) { dialogInterface, _ ->
                    dialogCommonListener.onPositiveButton(dialogInterface)
                }
                .setNegativeButton(
                    negativeBtnTitle
                ) { dialogInterface, _ ->
                    dialogCommonListener.onNegativeButton(dialogInterface)
                }.show()
        } catch (ex: Exception) {
            Toast.makeText(
                activity,
                message,
                Toast.LENGTH_LONG
            ).show()
        }
    }
}

class DialogCommon2(
    val activity: Activity,
    title: String,
    message: String,
    positiveBtnTitle: String = "YES",
    negativeBtnTitle: String = "NO",
    setCancelable: Boolean = false,
) {
    init {
        try {
            MaterialAlertDialogBuilder(activity)
                .setTitle(title)
                .setMessage(message)
                .setCancelable(setCancelable)
                .setPositiveButton(
                    positiveBtnTitle
                ) { _, _ ->

                }
                .setNegativeButton(
                    negativeBtnTitle
                ) { _, _ ->
                }.show()
        } catch (ex: Exception) {
            Toast.makeText(
                activity,
                message,
                Toast.LENGTH_LONG
            ).show()
        }
    }
}

interface DialogCommonListener {
    fun onPositiveButton(dialogInterface: DialogInterface)
    fun onNegativeButton(dialogInterface: DialogInterface)
}