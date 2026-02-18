package com.prangroup.mis.rele_service.task.assigned

import android.annotation.SuppressLint
import android.graphics.Color
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.prangroup.mis.rele_service.common.Utils.Companion.compareDate
import com.prangroup.mis.rele_service.databinding.ItemTicketBinding
import com.prgmis.libservice.models.Assigned

class AssignedAdapter(
    private var items: MutableList<Assigned>,
    private val assignedItemClick: AssignedItemClick,
    private val orgMenu: Int = OrgMenu.THA.orgCode
) : RecyclerView.Adapter<AssignedAdapter.ViewHolder>() {

    inner class ViewHolder(val binding: ItemTicketBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemTicketBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    @SuppressLint("SetTextI18n")
    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        with(holder) {
            val item = items[position]
            Log.d("DEBUG_PENDING", "=== Adapter bind [$position] === ticketID=${item.ticketID}, statusId=${item.statusId}, sendFeedback=${item.sendFeedback}, orgMenu=$orgMenu")
            binding.tvTicketId.text = item.ticketID
            binding.tvItemName.text = item.productName
            val dayCount = compareDate(date2 = item.entryDate)
            if (orgMenu == OrgMenu.THA.orgCode || orgMenu == OrgMenu.RAC.orgCode) {
                // due day
                //if (dayCount > 0 && item.statusId == 2) {
                if (dayCount > 0 && item.statusId == OrgMenu.THA.unSolveCode) {
                    binding.tvDueDays.visibility = View.VISIBLE
                    binding.tvDueDays.text = "$dayCount days"
                } else {
                    binding.tvDueDays.visibility = View.GONE
                    binding.tvDueDays.text = ""
                }
                // complain date
                try {
                    binding.tvComplainDate.text = "Complain Date# ${item.entryDate.split("T")[0]}"
                } catch (e: Exception) {
                    binding.tvComplainDate.text = "Complain Date# ${item.entryDate}"
                }
                binding.tvCustomerName.text = "${item.customerName} [${item.customerContactNo}]"
                // check for status
                //if (item.sendFeedback && item.statusId == 2) { // submitted
                if (item.sendFeedback && item.statusId == OrgMenu.THA.unSolveCode) { // submitted
                    binding.divider.setBackgroundColor(Color.parseColor("#F1C40F"))
                    //binding.clMain.setBackgroundColor(Color.parseColor("#FEF9E7"))
                    binding.ibFeedback.visibility = View.VISIBLE
                    //} else if (!item.sendFeedback && item.statusId == 2) { // new
                } else if (!item.sendFeedback && item.statusId == OrgMenu.THA.unSolveCode) { // new
                    binding.divider.setBackgroundColor(Color.parseColor("#E74C3C"))
                    //binding.clMain.setBackgroundColor(Color.parseColor("#FDEDEC"))
                    binding.ibFeedback.visibility = View.VISIBLE
                } else { // solved
                    binding.divider.setBackgroundColor(Color.parseColor("#2ECC71"))
                    //binding.clMain.setBackgroundColor(Color.parseColor("#EAFAF1"))
                    binding.ibFeedback.visibility = View.GONE
                    binding.ibBillInfo.visibility = View.GONE
                }
                // pickup button
                binding.ibPickUp.visibility = View.GONE
            } else {
                // due day
                //if (dayCount > 0 && item.statusId == 2) {
                if (dayCount > 0 && item.statusId == OrgMenu.RMIL.unSolveCode) {
                    binding.tvDueDays.visibility = View.VISIBLE
                    binding.tvDueDays.text = "$dayCount days"
                } else {
                    binding.tvDueDays.visibility = View.GONE
                    binding.tvDueDays.text = ""
                }
                // complain date
                try {
                    binding.tvComplainDate.text = "Complain Date# ${item.entryDate.split("T")[0]}"
                } catch (e: Exception) {
                    binding.tvComplainDate.text = "Complain Date# ${item.entryDate}"
                }
                binding.tvCustomerName.text = "${item.customerName} [${item.customerContactNo}]"
                // check for status
                //if (item.sendFeedback && item.statusId == 2) { // submitted
                if (item.sendFeedback && item.statusId == OrgMenu.RMIL.unSolveCode) { // submitted
                    binding.divider.setBackgroundColor(Color.parseColor("#F1C40F"))
                    //binding.clMain.setBackgroundColor(Color.parseColor("#FEF9E7"))
                    binding.ibFeedback.visibility = View.VISIBLE
                    // pickup button
                    binding.ibPickUp.visibility = View.VISIBLE
                    //} else if (!item.sendFeedback && item.statusId == 2) { // new
                } else if (!item.sendFeedback && item.statusId == OrgMenu.RMIL.unSolveCode) { // new
                    binding.divider.setBackgroundColor(Color.parseColor("#E74C3C"))
                    //binding.clMain.setBackgroundColor(Color.parseColor("#FDEDEC"))
                    binding.ibFeedback.visibility = View.VISIBLE
                    // pickup button
                    binding.ibPickUp.visibility = View.VISIBLE
                } else { // solved
                    binding.divider.setBackgroundColor(Color.parseColor("#2ECC71"))
                    //binding.clMain.setBackgroundColor(Color.parseColor("#EAFAF1"))
                    binding.ibFeedback.visibility = View.GONE
                    binding.ibBillInfo.visibility = View.GONE
                    binding.ibPickUp.visibility = View.GONE
                }
            }
            // click event
            binding.tvTicketId.setOnClickListener { assignedItemClick.onTicketId(item.ticketID) }
            binding.ibView.setOnClickListener { assignedItemClick.onView(position, item) }
            binding.ibFeedback.setOnClickListener { assignedItemClick.onFeedback(position, item) }
            binding.ibCall.setOnClickListener { assignedItemClick.onCall(position, item) }
            binding.ibBillInfo.setOnClickListener { assignedItemClick.onBill(position, item) }
            binding.ibPickUp.setOnClickListener { assignedItemClick.onPickUp(position, item) }
        }
    }

    override fun getItemCount(): Int {
        return items.size
    }

    @SuppressLint("NotifyDataSetChanged")
    fun filterList(filterList: MutableList<Assigned>) {
        items = filterList
        notifyDataSetChanged()
    }

}

interface AssignedItemClick {
    fun onTicketId(ticketId: String)
    fun onView(position: Int, assigned: Assigned)
    fun onFeedback(position: Int, assigned: Assigned)
    fun onCall(position: Int, assigned: Assigned)
    fun onBill(position: Int, assigned: Assigned)
    fun onPickUp(position: Int, assigned: Assigned)
}

