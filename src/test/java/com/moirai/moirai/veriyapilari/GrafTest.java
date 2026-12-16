package com.moirai.moirai.veriyapilari;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Arrays;
import org.junit.jupiter.api.Test;

/**
 * Graf için JUnit 5 testleri (eski Testler.grafTesti buraya taşındı ve genişletildi).
 * Not: Arrays.sort yalnızca testte, sırası önemsiz sonuçları karşılaştırmak için kullanılır.
 */
class GrafTest {

    /** BM101 → BM102 → BM201 → BM203 ve MT101 → BM201 */
    private Graf ornekGraf() {
        Graf g = new Graf(4);
        g.dersEkle("BM101");
        g.dersEkle("BM102");
        g.dersEkle("MT101");
        g.dersEkle("BM201");
        g.dersEkle("BM203");
        g.kenarEkle("BM101", "BM102");
        g.kenarEkle("BM102", "BM201");
        g.kenarEkle("MT101", "BM201");
        g.kenarEkle("BM201", "BM203");
        return g;
    }

    private String sirali(String[] dizi) {
        String[] kopya = dizi.clone();
        Arrays.sort(kopya);
        return Arrays.toString(kopya);
    }

    // ---- Eski Testler.grafTesti ----

    @Test
    void ayniDersIkiKezEklenmez() {
        Graf g = new Graf(10);
        assertTrue(g.dersEkle("BM101"));
        assertFalse(g.dersEkle("BM101"));
        assertEquals(1, g.dersSayisi());
    }

    @Test
    void kenarEkleVeReddedilenDurumlar() {
        Graf g = new Graf(10);
        g.dersEkle("BM101");
        g.dersEkle("BM102");
        assertTrue(g.kenarEkle("BM101", "BM102"));
        assertFalse(g.kenarEkle("BM101", "BM102"), "aynı kenar ikinci kez eklenmemeli");
        assertFalse(g.kenarEkle("BM101", "BM101"), "kendine kenar olmamalı");
        assertFalse(g.kenarEkle("BM101", "YOK"), "olmayan derse kenar olmamalı");
    }

    @Test
    void komsulariGetir() {
        Graf g = ornekGraf();
        assertEquals("[BM102]", sirali(g.komsulariGetir("BM101")));
        assertEquals("[BM203]", sirali(g.komsulariGetir("BM201")));
        assertEquals("[]", sirali(g.komsulariGetir("BM203")));
        assertEquals("[]", sirali(g.komsulariGetir("YOK")));
    }

    @Test
    void kenarSil() {
        Graf g = ornekGraf();
        assertTrue(g.kenarSil("BM201", "BM203"));
        assertFalse(g.kenarSil("BM201", "BM203"), "olmayan kenar silinemez");
        assertEquals("[]", sirali(g.komsulariGetir("BM201")));
    }

    // ---- Yeni testler ----

    @Test
    void yuzDersEkleyinceBuyur() {
        Graf g = new Graf(2);
        for (int i = 0; i < 100; i++) {
            assertTrue(g.dersEkle("D" + i));
        }
        assertEquals(100, g.dersSayisi());
        assertEquals(100, g.tumDersler().length);
    }

    @Test
    void sifirKapasiteIleCalisir() {
        Graf g = new Graf(0);
        assertTrue(g.dersEkle("A"));
        assertTrue(g.dersEkle("B"));
        assertEquals(2, g.dersSayisi());
    }

    @Test
    void onKosullariGetir() {
        Graf g = ornekGraf();
        assertEquals("[BM102, MT101]", sirali(g.onKosullariGetir("BM201")));
        assertEquals("[]", sirali(g.onKosullariGetir("BM101")));
        assertEquals("[]", sirali(g.onKosullariGetir("YOK")));
    }

    @Test
    void dersSilinceKenarlariDaSilinir() {
        Graf g = ornekGraf();
        assertTrue(g.dersSil("BM201"));
        assertFalse(g.dersSil("BM201"));
        assertEquals(4, g.dersSayisi());
        assertEquals("[]", sirali(g.komsulariGetir("BM102")));
        assertEquals("[]", sirali(g.komsulariGetir("MT101")));
        assertEquals("[]", sirali(g.onKosullariGetir("BM203")));
        assertEquals("[BM102]", sirali(g.komsulariGetir("BM101")), "diğer kenarlar bozulmamalı");
        assertEquals("[BM101, BM102, BM203, MT101]", sirali(g.tumDersler()));
    }

    @Test
    void zincirdeDonguTespiti() {
        Graf g = ornekGraf();
        assertTrue(g.donguOlusturur("BM203", "BM101"), "BM101 → ... → BM203 varken BM203 → BM101 döngü");
        assertTrue(g.donguOlusturur("BM201", "BM102"), "BM102 → BM201 varken ters ok döngü");
        assertTrue(g.donguOlusturur("BM203", "MT101"), "ikinci koldan da döngü bulunmalı");
        assertFalse(g.donguOlusturur("BM101", "BM203"), "aynı yönde ok döngü değil");
        assertFalse(g.donguOlusturur("MT101", "BM102"), "ilgisiz iki ders arasında döngü yok");
    }

    @Test
    void kendineKenarDonguSayilir() {
        Graf g = ornekGraf();
        assertTrue(g.donguOlusturur("BM101", "BM101"));
    }

    @Test
    void olmayanDersteDonguYok() {
        Graf g = ornekGraf();
        assertFalse(g.donguOlusturur("YOK", "BM101"));
        assertFalse(g.donguOlusturur("BM101", "YOK"));
    }

    @Test
    void tumOnKosulZinciri() {
        Graf g = ornekGraf();
        assertEquals("[BM101, BM102, BM201, MT101]", sirali(g.tumOnKosulZinciri("BM203")));
        assertEquals("[BM101, BM102, MT101]", sirali(g.tumOnKosulZinciri("BM201")));
        assertEquals("[]", sirali(g.tumOnKosulZinciri("BM101")));
        assertEquals("[]", sirali(g.tumOnKosulZinciri("YOK")));
    }
    // ---- Topolojik sıralama (Kahn) ----

    /** Sıralamada a, b'den önce mi geliyor? */
    private boolean once(String[] sira, String a, String b) {
        int ia = -1;
        int ib = -1;
        for (int i = 0; i < sira.length; i++) {
            if (sira[i].equals(a)) {
                ia = i;
            }
            if (sira[i].equals(b)) {
                ib = i;
            }
        }
        return ia != -1 && ib != -1 && ia < ib;
    }

    @Test
    void topolojikSiralaOnKosullarOnceGelir() {
        Graf g = ornekGraf();
        String[] sira = g.topolojikSirala();
        assertNotNull(sira);
        assertEquals(5, sira.length);
        assertTrue(once(sira, "BM101", "BM102"));
        assertTrue(once(sira, "BM102", "BM201"));
        assertTrue(once(sira, "MT101", "BM201"));
        assertTrue(once(sira, "BM201", "BM203"));
    }

    @Test
    void topolojikSiralaDonguVarsaNull() {
        Graf g = ornekGraf();
        g.kenarEkle("BM203", "BM101"); // kenarEkle döngüyü kontrol etmez, bilerek döngü kuruyoruz
        assertNull(g.topolojikSirala());
    }

    @Test
    void topolojikSiralaBosGraf() {
        Graf g = new Graf(4);
        assertEquals(0, g.topolojikSirala().length);
    }
}