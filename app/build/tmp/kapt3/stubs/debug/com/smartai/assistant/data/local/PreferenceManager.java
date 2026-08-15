package com.smartai.assistant.data.local;

/**
 * Satu-satunya pintu masuk ke preferensi pengguna SmartAI Assistant.
 *
 * Menyimpan seluruh pengaturan yang dikendalikan dari
 * [com.smartai.assistant.ui.settings.SettingsActivity]: tema, pengingat harian,
 * backup otomatis, dan nama pengguna.
 *
 * ## Kenapa SharedPreferences, bukan DataStore
 * Jetpack DataStore memang penerus resmi SharedPreferences — API-nya berbasis
 * `Flow`/`suspend`, aman dari `ANR` karena tidak pernah menyentuh disk di main thread,
 * dan punya penanganan error yang jelas. Untuk aplikasi ini, **SharedPreferences** tetap
 * dipilih karena dua pembacaan paling kritis di sini terjadi di tempat yang **tidak punya
 * coroutine scope**:
 *
 * 1. [com.smartai.assistant.SmartAiApplication.onCreate] — tema harus sudah ditetapkan
 *   **sebelum** Activity pertama tampil. Menunggu `Flow` di titik ini berarti layar
 *   sempat berkedip dengan tema lama.
 * 2. [com.smartai.assistant.receiver.BootReceiver.onReceive] — berjalan di main thread
 *   dengan batas waktu ~10 detik; membaca nilai secara sinkron jauh lebih sederhana
 *   daripada menahan `goAsync()` hanya untuk mengambil dua boolean.
 *
 * Data yang disimpan juga sedikit dan sederhana (5 nilai primitif), sehingga keunggulan
 * DataStore belum terasa. Kalau nanti preferensi bertambah banyak atau perlu diamati
 * secara reaktif oleh UI, migrasinya mudah: `preferencesDataStore` punya
 * `SharedPreferencesMigration` bawaan yang memindahkan seluruh key di kelas ini.
 *
 * ## Kenapa key-nya konstanta
 * Nama key ditulis satu kali di [Companion]. Kalau ditulis literal di setiap pemanggilan,
 * satu typo (`"pref_dark_mode"` vs `"pref_darkmode"`) tidak akan terdeteksi compiler —
 * nilainya cuma "tidak pernah tersimpan" dan bug-nya sulit dilacak.
 *
 * @see com.smartai.assistant.ui.settings.SettingsActivity
 */
@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000:\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0010\u000b\n\u0002\b\u0003\n\u0002\u0010\u0002\n\u0002\b\t\u0018\u0000 \u001a2\u00020\u0001:\u0001\u001aB\u000f\b\u0002\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u00a2\u0006\u0002\u0010\u0004J\u0012\u0010\b\u001a\u000e\u0012\u0004\u0012\u00020\n\u0012\u0004\u0012\u00020\n0\tJ\b\u0010\u000b\u001a\u0004\u0018\u00010\fJ\u0006\u0010\r\u001a\u00020\u000eJ\u0006\u0010\u000f\u001a\u00020\u000eJ\u0006\u0010\u0010\u001a\u00020\u000eJ\u000e\u0010\u0011\u001a\u00020\u00122\u0006\u0010\u0013\u001a\u00020\u000eJ\u000e\u0010\u0014\u001a\u00020\u00122\u0006\u0010\u0013\u001a\u00020\u000eJ\"\u0010\u0015\u001a\u00020\u00122\u0006\u0010\u0013\u001a\u00020\u000e2\b\b\u0002\u0010\u0016\u001a\u00020\n2\b\b\u0002\u0010\u0017\u001a\u00020\nJ\u000e\u0010\u0018\u001a\u00020\u00122\u0006\u0010\u0019\u001a\u00020\fR\u0016\u0010\u0005\u001a\n \u0007*\u0004\u0018\u00010\u00060\u0006X\u0082\u0004\u00a2\u0006\u0002\n\u0000\u00a8\u0006\u001b"}, d2 = {"Lcom/smartai/assistant/data/local/PreferenceManager;", "", "context", "Landroid/content/Context;", "(Landroid/content/Context;)V", "prefs", "Landroid/content/SharedPreferences;", "kotlin.jvm.PlatformType", "getReminderTime", "Lkotlin/Pair;", "", "getUserName", "", "isAutoBackupEnabled", "", "isDarkModeEnabled", "isReminderEnabled", "setAutoBackupEnabled", "", "enabled", "setDarkMode", "setReminderEnabled", "hour", "minute", "setUserName", "name", "Companion", "app_debug"})
public final class PreferenceManager {
    
    /**
     * Nama file XML preferensi di internal storage aplikasi.
     */
    @org.jetbrains.annotations.NotNull()
    private static final java.lang.String PREFS_NAME = "smartai_prefs";
    @org.jetbrains.annotations.NotNull()
    public static final java.lang.String PREF_DARK_MODE = "pref_dark_mode";
    @org.jetbrains.annotations.NotNull()
    public static final java.lang.String PREF_REMINDER_ENABLED = "pref_reminder_enabled";
    @org.jetbrains.annotations.NotNull()
    public static final java.lang.String PREF_REMINDER_HOUR = "pref_reminder_hour";
    @org.jetbrains.annotations.NotNull()
    public static final java.lang.String PREF_REMINDER_MINUTE = "pref_reminder_minute";
    @org.jetbrains.annotations.NotNull()
    public static final java.lang.String PREF_AUTO_BACKUP_ENABLED = "pref_auto_backup_enabled";
    @org.jetbrains.annotations.NotNull()
    public static final java.lang.String PREF_USER_NAME = "pref_user_name";
    
    /**
     * Jam default pengingat bila pengguna belum pernah memilih: 19:00.
     */
    public static final int DEFAULT_REMINDER_HOUR = 19;
    public static final int DEFAULT_REMINDER_MINUTE = 0;
    @kotlin.jvm.Volatile()
    @org.jetbrains.annotations.Nullable()
    private static volatile com.smartai.assistant.data.local.PreferenceManager INSTANCE;
    private final android.content.SharedPreferences prefs = null;
    @org.jetbrains.annotations.NotNull()
    public static final com.smartai.assistant.data.local.PreferenceManager.Companion Companion = null;
    
    private PreferenceManager(android.content.Context context) {
        super();
    }
    
    /**
     * @return `true` bila pengguna memilih mode gelap; `false` berarti mengikuti
     *  pengaturan sistem ([androidx.appcompat.app.AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM]).
     */
    public final boolean isDarkModeEnabled() {
        return false;
    }
    
    /**
     * Menyimpan pilihan mode gelap. Penerapan temanya dilakukan pemanggil.
     */
    public final void setDarkMode(boolean enabled) {
    }
    
    /**
     * @return `true` bila pengingat harian sedang aktif.
     */
    public final boolean isReminderEnabled() {
        return false;
    }
    
    /**
     * Menyimpan status **dan** jam pengingat dalam satu transaksi, supaya keduanya tidak
     * pernah berada dalam keadaan setengah tersimpan (status aktif tapi jamnya jam lama).
     *
     * @param enabled `true` bila pengingat diaktifkan.
     * @param hour Jam pengingat, format 24 jam (0..23).
     * @param minute Menit pengingat (0..59).
     */
    public final void setReminderEnabled(boolean enabled, int hour, int minute) {
    }
    
    /**
     * @return pasangan `(jam, menit)` pengingat; default 19:00 bila belum pernah diatur.
     */
    @org.jetbrains.annotations.NotNull()
    public final kotlin.Pair<java.lang.Integer, java.lang.Integer> getReminderTime() {
        return null;
    }
    
    /**
     * @return `true` bila backup otomatis diaktifkan pengguna.
     */
    public final boolean isAutoBackupEnabled() {
        return false;
    }
    
    /**
     * Menyimpan status backup otomatis. Penjadwalan job dilakukan pemanggil.
     */
    public final void setAutoBackupEnabled(boolean enabled) {
    }
    
    /**
     * @return nama pengguna tersimpan, atau `null` bila belum pernah diisi —
     *  pemanggil yang menentukan nama default agar teksnya bisa dilokalisasi
     *  (lihat `R.string.default_user_name`).
     */
    @org.jetbrains.annotations.Nullable()
    public final java.lang.String getUserName() {
        return null;
    }
    
    /**
     * Menyimpan nama pengguna yang dikirim sebagai Intent extra saat membuka
     * [com.smartai.assistant.ui.chat.ChatActivity].
     *
     * Nama kosong dianggap "belum diisi" dan menghapus nilai lama, supaya
     * [getUserName] tidak pernah mengembalikan string kosong.
     */
    public final void setUserName(@org.jetbrains.annotations.NotNull()
    java.lang.String name) {
    }
    
    @kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000(\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0002\b\b\n\u0002\u0018\u0002\n\u0000\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002\u00a2\u0006\u0002\u0010\u0002J\u000e\u0010\u0010\u001a\u00020\u00072\u0006\u0010\u0011\u001a\u00020\u0012R\u000e\u0010\u0003\u001a\u00020\u0004X\u0086T\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0005\u001a\u00020\u0004X\u0086T\u00a2\u0006\u0002\n\u0000R\u0010\u0010\u0006\u001a\u0004\u0018\u00010\u0007X\u0082\u000e\u00a2\u0006\u0002\n\u0000R\u000e\u0010\b\u001a\u00020\tX\u0082T\u00a2\u0006\u0002\n\u0000R\u000e\u0010\n\u001a\u00020\tX\u0086T\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u000b\u001a\u00020\tX\u0086T\u00a2\u0006\u0002\n\u0000R\u000e\u0010\f\u001a\u00020\tX\u0086T\u00a2\u0006\u0002\n\u0000R\u000e\u0010\r\u001a\u00020\tX\u0086T\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u000e\u001a\u00020\tX\u0086T\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u000f\u001a\u00020\tX\u0086T\u00a2\u0006\u0002\n\u0000\u00a8\u0006\u0013"}, d2 = {"Lcom/smartai/assistant/data/local/PreferenceManager$Companion;", "", "()V", "DEFAULT_REMINDER_HOUR", "", "DEFAULT_REMINDER_MINUTE", "INSTANCE", "Lcom/smartai/assistant/data/local/PreferenceManager;", "PREFS_NAME", "", "PREF_AUTO_BACKUP_ENABLED", "PREF_DARK_MODE", "PREF_REMINDER_ENABLED", "PREF_REMINDER_HOUR", "PREF_REMINDER_MINUTE", "PREF_USER_NAME", "getInstance", "context", "Landroid/content/Context;", "app_debug"})
    public static final class Companion {
        
        private Companion() {
            super();
        }
        
        /**
         * Mengembalikan singleton [PreferenceManager].
         *
         * Memakai **double-checked locking** seperti [AppDatabase.getInstance] — pola yang
         * sama dipakai konsisten di seluruh project ini. Instance tunggal penting karena
         * preferensi dibaca dari banyak tempat (Application, Activity, BroadcastReceiver,
         * AlarmScheduler) dan semuanya harus melihat nilai yang sama.
         *
         * @param context Context apa pun; hanya `applicationContext` yang disimpan.
         */
        @org.jetbrains.annotations.NotNull()
        public final com.smartai.assistant.data.local.PreferenceManager getInstance(@org.jetbrains.annotations.NotNull()
        android.content.Context context) {
            return null;
        }
    }
}