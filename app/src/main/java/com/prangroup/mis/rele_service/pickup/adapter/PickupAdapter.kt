package com.prangroup.mis.rele_service.pickup

import android.annotation.SuppressLint
import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.prangroup.mis.rele_service.databinding.ItemTicketBinding
import com.prgmis.libservice.models.Pickup2

class PickupAdapter(
    private var items: MutableList<Pickup2>, private val pickupItemClick: PickupItemClick
) : RecyclerView.Adapter<PickupAdapter.ViewHolder>() {


    inner class ViewHolder(val binding: ItemTicketBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemTicketBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    @SuppressLint("SetTextI18n")
    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        with(holder) {
            val item = items[position]
            binding.divider.setBackgroundColor(Color.parseColor("#F1C40F"))
            binding.tvTicketId.text = item.ticketId
            binding.tvItemName.text = item.productName
            binding.tvCustomerName.text = "${item.customerName} [${item.contactNo}]"
            binding.tvComplainDate.visibility = View.GONE
            binding.tvDueDays.visibility = View.GONE
            binding.ibCall.visibility = View.GONE
            // click event
            binding.ibView.setOnClickListener { pickupItemClick.onView(position, item) }
            binding.ibFeedback.setOnClickListener { pickupItemClick.onPickup(position, item) }
        }
    }

    override fun getItemCount(): Int {
        return items.size
    }

}

interface PickupItemClick {
    fun onView(position: Int, pickup: Pickup2)
    fun onPickup(position: Int, pickup: Pickup2)
}
