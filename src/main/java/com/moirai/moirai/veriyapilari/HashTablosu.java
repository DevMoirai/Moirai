package com.moirai.moirai.veriyapilari;


public class HashTablosu<D> {

    private static final double YUK_FAKTORU = 0.75;

    private static class Dugum<D> {
        String anahtar;
        D deger;
        Dugum<D> sonraki;

        Dugum(String anahtar, D deger) {
            this.anahtar = anahtar;
            this.deger = deger;
        }
    }

    private Dugum<D>[] tablo;
    private int boyut = 0;

    public HashTablosu() {
        this(16);
    }

    @SuppressWarnings("unchecked")
    public HashTablosu(int kapasite) {
        if (kapasite < 1) {
            kapasite = 1; // 0 kapasitede indeksBul'daki % 0 hata verir
        }
        tablo = (Dugum<D>[]) new Dugum[kapasite];
    }

    private int indeksBul(String anahtar) {
        return indeksBul(anahtar, tablo.length);
    }

    /** Verilen kapasiteye göre indeks; buyut() yeni dizi için bunu kullanır. */
    private int indeksBul(String anahtar, int kapasite) {
        int toplam = 0;
        for (int i = 0; i < anahtar.length(); i++) {
            toplam = toplam * 31 + anahtar.charAt(i);
        }
        int indeks = toplam % kapasite;
        if (indeks < 0) {
            indeks += kapasite; // int taşarsa toplam negatif olabilir
        }
        return indeks;
    }

    /** Anahtar zaten varsa eklemez ve false döner. */
    public boolean ekle(String anahtar, D deger) {
        if (varMi(anahtar)) {
            return false;
        }
        if (boyut + 1 > tablo.length * YUK_FAKTORU) {
            buyut();
        }
        int i = indeksBul(anahtar);
        Dugum<D> yeni = new Dugum<>(anahtar, deger);
        yeni.sonraki = tablo[i];
        tablo[i] = yeni;
        boyut++;
        return true;
    }

    /** Değeri döner, anahtar yoksa null döner. */
    public D bul(String anahtar) {
        Dugum<D> gezen = tablo[indeksBul(anahtar)];
        while (gezen != null) {
            if (gezen.anahtar.equals(anahtar)) {
                return gezen.deger;
            }
            gezen = gezen.sonraki;
        }
        return null;
    }

    /** Anahtar varsa değerini değiştirir ve true döner, yoksa false. */
    public boolean guncelle(String anahtar, D yeniDeger) {
        Dugum<D> gezen = tablo[indeksBul(anahtar)];
        while (gezen != null) {
            if (gezen.anahtar.equals(anahtar)) {
                gezen.deger = yeniDeger;
                return true;
            }
            gezen = gezen.sonraki;
        }
        return false;
    }

    public boolean varMi(String anahtar) {
        return bul(anahtar) != null;
    }

    public boolean sil(String anahtar) {
        int i = indeksBul(anahtar);
        Dugum<D> onceki = null;
        Dugum<D> gezen = tablo[i];
        while (gezen != null) {
            if (gezen.anahtar.equals(anahtar)) {
                if (onceki == null) {
                    tablo[i] = gezen.sonraki;
                } else {
                    onceki.sonraki = gezen.sonraki;
                }
                boyut--;
                return true;
            }
            onceki = gezen;
            gezen = gezen.sonraki;
        }
        return false;
    }

    public int getBoyut() {
        return boyut;
    }


    @SuppressWarnings("unchecked")
    private void buyut() {
        Dugum<D>[] yeniTablo = (Dugum<D>[]) new Dugum[tablo.length * 2];
        for (Dugum<D> kova : tablo) {
            Dugum<D> gezen = kova;
            while (gezen != null) {
                Dugum<D> sonraki = gezen.sonraki; // bağı koparmadan önce sakla
                int i = indeksBul(gezen.anahtar, yeniTablo.length);
                gezen.sonraki = yeniTablo[i];
                yeniTablo[i] = gezen;
                gezen = sonraki;
            }
        }
        tablo = yeniTablo;
    }

    // BagliListe (Zelal) main'e girince yorumdan çıkar:
    // public BagliListe<D> tumDegerler() {
    //     BagliListe<D> liste = new BagliListe<>();
    //     for (Dugum<D> kova : tablo) {
    //         for (Dugum<D> gezen = kova; gezen != null; gezen = gezen.sonraki) {
    //             liste.ekle(gezen.deger);
    //         }
    //     }
    //     return liste;
    // }
}
