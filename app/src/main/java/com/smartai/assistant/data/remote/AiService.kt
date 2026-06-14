package com.smartai.assistant.data.remote

import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Layanan AI berbasis rule (offline).
 *
 * Mencocokkan input pengguna dengan daftar keyword dan mengembalikan respons
 * yang sesuai. Tidak memerlukan koneksi internet.
 *
 * Delay 800ms disertakan untuk mensimulasikan waktu "berpikir" AI sehingga
 * UX terasa lebih natural. Ganti implementasi ini dengan panggilan API nyata
 * (misal Claude API) saat siap untuk production.
 *
 * ## Cara menambah rule baru
 * Tambahkan blok `q.containsAny(...)` baru di dalam fungsi [findResponse].
 * Urutan `when` penting — blok pertama yang cocok akan digunakan.
 */
class AiService {

    companion object {
        /** Simulasi delay "AI sedang berpikir" dalam milliseconds. */
        private const val THINKING_DELAY_MS = 800L
    }

    /**
     * Mengembalikan respons AI untuk input teks pengguna.
     *
     * Fungsi `suspend` — harus dipanggil dari coroutine.
     * Delay internal mensimulasikan latency jaringan / waktu inferensi model.
     *
     * @param input Teks yang diketik pengguna.
     * @return String respons AI yang siap ditampilkan di bubble chat.
     */
    suspend fun getResponse(input: String): String {
        delay(THINKING_DELAY_MS)
        return findResponse(input.lowercase(Locale.getDefault()).trim())
    }

    /**
     * Mencocokkan query ke aturan keyword dan mengembalikan respons yang sesuai.
     * Menggunakan `when` expression untuk keterbacaan.
     *
     * @param q Input yang sudah di-lowercase dan di-trim.
     */
    private fun findResponse(q: String): String = when {

        // ── Salam & Sapaan ───────────────────────────────────────────────
        q.containsAny("halo", "hai", "hi", "hello", "hey", "hei") ->
            "Halo! Saya SmartAI, asisten AI Anda. 😊 Ada yang bisa saya bantu hari ini?"

        q.containsAny("selamat pagi", "pagi nih", "good morning") ->
            "Selamat pagi! ☀️ Semoga hari Anda menyenangkan dan penuh produktivitas!"

        q.containsAny("selamat siang", "good afternoon") ->
            "Selamat siang! 🌤️ Jangan lupa makan siang dan istirahat sejenak ya!"

        q.containsAny("selamat malam", "good night", "good evening") ->
            "Selamat malam! 🌙 Semoga istirahat Anda malam ini berkualitas."

        q.containsAny("apa kabar", "gimana kabar", "bagaimana kabar") ->
            "Saya selalu siap dan bersemangat melayani Anda! 😄 Bagaimana dengan Anda hari ini?"

        // ── Identitas AI ─────────────────────────────────────────────────
        q.containsAny("siapa kamu", "kamu siapa", "nama kamu", "nama anda",
                      "siapa anda", "kamu itu apa") ->
            "Nama saya SmartAI Assistant — asisten kecerdasan buatan yang dikembangkan " +
            "untuk membantu Anda kapan saja! 🤖"

        q.containsAny("bisa apa", "kemampuan", "fitur kamu", "kamu bisa apa") ->
            "Saya bisa:\n" +
            "• Menjawab pertanyaan umum\n" +
            "• Bercerita tentang teknologi & sains\n" +
            "• Membantu brainstorming ide\n" +
            "• Menemani ngobrol & diskusi\n" +
            "• ...dan masih banyak lagi! 🚀\n\n" +
            "Coba tanyakan apa saja!"

        // ── Waktu & Tanggal (Dinamis) ────────────────────────────────────
        q.containsAny("jam berapa", "pukul berapa", "waktu sekarang", "sekarang jam") ->
            "Sekarang pukul ${currentTime()} WIB. ⏰"

        q.containsAny("tanggal berapa", "hari ini tanggal", "hari apa", "tanggal hari ini") ->
            "Hari ini ${currentDate()}. 📅"

        // ── Cuaca ────────────────────────────────────────────────────────
        q.containsAny("cuaca", "hujan", "panas", "mendung", "cerah") ->
            "Maaf, saya belum terhubung ke data cuaca real-time. ☁️\n" +
            "Untuk info cuaca terkini, cek BMKG (bmkg.go.id) atau buka aplikasi cuaca " +
            "di perangkat Anda!"

        // ── Teknologi ────────────────────────────────────────────────────
        q.containsAny("android", "kotlin") ->
            "Android adalah OS mobile berbasis Linux dari Google. 📱\n" +
            "Aplikasi ini dibangun dengan Kotlin — bahasa resmi Android yang modern, " +
            "ringkas, dan null-safe. Kotlin 100% interoperable dengan Java!"

        q.containsAny("ai", "kecerdasan buatan", "artificial intelligence", "machine learning",
                      "deep learning") ->
            "AI (Artificial Intelligence) adalah teknologi yang memungkinkan komputer belajar " +
            "dari data dan membuat keputusan layaknya manusia. 🧠\n" +
            "Saya sendiri adalah contoh rule-based AI yang sederhana!"

        q.containsAny("programming", "koding", "coding", "belajar program", "belajar coding") ->
            "Programming itu seru! 💻\n" +
            "Tips untuk pemula:\n" +
            "• Mulai dengan Python atau Kotlin\n" +
            "• Latihan 30 menit/hari lebih efektif dari marathon sesekali\n" +
            "• Buat proyek nyata secepat mungkin\n" +
            "• Jangan takut error — itu bagian dari proses belajar!"

        q.containsAny("internet", "wifi", "jaringan", "koneksi") ->
            "Internet adalah jaringan global yang menghubungkan miliaran perangkat. 🌐\n" +
            "Pastikan koneksi Anda stabil untuk pengalaman terbaik menggunakan SmartAI!"

        // ── Pengetahuan Umum ─────────────────────────────────────────────
        q.containsAny("indonesia", "nusantara", "ibu kota") ->
            "Indonesia adalah negara kepulauan terbesar di dunia! 🇮🇩\n" +
            "• 17.000+ pulau\n" +
            "• 270 juta penduduk\n" +
            "• 714 bahasa daerah\n" +
            "• Ibu kota baru: Nusantara (Kalimantan Timur)"

        q.containsAny("matematika", "hitung", "kalkulator") ->
            "Untuk perhitungan matematis kompleks, saya sarankan menggunakan kalkulator " +
            "bawaan perangkat Anda. 🧮 Tapi untuk konsep matematika, saya siap membantu!"

        // ── Percakapan & Emosi ───────────────────────────────────────────
        q.containsAny("terima kasih", "makasih", "thanks", "thx", "tengkyu") ->
            "Sama-sama! 🙏 Senang bisa membantu. Jangan segan untuk bertanya lagi ya!"

        q.containsAny("tolong", "bantuan", "help", "bantu saya", "butuh bantuan") ->
            "Tentu, saya siap membantu! 💪 Ceritakan apa yang Anda butuhkan."

        q.containsAny("lapar", "makan siang", "makan malam", "kuliner", "makanan enak") ->
            "Wah, bicara makanan saya jadi iri! 😄\n" +
            "Indonesia punya kuliner lezat dari Sabang sampai Merauke. " +
            "Sedang ingin makan apa hari ini?"

        q.containsAny("bosan", "boring", "jenuh", "gabut") ->
            "Jangan bosan! 🎯 Coba:\n" +
            "• Pelajari skill baru (coding, desain, bahasa asing)\n" +
            "• Baca buku atau artikel menarik\n" +
            "• Jalan-jalan sebentar untuk refresh pikiran\n" +
            "Otak butuh variasi untuk tetap segar!"

        q.containsAny("motivasi", "semangat", "down", "sedih", "lelah", "stress") ->
            "Ingat: setiap langkah kecil tetap membawa Anda maju. 💪\n" +
            "Masalah hari ini adalah cerita sukses di masa depan.\n" +
            "Anda lebih kuat dari yang Anda kira. Semangat! ✨"

        // ── Perpisahan ───────────────────────────────────────────────────
        q.containsAny("bye", "sampai jumpa", "dadah", "selamat tinggal", "pamit", "dah") ->
            "Sampai jumpa! 👋 Jangan segan kembali jika butuh bantuan. " +
            "Selamat beraktivitas dan semoga hari Anda menyenangkan!"

        // ── Default ───────────────────────────────────────────────────────
        else ->
            "Hmm, saya belum memahami pertanyaan itu sepenuhnya. 🤔\n" +
            "Bisakah Anda jelaskan lebih detail? Atau coba kata kunci seperti:\n" +
            "\"halo\", \"jam berapa\", \"android\", \"motivasi\", dll."
    }

    // ── Helper extensions (member extension — hanya callable di dalam kelas ini) ──

    /** Mengecek apakah String mengandung salah satu dari keyword yang diberikan. */
    private fun String.containsAny(vararg keywords: String): Boolean =
        keywords.any { keyword -> this.contains(keyword) }

    /** Mengembalikan waktu saat ini dalam format HH:mm. */
    private fun currentTime(): String =
        SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())

    /** Mengembalikan tanggal hari ini dalam format Bahasa Indonesia. */
    private fun currentDate(): String =
        SimpleDateFormat("EEEE, dd MMMM yyyy", Locale("id", "ID")).format(Date())
}
