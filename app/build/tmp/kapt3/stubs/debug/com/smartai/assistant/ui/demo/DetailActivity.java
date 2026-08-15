package com.smartai.assistant.ui.demo;

/**
 * Menampilkan detail satu [DemoItem] lewat [DetailFragment].
 *
 * Bisa dibuka lewat dua jalur:
 * 1. EXPLICIT INTENT dari [ListActivity] — via [newIntent], membawa data
 *   lengkap (id, nama, deskripsi, tanggal) lewat Bundle. Bisa dibaca langsung
 *   (synchronous), tidak perlu query database.
 * 2. IMPLICIT INTENT (deep link) — ACTION_VIEW dengan URI
 *   `smartai://detail/{id}` (lihat AndroidManifest.xml). URI hanya membawa
 *   id; field lain di-query dari SQLite lewat [ItemRepository.getById]
 *   (operasi database -> harus lewat coroutine, lihat [resolveViaDeepLinkOrFallback]).
 */
@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u00004\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0002\b\b\u0018\u0000 \u00162\u00020\u0001:\u0001\u0016B\u0005\u00a2\u0006\u0002\u0010\u0002J\b\u0010\t\u001a\u00020\nH\u0016J\u0012\u0010\u000b\u001a\u00020\n2\b\u0010\f\u001a\u0004\u0018\u00010\rH\u0014J\b\u0010\u000e\u001a\u00020\u000fH\u0016J\n\u0010\u0010\u001a\u0004\u0018\u00010\u0006H\u0002J\u000e\u0010\u0011\u001a\u00020\u0006H\u0082@\u00a2\u0006\u0002\u0010\u0012J\u0010\u0010\u0013\u001a\u00020\n2\u0006\u0010\u0014\u001a\u00020\u0006H\u0002J\u001a\u0010\u0015\u001a\u00020\n2\u0006\u0010\u0014\u001a\u00020\u00062\b\u0010\f\u001a\u0004\u0018\u00010\rH\u0002R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082.\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0005\u001a\u00020\u0006X\u0082\u000e\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0007\u001a\u00020\bX\u0082.\u00a2\u0006\u0002\n\u0000\u00a8\u0006\u0017"}, d2 = {"Lcom/smartai/assistant/ui/demo/DetailActivity;", "Landroidx/appcompat/app/AppCompatActivity;", "()V", "binding", "Lcom/smartai/assistant/databinding/ActivityDetailBinding;", "currentItem", "Lcom/smartai/assistant/ui/demo/DemoItem;", "itemRepository", "Lcom/smartai/assistant/data/repository/ItemRepository;", "finish", "", "onCreate", "savedInstanceState", "Landroid/os/Bundle;", "onSupportNavigateUp", "", "readBundleExtras", "resolveViaDeepLinkOrFallback", "(Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "shareItem", "item", "showItem", "Companion", "app_debug"})
public final class DetailActivity extends androidx.appcompat.app.AppCompatActivity {
    @org.jetbrains.annotations.NotNull()
    private static final java.lang.String EXTRA_BUNDLE = "com.smartai.assistant.ui.demo.EXTRA_BUNDLE";
    @org.jetbrains.annotations.NotNull()
    private static final java.lang.String KEY_ID = "KEY_ID";
    @org.jetbrains.annotations.NotNull()
    private static final java.lang.String KEY_NAMA = "KEY_NAMA";
    @org.jetbrains.annotations.NotNull()
    private static final java.lang.String KEY_DESKRIPSI = "KEY_DESKRIPSI";
    @org.jetbrains.annotations.NotNull()
    private static final java.lang.String KEY_TANGGAL = "KEY_TANGGAL";
    
    /**
     * Dipakai saat item yang dicari sudah tidak ada lagi (mis. sudah dihapus di ListActivity).
     */
    @org.jetbrains.annotations.NotNull()
    private static final com.smartai.assistant.ui.demo.DemoItem FALLBACK_ITEM = null;
    private com.smartai.assistant.databinding.ActivityDetailBinding binding;
    private com.smartai.assistant.data.repository.ItemRepository itemRepository;
    @org.jetbrains.annotations.NotNull()
    private com.smartai.assistant.ui.demo.DemoItem currentItem;
    @org.jetbrains.annotations.NotNull()
    public static final com.smartai.assistant.ui.demo.DetailActivity.Companion Companion = null;
    
    public DetailActivity() {
        super();
    }
    
    @java.lang.Override()
    protected void onCreate(@org.jetbrains.annotations.Nullable()
    android.os.Bundle savedInstanceState) {
    }
    
    /**
     * Baca Bundle extra yang dikirim [newIntent] dari ListActivity (EXPLICIT INTENT).
     */
    private final com.smartai.assistant.ui.demo.DemoItem readBundleExtras() {
        return null;
    }
    
    /**
     * Dibuka via deep link (ACTION_VIEW smartai://detail/{id}) -> URI hanya membawa id,
     * field lain di-query dari SQLite lewat [ItemRepository.getById].
     */
    private final java.lang.Object resolveViaDeepLinkOrFallback(kotlin.coroutines.Continuation<? super com.smartai.assistant.ui.demo.DemoItem> $completion) {
        return null;
    }
    
    private final void showItem(com.smartai.assistant.ui.demo.DemoItem item, android.os.Bundle savedInstanceState) {
    }
    
    private final void shareItem(com.smartai.assistant.ui.demo.DemoItem item) {
    }
    
    @java.lang.Override()
    public boolean onSupportNavigateUp() {
        return false;
    }
    
    /**
     * Slide-in dari kiri / slide-out ke kanan saat kembali ke ListActivity.
     */
    @java.lang.Override()
    public void finish() {
    }
    
    @kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000(\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002\u00a2\u0006\u0002\u0010\u0002J\u0016\u0010\u000b\u001a\u00020\f2\u0006\u0010\r\u001a\u00020\u000e2\u0006\u0010\u000f\u001a\u00020\u0006R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082T\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0005\u001a\u00020\u0006X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0007\u001a\u00020\u0004X\u0082T\u00a2\u0006\u0002\n\u0000R\u000e\u0010\b\u001a\u00020\u0004X\u0082T\u00a2\u0006\u0002\n\u0000R\u000e\u0010\t\u001a\u00020\u0004X\u0082T\u00a2\u0006\u0002\n\u0000R\u000e\u0010\n\u001a\u00020\u0004X\u0082T\u00a2\u0006\u0002\n\u0000\u00a8\u0006\u0010"}, d2 = {"Lcom/smartai/assistant/ui/demo/DetailActivity$Companion;", "", "()V", "EXTRA_BUNDLE", "", "FALLBACK_ITEM", "Lcom/smartai/assistant/ui/demo/DemoItem;", "KEY_DESKRIPSI", "KEY_ID", "KEY_NAMA", "KEY_TANGGAL", "newIntent", "Landroid/content/Intent;", "context", "Landroid/content/Context;", "item", "app_debug"})
    public static final class Companion {
        
        private Companion() {
            super();
        }
        
        /**
         * Best practice: factory function agar caller ([ListActivity]) tidak perlu
         * tahu key-key extras yang dipakai DetailActivity — cukup kirim [item].
         */
        @org.jetbrains.annotations.NotNull()
        public final android.content.Intent newIntent(@org.jetbrains.annotations.NotNull()
        android.content.Context context, @org.jetbrains.annotations.NotNull()
        com.smartai.assistant.ui.demo.DemoItem item) {
            return null;
        }
    }
}