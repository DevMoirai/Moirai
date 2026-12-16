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
}