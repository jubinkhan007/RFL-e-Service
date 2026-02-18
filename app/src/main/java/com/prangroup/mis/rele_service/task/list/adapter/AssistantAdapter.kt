package com.prangroup.mis.rele_service.task.list.adapter

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.prangroup.mis.rele_service.databinding.ItemCommonBinding
import com.prgmis.libservice.models.Assistant

class AssistantAdapter(
    private var items: MutableList<Assistant>,
    private val techItemClick: TechItemClick
) :
    RecyclerView.Adapter<AssistantAdapter.ViewHolder>() {

    inner class ViewHolder(val binding: ItemCommonBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding =
            ItemCommonBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    @SuppressLint("SetTextI18n")
    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        with(holder) {
            val item = items[position]
            binding.tvTitle.text = "(${position + 1}) ${item.name}"
            binding.ivDelete.setOnClickListener { techItemClick.onTechDeleteButtonClick(position) }
        }
    }

    override fun getItemCount(): Int {
        return items.size
    }

    interface TechItemClick {
        fun onTechDeleteButtonClick(position: Int)
    }

}

