package com.smartai.assistant.ui.demo;

/**
 * Menampilkan field id/nama/deskripsi/tanggal sebuah [DemoItem].
 *
 * Data diterima lewat [arguments] Bundle — bukan constructor — supaya Fragment
 * tetap punya constructor kosong (dibutuhkan saat Android merekonstruksi
 * Fragment secara otomatis, mis. setelah rotasi layar).
 */
@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u00004\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0004\u0018\u0000 \u00142\u00020\u0001:\u0001\u0014B\u0005\u00a2\u0006\u0002\u0010\u0002J$\u0010\b\u001a\u00020\t2\u0006\u0010\n\u001a\u00020\u000b2\b\u0010\f\u001a\u0004\u0018\u00010\r2\b\u0010\u000e\u001a\u0004\u0018\u00010\u000fH\u0016J\b\u0010\u0010\u001a\u00020\u0011H\u0016J\u001a\u0010\u0012\u001a\u00020\u00112\u0006\u0010\u0013\u001a\u00020\t2\b\u0010\u000e\u001a\u0004\u0018\u00010\u000fH\u0016R\u0010\u0010\u0003\u001a\u0004\u0018\u00010\u0004X\u0082\u000e\u00a2\u0006\u0002\n\u0000R\u0014\u0010\u0005\u001a\u00020\u00048BX\u0082\u0004\u00a2\u0006\u0006\u001a\u0004\b\u0006\u0010\u0007\u00a8\u0006\u0015"}, d2 = {"Lcom/smartai/assistant/ui/demo/DetailFragment;", "Landroidx/fragment/app/Fragment;", "()V", "_binding", "Lcom/smartai/assistant/databinding/FragmentDetailBinding;", "binding", "getBinding", "()Lcom/smartai/assistant/databinding/FragmentDetailBinding;", "onCreateView", "Landroid/view/View;", "inflater", "Landroid/view/LayoutInflater;", "container", "Landroid/view/ViewGroup;", "savedInstanceState", "Landroid/os/Bundle;", "onDestroyView", "", "onViewCreated", "view", "Companion", "app_debug"})
public final class DetailFragment extends androidx.fragment.app.Fragment {
    @org.jetbrains.annotations.NotNull()
    private static final java.lang.String ARG_ID = "ARG_ID";
    @org.jetbrains.annotations.NotNull()
    private static final java.lang.String ARG_NAMA = "ARG_NAMA";
    @org.jetbrains.annotations.NotNull()
    private static final java.lang.String ARG_DESKRIPSI = "ARG_DESKRIPSI";
    @org.jetbrains.annotations.NotNull()
    private static final java.lang.String ARG_TANGGAL = "ARG_TANGGAL";
    @org.jetbrains.annotations.Nullable()
    private com.smartai.assistant.databinding.FragmentDetailBinding _binding;
    @org.jetbrains.annotations.NotNull()
    public static final com.smartai.assistant.ui.demo.DetailFragment.Companion Companion = null;
    
    public DetailFragment() {
        super();
    }
    
    private final com.smartai.assistant.databinding.FragmentDetailBinding getBinding() {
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
    
    @java.lang.Override()
    public void onDestroyView() {
    }
    
    @kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000 \n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002\u00a2\u0006\u0002\u0010\u0002J\u000e\u0010\b\u001a\u00020\t2\u0006\u0010\n\u001a\u00020\u000bR\u000e\u0010\u0003\u001a\u00020\u0004X\u0082T\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0005\u001a\u00020\u0004X\u0082T\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0006\u001a\u00020\u0004X\u0082T\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0007\u001a\u00020\u0004X\u0082T\u00a2\u0006\u0002\n\u0000\u00a8\u0006\f"}, d2 = {"Lcom/smartai/assistant/ui/demo/DetailFragment$Companion;", "", "()V", "ARG_DESKRIPSI", "", "ARG_ID", "ARG_NAMA", "ARG_TANGGAL", "newInstance", "Lcom/smartai/assistant/ui/demo/DetailFragment;", "item", "Lcom/smartai/assistant/ui/demo/DemoItem;", "app_debug"})
    public static final class Companion {
        
        private Companion() {
            super();
        }
        
        /**
         * Factory pattern: bungkus data ke [arguments] sebelum Fragment dipasang.
         */
        @org.jetbrains.annotations.NotNull()
        public final com.smartai.assistant.ui.demo.DetailFragment newInstance(@org.jetbrains.annotations.NotNull()
        com.smartai.assistant.ui.demo.DemoItem item) {
            return null;
        }
    }
}