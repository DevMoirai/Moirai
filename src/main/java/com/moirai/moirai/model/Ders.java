package com.moirai.moirai.model;
import java.util.Locale;

/** Bir dersi temsil eder. Dosyadaki satır biçimi: kod;ad;kredi;yariyil */
public class Ders {
    private final String kod;
    private String ad;
    private int kredi;
    private int yariyil;

    public Ders(String kod, String ad, int kredi, int yariyil) {
        // Kod her zaman büyük harf: "bm201" ile "BM201" aynı ders olsun
        this.kod = kod == null ? null : kod.trim().toUpperCase(Locale.ROOT);
        this.ad = ad;
        this.kredi = kredi;
        this.yariyil = yariyil;
    }

    public String getKod() { return kod; }
    public String getAd() { return ad; }
    public int getKredi() { return kredi; }
    public int getYariyil() { return yariyil; }

    public void setAd(String ad) { this.ad = ad; }
    public void setKredi(int kredi) { this.kredi = kredi; }
    public void setYariyil(int yariyil) { this.yariyil = yariyil; }

    /** "BM201;Veri Yapilari;5;3" gibi bir satırdan Ders oluşturur. */
    public static Ders satirdanOku(String satir) {
        if (satir == null) {
            throw new IllegalArgumentException("Ders satırı boş olamaz.");
        }
        String[] parcalar = satir.split(";");
        if (parcalar.length != 4) {
            throw new IllegalArgumentException("Ders satırı 4 alan içermeli: " + satir);
        }
        try {
            String kod = parcalar[0].trim();
            String ad = parcalar[1].trim();
            int kredi = Integer.parseInt(parcalar[2].trim());
            int yariyil = Integer.parseInt(parcalar[3].trim());
            return new Ders(kod, ad, kredi, yariyil);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Kredi ve yarıyıl sayı olmalı: " + satir);
        }
    }

    /** Dersi dosyaya yazılacak satıra çevirir. */
    public String satiraCevir() {
        return kod + ";" + ad + ";" + kredi + ";" + yariyil;
    }

    @Override
    public String toString() {
        return kod + " - " + ad;
    }
}