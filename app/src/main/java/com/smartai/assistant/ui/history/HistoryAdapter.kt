package com.smartai.assistant.ui.history

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.smartai.assistant.R
import com.smartai.assistant.data.local.entity.ChatEntity
import com.smartai.assistant.databinding.ItemHistoryBinding
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * RecyclerView Adapter untuk daftar riwayat chat di [HistoryActivity].
 *
 * Menampilkan langsung [ChatEntity] (baris tabel `chats`) karena data yang dimuat
 * [com.smartai.assistant.task.LoadHistoryAsyncTask] dan
 * [com.smartai.assistant.task.HistoryAsyncTaskLoader] memang berupa entity Room.
 *
 * Menggunakan [ListAdapter] + [DiffUtil] agar pembaruan list efisien dan beranimasi
 * tanpa `notifyDataSetChanged()`.
 */
class HistoryAdapter : ListAdapter<ChatEntity, HistoryAdapter.HistoryViewHolder>(DiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HistoryViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return HistoryViewHolder(ItemHistoryBinding.inflate(inflater, parent, false))
    }

    override fun onBindViewHolder(holder: HistoryViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    /** ViewHolder satu baris riwayat: pengirim, isi pesan, dan waktu. */
    class HistoryViewHolder(
        private val binding: ItemHistoryBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(chat: ChatEntity) {
            val context = binding.root.context
            binding.tvHistoryRole.text = context.getString(
                if (chat.isUser) R.string.history_role_user else R.string.history_role_ai
            )
            binding.tvHistoryMessage.text = chat.message
            binding.tvHistoryTime.text    = chat.timestamp.toDateTimeString()
        }
    }

    /**
     * [ChatEntity.id] adalah primary key auto-increment → stabil untuk [areItemsTheSame].
     * [areContentsTheSame] cukup pakai structural equality dari data class.
     */
    class DiffCallback : DiffUtil.ItemCallback<ChatEntity>() {
        override fun areItemsTheSame(oldItem: ChatEntity, newItem: ChatEntity): Boolean =
            oldItem.id == newItem.id

        override fun areContentsTheSame(oldItem: ChatEntity, newItem: ChatEntity): Boolean =
            oldItem == newItem
    }
}

/** Mengonversi Unix epoch milliseconds ke string "dd MMM yyyy • HH:mm". */
private fun Long.toDateTimeString(): String =
    SimpleDateFormat("dd MMM yyyy • HH:mm", Locale.getDefault()).format(Date(this))
