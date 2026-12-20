package com.moirai.moirai.servis;

import static org.junit.jupiter.api.Assertions.*;

import com.moirai.moirai.model.Ders;
import com.moirai.moirai.veriyapilari.BagliListe;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** DersServisi için JUnit 5 testleri: bul, onKosullariGetir ve dönem planı. */
class DersServisiTest {

    @BeforeEach
    void hazirla() {
        DersServisi.sifirla();
    }

    private void ders(String kod, int kredi) {
        DersServisi.dosyadanEkle(new Ders(kod, kod + " dersi", kredi, 1));
    }

    /**
     * 6 derslik örnek:
     * BM101 → BM102 → BM201 → BM203
     * MT101 → BM201
     * MT101 → MT102
     */
    private void ornekVeri() {
        ders("BM101", 6);
        ders("BM102", 6);
        ders("MT101", 5);
        ders("MT102", 5);
        ders("BM201", 7);
        ders("BM203", 6);
        DersServisi.dosyadanOnKosulEkle("BM101", "BM102");
        DersServisi.dosyadanOnKosulEkle("BM102", "BM201");
        DersServisi.dosyadanOnKosulEkle("MT101", "BM201");
        DersServisi.dosyadanOnKosulEkle("BM201", "BM203");
        DersServisi.dosyadanOnKosulEkle("MT101", "MT102");
    }

    /** Ders planda hangi dönemde? (0'dan başlar) Yoksa -1. */
    private int donemi(BagliListe<BagliListe<Ders>> plan, String kod) {
        for (int d = 0; d < plan.boyut(); d++) {
            for (Ders ders : plan.get(d)) {
                if (ders.getKod().equals(kod)) {
                    return d;
                }
            }
        }
        return -1;
    }

    private int donemKredisi(BagliListe<Ders> donem) {
        int toplam = 0;
        for (Ders ders : donem) {
            toplam += ders.getKredi();
        }
        return toplam;
    }

    @Test
    void bulVeOnKosullariGetir() {
        ornekVeri();
        assertEquals("BM201", DersServisi.bul("BM201").getKod());
        assertNull(DersServisi.bul("YOK"));
        assertEquals(2, DersServisi.onKosullariGetir("BM201").length);
        assertEquals(0, DersServisi.onKosullariGetir("BM101").length);
    }

    @Test
    void herDersOnKosullarindanSonrakiDonemde() {
        ornekVeri();
        BagliListe<BagliListe<Ders>> plan = DersServisi.donemPlaniOlustur(30);
        assertNotNull(plan);

        String[] kodlar = {"BM101", "BM102", "MT101", "MT102", "BM201", "BM203"};
        for (String kod : kodlar) {
            int donem = donemi(plan, kod);
            assertNotEquals(-1, donem, kod + " planda olmalı");
            for (String onKosul : DersServisi.onKosullariGetir(kod)) {
                assertTrue(donemi(plan, onKosul) < donem,
                        onKosul + " dersi " + kod + " dersinden önceki bir dönemde olmalı");
            }
        }
        assertEquals(4, plan.boyut(), "BM101 → BM102 → BM201 → BM203 zinciri 4 dönem sürer");
    }

    @Test
    void donemKredisiSiniriAsmaz() {
        ornekVeri();
        BagliListe<BagliListe<Ders>> plan = DersServisi.donemPlaniOlustur(11);
        assertNotNull(plan);
        for (BagliListe<Ders> donem : plan) {
            assertTrue(donemKredisi(donem) <= 11);
        }
        int toplamDers = 0;
        for (BagliListe<Ders> donem : plan) {
            toplamDers += donem.boyut();
        }
        assertEquals(6, toplamDers, "bütün dersler yerleşmeli");
    }

    @Test
    void sinirdanBuyukDersTekBasinaDonemOlur() {
        ders("BUYUK", 40);
        ders("KUCUK", 5);
        BagliListe<BagliListe<Ders>> plan = DersServisi.donemPlaniOlustur(30);
        assertNotNull(plan);
        assertEquals(2, plan.boyut());
        int buyukDonemi = donemi(plan, "BUYUK");
        assertEquals(1, plan.get(buyukDonemi).boyut(), "40 kredilik ders tek başına olmalı");
    }

    @Test
    void donguVarsaPlanNull() {
        ornekVeri();
        DersServisi.dosyadanOnKosulEkle("BM203", "BM101"); // kontrolsüz ekleme, bilerek döngü
        assertNull(DersServisi.donemPlaniOlustur(30));
    }

    @Test
    void bosPlan() {
        assertEquals(0, DersServisi.donemPlaniOlustur(30).boyut());
    }

    // ---- Adım 4: kontrollü işlemler ----

    private Ders yeni(String kod, String ad, int kredi, int yariyil) {
        return new Ders(kod, ad, kredi, yariyil);
    }

    @Test
    void ekleVeBul() {
        DersServisi.ekle(yeni("BM201", "Veri Yapilari", 5, 3));
        assertEquals("Veri Yapilari", DersServisi.bul("BM201").getAd());
    }

    @Test
    void ayniKodIkiKezEklenemez() {
        DersServisi.ekle(yeni("BM201", "Veri Yapilari", 5, 3));
        assertThrows(IslemHatasi.class, () -> DersServisi.ekle(yeni("BM201", "Baska", 5, 3)));
    }

    @Test
    void hataliAlanlarReddedilir() {
        assertThrows(IslemHatasi.class, () -> DersServisi.ekle(yeni("", "Ad", 5, 3)));
        assertThrows(IslemHatasi.class, () -> DersServisi.ekle(yeni("K1", " ", 5, 3)));
        assertThrows(IslemHatasi.class, () -> DersServisi.ekle(yeni("K1", "Ad", 0, 3)));
        assertThrows(IslemHatasi.class, () -> DersServisi.ekle(yeni("K1", "Ad", 16, 3)));
        assertThrows(IslemHatasi.class, () -> DersServisi.ekle(yeni("K1", "Ad", 5, 0)));
        assertThrows(IslemHatasi.class, () -> DersServisi.ekle(yeni("K1", "Ad", 5, 9)));
        assertNull(DersServisi.bul("K1"));
    }

    @Test
    void silinceHerYerdenGider() {
        ornekVeri();
        DersServisi.sil("BM201");
        assertNull(DersServisi.bul("BM201"));
        assertEquals(0, DersServisi.onKosullariGetir("BM203").length);
        assertEquals(0, DersServisi.oneri("BM201").boyut());
        assertThrows(IslemHatasi.class, () -> DersServisi.sil("BM201"));
    }

    @Test
    void guncellenenAdOneridenGelir() {
        DersServisi.ekle(yeni("BM201", "Veri Yapilari", 5, 3));
        DersServisi.guncelle(yeni("BM201", "Algoritmalar", 6, 3));
        assertEquals(6, DersServisi.bul("BM201").getKredi());
        assertEquals(0, DersServisi.oneri("veri").boyut(), "eski ad artık önerilmemeli");
        assertEquals(1, DersServisi.oneri("algo").boyut());
        assertThrows(IslemHatasi.class, () -> DersServisi.guncelle(yeni("YOK", "Ad", 5, 3)));
    }

    @Test
    void oneriAdVeKodIleCalisir() {
        DersServisi.ekle(yeni("BM201", "Veri Yapilari", 5, 3));
        DersServisi.ekle(yeni("BM203", "Algoritma Analizi", 5, 4));
        DersServisi.ekle(yeni("MT101", "Matematik I", 5, 1));
        assertEquals("BM201", DersServisi.oneri("ver").get(0).getKod());
        assertEquals(2, DersServisi.oneri("bm2").boyut());
        assertEquals(0, DersServisi.oneri("xyz").boyut());
    }

    @Test
    void onKosulEkleDonguyuReddeder() {
        ornekVeri();
        IslemHatasi hata = assertThrows(IslemHatasi.class,
                () -> DersServisi.onKosulEkle("BM203", "BM101"));
        assertEquals("Bu ön koşul döngü oluşturur", hata.getMessage());
        assertThrows(IslemHatasi.class, () -> DersServisi.onKosulEkle("BM101", "BM102"), "zaten var");
        assertThrows(IslemHatasi.class, () -> DersServisi.onKosulEkle("YOK", "BM101"));
        DersServisi.onKosulEkle("MT102", "BM203");
        assertEquals(2, DersServisi.onKosullariGetir("BM203").length);
    }

    @Test
    void onKosulKaldir() {
        ornekVeri();
        DersServisi.onKosulKaldir("BM201", "BM203");
        assertEquals(0, DersServisi.onKosullariGetir("BM203").length);
        assertThrows(IslemHatasi.class, () -> DersServisi.onKosulKaldir("BM201", "BM203"));
    }

    @Test
    void siralaOlcuteGore() {
        ornekVeri();
        BagliListe<Ders> koda = DersServisi.tumu();
        assertEquals("BM101", koda.get(0).getKod());
        assertEquals("MT102", koda.get(5).getKod());
        BagliListe<Ders> krediye = DersServisi.sirala("KREDI");
        assertEquals(5, krediye.get(0).getKredi());
        assertEquals(7, krediye.get(5).getKredi());
    }

    @Test
    void onKosulSatirlariDersOnce() {
        ornekVeri();
        BagliListe<String> satirlar = DersServisi.onKosulSatirlari();
        assertEquals(5, satirlar.boyut());
        boolean bulundu = false;
        for (String s : satirlar) {
            if (s.equals("BM102;BM101")) {
                bulundu = true;
            }
        }
        assertTrue(bulundu, "BM101 → BM102 kenarı \"BM102;BM101\" olarak yazılmalı");
    }

    // ---- Düzeltme: kod büyük harf, ';' reddi ----

    @Test
    void kucukHarfliKodAyniDersSayilir() {
        DersServisi.ekle(yeni("BM201", "Veri Yapilari", 5, 3));
        assertThrows(IslemHatasi.class, () -> DersServisi.ekle(yeni("bm201", "Baska", 5, 3)));
        assertEquals("BM201", DersServisi.bul("bm201").getKod());
    }

    @Test
    void noktaliVirgulReddedilir() {
        assertThrows(IslemHatasi.class, () -> DersServisi.ekle(yeni("BM9;1", "Ad", 3, 1)));
        assertThrows(IslemHatasi.class, () -> DersServisi.ekle(yeni("BM901", "Veri;Yapilari", 3, 1)));
    }
}
