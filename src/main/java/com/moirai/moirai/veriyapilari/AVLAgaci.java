package com.moirai.moirai.veriyapilari;

import com.moirai.moirai.model.Ogrenci;

/** Öğrencileri numaraya göre sıralı tutan dengeli ağaç. Ekle, sil, bul: O(log n) */
public class AVLAgaci {

    private static class AVLDugumu {
        Ogrenci veri;
        AVLDugumu sol;
        AVLDugumu sag;
        int yukseklik = 1;

        AVLDugumu(Ogrenci veri) {
            this.veri = veri;
        }
    }

    private AVLDugumu kok;
    private int boyut = 0;

    /** Aynı numara zaten varsa eklemez ve false döner. */
    public boolean ekle(Ogrenci o) {
        if (bul(o.getNo()) != null) {
            return false;
        }
        kok = ekle(kok, o);
        boyut++;
        return true;
    }

    private AVLDugumu ekle(AVLDugumu d, Ogrenci o) {
        if (d == null) {
            return new AVLDugumu(o);
        }
        if (o.getNo().compareTo(d.veri.getNo()) < 0) {
            d.sol = ekle(d.sol, o);
        } else {
            d.sag = ekle(d.sag, o);
        }
        return dengele(d);
    }

    /** Numara yoksa false döner. */
    public boolean sil(String no) {
        if (bul(no) == null) {
            return false;
        }
        kok = sil(kok, no);
        boyut--;
        return true;
    }

    private AVLDugumu sil(AVLDugumu d, String no) {
        int fark = no.compareTo(d.veri.getNo());
        if (fark < 0) {
            d.sol = sil(d.sol, no);
        } else if (fark > 0) {
            d.sag = sil(d.sag, no);
        } else if (d.sol == null) {
            return d.sag;
        } else if (d.sag == null) {
            return d.sol;
        } else {
            // İki çocuk var: sağ alt ağacın en küçüğü buraya gelir, eski yerinden silinir.
            AVLDugumu enKucuk = d.sag;
            while (enKucuk.sol != null) {
                enKucuk = enKucuk.sol;
            }
            d.veri = enKucuk.veri;
            d.sag = sil(d.sag, enKucuk.veri.getNo());
        }
        return dengele(d);
    }

    /** Numara yoksa null döner. */
    public Ogrenci bul(String no) {
        AVLDugumu gezen = kok;
        while (gezen != null) {
            int fark = no.compareTo(gezen.veri.getNo());
            if (fark == 0) {
                return gezen.veri;
            }
            gezen = fark < 0 ? gezen.sol : gezen.sag;
        }
        return null;
    }

    public int yukseklik() {
        return yukseklik(kok);
    }

    private int yukseklik(AVLDugumu d) {
        return d == null ? 0 : d.yukseklik;
    }

    private int dengeFaktoru(AVLDugumu d) {
        return yukseklik(d.sol) - yukseklik(d.sag);
    }

    private void yukseklikGuncelle(AVLDugumu d) {
        d.yukseklik = 1 + Math.max(yukseklik(d.sol), yukseklik(d.sag));
    }

    /** Yüksekliği günceller, denge bozulduysa döndürür ve alt ağacın yeni kökünü döner. */
    private AVLDugumu dengele(AVLDugumu d) {
        yukseklikGuncelle(d);
        int denge = dengeFaktoru(d);
        if (denge > 1) {
            if (dengeFaktoru(d.sol) < 0) {
                d.sol = solaDondur(d.sol); // LR
            }
            return sagaDondur(d); // LL
        }
        if (denge < -1) {
            if (dengeFaktoru(d.sag) > 0) {
                d.sag = sagaDondur(d.sag); // RL
            }
            return solaDondur(d); // RR
        }
        return d;
    }

    private AVLDugumu sagaDondur(AVLDugumu y) {
        AVLDugumu x = y.sol;
        y.sol = x.sag;
        x.sag = y;
        yukseklikGuncelle(y); // önce alttaki
        yukseklikGuncelle(x);
        return x;
    }

    private AVLDugumu solaDondur(AVLDugumu x) {
        AVLDugumu y = x.sag;
        x.sag = y.sol;
        y.sol = x;
        yukseklikGuncelle(x); // önce alttaki
        yukseklikGuncelle(y);
        return y;
    }

    /** Öğrencileri numara sırasıyla diziye koyar (in-order gezinme). O(n) */
    Ogrenci[] siraliDizi() {
        Ogrenci[] dizi = new Ogrenci[boyut];
        doldur(kok, dizi, 0);
        return dizi;
    }

    /** sol, kök, sağ sırasıyla yazar; sıradaki boş indeksi döner. */
    private int doldur(AVLDugumu d, Ogrenci[] dizi, int i) {
        if (d == null) {
            return i;
        }
        i = doldur(d.sol, dizi, i);
        dizi[i++] = d.veri;
        return doldur(d.sag, dizi, i);
    }

    // BagliListe (Zelal) main'e girince yorumdan çıkar:
    // public BagliListe<Ogrenci> siraliListe() {
    //     BagliListe<Ogrenci> liste = new BagliListe<>();
    //     for (Ogrenci o : siraliDizi()) {
    //         liste.ekle(o);
    //     }
    //     return liste;
    // }
}
