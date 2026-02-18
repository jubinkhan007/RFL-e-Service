package com.prangroup.mis.rele_service.common

import android.app.Activity
import android.app.AlertDialog
import android.content.DialogInterface
import com.prangroup.mis.rele_service.R

class DialogMultipleSelection(
    activity: Activity,
    title: String,
    positiveBtnTitle: String = activity.getString(R.string.ok),
    negativeBtnTitle: String = activity.getString(R.string.cancel),
    items: List<String>,
    checked: List<Boolean>,
    listener: DialogMultipleSelectionListener
) {
    init {
        val builder = AlertDialog.Builder(activity)
        builder.setTitle(title)
        builder.setMultiChoiceItems(
            items.toTypedArray(),
            checked.toBooleanArray()
        ) { dialog, which, isChecked ->
            listener.onCheckedListener(dialog, which, isChecked)
        }

        builder.setPositiveButton(positiveBtnTitle) { dialog, which ->
            listener.onPositiveButton(dialog, which)
        }
        builder.setNegativeButton(negativeBtnTitle) { dialog, which ->
            listener.onNegativeButton(dialog, which)
        }

        val dialog = builder.create()
        dialog.show()
    }

}

interface DialogMultipleSelectionListener {
    fun onPositiveButton(dialogInterface: DialogInterface, position: Int)
    fun onNegativeButton(dialogInterface: DialogInterface, position: Int)
    fun onCheckedListener(dialogInterface: DialogInterface, position: Int, isChecked: Boolean)
}


