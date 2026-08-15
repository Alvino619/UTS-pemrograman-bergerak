package com.smartai.assistant.ui.demo

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.smartai.assistant.databinding.ItemDemoBinding

/**
 * ListAdapter + DiffUtil: submitList() menghitung perbedaan list lama/baru di
 * background thread dan hanya menganimasikan item yang benar-benar berubah,
 * jadi lebih efisien daripada notifyDataSetChanged() untuk seluruh list.
 */
class DemoItemAdapter(
    private val onItemClick:   (DemoItem) -> Unit,
    private val onEditClick:   (DemoItem) -> Unit,
    private val onDeleteClick: (DemoItem) -> Unit
) : ListAdapter<DemoItem, DemoItemAdapter.ItemViewHolder>(DIFF_CALLBACK) {

    inner class ItemViewHolder(val binding: ItemDemoBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ItemViewHolder {
        val binding = ItemDemoBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ItemViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ItemViewHolder, position: Int) {
        val item = getItem(position)
        holder.binding.tvItemNama.text = item.nama
        holder.binding.tvItemDeskripsi.text = item.deskripsi
        holder.binding.tvItemTanggal.text = item.tanggal
        holder.binding.root.setOnClickListener { onItemClick(item) }
        holder.binding.btnEdit.setOnClickListener { onEditClick(item) }
        holder.binding.btnDelete.setOnClickListener { onDeleteClick(item) }
    }

    companion object {
        private val DIFF_CALLBACK = object : DiffUtil.ItemCallback<DemoItem>() {
            override fun areItemsTheSame(oldItem: DemoItem, newItem: DemoItem) = oldItem.id == newItem.id
            override fun areContentsTheSame(oldItem: DemoItem, newItem: DemoItem) = oldItem == newItem
        }
    }
}
