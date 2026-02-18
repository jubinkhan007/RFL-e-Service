package com.prangroup.mis.rele_service.task.list.adapter

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.prangroup.mis.rele_service.common.Utils.Companion.getDecimalFormattedValueTwoDigit
import com.prangroup.mis.rele_service.databinding.ItemSpareOtherBinding
import com.prgmis.libservice.models.OtherPart
import java.util.*

class OtherAdapter(
    private var originalList: MutableList<OtherPart>,
    private val otherItemClick: OtherItemClick
) :
    RecyclerView.Adapter<OtherAdapter.ViewHolder>() {

    inner class ViewHolder(val binding: ItemSpareOtherBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding =
            ItemSpareOtherBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    @SuppressLint("SetTextI18n")
    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        with(holder) {
            val item = originalList[position]

            binding.apply {
                tvName.text = item.name
                tvCode.text = item.id
                tvPrice.text = "৳${item.rate}"
                edtQty.setText("${item.qty}")

                // click listener
                ibAdd.setOnClickListener {
                    otherItemClick.onOtherAddition(
                        position
                    )
                }
                ibSubtract.setOnClickListener {
                    otherItemClick.onOtherSubtraction(
                        position
                    )
                }
                ibDelete.setOnClickListener {
                    otherItemClick.onOtherDelete(
                        position
                    )
                }
                edtQty.setOnClickListener {
                    otherItemClick.onOtherEditable(
                        position
                    )
                }

            }
        }
    }

    override fun getItemCount(): Int {
        return originalList.size
    }

    fun getTotalAmount(): String? {
        var totalAmount = 0.0
        for (i in originalList) {
            totalAmount += (i.rate * i.qty)
        }
        if (originalList.size == 0)
            return null
        return "${originalList.size}/${getDecimalFormattedValueTwoDigit(totalAmount)}৳"
    }

}

interface OtherItemClick {
    fun onOtherAddition(position: Int)
    fun onOtherSubtraction(position: Int)
    fun onOtherDelete(position: Int)
    fun onOtherEditable(position: Int)
}







