package com.prangroup.mis.rele_service.common

import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.text.TextUtils
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.DialogFragment
import com.prangroup.mis.rele_service.R
import com.prangroup.mis.rele_service.databinding.DlBillInfoBinding
import com.prgmis.libservice.models.ItemInfo

class DialogBillInfo : DialogFragment() {
    private var binding: DlBillInfoBinding? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        //setStyle(STYLE_NO_FRAME, R.style.FullScreenDialog)
    }

    override fun onStart() {
        super.onStart()
        // Set the dialog to fullscreen
        // Set the dialog to fullscreen
        dialog?.window?.apply {
            setLayout(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
            setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View? {
        binding = DlBillInfoBinding.inflate(inflater, container, false)
        return binding?.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        init()
    }

    private fun init() {
        binding!!.apply {
            toolbar.tvTitle.text = getString(R.string.bill_info)
            error.tvEmpty.text = getString(R.string.put_ticket_id_into_searchbox)
            // click event
            toolbar.ibBack.setOnClickListener { dismiss() }
            ibSearch.setOnClickListener {
                if (!TextUtils.isEmpty(svAll.text.toString())) {
                    setData(isEmpty = false)
                }
            }
        }
    }

    private fun setData(
        isError: Boolean = false,
        isEmpty: Boolean,
        message: String = getString(R.string.put_ticket_id_into_searchbox),
        itemInfo: ItemInfo? = null
    ) {
        binding!!.apply {
            if (!isError) {
                clDataContainer.visibility = View.VISIBLE
                error.clEmptyView.visibility = View.INVISIBLE

                if (isEmpty) {
                    clDataContainer.visibility = View.INVISIBLE
                    error.clEmptyView.visibility = View.VISIBLE
                    error.tvEmpty.text = getString(R.string.no_data_available)
                } else {
                    //if (itemInfo != null) {
                    tilBarcode.editText!!.setText("123456789")
                    tilBrandName.editText!!.setText("Vision")
                    tilModelName.editText!!.setText("Fan 123456")
                    tilName.editText!!.setText("Md. Akash Ahmed")
                    tilMobileNo.editText!!.setText("01674123654")
                    //}
                }
            } else {
                tilBarcode.editText!!.setText("")
                tilBrandName.editText!!.setText("")
                tilModelName.editText!!.setText("")
                tilName.editText!!.setText("")
                tilMobileNo.editText!!.setText("")
                tilBill.editText!!.setText("")
                tilNote.editText!!.setText("")

                clDataContainer.visibility = View.INVISIBLE
                error.clEmptyView.visibility = View.VISIBLE
                error.tvEmpty.text = message
            }
        }
    }

    private fun shPB(isShowed: Boolean) {
        binding!!.apply {
            clDataContainer.visibility = View.GONE
            error.clEmptyView.visibility = View.VISIBLE
            if (isShowed) {
                pb.visibility = View.VISIBLE
                ibSearch.visibility = View.INVISIBLE
                error.tvEmpty.text = getString(R.string.loading)
            } else {
                pb.visibility = View.INVISIBLE
                ibSearch.visibility = View.VISIBLE
                error.tvEmpty.text = getString(R.string.put_ticket_id_into_searchbox)
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        binding = null
    }
}