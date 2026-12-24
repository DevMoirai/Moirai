package com.moirai.moirai.servis;

import static org.junit.jupiter.api.Assertions.*;

import com.moirai.moirai.model.Ders;
import com.moirai.moirai.model.Kayit;
import com.moirai.moirai.model.Ogrenci;
import com.moirai.moirai.model.Sube;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Giriş sınırları: mantıksız değerler reddedilmeli, sınırdaki değerler kabul edilmeli. */
class KurallarTest {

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

    private static void hata(Runnable islem) {
        assertThrows(IslemHatasi.class, islem::run);
    }

    private static Sube sube(String kod, String ders, int kontenjan, String bas, String bit) {
        return new Sube(kod, ders, kontenjan, "SALI", bas, bit);
    }

    private static void ogrenci(String no) {
        OgrenciServisi.ekle(new Ogrenci(no, "Ali", "Yılmaz", "Bilgisayar", 2));
    }

    @Test
    void ogrenciAdiVeBolumuMantikliOlmali() {
        hata(() -> OgrenciServisi.ekle(new Ogrenci("2026001", "A", "Yılmaz", "Bilgisayar", 1)));
        hata(() -> OgrenciServisi.ekle(new Ogrenci("2026001", "Ali3", "Yılmaz", "Bilgisayar", 1)));
        hata(() -> OgrenciServisi.ekle(new Ogrenci("2026001", "Ali", "Y".repeat(31), "Bilgisayar", 1)));
        hata(() -> OgrenciServisi.ekle(new Ogrenci("2026001", "Ali", "Yılmaz", "Bilgisayar 2", 1)));
        hata(() -> OgrenciServisi.ekle(new Ogrenci("20260O1", "Ali", "Yılmaz", "Bilgisayar", 1)));
        OgrenciServisi.ekle(new Ogrenci("2026001", "Ayşe Nur", "Öztürk-Şen", "Bilgisayar", 4));
        assertNotNull(OgrenciServisi.bul("2026001"));
    }

    @Test
    void dersKoduAdiVeKredisiSinirli() {
        hata(() -> DersServisi.ekle(new Ders("B1", "Veri Yapilari", 5, 3)));
        hata(() -> DersServisi.ekle(new Ders("BM20", "Veri Yapilari", 5, 3)));
        hata(() -> DersServisi.ekle(new Ders("BM201", "VY", 5, 3)));
        hata(() -> DersServisi.ekle(new Ders("BM201", "Veri Yapilari", 11, 3)));
        DersServisi.ekle(new Ders("bm201", "Veri Yapilari", 10, 3));
        assertEquals(10, DersServisi.bul("BM201").getKredi());
    }

    @Test
    void subeKontenjanSaatVeKodKurallari() {
        DersServisi.ekle(new Ders("BM101", "Programlamaya Giris", 4, 1));
        DersServisi.ekle(new Ders("BM102", "Nesneye Dayali", 4, 2));
        hata(() -> SubeServisi.ac(sube("BM101-1", "BM101", 0, "10:00", "12:00")));
        hata(() -> SubeServisi.ac(sube("BM101-1", "BM101", 201, "10:00", "12:00")));
        hata(() -> SubeServisi.ac(sube("BM101-1", "BM101", 40, "25:00", "26:00")));
        hata(() -> SubeServisi.ac(sube("BM101-1", "BM101", 40, "9:00", "11:00")));
        hata(() -> SubeServisi.ac(sube("BM101-1", "BM101", 40, "07:00", "09:00")));
        hata(() -> SubeServisi.ac(sube("BM101-1", "BM101", 40, "21:00", "23:00")));
        hata(() -> SubeServisi.ac(sube("BM101-1", "BM101", 40, "10:00", "10:20")));
        hata(() -> SubeServisi.ac(sube("BM101-1", "BM101", 40, "10:00", "15:00")));
        hata(() -> SubeServisi.ac(sube("X-1", "BM101", 40, "10:00", "12:00")));
        hata(() -> SubeServisi.ac(sube("BM102-1", "BM101", 40, "10:00", "12:00")));

        SubeServisi.ac(sube("bm101-1", "bm101", 200, "08:00", "12:00"));
        Sube s = SubeServisi.bul("BM101-1");
        assertNotNull(s);
        assertEquals("BM101", s.getDersKod());

        hata(() -> SubeServisi.guncelle(sube("BM101-1", "BM102", 40, "10:00", "12:00")));
    }

    @Test
    void kayittaDonemBicimiVeGecilenDers() {
        DersServisi.ekle(new Ders("BM101", "Programlamaya Giris", 4, 1));
        SubeServisi.ac(sube("BM101-1", "BM101", 40, "10:00", "12:00"));
        ogrenci("2026001");
        ogrenci("2026002");

        hata(() -> KayitServisi.kaydet("2026001", "BM101-1", "2026-KIS"));
        hata(() -> KayitServisi.kaydet("2026001", "BM101-1", "2019-GUZ"));
        hata(() -> KayitServisi.kaydet("2026001", "BM101-1", ""));

        Kayit k = KayitServisi.kaydet("2026001", "bm101-1", "2026-guz");
        assertEquals("2026-GUZ", k.getDonem());
        assertEquals("BM101-1", k.getSubeKod());

        NotServisi.notGir("2026002", "BM101", 80, "2025-GUZ");
        hata(() -> KayitServisi.kaydet("2026002", "BM101-1", "2026-GUZ"));
    }

    @Test
    void notPuanVeDonemKurallari() {
        DersServisi.ekle(new Ders("BM101", "Programlamaya Giris", 4, 1));
        ogrenci("2026001");
        hata(() -> NotServisi.notGir("2026001", "BM101", -1, "2026-GUZ"));
        hata(() -> NotServisi.notGir("2026001", "BM101", 101, "2026-GUZ"));
        hata(() -> NotServisi.notGir("2026001", "BM101", 50, "GUZ"));
        hata(() -> NotServisi.notGir(null, "BM101", 50, "2026-GUZ"));
        NotServisi.notGir("2026001", "bm101", 100, "2026-guz");
        assertTrue(NotServisi.dersiGectiMi("2026001", "BM101"));
    }

    @Test
    void subesiOlanDersSilinemez() {
        DersServisi.ekle(new Ders("BM101", "Programlamaya Giris", 4, 1));
        SubeServisi.ac(sube("BM101-1", "BM101", 40, "10:00", "12:00"));
        hata(() -> DersServisi.sil("BM101"));
        SubeServisi.sil("BM101-1");
        DersServisi.sil("BM101");
        assertNull(DersServisi.bul("BM101"));
    }

    @Test
    void ogrenciSilinceKaydiGiderBekleyenYerlesir() {
        DersServisi.ekle(new Ders("BM101", "Programlamaya Giris", 4, 1));
        SubeServisi.ac(sube("BM101-1", "BM101", 1, "10:00", "12:00"));
        ogrenci("2026001");
        ogrenci("2026002");
        assertEquals(Kayit.KAYITLI, KayitServisi.kaydet("2026001", "BM101-1", "2026-GUZ").getDurum());
        Kayit bekleyen = KayitServisi.kaydet("2026002", "BM101-1", "2026-GUZ");
        assertEquals(Kayit.BEKLEMEDE, bekleyen.getDurum());

        OgrenciServisi.sil("2026001");

        assertEquals(0, KayitServisi.ogrencininKayitlari("2026001").boyut());
        assertEquals(Kayit.KAYITLI, bekleyen.getDurum());
        assertEquals(0, KayitServisi.beklemeListesi("BM101-1").boyut());
    }

    @Test
    void subeDegistirSadeceAyniDersinSubesine() {
        DersServisi.ekle(new Ders("BM101", "Programlamaya Giris", 4, 1));
        DersServisi.ekle(new Ders("BM102", "Nesneye Dayali", 4, 2));
        SubeServisi.ac(sube("BM101-1", "BM101", 40, "10:00", "12:00"));
        SubeServisi.ac(sube("BM101-2", "BM101", 40, "13:00", "15:00"));
        SubeServisi.ac(sube("BM102-1", "BM102", 40, "15:00", "17:00"));
        ogrenci("2026001");
        KayitServisi.kaydet("2026001", "BM101-1", "2026-GUZ");

        hata(() -> KayitServisi.subeDegistir("2026001", "BM101-1", "BM102-1", "2026-GUZ"));
        hata(() -> KayitServisi.subeDegistir("2026001", "BM101-1", "BM101-1", "2026-GUZ"));
        KayitServisi.subeDegistir("2026001", "BM101-1", "BM101-2", "2026-GUZ");
        assertEquals("BM101-2", KayitServisi.ogrencininKayitlari("2026001").get(0).getSubeKod());
    }
}
