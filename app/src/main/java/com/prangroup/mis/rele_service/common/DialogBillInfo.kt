package com.prangroup.mis.rele_service.common

import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.text.Editable
import android.text.TextUtils
import android.text.TextWatcher
import android.transition.AutoTransition
import android.transition.TransitionManager
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.fragment.app.DialogFragment
import com.prangroup.mis.rele_service.R
import com.prangroup.mis.rele_service.databinding.DlBillInfoBinding
import com.prgmis.libservice.models.BillInfoResponse

class DialogBillInfo(
    val onSearch: (ticketId: String) -> Unit,
    val onSave: (
        ticketId: String,
        amount: String,
        discount: String,
        netAmount: String,
        name: String,
        mobileNo: String,
        note: String,
    ) -> Unit,
) : DialogFragment() {
    private var binding: DlBillInfoBinding? = null

    override fun onStart() {
        super.onStart()
        // Set the dialog to fullscreen
        // Set the dialog to fullscreen
        dialog?.window?.apply {
            setLayout(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT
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
        // reset view
        //setData(isError = true, isEmpty = true)
        binding!!.apply {
            toolbar.tvTitle.text = getString(R.string.bill_info)
            error.tvEmpty.text = getString(R.string.put_ticket_id_into_searchbox)
            // click event
            toolbar.ibBack.setOnClickListener { dismiss() }
            ibSearch.setOnClickListener {
                if (!TextUtils.isEmpty(svAll.text.toString())) {
                    onSearch(svAll.text.toString())
                    svAll.setText("")
                }
            }
            tvProductInfo.setOnClickListener {
                exProductInfo(
                    clProductInfoContainer, clProductInfoContainer, tvProductInfo
                )
            }
            btnSave.setOnClickListener {
                if (!TextUtils.isEmpty(tilBill.editText!!.text.toString())) {
                    tilBill.isErrorEnabled = false
                    // calculate net amount & discount
                    val netAmount = try {
                        btnSave.text.split("৳")[1]
                    } catch (e: Exception) {
                        "0"
                    }
                    val discount = try {
                        if (!TextUtils.isEmpty(tilDiscount.editText!!.text.toString()))
                            tilDiscount.editText!!.text.toString()
                        else "0"
                    } catch (e: Exception) {
                        "0"
                    }
                    onSave(
                        tilTicketId.editText!!.text.toString(),
                        tilBill.editText!!.text.toString(), // amount
                        discount,
                        netAmount, // net amount
                        tilName.editText!!.text.toString(), // customer name
                        tilMobileNo.editText!!.text.toString(), // customer mobile no
                        tilNote.editText!!.text.toString(),
                    )
                } else
                    tilBill.error = getString(R.string.required)
            }
            // text change listener
            tilDiscount.editText!!.addTextChangedListener(object : TextWatcher {
                override fun afterTextChanged(s: Editable?) {
                    if (!TextUtils.isEmpty(tilBill.editText!!.text.toString())) {
                        try {
                            if (tilBill.editText!!.text.toString()
                                    .toInt() >= tilDiscount.editText!!.text.toString().toInt()
                            ) {
                                binding!!.btnSave.visibility = View.VISIBLE
                                val totalAmount = tilBill.editText!!.text.toString()
                                    .toInt() - tilDiscount.editText!!.text.toString().toInt()
                                if (totalAmount >= 0)
                                    btnSave.text =
                                        getString(R.string.add_bill, totalAmount.toString())
                                else
                                    btnSave.text =
                                        getString(
                                            R.string.add_bill,
                                            tilBill.editText!!.text.toString()
                                        )
                            } else {
                                binding!!.btnSave.visibility = View.INVISIBLE
                            }
                        } catch (e: Exception) {
                            btnSave.text =
                                getString(R.string.add_bill, tilBill.editText!!.text.toString())
                        }

                    }
                }

                override fun beforeTextChanged(
                    s: CharSequence?, start: Int, count: Int, after: Int
                ) {
                }

                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                }
            })
            tilBill.editText!!.addTextChangedListener(object : TextWatcher {
                override fun afterTextChanged(s: Editable?) {
                    try {
                        tilDiscount.editText!!.setText("")
                        tilBill.isErrorEnabled = false
                        btnSave.text =
                            getString(R.string.add_bill, tilBill.editText!!.text.toString())
                    } catch (e: Exception) {
                        btnSave.text =
                            getString(R.string.add_bill, tilBill.editText!!.text.toString())
                    }
                }

                override fun beforeTextChanged(
                    s: CharSequence?, start: Int, count: Int, after: Int
                ) {
                }

                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                }
            })
        }
    }

    fun setData(
        isError: Boolean = false,
        isEmpty: Boolean,
        message: String = getString(R.string.put_ticket_id_into_searchbox),
        billInfoResponse: BillInfoResponse? = null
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
                    if (billInfoResponse != null) {
                        if (billInfoResponse.billInfo != null) {
                            tilTicketId.editText!!.setText(billInfoResponse.billInfo!!.ticketId)
                            tilProductName.editText!!.setText(billInfoResponse.billInfo!!.productName)
                            if (billInfoResponse.billInfo!!.problemName != null)
                                tilProblemName.editText!!.setText(billInfoResponse.billInfo!!.problemName!!.trim())
                            tilName.editText!!.setText(billInfoResponse.billInfo!!.customerName)
                            tilMobileNo.editText!!.setText(billInfoResponse.billInfo!!.customerContactNo)

                        }
                    }
                }
            } else {
                tilTicketId.editText!!.setText("")
                tilProductName.editText!!.setText("")
                tilProblemName.editText!!.setText("")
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

    fun close() {
        dismiss()
    }

    fun shPB(isShowed: Boolean) {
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

    fun shPBSave(isShowed: Boolean) {
        binding!!.apply {
            if (isShowed) {
                pbSave.visibility = View.VISIBLE
                btnSave.visibility = View.INVISIBLE
            } else {
                pbSave.visibility = View.INVISIBLE
                btnSave.visibility = View.VISIBLE
            }
        }
    }


    private fun exProductInfo(
        clMain: ConstraintLayout, llSubMain: ConstraintLayout, tvArrow: TextView
    ) {
        // if already expanded
        if (llSubMain.visibility == View.VISIBLE) {
            llSubMain.visibility = View.GONE
            tvArrow.setCompoundDrawablesWithIntrinsicBounds(0, 0, R.drawable.ic_arrow_down_24, 0)
        } else {
            TransitionManager.beginDelayedTransition(clMain, AutoTransition())
            llSubMain.visibility = View.VISIBLE
            tvArrow.setCompoundDrawablesWithIntrinsicBounds(
                0, 0, R.drawable.ic_arrow_up_24, 0
            )
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        binding = null
    }


}