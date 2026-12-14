package com.moirai.moirai.veriyapilari;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

/** HashTablosu için JUnit 5 testleri (eski Testler.hashTesti buraya taşındı). */
class HashTablosuTest {

    @Test
    void ekleBulSilKapasite16() {
        ekleBulSil(16);
    }

    /** Kapasite 1: hepsi aynı zincire düşer (çakışma). */
    @Test
    void ekleBulSilKapasite1() {
        ekleBulSil(1);
    }

    private void ekleBulSil(int kapasite) {
        HashTablosu<String> h = new HashTablosu<>(kapasite);
        assertTrue(h.ekle("2026001", "Ali"));
        assertTrue(h.ekle("2026017", "Ayşe"));
        assertTrue(h.ekle("2026003", "Veli"));
        assertEquals("Ali", h.bul("2026001"));
        assertEquals("Ayşe", h.bul("2026017"));
        assertEquals("Veli", h.bul("2026003"));

        assertFalse(h.ekle("2026001", "Başkası"), "aynı anahtar ikinci kez eklenmemeli");
        assertEquals("Ali", h.bul("2026001"));
        assertEquals(3, h.getBoyut());

        assertFalse(h.sil("2026999"));
        assertTrue(h.sil("2026017"));
        assertNull(h.bul("2026017"));
        assertEquals("Ali", h.bul("2026001"));
        assertEquals("Veli", h.bul("2026003"));
        assertEquals(2, h.getBoyut());
    }

    @Test
    void olmayanAnahtarNullDoner() {
        HashTablosu<Integer> h = new HashTablosu<>();
        assertNull(h.bul("yok"));
        assertFalse(h.varMi("yok"));
    }

    @Test
    void varMi() {
        HashTablosu<Integer> h = new HashTablosu<>();
        h.ekle("a", 1);
        assertTrue(h.varMi("a"));
        h.sil("a");
        assertFalse(h.varMi("a"));
    }

    @Test
    void guncelle() {
        HashTablosu<String> h = new HashTablosu<>();
        h.ekle("2026001", "Ali");
        assertTrue(h.guncelle("2026001", "Ali Can"));
        assertEquals("Ali Can", h.bul("2026001"));
        assertEquals(1, h.getBoyut(), "güncelleme boyutu değiştirmemeli");
        assertFalse(h.guncelle("2026999", "Kimse"), "olmayan anahtar güncellenmemeli");
        assertFalse(h.varMi("2026999"));
    }

    /** Kapasite 16 ile başlayıp 1000 öğe: birkaç kez rehash olur, hiçbir öğe kaybolmamalı. */
    @Test
    void buyumeSonrasiHepsiBulunur() {
        HashTablosu<Integer> h = new HashTablosu<>();
        for (int i = 0; i < 1000; i++) {
            assertTrue(h.ekle("ogr" + i, i));
        }
        assertEquals(1000, h.getBoyut());
        for (int i = 0; i < 1000; i++) {
            assertEquals(i, h.bul("ogr" + i));
        }
    }

    /** Kapasite 1: ilk eklemeler hep çakışır ve tablo sık sık büyür. */
    @Test
    void kapasiteBirIleCakismaVeBuyume() {
        HashTablosu<Integer> h = new HashTablosu<>(1);
        for (int i = 0; i < 100; i++) {
            h.ekle("k" + i, i);
        }
        assertEquals(100, h.getBoyut());
        for (int i = 0; i < 100; i += 2) {
            assertTrue(h.sil("k" + i));
        }
        assertEquals(50, h.getBoyut());
        for (int i = 0; i < 100; i++) {
            if (i % 2 == 0) {
                assertNull(h.bul("k" + i));
            } else {
                assertEquals(i, h.bul("k" + i));
            }
        }
    }

    @Test
    void sifirKapasiteHataVermez() {
        HashTablosu<String> h = new HashTablosu<>(0);
        assertTrue(h.ekle("a", "x"));
        assertEquals("x", h.bul("a"));
    }

    /** Uzun anahtarda int taşar, indeks negatif olmamalı (ArrayIndexOutOfBounds atmamalı). */
    @Test
    void uzunAnahtarTasmaGuvenli() {
        HashTablosu<String> h = new HashTablosu<>();
        String uzun = "bu-cok-uzun-bir-anahtar-int-tasmasina-yol-acar-0123456789";
        assertTrue(h.ekle(uzun, "tamam"));
        assertEquals("tamam", h.bul(uzun));
    }
}
