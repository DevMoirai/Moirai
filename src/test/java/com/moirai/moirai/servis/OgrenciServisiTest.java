package com.moirai.moirai.servis;

import static org.junit.jupiter.api.Assertions.*;

import com.moirai.moirai.model.NotKaydi;
import com.moirai.moirai.model.Ogrenci;
import com.moirai.moirai.veriyapilari.BagliListe;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class OgrenciServisiTest {

    /** Depo bütün testlerde ortak olduğu için her testten önce ve sonra boşaltılır. */
    @AfterEach
    void bosalt() {
        for (Ogrenci o : VeriDeposu.al().ogrenciler.tumDegerler()) {
            OgrenciServisi.sil(o.getNo());
        }
    }

    @BeforeEach
    void hazirla() {
        bosalt();
        OgrenciServisi.ekle(ogrenci("2026003", "Zeynep", "Ak", 2.50));
        OgrenciServisi.ekle(ogrenci("2026001", "Çağla", "Irmak", 1.80));
        OgrenciServisi.ekle(ogrenci("2026002", "Deniz", "Işık", 3.70));
    }

    private static Ogrenci ogrenci(String no, String ad, String soyad, double gno) {
        Ogrenci o = new Ogrenci(no, ad, soyad, "Bilgisayar", 2);
        o.setGno(gno);
        return o;
    }

    private static String numaralar(BagliListe<Ogrenci> liste) {
        StringBuilder sb = new StringBuilder();
        for (Ogrenci o : liste) {
            sb.append(o.getNo().charAt(6));
        }
        return sb.toString();
    }

    private static void hataBekle(Ogrenci o) {
        assertThrows(IslemHatasi.class, () -> OgrenciServisi.ekle(o));
    }

    @Test
    void tumuNumarayaGoreSirali() {
        assertEquals("123", numaralar(OgrenciServisi.tumu()));
    }

    @Test
    void ekleKurallari() {
        hataBekle(ogrenci("2026001", "Aynı", "Numara", 0));
        hataBekle(ogrenci("123", "Kısa", "Numara", 0));
        hataBekle(ogrenci("20260AB", "Harfli", "Numara", 0));
        hataBekle(ogrenci("2026009", " ", "BosAd", 0));
        hataBekle(ogrenci("2026009", "Ali;Veli", "Ayirici", 0));
        hataBekle(new Ogrenci("2026009", "Ali", "Can", "Bilgisayar", 5));
        hataBekle(new Ogrenci("2026009", "Ali", "Can", null, 1));
        assertEquals("123", numaralar(OgrenciServisi.tumu()));
    }

    @Test
    void silHerIkiYapidanVeNotlardanSiler() {
        NotServisi.dosyadanEkle(new NotKaydi("2026002", "BM201", 80, "2026-GUZ"));
        OgrenciServisi.sil("2026002");
        assertTrue(NotServisi.ogrencininNotlari("2026002").bosMu());
        assertNull(OgrenciServisi.bul("2026002"));
        assertEquals("13", numaralar(OgrenciServisi.tumu()));
        assertThrows(IslemHatasi.class, () -> OgrenciServisi.sil("2026002"));
    }

    @Test
    void guncelleIkiYapidaDaDegisirGnoKorunur() {
        Ogrenci yeni = new Ogrenci("2026002", "Derya", "Işık", "Elektrik", 3);
        OgrenciServisi.guncelle(yeni);
        assertSame(yeni, OgrenciServisi.bul("2026002"));
        assertSame(yeni, VeriDeposu.al().ogrenciAgaci.bul("2026002"));
        assertEquals(3.70, OgrenciServisi.bul("2026002").getGno());
        assertThrows(IslemHatasi.class,
                () -> OgrenciServisi.guncelle(ogrenci("2026999", "Yok", "Yok", 0)));
    }

    @Test
    void ara() {
        assertEquals("1", numaralar(OgrenciServisi.ara("ÇAĞ")));
        assertEquals("12", numaralar(OgrenciServisi.ara("ı")));
        assertEquals("3", numaralar(OgrenciServisi.ara("6003")));
        assertEquals("2", numaralar(OgrenciServisi.ara("deniz ış")));
        assertEquals("123", numaralar(OgrenciServisi.ara("")));
        assertEquals("", numaralar(OgrenciServisi.ara("yok")));
    }

    @Test
    void sirala() {
        assertEquals("123", numaralar(OgrenciServisi.sirala("NO")));
        assertEquals("123", numaralar(OgrenciServisi.sirala("AD"))); // Çağla, Deniz, Zeynep
        assertEquals("231", numaralar(OgrenciServisi.sirala("GNO")));
        assertThrows(IslemHatasi.class, () -> OgrenciServisi.sirala("BOY"));
        assertEquals("21", numaralar(OgrenciServisi.sirala(OgrenciServisi.ara("ı"), "GNO")));
    }

    @Test
    void enYuksekGno() {
        assertEquals("23", numaralar(OgrenciServisi.enYuksekGno(2)));
        assertEquals("231", numaralar(OgrenciServisi.enYuksekGno(10)), "n öğrenci sayısından büyük");
        assertEquals("", numaralar(OgrenciServisi.enYuksekGno(0)));
    }

    @Test
    void riskliOgrencilerEnDusukOnde() {
        OgrenciServisi.ekle(ogrenci("2026004", "Ece", "Su", 2.00)); // sınırda, riskli değil
        OgrenciServisi.ekle(ogrenci("2026005", "Can", "Er", 1.20));
        assertEquals("51", numaralar(OgrenciServisi.riskliOgrenciler()));
        assertEquals(5, OgrenciServisi.tumu().boyut(), "rapor öğrencileri silmemeli");
    }

    @Test
    void degisiklikIsaretlenir() {
        VeriDeposu.al().kaydedildi();
        OgrenciServisi.sil("2026001");
        assertTrue(VeriDeposu.al().degistiMi());
    }
}
