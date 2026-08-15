package com.smartai.assistant.ui.main;

/**
 * Tab "Riwayat" — sebelumnya [com.smartai.assistant.ui.history.HistoryActivity],
 * kini destination Bottom Navigation di [MainActivity].
 *
 * Riwayat dimuat lewat [HistoryViewModel] yang mengubah `Flow` Room menjadi LiveData:
 * daftar ikut ter-update otomatis setiap ada pesan baru, tanpa perlu memuat ulang manual
 * saat tab dibuka.
 */
@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000B\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0006\u0018\u00002\u00020\u0001B\u0005\u00a2\u0006\u0002\u0010\u0002J\b\u0010\u0010\u001a\u00020\u0011H\u0002J$\u0010\u0012\u001a\u00020\u00132\u0006\u0010\u0014\u001a\u00020\u00152\b\u0010\u0016\u001a\u0004\u0018\u00010\u00172\b\u0010\u0018\u001a\u0004\u0018\u00010\u0019H\u0016J\b\u0010\u001a\u001a\u00020\u0011H\u0016J\u001a\u0010\u001b\u001a\u00020\u00112\u0006\u0010\u001c\u001a\u00020\u00132\b\u0010\u0018\u001a\u0004\u0018\u00010\u0019H\u0016J\b\u0010\u001d\u001a\u00020\u0011H\u0002J\b\u0010\u001e\u001a\u00020\u0011H\u0002R\u0010\u0010\u0003\u001a\u0004\u0018\u00010\u0004X\u0082\u000e\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0005\u001a\u00020\u0006X\u0082.\u00a2\u0006\u0002\n\u0000R\u0014\u0010\u0007\u001a\u00020\u00048BX\u0082\u0004\u00a2\u0006\u0006\u001a\u0004\b\b\u0010\tR\u001b\u0010\n\u001a\u00020\u000b8BX\u0082\u0084\u0002\u00a2\u0006\f\n\u0004\b\u000e\u0010\u000f\u001a\u0004\b\f\u0010\r\u00a8\u0006\u001f"}, d2 = {"Lcom/smartai/assistant/ui/main/HistoryFragment;", "Landroidx/fragment/app/Fragment;", "()V", "_binding", "Lcom/smartai/assistant/databinding/FragmentHistoryBinding;", "adapter", "Lcom/smartai/assistant/ui/history/HistoryAdapter;", "binding", "getBinding", "()Lcom/smartai/assistant/databinding/FragmentHistoryBinding;", "viewModel", "Lcom/smartai/assistant/ui/history/HistoryViewModel;", "getViewModel", "()Lcom/smartai/assistant/ui/history/HistoryViewModel;", "viewModel$delegate", "Lkotlin/Lazy;", "observeHistory", "", "onCreateView", "Landroid/view/View;", "inflater", "Landroid/view/LayoutInflater;", "container", "Landroid/view/ViewGroup;", "savedInstanceState", "Landroid/os/Bundle;", "onDestroyView", "onViewCreated", "view", "setupRecyclerView", "showDeleteConfirmation", "app_debug"})
public final class HistoryFragment extends androidx.fragment.app.Fragment {
    @org.jetbrains.annotations.Nullable()
    private com.smartai.assistant.databinding.FragmentHistoryBinding _binding;
    private com.smartai.assistant.ui.history.HistoryAdapter adapter;
    @org.jetbrains.annotations.NotNull()
    private final kotlin.Lazy viewModel$delegate = null;
    
    public HistoryFragment() {
        super();
    }
    
    private final com.smartai.assistant.databinding.FragmentHistoryBinding getBinding() {
        return null;
    }
    
    private final com.smartai.assistant.ui.history.HistoryViewModel getViewModel() {
        return null;
    }
    
    @java.lang.Override()
    @org.jetbrains.annotations.NotNull()
    public android.view.View onCreateView(@org.jetbrains.annotations.NotNull()
    android.view.LayoutInflater inflater, @org.jetbrains.annotations.Nullable()
    android.view.ViewGroup container, @org.jetbrains.annotations.Nullable()
    android.os.Bundle savedInstanceState) {
        return null;
    }
    
    @java.lang.Override()
    public void onViewCreated(@org.jetbrains.annotations.NotNull()
    android.view.View view, @org.jetbrains.annotations.Nullable()
    android.os.Bundle savedInstanceState) {
    }
    
    private final void setupRecyclerView() {
    }
    
    /**
     * Mengamati riwayat dari ViewModel.
     *
     * `viewLifecycleOwner` (bukan `this`) dipakai sebagai LifecycleOwner supaya observer
     * ikut dilepas saat View fragment dihancurkan — kalau memakai `this`, observer lama
     * tetap hidup dan menyentuh binding yang sudah `null` ketika tab dibuka kembali.
     */
    private final void observeHistory() {
    }
    
    private final void showDeleteConfirmation() {
    }
    
    @java.lang.Override()
    public void onDestroyView() {
    }
}