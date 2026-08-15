package com.smartai.assistant.utils

import android.view.View
import android.widget.Toast
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import androidx.fragment.app.Fragment

// TODO: Add commonly used extension functions

fun View.visible() { visibility = View.VISIBLE }
fun View.gone() { visibility = View.GONE }
fun View.invisible() { visibility = View.INVISIBLE }

/**
 * Menambahkan padding sebesar area bilah sistem (status bar / navigation bar) pada View ini.
 *
 * Dibutuhkan sejak aplikasi tampil **edge-to-edge**: konten menggambar sampai ke tepi layar,
 * jadi toolbar bisa tertimpa status bar dan tombol bawah tertimpa navigation bar kalau
 * inset-nya tidak diteruskan. Sejak Android 15 (targetSdk 35) edge-to-edge dipaksakan
 * sistem, sehingga penanganan ini bukan lagi opsional.
 *
 * Padding **ditambahkan** ke padding asli View (bukan menimpanya), dan padding asli itu
 * disimpan sekali di awal — supaya nilainya tidak menumpuk setiap kali inset dikirim ulang
 * (mis. saat rotasi layar atau keyboard muncul).
 *
 * @param top Terapkan inset atas (status bar) — untuk toolbar/app bar.
 * @param bottom Terapkan inset bawah (navigation bar) — untuk elemen paling bawah.
 * @param ime Ikut sertakan tinggi keyboard pada inset bawah — untuk baris input chat,
 *   agar kolom ketik terdorong ke atas keyboard alih-alih tertutup.
 */
fun View.applySystemBarInsets(
    top: Boolean = false,
    bottom: Boolean = false,
    ime: Boolean = false
) {
    val initialTop = paddingTop
    val initialBottom = paddingBottom

    ViewCompat.setOnApplyWindowInsetsListener(this) { view, windowInsets ->
        val bars = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars())
        val imeInset = if (ime) {
            windowInsets.getInsets(WindowInsetsCompat.Type.ime()).bottom
        } else {
            0
        }

        view.updatePadding(
            top = if (top) initialTop + bars.top else initialTop,
            // Saat keyboard tampil, tingginya sudah mencakup area navigation bar —
            // ambil yang terbesar agar tidak dihitung dua kali.
            bottom = if (bottom || ime) initialBottom + maxOf(bars.bottom, imeInset) else initialBottom
        )

        // Inset diteruskan apa adanya supaya View lain di pohon yang sama tetap menerimanya.
        windowInsets
    }
}

fun Fragment.showToast(message: String) {
    Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
}
