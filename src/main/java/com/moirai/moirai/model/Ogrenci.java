package com.moirai.moirai.model;

/**
 * Bir öğrenciyi temsil eder. Dosyadaki satır biçimi: no;ad;soyad;bolum;sinif
 * GNO dosyaya yazılmaz, NotServisi notlardan hesaplayıp setGno ile koyar.
 */
public class Ogrenci {
    private final String no; // anahtar: hash tablosu ve AVL bunu kullanır, değişmez
    private String ad;
    private String soyad;
    private String bolum;
    private int sinif;
    private double gno;

    public Ogrenci(String no, String ad, String soyad, String bolum, int sinif) {
        this.no = no;
        this.ad = ad;
        this.soyad = soyad;
        this.bolum = bolum;
        this.sinif = sinif;
    }

    // TableView PropertyValueFactory("no") -> getNo() gibi bu isimleri çağırır.
    public String getNo() { return no; }
    public String getAd() { return ad; }
    public String getSoyad() { return soyad; }
    public String getBolum() { return bolum; }
    public int getSinif() { return sinif; }
    public double getGno() { return gno; }

    public void setAd(String ad) { this.ad = ad; }
    public void setSoyad(String soyad) { this.soyad = soyad; }
    public void setBolum(String bolum) { this.bolum = bolum; }
    public void setSinif(int sinif) { this.sinif = sinif; }
    public void setGno(double gno) { this.gno = gno; }

    /** "2026001;Ali;Yilmaz;Bilgisayar;3" gibi bir satırdan Ogrenci oluşturur. */
    public static Ogrenci satirdanOku(String satir) {
        if (satir == null) {
            throw new IllegalArgumentException("Öğrenci satırı boş olamaz.");
        }
        String[] p = satir.split(";");
        if (p.length != 5) {
            throw new IllegalArgumentException("Hatalı öğrenci satırı: " + satir);
        }
        try {
            return new Ogrenci(p[0].trim(), p[1].trim(), p[2].trim(), p[3].trim(),
                    Integer.parseInt(p[4].trim()));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Sınıf sayı olmalı: " + satir);
        }
    }

    /** Öğrenciyi dosyaya yazılacak satıra çevirir (GNO yazılmaz). */
    public String satiraCevir() {
        return no + ";" + ad + ";" + soyad + ";" + bolum + ";" + sinif;
    }

    @Override
    public String toString() {
        return no + " - " + ad + " " + soyad;
    }
}
