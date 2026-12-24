package com.moirai.moirai.servis;

import static org.junit.jupiter.api.Assertions.*;

import com.moirai.moirai.model.Ders;
import com.moirai.moirai.model.Ogrenci;
import com.moirai.moirai.model.Sube;
import com.moirai.moirai.veriyapilari.HashTablosu;
import com.moirai.moirai.web.BelgeWeb;
import com.moirai.moirai.web.QrKod;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** QR'lı belge: kod bilgilerle birlikte değişmeli, değişen belge geçersiz sayılmalı. */
class BelgeServisiTest {

    @BeforeEach
    @AfterEach
    void bosalt() {
        VeriDeposu d = VeriDeposu.al();
        d.kayitlar.temizle();
        d.notlar.temizle();
        for (Sube s : d.subeler.tumDegerler()) {
            d.subeler.sil(s.getSubeKod());
            d.beklemeListeleri.sil(s.getSubeKod());
        }
        for (Ogrenci o : d.ogrenciler.tumDegerler()) {
            d.ogrenciler.sil(o.getNo());
            d.ogrenciAgaci.sil(o.getNo());
        }
        DersServisi.sifirla();
    }

    private static void hazirla() {
        OgrenciServisi.ekle(new Ogrenci("2026001", "Ali", "Yılmaz", "Bilgisayar", 2));
        OgrenciServisi.ekle(new Ogrenci("2026002", "Ayşe", "Kaya", "Bilgisayar", 2));
        DersServisi.ekle(new Ders("BM101", "Programlamaya Giris", 4, 1));
        NotServisi.notGir("2026001", "BM101", 80, "2026-GUZ");
    }

    @Test
    void ayniBilgilerAyniKoduVerir() {
        hazirla();
        String kod = BelgeServisi.dogrulamaKodu("2026001");
        assertEquals(12, kod.length());
        assertTrue(kod.matches("[0-9A-F]{12}"));
        assertEquals(kod, BelgeServisi.dogrulamaKodu(" 2026001 "));
        assertNotEquals(kod, BelgeServisi.dogrulamaKodu("2026002"));
        assertTrue(BelgeServisi.dogrula("2026001", kod));
        assertTrue(BelgeServisi.dogrula("2026001", kod.toLowerCase()));
    }

    @Test
    void notDegisinceEskiBelgeGecersizOlur() {
        hazirla();
        String eski = BelgeServisi.dogrulamaKodu("2026001");
        NotServisi.notDuzelt("2026001", "BM101", "2026-GUZ", 95);
        assertFalse(BelgeServisi.dogrula("2026001", eski));
        assertTrue(BelgeServisi.dogrula("2026001", BelgeServisi.dogrulamaKodu("2026001")));
    }

    @Test
    void bilgiDegisinceDeGecersizOlur() {
        hazirla();
        String eski = BelgeServisi.dogrulamaKodu("2026002");
        OgrenciServisi.guncelle(new Ogrenci("2026002", "Ayşe", "Kaya", "Bilgisayar", 3));
        assertFalse(BelgeServisi.dogrula("2026002", eski));
    }

    @Test
    void yanlisVeEksikIsteklerReddedilir() {
        hazirla();
        String kod = BelgeServisi.dogrulamaKodu("2026001");
        assertFalse(BelgeServisi.dogrula("2026002", kod)); // başkasının kodu
        assertFalse(BelgeServisi.dogrula("2026001", "000000000000"));
        assertFalse(BelgeServisi.dogrula("9999999", kod));
        assertFalse(BelgeServisi.dogrula(null, kod));
        assertFalse(BelgeServisi.dogrula("2026001", null));
        assertThrows(IslemHatasi.class, () -> BelgeServisi.dogrulamaKodu("9999999"));
    }

    @Test
    void qrAdresiVeMatrisiDogru() {
        hazirla();
        String adres = BelgeServisi.dogrulamaAdresi("2026001");
        assertTrue(adres.startsWith("http://"));
        assertTrue(adres.endsWith(":8081/dogrula?no=2026001&kod=" + BelgeServisi.dogrulamaKodu("2026001")));
        boolean[][] m = QrKod.matris(adres);
        assertEquals(m.length, m[0].length);   // kare
        assertTrue(m.length >= 21);           // en küçük QR 21x21
        assertTrue(QrKod.svg(adres, 200).startsWith("<svg"));
    }

    @Test
    void dogrulamaSayfasiGecerliVeGecersizGosterir() {
        hazirla();
        HashTablosu<String> p = new HashTablosu<>();
        p.ekle("no", "2026001");
        p.ekle("kod", BelgeServisi.dogrulamaKodu("2026001"));
        String sayfa = new BelgeWeb(true).isle(p, false);
        assertTrue(sayfa.contains("Belge geçerli"));
        assertTrue(sayfa.contains("BM101"));

        p.guncelle("kod", "ABCDEF123456");
        assertTrue(new BelgeWeb(true).isle(p, false).contains("Belge geçersiz"));

        HashTablosu<String> belge = new HashTablosu<>();
        belge.ekle("no", "2026001");
        assertTrue(new BelgeWeb(false).isle(belge, false).contains("<svg"));
    }
}
