package com.yhxjlb.apkdownloader.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.yhxjlb.apkdownloader.databinding.ItemCdnNodeBinding
import com.yhxjlb.apkdownloader.model.CdnNode

class CdnAdapter(
    private val onItemSelected: (CdnNode, Int) -> Unit
) : RecyclerView.Adapter<CdnAdapter.CdnViewHolder>() {

    private var items: List<CdnNode> = emptyList()
    private var selectedPosition: Int = -1

    fun setItems(newItems: List<CdnNode>) {
        items = newItems
        selectedPosition = -1
        notifyDataSetChanged()
    }

    fun getSelectedItem(): CdnNode? = items.getOrNull(selectedPosition)

    inner class CdnViewHolder(private val binding: ItemCdnNodeBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(node: CdnNode, isSelected: Boolean) {
            binding.tvNodeName.text = node.name
            binding.root.isSelected = isSelected
            binding.radioBtn.isChecked = isSelected
            binding.root.setOnClickListener {
                val old = selectedPosition
                selectedPosition = adapterPosition
                notifyItemChanged(old)
                notifyItemChanged(selectedPosition)
                onItemSelected(node, selectedPosition)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CdnViewHolder {
        val binding = ItemCdnNodeBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return CdnViewHolder(binding)
    }

    override fun onBindViewHolder(holder: CdnViewHolder, position: Int) {
        holder.bind(items[position], position == selectedPosition)
    }

    override fun getItemCount(): Int = items.size
}
