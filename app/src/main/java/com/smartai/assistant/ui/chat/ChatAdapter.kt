package com.smartai.assistant.ui.chat

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.smartai.assistant.R
import com.smartai.assistant.databinding.ItemMessageAiBinding
import com.smartai.assistant.databinding.ItemMessageUserBinding
import com.smartai.assistant.domain.model.Message
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * RecyclerView Adapter untuk daftar pesan chat.
 *
 * Menggunakan dua ViewType:
 * - [VIEW_TYPE_USER] → [UserViewHolder] (bubble kanan, warna Primary).
 * - [VIEW_TYPE_AI]   → [AiViewHolder]   (bubble kiri, warna SurfaceVariant + avatar).
 *
 * Extends [ListAdapter] dengan [DiffUtil.ItemCallback] sehingga animasi tambah/ubah
 * pesan otomatis dan efisien (tidak perlu `notifyDataSetChanged()`).
 *
 * @param onLongPress Callback yang dipicu saat pengguna long-press pada pesan AI.
 *   [ChatActivity] menggunakannya untuk membuka context menu "Bagikan / Salin".
 */
class ChatAdapter(
    private val onLongPress: (Message) -> Unit
) : ListAdapter<Message, RecyclerView.ViewHolder>(DiffCallback()) {

    companion object {
        private const val VIEW_TYPE_USER = 1
        private const val VIEW_TYPE_AI   = 2
    }

    override fun getItemViewType(position: Int): Int =
        if (getItem(position).isFromUser) VIEW_TYPE_USER else VIEW_TYPE_AI

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return when (viewType) {
            VIEW_TYPE_USER ->
                UserViewHolder(ItemMessageUserBinding.inflate(inflater, parent, false))
            else ->
                AiViewHolder(ItemMessageAiBinding.inflate(inflater, parent, false))
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val message = getItem(position)
        when (holder) {
            is UserViewHolder -> holder.bind(message)
            is AiViewHolder   -> holder.bind(message, onLongPress)
        }
    }

    // ── ViewHolder: Pengguna ─────────────────────────────────────────────────

    /** ViewHolder untuk pesan dari pengguna (bubble kanan). */
    class UserViewHolder(
        private val binding: ItemMessageUserBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(message: Message) {
            binding.tvMessage.text = message.text
            binding.tvTime.text    = message.timestamp.toTimeString()

            // Satu contentDescription gabungan agar TalkBack membaca seluruh bubble sekali jalan
            binding.root.contentDescription = binding.root.context.getString(
                R.string.cd_message_user, message.text, message.timestamp.toTimeString()
            )
        }
    }

    // ── ViewHolder: AI ───────────────────────────────────────────────────────

    /** ViewHolder untuk pesan dari AI (bubble kiri dengan avatar). */
    class AiViewHolder(
        private val binding: ItemMessageAiBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(message: Message, onLongPress: (Message) -> Unit) {
            binding.tvMessage.text = message.text
            binding.tvTime.text    = message.timestamp.toTimeString()

            // Satu contentDescription gabungan agar TalkBack membaca seluruh bubble sekali jalan
            binding.root.contentDescription = binding.root.context.getString(
                R.string.cd_message_ai, message.text, message.timestamp.toTimeString()
            )

            // Long-press hanya aktif pada pesan AI (untuk Bagikan / Salin)
            binding.root.setOnLongClickListener {
                onLongPress(message)
                true
            }
        }
    }

    // ── DiffUtil Callback ────────────────────────────────────────────────────

    /**
     * Menentukan kesamaan item dan konten untuk animasi [ListAdapter].
     *
     * [areItemsTheSame] menggunakan [Message.id] (UUID) — stabil, tidak berubah.
     * [areContentsTheSame] menggunakan structural equality (`==`) dari data class.
     */
    class DiffCallback : DiffUtil.ItemCallback<Message>() {
        override fun areItemsTheSame(oldItem: Message, newItem: Message): Boolean =
            oldItem.id == newItem.id

        override fun areContentsTheSame(oldItem: Message, newItem: Message): Boolean =
            oldItem == newItem
    }
}

// ── Extension function (file-level) ──────────────────────────────────────────

/** Mengonversi Unix epoch milliseconds ke string waktu "HH:mm". */
private fun Long.toTimeString(): String =
    SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(this))
