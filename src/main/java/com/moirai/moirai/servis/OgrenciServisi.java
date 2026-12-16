package com.moirai.moirai.servis;

import com.moirai.moirai.model.Ogrenci;
import com.moirai.moirai.veriyapilari.AVLAgaci;
import com.moirai.moirai.veriyapilari.HashTablosu;

/**
 * Öğrenci işlemleri (ilk sürüm).
 * Diğer üyelerin kullandığı bul ve dosyadanEkle hazır.
 * NOT: VeriDeposu main'e gelince ogrenciler ve ogrenciAgaci oradan kullanılacak.
 */
public final class OgrenciServisi {

    private static final HashTablosu<Ogrenci> ogrenciler = new HashTablosu<>();
    private static final AVLAgaci ogrenciAgaci = new AVLAgaci();

    private OgrenciServisi() {
        // Bütün metotlar static, nesne oluşturulmaz.
    }

    /** Numarası verilen öğrenciyi döner, yoksa null. Ortalama O(1) */
    public static Ogrenci bul(String no) {
        return ogrenciler.bul(no);
    }

    /** Dosyadan okunan öğrenciyi kontrol yapmadan ekler (açılışta kullanılır). */
    public static void dosyadanEkle(Ogrenci o) {
        ogrenciler.ekle(o.getNo(), o);
        ogrenciAgaci.ekle(o);
    }
}
