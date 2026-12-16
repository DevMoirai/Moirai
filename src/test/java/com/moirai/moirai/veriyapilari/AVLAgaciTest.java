package com.moirai.moirai.veriyapilari;

import static org.junit.jupiter.api.Assertions.*;

import com.moirai.moirai.model.Ogrenci;
import java.util.Random;
import java.util.TreeSet;
import org.junit.jupiter.api.Test;

/** Not: TreeSet yalnızca burada, doğru sonucu bilen referans olarak kullanılır. */
class AVLAgaciTest {

    private static String no(int i) {
        return String.format("%07d", i);
    }

    private static Ogrenci ogrenci(String no) {
        return new Ogrenci(no, "Ad" + no, "Soyad", "Bilgisayar", 1);
    }

    private static AVLAgaci agac(String... numaralar) {
        AVLAgaci a = new AVLAgaci();
        for (String n : numaralar) {
            assertTrue(a.ekle(ogrenci(n)));
        }
        return a;
    }

    private static String sira(AVLAgaci a) {
        StringBuilder sb = new StringBuilder();
        for (Ogrenci o : a.siraliDizi()) {
            sb.append(o.getNo()).append(' ');
        }
        return sb.toString().trim();
    }

    private static void yukseklikSiniriniKontrolEt(AVLAgaci a, int n) {
        double sinir = 1.4405 * Math.log(n + 2) / Math.log(2);
        assertTrue(a.yukseklik() <= sinir, n + " öğede yükseklik " + a.yukseklik());
    }

    @Test
    void bosAgac() {
        AVLAgaci a = new AVLAgaci();
        assertEquals(0, a.yukseklik());
        assertNull(a.bul("1"));
        assertFalse(a.sil("1"));
        assertEquals(0, a.siraliDizi().length);
    }

    /** Üç öğe hangi sırayla gelirse gelsin dört döndürmeden sonra yükseklik 2 olmalı. */
    @Test
    void dortDondurmeDurumu() {
        String[][] siralar = {
                {"3", "2", "1"}, // LL
                {"1", "2", "3"}, // RR
                {"3", "1", "2"}, // LR
                {"1", "3", "2"}, // RL
        };
        for (String[] s : siralar) {
            AVLAgaci a = agac(s);
            assertEquals(2, a.yukseklik());
            assertEquals("1 2 3", sira(a));
        }
    }

    /** Dengesiz BST'de yükseklik 1000 olurdu. */
    @Test
    void siraliBinEklemedeYukseklikEnFazla14() {
        AVLAgaci a = new AVLAgaci();
        for (int i = 1; i <= 1000; i++) {
            a.ekle(ogrenci(no(i)));
        }
        assertTrue(a.yukseklik() <= 14, "yükseklik: " + a.yukseklik());
        for (int i = 1; i <= 1000; i++) {
            assertEquals(no(i), a.bul(no(i)).getNo());
        }
    }

    @Test
    void ayniNumaraReddedilir() {
        AVLAgaci a = agac("1", "2");
        Ogrenci ilk = a.bul("1");
        assertFalse(a.ekle(ogrenci("1")));
        assertSame(ilk, a.bul("1"));
        assertEquals("1 2", sira(a));
    }

    @Test
    void yaprakTekCocukVeIkiCocukSilinir() {
        AVLAgaci a = agac("4", "2", "6", "1", "3", "5", "7");
        assertTrue(a.sil("1")); // yaprak
        assertTrue(a.sil("2")); // tek çocuk
        assertTrue(a.sil("4")); // kök, iki çocuk
        assertFalse(a.sil("4"));
        assertEquals("3 5 6 7", sira(a));
    }

    /** Rastgele ekle/sil: her adımda TreeSet ile aynı içerik ve AVL yükseklik sınırı. */
    @Test
    void rastgeleIslemlerReferanslaAyni() {
        Random r = new Random(42);
        AVLAgaci a = new AVLAgaci();
        TreeSet<String> referans = new TreeSet<>();
        for (int i = 0; i < 5000; i++) {
            String n = no(r.nextInt(400));
            if (r.nextBoolean()) {
                assertEquals(referans.add(n), a.ekle(ogrenci(n)));
            } else {
                assertEquals(referans.remove(n), a.sil(n));
            }
            assertEquals(String.join(" ", referans), sira(a));
            yukseklikSiniriniKontrolEt(a, referans.size());
        }
    }
}
