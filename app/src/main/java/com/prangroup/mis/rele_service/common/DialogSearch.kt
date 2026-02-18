package com.prangroup.mis.rele_service.common

import android.app.Activity
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import androidx.appcompat.app.AlertDialog
import com.prangroup.mis.rele_service.databinding.DlSearchBinding
import com.prangroup.mis.rele_service.task.list.adapter.FgCodeAdapter
import com.prangroup.mis.rele_service.task.list.adapter.FgCodeItemClickListener
import com.prgmis.libservice.models.ModelCode


class SearchDialog(
    private val activity: Activity,
    codes: MutableList<ModelCode>,
    private val fgCodeDialogItemListener: FgCodeDialogItemListener
) : TextWatcher,
    FgCodeItemClickListener {
    private val binding by lazy { DlSearchBinding.inflate(LayoutInflater.from(activity)) }
    private val builder by lazy { AlertDialog.Builder(activity) }
    private var alertDialog: AlertDialog
    private val fgCodeAdapter =
        FgCodeAdapter(activity, codes, this)

    init {
        builder.setView(binding.root)
        alertDialog = builder.create()
        alertDialog.setCancelable(true)
        setupAdapter()
        // text change listener
        binding.edtSearch.addTextChangedListener(this)

    }

    private fun setupAdapter() {
        binding.rvSearch.adapter = fgCodeAdapter
    }

    fun showDialog() {
        alertDialog.show()
    }

    override fun beforeTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {
    }

    override fun onTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {
        fgCodeAdapter.filter.filter(p0.toString())
    }

    override fun afterTextChanged(p0: Editable?) {
    }

    /**
     * FROM FG CODE ADAPTER*/
    override fun itemClick(modelCode: ModelCode?, position: Int) {
        if (modelCode != null) {
            fgCodeDialogItemListener.clickOnItem(modelCode, position)
            alertDialog.dismiss()
        }
        //Log.i("TAG", "itemClick: ${modelCode.name}")
    }

}


interface FgCodeDialogItemListener {
    fun clickOnItem(modelCode: ModelCode?, position: Int)
}