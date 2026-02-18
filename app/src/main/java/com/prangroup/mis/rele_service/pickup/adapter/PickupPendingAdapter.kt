package com.prangroup.mis.rele_service.pickup

import android.annotation.SuppressLint
import android.app.Activity
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.prangroup.mis.rele_service.R
import com.prangroup.mis.rele_service.databinding.ItemPkuPendingBinding
import com.prgmis.libservice.models.Pickup

class PickupAdapter2(
    private val activity: Activity,
    private var items: MutableList<Pickup>, private val pickupItemClick: PkuItemClick
) : RecyclerView.Adapter<PickupAdapter2.ViewHolder>() {


    inner class ViewHolder(val binding: ItemPkuPendingBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding =
            ItemPkuPendingBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    @SuppressLint("SetTextI18n")
    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        with(holder) {
            val item = items[position]
            binding.tvTicketId.text = item.ticketId
            binding.tvItemName.text = item.productName
            binding.tvCustomerName.text = "${item.customerName} [${item.contactNo.trim()}]"
            try {
                binding.tvMode.text = item.pSMode.split(",")[0]
                // get ps mode
                val mode = item.pSMode.split(",")[1]
                if (mode.lowercase() == "f") // first approve
                    binding.tvMode.background =
                        ContextCompat.getDrawable(activity, R.drawable.bg_rectangle_success_light)
                else if (mode.lowercase() == "p") // first apply
                    binding.tvMode.background =
                        ContextCompat.getDrawable(activity, R.drawable.bg_rectangle_error_light)
                else if (mode.lowercase() == "r") // reject
                    binding.tvMode.background =
                        ContextCompat.getDrawable(activity, R.drawable.bg_rectangle_error_dark)
                else
                    binding.tvMode.background =
                        ContextCompat.getDrawable(activity, R.drawable.bg_rectangle_pending_light)

            } catch (e: Exception) {
                binding.tvMode.text = item.pSMode
            }
            // click event
            holder.itemView.setOnClickListener { pickupItemClick.onView(position, item) }
        }
    }

    override fun getItemCount(): Int {
        return items.size
    }

}

interface PkuItemClick {
    fun onView(position: Int, pickup: Pickup)
}
