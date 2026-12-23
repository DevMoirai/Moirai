package com.moirai.moirai.servis;

import java.util.Locale;

/**
 * Bütün giriş sınırları tek yerde. Servisler veriyi kaydetmeden önce buradaki kontrolleri çağırır,
 * kural bozulursa IslemHatasi fırlar ve mesaj ekranda/webde gösterilir.
 * Dosyadan yükleme (dosyadanEkle) bu kontrollerden geçmez, çünkü dosya bizim yazdığımız veridir.
 */
public final class Kurallar {

    // Öğrenci
    public static final int AD_EN_AZ = 2;
    public static final int AD_EN_COK = 30;
    public static final int BOLUM_EN_COK = 50;

    // Ders
    public static final int DERS_ADI_EN_AZ = 3;
    public static final int DERS_ADI_EN_COK = 60;
    public static final int KREDI_EN_AZ = 1;
    public static final int KREDI_EN_COK = 10;

    // Şube: kontenjan ve ders saatleri (dakika cinsinden)
    public static final int KONTENJAN_EN_AZ = 1;
    public static final int KONTENJAN_EN_COK = 200;
    public static final int GUN_BASLANGICI = 8 * 60;   // 08:00
    public static final int GUN_BITISI = 22 * 60;      // 22:00
    public static final int DERS_SURESI_EN_AZ = 30;    // dakika
    public static final int DERS_SURESI_EN_COK = 4 * 60;

    // Dönem: "2026-GUZ", "2026-BAHAR", "2026-YAZ"
    public static final int YIL_EN_AZ = 2020;
    public static final int YIL_EN_COK = 2030;

    // Not
    public static final int PUAN_EN_AZ = 0;
    public static final int PUAN_EN_COK = 100;

    private Kurallar() {
    }

    /** Boş olmamalı, ';' içermemeli (dosyada alan ayırıcı), uzunluğu sınırlar içinde olmalı. */
    public static String metin(String deger, String alan, int enAz, int enCok) {
        if (deger == null || deger.isBlank()) {
            throw new IslemHatasi(alan + " boş olamaz");
        }
        String s = deger.trim();
        if (s.contains(";")) {
            throw new IslemHatasi(alan + " içinde ';' olamaz");
        }
        if (s.length() < enAz || s.length() > enCok) {
            throw new IslemHatasi(alan + " " + enAz + " ile " + enCok + " karakter arasında olmalı");
        }
        return s;
    }

    /** Ad, soyad, bölüm gibi alanlar: sadece harf, boşluk, kesme ve tire. "Ali3" kabul edilmez. */
    public static String isim(String deger, String alan, int enAz, int enCok) {
        String s = metin(deger, alan, enAz, enCok);
        if (!s.matches("[\\p{L}][\\p{L} '\\-]*")) {
            throw new IslemHatasi(alan + " sadece harflerden oluşmalı");
        }
        return s;
    }

    /** Sayı sınır içinde mi? Örnek: aralik(puan, 0, 100, "Puan"). */
    public static void aralik(int deger, int enAz, int enCok, String alan) {
        if (deger < enAz || deger > enCok) {
            throw new IslemHatasi(alan + " " + enAz + " ile " + enCok + " arasında olmalı");
        }
    }

    /** "2026-guz " → "2026-GUZ". Yıl 2020-2030, dönem GUZ, BAHAR ya da YAZ olmalı. */
    public static String donem(String donem) {
        if (donem == null || donem.isBlank()) {
            throw new IslemHatasi("Dönem boş olamaz");
        }
        String d = donem.trim().toUpperCase(Locale.ROOT);
        if (!d.matches("[0-9]{4}-(GUZ|BAHAR|YAZ)")) {
            throw new IslemHatasi("Dönem 2026-GUZ, 2026-BAHAR ya da 2026-YAZ biçiminde olmalı");
        }
        int yil = Integer.parseInt(d.substring(0, 4));
        if (yil < YIL_EN_AZ || yil > YIL_EN_COK) {
            throw new IslemHatasi("Dönem yılı " + YIL_EN_AZ + " ile " + YIL_EN_COK + " arasında olmalı");
        }
        return d;
    }

    /** "09:30" → 570. Saat 00-23, dakika 00-59 olmalı. */
    public static int saat(String saat, String alan) {
        if (saat == null || !saat.trim().matches("[0-9]{2}:[0-9]{2}")) {
            throw new IslemHatasi(alan + " saati 10:30 biçiminde olmalı");
        }
        String s = saat.trim();
        int sa = Integer.parseInt(s.substring(0, 2));
        int dk = Integer.parseInt(s.substring(3));
        if (sa > 23 || dk > 59) {
            throw new IslemHatasi(alan + " saati geçersiz: " + s);
        }
        return sa * 60 + dk;
    }

    /** Ders/şube kodlarını tek biçime getirir: boşluksuz, büyük harf. */
    public static String kod(String kod) {
        return kod == null ? null : kod.trim().toUpperCase(Locale.ROOT);
    }
}
