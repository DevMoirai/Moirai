package com.moirai.moirai.model;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class OgrenciTest {

    @Test
    void satirdanOkuAlanlariDoldurur() {
        Ogrenci o = Ogrenci.satirdanOku("2026001;Ali;Yilmaz;Bilgisayar;3");
        assertEquals("2026001", o.getNo());
        assertEquals("Ali", o.getAd());
        assertEquals("Yilmaz", o.getSoyad());
        assertEquals("Bilgisayar", o.getBolum());
        assertEquals(3, o.getSinif());
        assertEquals(0.0, o.getGno());
    }

    @Test
    void bosluklarKirpilir() {
        Ogrenci o = Ogrenci.satirdanOku(" 2026001 ; Ali ; Yilmaz ; Bilgisayar ; 3 ");
        assertEquals("2026001", o.getNo());
        assertEquals("Bilgisayar", o.getBolum());
        assertEquals(3, o.getSinif());
    }

    /** Satıra çevirip geri okuyunca aynı öğrenci çıkmalı; GNO satıra yazılmaz. */
    @Test
    void satiraCevirVeGeriOku() {
        Ogrenci o = new Ogrenci("2026017", "Ayşe", "Demir", "Elektrik", 1);
        o.setGno(3.45);
        String satir = o.satiraCevir();
        assertEquals("2026017;Ayşe;Demir;Elektrik;1", satir);

        Ogrenci geri = Ogrenci.satirdanOku(satir);
        assertEquals(o.getNo(), geri.getNo());
        assertEquals(o.getAd(), geri.getAd());
        assertEquals(o.getSoyad(), geri.getSoyad());
        assertEquals(o.getBolum(), geri.getBolum());
        assertEquals(o.getSinif(), geri.getSinif());
    }

    @Test
    void eksikAlanHataVerir() {
        assertThrows(IllegalArgumentException.class,
                () -> Ogrenci.satirdanOku("2026001;Ali;Yilmaz;3"));
    }

    @Test
    void fazlaAlanHataVerir() {
        assertThrows(IllegalArgumentException.class,
                () -> Ogrenci.satirdanOku("2026001;Ali;Yilmaz;Bilgisayar;3;fazla"));
    }

    @Test
    void sinifSayiDegilseHataVerir() {
        assertThrows(IllegalArgumentException.class,
                () -> Ogrenci.satirdanOku("2026001;Ali;Yilmaz;Bilgisayar;uc"));
    }

    @Test
    void nullSatirHataVerir() {
        assertThrows(IllegalArgumentException.class, () -> Ogrenci.satirdanOku(null));
    }

    @Test
    void settersCalisir() {
        Ogrenci o = new Ogrenci("2026001", "Ali", "Yilmaz", "Bilgisayar", 3);
        o.setAd("Ali Can");
        o.setSinif(4);
        assertEquals("Ali Can", o.getAd());
        assertEquals(4, o.getSinif());
        assertEquals("2026001 - Ali Can Yilmaz", o.toString());
    }
}
