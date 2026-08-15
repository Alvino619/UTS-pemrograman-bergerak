package com.smartai.assistant.ui.demo

import android.graphics.Rect
import android.view.View
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView

/**
 * Memberi jarak seragam antar item, untuk LinearLayoutManager (spanCount = 1)
 * maupun GridLayoutManager — tidak perlu margin di layout item itu sendiri.
 */
class SpacingItemDecoration(private val spacingPx: Int) : RecyclerView.ItemDecoration() {

    override fun getItemOffsets(
        outRect: Rect,
        view: View,
        parent: RecyclerView,
        state: RecyclerView.State
    ) {
        val position = parent.getChildAdapterPosition(view)
        if (position == RecyclerView.NO_POSITION) return

        val spanCount = (parent.layoutManager as? GridLayoutManager)?.spanCount ?: 1
        val column = position % spanCount

        outRect.left   = spacingPx - column * spacingPx / spanCount
        outRect.right  = (column + 1) * spacingPx / spanCount
        outRect.top    = if (position < spanCount) spacingPx else 0
        outRect.bottom = spacingPx
    }
}
