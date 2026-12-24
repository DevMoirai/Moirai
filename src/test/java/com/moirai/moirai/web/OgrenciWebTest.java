package com.moirai.moirai.web;

import static org.junit.jupiter.api.Assertions.*;

import com.moirai.moirai.model.NotKaydi;
import com.moirai.moirai.model.Ogrenci;
import com.moirai.moirai.servis.NotServisi;
import com.moirai.moirai.servis.OgrenciServisi;
import com.moirai.moirai.servis.VeriDeposu;
import com.moirai.moirai.veriyapilari.HashTablosu;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class OgrenciWebTest {

    @AfterEach
    void bosalt() {
        for (Ogrenci o : VeriDeposu.al().ogrenciler.tumDegerler()) {
            OgrenciServisi.sil(o.getNo());
        }
    }

    @BeforeEach
    void hazirla() {
        bosalt();
        for (int i = 1; i <= 12; i++) {
            Ogrenci o = new Ogrenci(String.valueOf(2026000 + i), "Ad" + (char) ('A' + i), "<b>Soyad</b>", "Bilgisayar", 2);
            o.setGno(i / 4.0);
            OgrenciServisi.dosyadanEkle(o); // kaçış testi için kurallardan geçmeyen soyad
        }
        NotServisi.dosyadanEkle(new NotKaydi("2026001", "BM201", 92, "2026-GUZ"));
    }

    private static String ogrenciSayfasi(String no) {
        HashTablosu<String> p = new HashTablosu<>();
        if (no != null) {
            p.ekle("no", no);
        }
        return new OgrenciWeb().isle(p, no != null);
    }

    @Test
    void ogrenciBilgisiVeNotlariGorunur() {
        String html = ogrenciSayfasi(" 2026001 ");
        assertTrue(html.contains("AdB"));
        assertTrue(html.contains("BM201"));
        assertTrue(html.contains("AA"));
    }

    @Test
    void kullanicidanGelenMetinKacisliYazilir() {
        assertFalse(ogrenciSayfasi("2026001").contains("<b>Soyad"));
        assertFalse(ogrenciSayfasi("<script>").contains("<script>"));
    }

    @Test
    void numaraYoksaFormYanlissaHata() {
        assertTrue(ogrenciSayfasi(null).contains("<form"));
        assertFalse(ogrenciSayfasi(null).contains("class='hata'"));
        assertTrue(ogrenciSayfasi("9999999").contains("Öğrenci bulunamadı"));
    }

    @Test
    void raporIlkOnOgrenciyiGosterir() {
        String html = new RaporWeb().isle(new HashTablosu<>(), false);
        assertTrue(html.indexOf("2026012") < html.indexOf("2026003"));
        assertTrue(html.contains("2026003"));
        assertFalse(html.contains("2026002"), "11. öğrenci listede olmamalı");
    }
}
