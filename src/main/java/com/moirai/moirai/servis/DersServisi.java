package com.moirai.moirai.servis;

import com.moirai.moirai.model.Ders;
import com.moirai.moirai.veriyapilari.Graf;
import com.moirai.moirai.veriyapilari.HashTablosu;

/**
 * Ders işlemleri (ilk sürüm).
 * Diğer üyelerin kullandığı bul ve onKosullariGetir hazır.
 * NOT: VeriDeposu main'e gelince dersler ve onKosulGrafi oraya taşınacak.
 */
public final class DersServisi {

    private static final HashTablosu<Ders> dersler = new HashTablosu<>();
    private static final Graf onKosulGrafi = new Graf(16);

    private DersServisi() {
        // Bütün metotlar static, nesne oluşturulmaz.
    }

    /** Kodu verilen dersi döner, yoksa null. Ortalama O(1) */
    public static Ders bul(String kod) {
        return dersler.bul(kod);
    }

    /** Dersin doğrudan ön koşullarının kodları. Ders yoksa boş dizi. O(V + E) */
    public static String[] onKosullariGetir(String dersKod) {
        return onKosulGrafi.onKosullariGetir(dersKod);
    }

    /** Dosyadan okunan dersi kontrol yapmadan ekler (açılışta kullanılır). */
    public static void dosyadanEkle(Ders d) {
        dersler.ekle(d.getKod(), d);
        onKosulGrafi.dersEkle(d.getKod());
    }

    /** Dosyadan okunan ön koşulu kontrol yapmadan ekler. onKosul → ders */
    public static void dosyadanOnKosulEkle(String onKosul, String ders) {
        onKosulGrafi.kenarEkle(onKosul, ders);
    }
}