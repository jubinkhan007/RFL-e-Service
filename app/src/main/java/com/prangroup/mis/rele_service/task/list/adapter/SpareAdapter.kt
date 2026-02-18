package com.prangroup.mis.rele_service.task.list.adapter

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.prangroup.mis.rele_service.common.Utils.Companion.getDecimalFormattedValueTwoDigit
import com.prangroup.mis.rele_service.databinding.ItemSpareOtherBinding
import com.prgmis.libservice.models.SparePart
import java.util.*

class SpareAdapter(
    private var originalList: MutableList<SparePart>,
    private val spareOtherItemClick: SpareOtherItemClick
) :
    RecyclerView.Adapter<SpareAdapter.ViewHolder>() {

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
                    spareOtherItemClick.onAddition(
                        position
                    )
                }
                ibSubtract.setOnClickListener {
                    spareOtherItemClick.onSubtraction(
                        position
                    )
                }
                ibDelete.setOnClickListener {
                    spareOtherItemClick.onDelete(
                        position
                    )
                }
                edtQty.setOnClickListener {
                    spareOtherItemClick.onEditable(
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
        if (totalAmount == 0.0)
            return null
        return "${originalList.size}/${getDecimalFormattedValueTwoDigit(totalAmount)}৳"
    }

}

interface SpareOtherItemClick {
    fun onAddition(position: Int)
    fun onSubtraction(position: Int)
    fun onDelete(position: Int)
    fun onEditable(position: Int)
}







