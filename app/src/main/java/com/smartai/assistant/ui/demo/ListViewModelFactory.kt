package com.smartai.assistant.ui.demo

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.smartai.assistant.data.repository.ItemRemoteRepository
import com.smartai.assistant.data.repository.ItemRepository

/**
 * Factory manual untuk [ListViewModel].
 *
 * Diperlukan karena [ListViewModel] punya constructor dengan parameter (repository lokal +
 * remote) — [ViewModelProvider] bawaan hanya bisa membangun ViewModel lewat constructor
 * kosong, jadi kita harus menyediakan cara membuatnya sendiri lewat [create].
 */
class ListViewModelFactory(
    private val remoteRepository: ItemRemoteRepository,
    private val localRepository: ItemRepository
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        require(modelClass.isAssignableFrom(ListViewModel::class.java)) {
            "Unknown ViewModel class: ${modelClass.name}"
        }
        return ListViewModel(remoteRepository, localRepository) as T
    }
}
