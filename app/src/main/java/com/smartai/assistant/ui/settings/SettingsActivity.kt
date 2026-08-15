package com.smartai.assistant.ui.settings

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.content.ContextCompat
import androidx.core.widget.doAfterTextChanged
import com.google.android.material.snackbar.Snackbar
import com.google.android.material.timepicker.MaterialTimePicker
import com.google.android.material.timepicker.TimeFormat
import com.smartai.assistant.R
import com.smartai.assistant.alarm.AlarmScheduler
import com.smartai.assistant.data.local.PreferenceManager
import com.smartai.assistant.databinding.ActivitySettingsBinding
import com.smartai.assistant.job.JobSchedulerHelper
import com.smartai.assistant.receiver.SyncCompleteReceiver
import com.smartai.assistant.service.ChatSyncService
import com.smartai.assistant.utils.applySystemBarInsets

/**
 * Pusat kontrol seluruh fitur latar belakang SmartAI Assistant.
 *
 * Semua pengaturan di layar ini disimpan permanen lewat [PreferenceManager]
 * (SharedPreferences), sehingga tetap konsisten setelah aplikasi ditutup, dibuka
 * kembali, bahkan setelah perangkat di-reboot.
 *
 * | Pengaturan          | Disimpan ke                              | Efek langsung                                    |
 * |---------------------|------------------------------------------|--------------------------------------------------|
 * | Nama Pengguna       | [PreferenceManager.setUserName]          | dipakai sebagai Intent extra saat membuka Chat   |
 * | Mode Gelap          | [PreferenceManager.setDarkMode]          | [AppCompatDelegate.setDefaultNightMode] seketika |
 * | Pengingat Harian    | [PreferenceManager.setReminderEnabled]   | [AlarmScheduler] memasang/membatalkan alarm      |
 * | Backup Otomatis     | [PreferenceManager.setAutoBackupEnabled] | [JobSchedulerHelper] menjadwalkan/membatalkan job|
 * | Sinkronkan Sekarang | —                                        | menjalankan [ChatSyncService]                    |
 *
 * Preferensi yang tersimpan dibaca kembali oleh
 * [com.smartai.assistant.SmartAiApplication] (tema, saat aplikasi dibuka) dan
 * [com.smartai.assistant.receiver.BootReceiver] (pengingat & backup, setelah reboot).
 */
class SettingsActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySettingsBinding

    /** Satu sumber kebenaran untuk seluruh preferensi di layar ini. */
    private val prefs by lazy { PreferenceManager.getInstance(this) }

    /**
     * Penerima broadcast kustom dari [ChatSyncService] — didaftarkan **dinamis**
     * di [onResume], dilepas di [onPause].
     */
    private val syncCompleteReceiver = SyncCompleteReceiver { itemCount ->
        val message = if (itemCount > 0) {
            getString(R.string.sync_complete_count, itemCount)
        } else {
            getString(R.string.sync_complete)
        }
        Snackbar.make(binding.root, message, Snackbar.LENGTH_LONG).show()
    }

    /**
     * Izin runtime POST_NOTIFICATIONS (Android 13+) untuk **sinkronisasi**.
     *
     * Service tetap dijalankan apa pun hasilnya — izin ini hanya menentukan apakah
     * notifikasi foreground-nya **terlihat** oleh pengguna, bukan apakah sinkronisasi
     * boleh berjalan.
     */
    private val notificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (!granted) {
            Toast.makeText(this, R.string.sync_permission_denied, Toast.LENGTH_LONG).show()
        }
        startSyncService()
    }

    /**
     * Izin runtime POST_NOTIFICATIONS untuk **pengingat harian**.
     *
     * Berbeda dari sinkronisasi: pengingat yang tidak bisa menampilkan notifikasi sama
     * sekali tidak ada gunanya, jadi kalau izin ditolak, switch dikembalikan ke posisi
     * mati dan alarm tidak jadi dipasang.
     */
    private val reminderPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            enableReminder()
        } else {
            setReminderSwitchSilently(false)
            Toast.makeText(this, R.string.reminder_notification_required, Toast.LENGTH_LONG).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()   // harus sebelum setContentView

        super.onCreate(savedInstanceState)
        binding = ActivitySettingsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        binding.appBar.applySystemBarInsets(top = true)
        // Konten bisa di-scroll sampai di bawah navigation bar tanpa terpotong.
        binding.settingsContent.applySystemBarInsets(bottom = true)

        // Semua setup di bawah memulihkan state-nya dari PreferenceManager,
        // sehingga tampilan layar ini selalu cocok dengan yang tersimpan.
        setupUserName()
        setupDarkModeSwitch()
        setupDailyReminder()
        setupAutoBackup()
        setupLanguageDropdown()

        // ── B. IMPLICIT INTENT — tombol Bagikan Aplikasi ─────────────────────
        binding.btnShare.setOnClickListener { shareApp() }

        // ── SERVICE — mulai sinkronisasi riwayat chat di background ──────────
        binding.btnSyncNow.setOnClickListener { requestSync() }
    }

    /** Registrasi dinamis receiver — berpasangan dengan [onPause]. */
    override fun onResume() {
        super.onResume()
        syncCompleteReceiver.register(this)
    }

    /** Wajib dilepas agar Activity tidak tertahan di memori. */
    override fun onPause() {
        syncCompleteReceiver.unregister(this)
        super.onPause()
    }

    // ════════════════════════════════════════════════════════════════════════
    // NAMA PENGGUNA — dipakai sebagai Intent extra saat membuka ChatActivity
    // ════════════════════════════════════════════════════════════════════════

    /**
     * Mengisi field dengan nama tersimpan lalu menyimpan setiap perubahan.
     *
     * `doAfterTextChanged` dipasang **setelah** `setText()` supaya pemulihan nilai awal
     * tidak ikut memicu penyimpanan ulang. Nama ini dibaca
     * [com.smartai.assistant.ui.main.HomeFragment] dan
     * [com.smartai.assistant.alarm.ReminderAlarmReceiver] ketika membuka ChatActivity.
     */
    private fun setupUserName() {
        binding.etUserName.setText(prefs.getUserName().orEmpty())
        binding.etUserName.doAfterTextChanged { text ->
            prefs.setUserName(text?.toString().orEmpty())
        }
    }

    // ════════════════════════════════════════════════════════════════════════
    // TEMA — mode gelap tanpa restart aplikasi
    // ════════════════════════════════════════════════════════════════════════

    /**
     * Posisi switch dibaca dari [PreferenceManager], **bukan** dari
     * [AppCompatDelegate.getDefaultNightMode] — preferensi tersimpan adalah sumber
     * kebenarannya, dan nilai itu pula yang diterapkan
     * [com.smartai.assistant.SmartAiApplication] saat aplikasi dibuka.
     */
    private fun setupDarkModeSwitch() {
        binding.switchDarkMode.setOnCheckedChangeListener(null)
        binding.switchDarkMode.isChecked = prefs.isDarkModeEnabled()

        binding.switchDarkMode.setOnCheckedChangeListener { _, isChecked ->
            prefs.setDarkMode(isChecked)

            // Diterapkan seketika: AppCompat me-recreate Activity yang sedang tampil,
            // jadi tema langsung berubah tanpa perlu menutup aplikasi.
            AppCompatDelegate.setDefaultNightMode(
                if (isChecked) AppCompatDelegate.MODE_NIGHT_YES
                else AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
            )
        }
    }

    // ════════════════════════════════════════════════════════════════════════
    // ALARM MANAGER — pengingat harian
    // ════════════════════════════════════════════════════════════════════════

    /**
     * Menyiapkan switch pengingat + pemilih jam dari nilai tersimpan.
     *
     * State-nya dipulihkan dari SharedPreferences, bukan dari AlarmManager: sistem tidak
     * menyediakan cara membaca daftar alarm yang terpasang, jadi aplikasi wajib mencatat
     * sendiri apa yang sudah dijadwalkan.
     */
    private fun setupDailyReminder() {
        renderReminderTime()
        setReminderSwitchSilently(prefs.isReminderEnabled())

        binding.btnPickTime.setOnClickListener { showTimePicker() }
    }

    /** Menampilkan jam tersimpan dalam format 24 jam, mis. "19:00". */
    private fun renderReminderTime() {
        val (hour, minute) = prefs.getReminderTime()
        binding.tvReminderTime.text = getString(R.string.reminder_time_format, hour, minute)
    }

    /**
     * Mengubah posisi switch **tanpa** memicu listener-nya.
     *
     * Diperlukan saat UI dipulihkan dari preferensi atau dikembalikan karena izin ditolak —
     * kalau listener ikut terpanggil, alarm akan dijadwalkan/dibatalkan padahal pengguna
     * tidak menekan apa pun.
     */
    private fun setReminderSwitchSilently(checked: Boolean) {
        binding.switchReminder.setOnCheckedChangeListener(null)
        binding.switchReminder.isChecked = checked
        binding.switchReminder.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) requestEnableReminder() else disableReminder()
        }
    }

    /**
     * Dipanggil saat switch dinyalakan.
     *
     * Android 13+ (API 33): izin POST_NOTIFICATIONS diminta lebih dulu — pengingat tanpa
     * notifikasi tidak ada gunanya. Setelah izin beres, [enableReminder] yang memasang alarm.
     */
    private fun requestEnableReminder() {
        val needsPermission = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED

        if (needsPermission) {
            reminderPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            enableReminder()
        }
    }

    /**
     * Menyimpan status+jam ke [PreferenceManager] lalu memasang alarm lewat
     * [AlarmScheduler.scheduleDailyReminder].
     *
     * Bila alarm presisi belum diizinkan (Android 12+), pengingat **tetap** dipasang dalam
     * mode `setRepeating` yang tidak presisi; pengguna diberi tahu lewat Snackbar berisi
     * pintasan ke layar izin sistem.
     */
    private fun enableReminder() {
        val (hour, minute) = prefs.getReminderTime()
        prefs.setReminderEnabled(true, hour, minute)
        AlarmScheduler.scheduleDailyReminder(this, hour, minute)

        Toast.makeText(
            this,
            getString(
                R.string.reminder_scheduled,
                getString(R.string.reminder_time_format, hour, minute)
            ),
            Toast.LENGTH_SHORT
        ).show()

        if (!AlarmScheduler.canScheduleExactAlarms(this)) showExactAlarmHint()
    }

    /** Mematikan pengingat: batalkan alarm + simpan statusnya. */
    private fun disableReminder() {
        prefs.setReminderEnabled(false)
        AlarmScheduler.cancelReminder(this)
        Toast.makeText(this, R.string.reminder_cancelled, Toast.LENGTH_SHORT).show()
    }

    /**
     * Membuka [MaterialTimePicker] 24 jam; jam terpilih disimpan ke preferensi dan —
     * bila pengingat sedang aktif — alarm langsung dijadwalkan ulang ke jam baru.
     */
    private fun showTimePicker() {
        val (savedHour, savedMinute) = prefs.getReminderTime()

        val picker = MaterialTimePicker.Builder()
            .setTimeFormat(TimeFormat.CLOCK_24H)
            .setHour(savedHour)
            .setMinute(savedMinute)
            .setTitleText(R.string.time_picker_title)
            .build()

        picker.addOnPositiveButtonClickListener {
            prefs.setReminderEnabled(prefs.isReminderEnabled(), picker.hour, picker.minute)
            renderReminderTime()

            // Alarm lama otomatis tergantikan (PendingIntent-nya sama, FLAG_UPDATE_CURRENT).
            if (prefs.isReminderEnabled()) enableReminder()
        }
        picker.show(supportFragmentManager, "reminder_time_picker")
    }

    /**
     * Snackbar dengan aksi menuju layar "Alarm & pengingat" milik sistem
     * (`ACTION_REQUEST_SCHEDULE_EXACT_ALARM`, tersedia sejak Android 12/API 31).
     *
     * Izin ini tidak bisa diminta lewat dialog runtime biasa — pengguna harus
     * mengaktifkannya sendiri di Settings.
     */
    private fun showExactAlarmHint() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return

        Snackbar.make(binding.root, R.string.reminder_exact_alarm_hint, Snackbar.LENGTH_LONG)
            .setAction(R.string.action_settings) {
                val intent = Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
                    data = Uri.fromParts("package", packageName, null)
                }
                runCatching { startActivity(intent) }
            }
            .show()
    }

    // ════════════════════════════════════════════════════════════════════════
    // JOB SCHEDULER — backup database otomatis
    // ════════════════════════════════════════════════════════════════════════

    /**
     * Menyiapkan switch "Backup Otomatis" dari preferensi tersimpan.
     *
     * Sekaligus **self-healing**: kalau pengguna mengaktifkan backup tapi job-nya hilang
     * dari [android.app.job.JobScheduler] (mis. aplikasi di-force stop), jadwalnya
     * dipasang ulang diam-diam agar preferensi dan kondisi nyata tidak berbeda.
     */
    private fun setupAutoBackup() {
        val enabled = prefs.isAutoBackupEnabled()
        if (enabled && !JobSchedulerHelper.isBackupScheduled(this)) {
            JobSchedulerHelper.scheduleBackupJob(this)
        }
        setAutoBackupSwitchSilently(enabled)
    }

    /** Mengubah posisi switch tanpa memicu listener-nya (lihat [setReminderSwitchSilently]). */
    private fun setAutoBackupSwitchSilently(checked: Boolean) {
        binding.switchAutoBackup.setOnCheckedChangeListener(null)
        binding.switchAutoBackup.isChecked = checked
        binding.switchAutoBackup.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) enableAutoBackup() else disableAutoBackup()
        }
    }

    /**
     * Menjadwalkan job backup periodik dan menyimpan statusnya.
     *
     * Perlu diingat saat menguji: job **tidak langsung berjalan**. Sistem menunggu
     * sampai perangkat menganggur, mengisi daya, dan terhubung WiFi — persis constraint
     * yang membuat backup ini hemat kuota dan baterai.
     */
    private fun enableAutoBackup() {
        val scheduled = JobSchedulerHelper.scheduleBackupJob(this)
        if (scheduled) {
            prefs.setAutoBackupEnabled(true)
            Toast.makeText(this, R.string.backup_scheduled, Toast.LENGTH_SHORT).show()
        } else {
            // Gagal dijadwalkan → jangan simpan status aktif, supaya preferensi tidak
            // berbohong tentang kondisi sebenarnya.
            setAutoBackupSwitchSilently(false)
            Toast.makeText(this, R.string.backup_schedule_failed, Toast.LENGTH_LONG).show()
        }
    }

    /** Membatalkan job backup yang terjadwal + simpan statusnya. */
    private fun disableAutoBackup() {
        prefs.setAutoBackupEnabled(false)
        JobSchedulerHelper.cancelBackupJob(this)
        Toast.makeText(this, R.string.backup_cancelled, Toast.LENGTH_SHORT).show()
    }

    // ════════════════════════════════════════════════════════════════════════
    // SERVICE — memulai ChatSyncService (Started Service, unbound)
    // ════════════════════════════════════════════════════════════════════════

    /**
     * Meminta izin notifikasi bila perlu, lalu menjalankan [ChatSyncService].
     *
     * Pada Android 13+ (API 33) notifikasi foreground tidak tampil tanpa izin
     * `POST_NOTIFICATIONS`, jadi izinnya diminta lebih dulu — hasilnya apa pun,
     * [startSyncService] tetap dipanggil dari callback launcher.
     */
    private fun requestSync() {
        val needsPermission = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED

        if (needsPermission) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            startSyncService()
        }
    }

    /**
     * Menjalankan [ChatSyncService] sebagai **Started Service** (bukan Bound Service).
     *
     * [ContextCompat.startForegroundService] memakai `startForegroundService()` pada
     * API 26+ dan `startService()` biasa di bawahnya. Konsekuensinya: service **wajib**
     * memanggil `startForeground()` dalam ~5 detik, kalau tidak aplikasi crash dengan
     * `ForegroundServiceDidNotStartInTimeException` — lihat `ChatSyncService.onStartCommand`.
     *
     * Setelah Intent dikirim, Activity tidak lagi terhubung ke service: layar ini boleh
     * ditutup dan sinkronisasi tetap berjalan sampai selesai. Hasilnya kembali ke UI
     * lewat broadcast [SyncCompleteReceiver.ACTION_SYNC_COMPLETE], bukan lewat [android.os.IBinder].
     */
    private fun startSyncService() {
        ContextCompat.startForegroundService(this, ChatSyncService.newIntent(this))
        Toast.makeText(this, R.string.sync_started, Toast.LENGTH_SHORT).show()
    }

    private fun setupLanguageDropdown() {
        val languages = resources.getStringArray(R.array.languages)
        val adapter = ArrayAdapter(this, R.layout.list_item_dropdown, languages)
        binding.actvLanguage.setAdapter(adapter)
        binding.actvLanguage.setText(languages[0], false)
    }

    // ════════════════════════════════════════════════════════════════════════
    // B. IMPLICIT INTENT — ACTION_SEND untuk berbagi teks promosi aplikasi
    //    Android memilih app yang bisa menangani aksi ini (tidak ada kelas tujuan
    //    yang disebutkan); createChooser memastikan dialog pemilihan selalu muncul.
    // ════════════════════════════════════════════════════════════════════════

    /**
     * Membagikan teks promosi aplikasi menggunakan Implicit Intent ACTION_SEND.
     * Sistem menampilkan dialog chooser berisi semua app yang mendukung berbagi teks
     * (WhatsApp, Telegram, Gmail, SMS, dll.) — kita tidak menentukan kelas tujuan.
     */
    private fun shareApp() {
        // Buat Implicit Intent: aksi = ACTION_SEND, tipe data = text/plain
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"                                               // filter untuk teks
            putExtra(Intent.EXTRA_SUBJECT, getString(R.string.share_subject)) // subjek (email)
            putExtra(Intent.EXTRA_TEXT,    getString(R.string.share_text))    // isi pesan promosi
        }
        // createChooser memunculkan dialog setiap kali (tidak "remember" pilihan user)
        startActivity(Intent.createChooser(shareIntent, getString(R.string.share_chooser_title)))
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressedDispatcher.onBackPressed()
        return true
    }

    /** Slide-in dari kiri / slide-out ke kanan saat kembali ke MainActivity. */
    override fun finish() {
        super.finish()
        @Suppress("DEPRECATION")
        overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right)
    }
}
