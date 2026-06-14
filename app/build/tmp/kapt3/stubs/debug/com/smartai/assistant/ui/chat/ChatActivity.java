package com.smartai.assistant.ui.chat;

/**
 * Layar percakapan utama aplikasi SmartAI Assistant.
 *
 * Menerima dua extras dari [com.smartai.assistant.ui.main.MainActivity]:
 * - [EXTRA_USER_NAME]  → nama pengguna ditampilkan di subtitle Toolbar.
 * - [EXTRA_SESSION_ID] → ID sesi digunakan sebagai kunci Room untuk memisahkan riwayat.
 *
 * Arsitektur:
 * - [ChatViewModel] mengelola state (pesan, typing indicator) dan logika bisnis.
 * - [ChatAdapter] merender daftar pesan menggunakan dua ViewType (user/AI).
 * - [ChatActivity] hanya mengobservasi LiveData dan memperbarui UI.
 */
@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000d\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0003\n\u0002\u0010\u000b\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\t\u0018\u0000 )2\u00020\u0001:\u0001)B\u0005\u00a2\u0006\u0002\u0010\u0002J\u0010\u0010\u0010\u001a\u00020\u00112\u0006\u0010\u0012\u001a\u00020\bH\u0002J\b\u0010\u0013\u001a\u00020\u0011H\u0002J\u0010\u0010\u0014\u001a\u00020\u00152\u0006\u0010\u0016\u001a\u00020\u0017H\u0016J\u0012\u0010\u0018\u001a\u00020\u00112\b\u0010\u0019\u001a\u0004\u0018\u00010\u001aH\u0014J\"\u0010\u001b\u001a\u00020\u00112\u0006\u0010\u001c\u001a\u00020\u001d2\u0006\u0010\u001e\u001a\u00020\u001f2\b\u0010 \u001a\u0004\u0018\u00010!H\u0016J\b\u0010\"\u001a\u00020\u0015H\u0016J\b\u0010#\u001a\u00020\u0011H\u0002J\b\u0010$\u001a\u00020\u0011H\u0002J\b\u0010%\u001a\u00020\u0011H\u0002J\b\u0010&\u001a\u00020\u0011H\u0002J\b\u0010\'\u001a\u00020\u0011H\u0002J\u0010\u0010(\u001a\u00020\u00112\u0006\u0010\u0012\u001a\u00020\bH\u0002R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082.\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0005\u001a\u00020\u0006X\u0082.\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0007\u001a\u00020\bX\u0082\u000e\u00a2\u0006\u0002\n\u0000R\u000e\u0010\t\u001a\u00020\bX\u0082\u000e\u00a2\u0006\u0002\n\u0000R\u001c\u0010\n\u001a\u0010\u0012\f\u0012\n \r*\u0004\u0018\u00010\f0\f0\u000bX\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u000e\u001a\u00020\u000fX\u0082.\u00a2\u0006\u0002\n\u0000\u00a8\u0006*"}, d2 = {"Lcom/smartai/assistant/ui/chat/ChatActivity;", "Landroidx/appcompat/app/AppCompatActivity;", "()V", "adapter", "Lcom/smartai/assistant/ui/chat/ChatAdapter;", "binding", "Lcom/smartai/assistant/databinding/ActivityChatBinding;", "selectedMessage", "", "sessionId", "speechLauncher", "Landroidx/activity/result/ActivityResultLauncher;", "Landroid/content/Intent;", "kotlin.jvm.PlatformType", "viewModel", "Lcom/smartai/assistant/ui/chat/ChatViewModel;", "copyToClipboard", "", "text", "launchSpeechInput", "onContextItemSelected", "", "item", "Landroid/view/MenuItem;", "onCreate", "savedInstanceState", "Landroid/os/Bundle;", "onCreateContextMenu", "menu", "Landroid/view/ContextMenu;", "v", "Landroid/view/View;", "menuInfo", "Landroid/view/ContextMenu$ContextMenuInfo;", "onSupportNavigateUp", "readIntentExtras", "setupContextMenu", "setupInputArea", "setupObservers", "setupRecyclerView", "shareMessage", "Companion", "app_debug"})
public final class ChatActivity extends androidx.appcompat.app.AppCompatActivity {
    
    /**
     * Key untuk Explicit Intent extra: nama pengguna.
     */
    @org.jetbrains.annotations.NotNull()
    public static final java.lang.String EXTRA_USER_NAME = "USER_NAME";
    
    /**
     * Key untuk Explicit Intent extra: ID sesi percakapan (UUID).
     */
    @org.jetbrains.annotations.NotNull()
    public static final java.lang.String EXTRA_SESSION_ID = "SESSION_ID";
    private static final int MENU_SHARE = 1;
    private static final int MENU_COPY = 2;
    private com.smartai.assistant.databinding.ActivityChatBinding binding;
    private com.smartai.assistant.ui.chat.ChatViewModel viewModel;
    private com.smartai.assistant.ui.chat.ChatAdapter adapter;
    
    /**
     * Teks pesan AI yang sedang di-long-press; diisi adapter → dibaca context menu.
     */
    @org.jetbrains.annotations.NotNull()
    private java.lang.String selectedMessage = "";
    
    /**
     * Session ID saat ini — diset di [readIntentExtras] sebelum ViewModel dibuat.
     */
    @org.jetbrains.annotations.NotNull()
    private java.lang.String sessionId = "";
    @org.jetbrains.annotations.NotNull()
    private final androidx.activity.result.ActivityResultLauncher<android.content.Intent> speechLauncher = null;
    @org.jetbrains.annotations.NotNull()
    public static final com.smartai.assistant.ui.chat.ChatActivity.Companion Companion = null;
    
    public ChatActivity() {
        super();
    }
    
    @java.lang.Override()
    protected void onCreate(@org.jetbrains.annotations.Nullable()
    android.os.Bundle savedInstanceState) {
    }
    
    /**
     * Membaca data yang dikirim via `putExtra()` dari MainActivity.
     * USER_NAME dan SESSION_ID ditampilkan di subtitle Toolbar.
     */
    private final void readIntentExtras() {
    }
    
    private final void setupRecyclerView() {
    }
    
    private final void setupInputArea() {
    }
    
    private final void setupContextMenu() {
    }
    
    /**
     * Android memanggil ini untuk membangun isi context menu.
     */
    @java.lang.Override()
    public void onCreateContextMenu(@org.jetbrains.annotations.NotNull()
    android.view.ContextMenu menu, @org.jetbrains.annotations.NotNull()
    android.view.View v, @org.jetbrains.annotations.Nullable()
    android.view.ContextMenu.ContextMenuInfo menuInfo) {
    }
    
    /**
     * Android memanggil ini ketika user memilih item dari context menu.
     */
    @java.lang.Override()
    public boolean onContextItemSelected(@org.jetbrains.annotations.NotNull()
    android.view.MenuItem item) {
        return false;
    }
    
    /**
     * IMPLICIT INTENT — ACTION_SEND untuk berbagi teks pesan AI.
     * Sistem menampilkan chooser; pengguna memilih WhatsApp, Telegram, Gmail, dll.
     */
    private final void shareMessage(java.lang.String text) {
    }
    
    private final void copyToClipboard(java.lang.String text) {
    }
    
    /**
     * IMPLICIT INTENT — speech recognition; ACTION_RECOGNIZE_SPEECH.
     */
    private final void launchSpeechInput() {
    }
    
    private final void setupObservers() {
    }
    
    @java.lang.Override()
    public boolean onSupportNavigateUp() {
        return false;
    }
    
    @kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000\u001c\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\u0002\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002\u00a2\u0006\u0002\u0010\u0002R\u000e\u0010\u0003\u001a\u00020\u0004X\u0086T\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0005\u001a\u00020\u0004X\u0086T\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0006\u001a\u00020\u0007X\u0082T\u00a2\u0006\u0002\n\u0000R\u000e\u0010\b\u001a\u00020\u0007X\u0082T\u00a2\u0006\u0002\n\u0000\u00a8\u0006\t"}, d2 = {"Lcom/smartai/assistant/ui/chat/ChatActivity$Companion;", "", "()V", "EXTRA_SESSION_ID", "", "EXTRA_USER_NAME", "MENU_COPY", "", "MENU_SHARE", "app_debug"})
    public static final class Companion {
        
        private Companion() {
            super();
        }
    }
}