package com.smartai.assistant.utils;

@kotlin.Metadata(mv = {1, 9, 0}, k = 2, xi = 48, d1 = {"\u0000\"\n\u0000\n\u0002\u0010\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0002\u001a(\u0010\u0000\u001a\u00020\u0001*\u00020\u00022\b\b\u0002\u0010\u0003\u001a\u00020\u00042\b\b\u0002\u0010\u0005\u001a\u00020\u00042\b\b\u0002\u0010\u0006\u001a\u00020\u0004\u001a\n\u0010\u0007\u001a\u00020\u0001*\u00020\u0002\u001a\n\u0010\b\u001a\u00020\u0001*\u00020\u0002\u001a\u0012\u0010\t\u001a\u00020\u0001*\u00020\n2\u0006\u0010\u000b\u001a\u00020\f\u001a\n\u0010\r\u001a\u00020\u0001*\u00020\u0002\u00a8\u0006\u000e"}, d2 = {"applySystemBarInsets", "", "Landroid/view/View;", "top", "", "bottom", "ime", "gone", "invisible", "showToast", "Landroidx/fragment/app/Fragment;", "message", "", "visible", "app_debug"})
public final class ExtensionsKt {
    
    public static final void visible(@org.jetbrains.annotations.NotNull()
    android.view.View $this$visible) {
    }
    
    public static final void gone(@org.jetbrains.annotations.NotNull()
    android.view.View $this$gone) {
    }
    
    public static final void invisible(@org.jetbrains.annotations.NotNull()
    android.view.View $this$invisible) {
    }
    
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
     *  agar kolom ketik terdorong ke atas keyboard alih-alih tertutup.
     */
    public static final void applySystemBarInsets(@org.jetbrains.annotations.NotNull()
    android.view.View $this$applySystemBarInsets, boolean top, boolean bottom, boolean ime) {
    }
    
    public static final void showToast(@org.jetbrains.annotations.NotNull()
    androidx.fragment.app.Fragment $this$showToast, @org.jetbrains.annotations.NotNull()
    java.lang.String message) {
    }
}