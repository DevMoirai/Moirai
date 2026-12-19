package com.moirai.moirai.veriyapilari;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

/** Trie için JUnit 5 testleri. */
class TrieTest {

    private Trie ornekTrie() {
        Trie t = new Trie();
        t.ekle("BM201", "BM201");
        t.ekle("Veri Yapilari", "BM201");
        t.ekle("BM203", "BM203");
        t.ekle("Algoritma Analizi", "BM203");
        t.ekle("BM101", "BM101");
        t.ekle("Programlamaya Giriş", "BM101");
        t.ekle("MT101", "MT101");
        t.ekle("Matematik I", "MT101");
        return t;
    }

    private String sirali(BagliListe<String> liste) {
        String[] dizi = new String[liste.boyut()];
        int i = 0;
        for (String s : liste) {
            dizi[i++] = s;
        }
        java.util.Arrays.sort(dizi); // sadece testte, karşılaştırma için
        return java.util.Arrays.toString(dizi);
    }

    @Test
    void verYazincaVeriYapilariGelir() {
        assertEquals("[BM201]", sirali(ornekTrie().oneriGetir("ver")));
    }

    @Test
    void buyukKucukHarfFarkEtmez() {
        assertEquals("[BM201]", sirali(ornekTrie().oneriGetir("VERİ")));
        assertEquals("[BM201]", sirali(ornekTrie().oneriGetir("Veri y")));
    }

    @Test
    void bm2YazincaBm2xxDersleriGelir() {
        assertEquals("[BM201, BM203]", sirali(ornekTrie().oneriGetir("BM2")));
    }

    @Test
    void ayniKodIkiKezGelmez() {
        // "m" hem MT101 kodunu hem "Matematik I" adını kapsar, MT101 bir kez gelmeli
        assertEquals("[MT101]", sirali(ornekTrie().oneriGetir("m")));
    }

    @Test
    void turkceHarflerCalisir() {
        assertEquals("[BM101]", sirali(ornekTrie().oneriGetir("programlamaya gir")));
    }

    @Test
    void olmayanOnekBosDoner() {
        assertEquals(0, ornekTrie().oneriGetir("xyz").boyut());
    }

    @Test
    void bosOnekBosDoner() {
        assertEquals(0, ornekTrie().oneriGetir("").boyut());
        assertEquals(0, ornekTrie().oneriGetir(null).boyut());
    }

    @Test
    void temizleyinceBosalir() {
        Trie t = ornekTrie();
        t.temizle();
        assertEquals(0, t.oneriGetir("bm").boyut());
    }
}
