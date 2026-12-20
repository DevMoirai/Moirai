package com.moirai.moirai.servis;

import com.moirai.moirai.model.Ogrenci;
import com.moirai.moirai.veriyapilari.BagliListe;
import com.moirai.moirai.veriyapilari.MergeSort;
import com.moirai.moirai.veriyapilari.OncelikKuyrugu;
import java.text.Collator;
import java.util.Comparator;
import java.util.Locale;

/** Öğrenci işlemleri. Her öğrenci hem hash tablosunda hem AVL ağacında durur. */
public final class OgrenciServisi {

    private static final Locale TR = Locale.forLanguageTag("tr");
    private static final double RISK_SINIRI = 2.00;

    private OgrenciServisi() {
        // Bütün metotlar static, nesne oluşturulmaz.
    }

    public static void ekle(Ogrenci o) {
        kontrolEt(o);
        VeriDeposu d = VeriDeposu.al();
        if (d.ogrenciler.varMi(o.getNo())) {
            throw new IslemHatasi("Bu numarayla öğrenci zaten var");
        }
        dosyadanEkle(o);
        d.degistiIsaretle();
    }

    /** Öğrenciyi ve notlarını siler. */
    public static void sil(String no) {
        VeriDeposu d = VeriDeposu.al();
        if (!d.ogrenciler.varMi(no)) {
            throw new IslemHatasi("Öğrenci bulunamadı: " + no);
        }
        // TODO: KayitServisi (Üye 3) main'e gelince aç:
        // KayitServisi.ogrenciKayitlariniSil(no);
        NotServisi.ogrenciNotlariniSil(no);
        d.ogrenciler.sil(no);
        d.ogrenciAgaci.sil(no);
        d.degistiIsaretle();
    }

    /** Numara değişmez, diğer alanlar değişir. */
    public static void guncelle(Ogrenci o) {
        kontrolEt(o);
        VeriDeposu d = VeriDeposu.al();
        Ogrenci eski = d.ogrenciler.bul(o.getNo());
        if (eski == null) {
            throw new IslemHatasi("Öğrenci bulunamadı: " + o.getNo());
        }
        o.setGno(eski.getGno()); // formdan gelen nesnede GNO 0'dır, kaybolmasın
        d.ogrenciler.guncelle(o.getNo(), o);
        d.ogrenciAgaci.sil(o.getNo());
        d.ogrenciAgaci.ekle(o);
        d.degistiIsaretle();
    }

    /** Numarası verilen öğrenciyi döner, yoksa null. Ortalama O(1) */
    public static Ogrenci bul(String no) {
        return VeriDeposu.al().ogrenciler.bul(no);
    }

    /** Bütün öğrenciler, numaraya göre sıralı. O(n) */
    public static BagliListe<Ogrenci> tumu() {
        return VeriDeposu.al().ogrenciAgaci.siraliListe();
    }

    /** Adında, soyadında veya numarasında metin geçenler. O(n) */
    public static BagliListe<Ogrenci> ara(String metin) {
        String aranan = metin.trim().toLowerCase(TR);
        BagliListe<Ogrenci> sonuc = new BagliListe<>();
        for (Ogrenci o : tumu()) {
            String tamAd = (o.getAd() + " " + o.getSoyad()).toLowerCase(TR);
            if (tamAd.contains(aranan) || o.getNo().contains(aranan)) {
                sonuc.ekle(o);
            }
        }
        return sonuc;
    }

    /** Ölçüt: "NO", "AD" veya "GNO" (büyükten küçüğe). */
    public static BagliListe<Ogrenci> sirala(String olcut) {
        return sirala(tumu(), olcut);
    }

    /** Verilen listeyi (ör. arama sonucunu) ölçüte göre sıralar. */
    public static BagliListe<Ogrenci> sirala(BagliListe<Ogrenci> liste, String olcut) {
        Comparator<Ogrenci> k;
        switch (olcut) {
            case "NO":
                k = Comparator.comparing(Ogrenci::getNo);
                break;
            case "AD":
                // Collator: Türkçe alfabe sırası (Ç, C'den sonra gelir; Z'den sonra değil).
                k = Comparator.comparing(Ogrenci::getAd, Collator.getInstance(TR));
                break;
            case "GNO":
                k = (a, b) -> Double.compare(b.getGno(), a.getGno());
                break;
            default:
                throw new IslemHatasi("Bilinmeyen sıralama ölçütü: " + olcut);
        }
        return MergeSort.sirala(liste, k);
    }

    /** GNO'su en yüksek n öğrenci; n'den az öğrenci varsa hepsi. O(N + n log N), N: öğrenci sayısı */
    public static BagliListe<Ogrenci> enYuksekGno(int n) {
        OncelikKuyrugu<Ogrenci> heap = OncelikKuyrugu.kur(tumu(),
                (a, b) -> Double.compare(a.getGno(), b.getGno()));
        BagliListe<Ogrenci> sonuc = new BagliListe<>();
        while (sonuc.boyut() < n && !heap.bosMu()) {
            sonuc.ekle(heap.enBuyuguCikar());
        }
        return sonuc;
    }

    /** GNO'su 2.00'ın altındakiler, en düşük önde. */
    public static BagliListe<Ogrenci> riskliOgrenciler() {
        // Ters karşılaştırıcı: heap'in "en büyüğü" GNO'su en düşük öğrenci olur.
        OncelikKuyrugu<Ogrenci> heap = OncelikKuyrugu.kur(tumu(),
                (a, b) -> Double.compare(b.getGno(), a.getGno()));
        BagliListe<Ogrenci> sonuc = new BagliListe<>();
        while (!heap.bosMu() && heap.bak().getGno() < RISK_SINIRI) {
            sonuc.ekle(heap.enBuyuguCikar());
        }
        return sonuc;
    }

    /** Dosyadan okunan öğrenciyi kontrol yapmadan ekler (açılışta kullanılır). */
    public static void dosyadanEkle(Ogrenci o) {
        VeriDeposu d = VeriDeposu.al();
        d.ogrenciler.ekle(o.getNo(), o);
        d.ogrenciAgaci.ekle(o);
    }

    private static void kontrolEt(Ogrenci o) {
        alanKontrol(o.getNo(), "Numara");
        alanKontrol(o.getAd(), "Ad");
        alanKontrol(o.getSoyad(), "Soyad");
        alanKontrol(o.getBolum(), "Bölüm");
        if (!o.getNo().matches("[0-9]{7}")) {
            throw new IslemHatasi("Numara 7 haneli olmalı");
        }
        if (o.getSinif() < 1 || o.getSinif() > 4) {
            throw new IslemHatasi("Sınıf 1 ile 4 arasında olmalı");
        }
    }

    private static void alanKontrol(String deger, String alan) {
        if (deger == null || deger.isBlank()) {
            throw new IslemHatasi(alan + " boş olamaz");
        }
        if (deger.contains(";")) { // dosyada alan ayırıcı, satırı bozar
            throw new IslemHatasi(alan + " içinde ';' olamaz");
        }
    }
}
