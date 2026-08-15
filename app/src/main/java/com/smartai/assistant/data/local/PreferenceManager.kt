package com.smartai.assistant.data.local

import android.content.Context
import androidx.core.content.edit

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
 *    **sebelum** Activity pertama tampil. Menunggu `Flow` di titik ini berarti layar
 *    sempat berkedip dengan tema lama.
 * 2. [com.smartai.assistant.receiver.BootReceiver.onReceive] — berjalan di main thread
 *    dengan batas waktu ~10 detik; membaca nilai secara sinkron jauh lebih sederhana
 *    daripada menahan `goAsync()` hanya untuk mengambil dua boolean.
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
class PreferenceManager private constructor(context: Context) {

    companion object {

        /** Nama file XML preferensi di internal storage aplikasi. */
        private const val PREFS_NAME = "smartai_prefs"

        // ── Key preferensi ────────────────────────────────────────────────
        const val PREF_DARK_MODE           = "pref_dark_mode"
        const val PREF_REMINDER_ENABLED    = "pref_reminder_enabled"
        const val PREF_REMINDER_HOUR       = "pref_reminder_hour"
        const val PREF_REMINDER_MINUTE     = "pref_reminder_minute"
        const val PREF_AUTO_BACKUP_ENABLED = "pref_auto_backup_enabled"
        const val PREF_USER_NAME           = "pref_user_name"

        /** Jam default pengingat bila pengguna belum pernah memilih: 19:00. */
        const val DEFAULT_REMINDER_HOUR = 19
        const val DEFAULT_REMINDER_MINUTE = 0

        @Volatile
        private var INSTANCE: PreferenceManager? = null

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
        fun getInstance(context: Context): PreferenceManager =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: PreferenceManager(context).also { INSTANCE = it }
            }
    }

    private val prefs = context.applicationContext
        .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    // ══════════════════════════════════════════════════════════════════════
    // Tema
    // ══════════════════════════════════════════════════════════════════════

    /**
     * @return `true` bila pengguna memilih mode gelap; `false` berarti mengikuti
     *   pengaturan sistem ([androidx.appcompat.app.AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM]).
     */
    fun isDarkModeEnabled(): Boolean = prefs.getBoolean(PREF_DARK_MODE, false)

    /** Menyimpan pilihan mode gelap. Penerapan temanya dilakukan pemanggil. */
    fun setDarkMode(enabled: Boolean) = prefs.edit { putBoolean(PREF_DARK_MODE, enabled) }

    // ══════════════════════════════════════════════════════════════════════
    // Pengingat harian (AlarmManager)
    // ══════════════════════════════════════════════════════════════════════

    /** @return `true` bila pengingat harian sedang aktif. */
    fun isReminderEnabled(): Boolean = prefs.getBoolean(PREF_REMINDER_ENABLED, false)

    /**
     * Menyimpan status **dan** jam pengingat dalam satu transaksi, supaya keduanya tidak
     * pernah berada dalam keadaan setengah tersimpan (status aktif tapi jamnya jam lama).
     *
     * @param enabled `true` bila pengingat diaktifkan.
     * @param hour Jam pengingat, format 24 jam (0..23).
     * @param minute Menit pengingat (0..59).
     */
    fun setReminderEnabled(
        enabled: Boolean,
        hour: Int = getReminderTime().first,
        minute: Int = getReminderTime().second
    ) = prefs.edit {
        putBoolean(PREF_REMINDER_ENABLED, enabled)
        putInt(PREF_REMINDER_HOUR, hour)
        putInt(PREF_REMINDER_MINUTE, minute)
    }

    /**
     * @return pasangan `(jam, menit)` pengingat; default 19:00 bila belum pernah diatur.
     */
    fun getReminderTime(): Pair<Int, Int> = Pair(
        prefs.getInt(PREF_REMINDER_HOUR, DEFAULT_REMINDER_HOUR),
        prefs.getInt(PREF_REMINDER_MINUTE, DEFAULT_REMINDER_MINUTE)
    )

    // ══════════════════════════════════════════════════════════════════════
    // Backup otomatis (JobScheduler)
    // ══════════════════════════════════════════════════════════════════════

    /** @return `true` bila backup otomatis diaktifkan pengguna. */
    fun isAutoBackupEnabled(): Boolean = prefs.getBoolean(PREF_AUTO_BACKUP_ENABLED, false)

    /** Menyimpan status backup otomatis. Penjadwalan job dilakukan pemanggil. */
    fun setAutoBackupEnabled(enabled: Boolean) =
        prefs.edit { putBoolean(PREF_AUTO_BACKUP_ENABLED, enabled) }

    // ══════════════════════════════════════════════════════════════════════
    // Profil pengguna
    // ══════════════════════════════════════════════════════════════════════

    /**
     * @return nama pengguna tersimpan, atau `null` bila belum pernah diisi —
     *   pemanggil yang menentukan nama default agar teksnya bisa dilokalisasi
     *   (lihat `R.string.default_user_name`).
     */
    fun getUserName(): String? = prefs.getString(PREF_USER_NAME, null)?.takeIf { it.isNotBlank() }

    /**
     * Menyimpan nama pengguna yang dikirim sebagai Intent extra saat membuka
     * [com.smartai.assistant.ui.chat.ChatActivity].
     *
     * Nama kosong dianggap "belum diisi" dan menghapus nilai lama, supaya
     * [getUserName] tidak pernah mengembalikan string kosong.
     */
    fun setUserName(name: String) = prefs.edit {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) remove(PREF_USER_NAME) else putString(PREF_USER_NAME, trimmed)
    }
}
