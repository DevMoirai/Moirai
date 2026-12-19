package com.moirai.moirai.veriyapilari;

import java.util.Locale;

/**
 * Ders kodu ve adı için önek ağacı (Trie).
 * "ver" yazılınca "Veri Yapilari" dersinin kodunu, "bm2" yazılınca BM2xx derslerini bulur.
 * Arama, ders sayısından bağımsız olarak önek uzunluğu kadar adımda önekin sonuna iner: O(m).
 */
public class Trie {

    private static final Locale TURKCE = Locale.forLanguageTag("tr");

    private TrieDugumu kok = new TrieDugumu(' ');

    /** Türkçe kurallarına göre küçük harfe çevirir ("I" → "ı", "İ" → "i"). */
    private String kucult(String s) {
        return s.trim().toLowerCase(TURKCE);
    }

    /**
     * Kelimeyi harf harf ağaca ekler, sonuna dersKod'u yazar.
     * Hem kodu ("bm201") hem adı ("veri yapilari") eklemek için kullanılır. O(kelime uzunluğu)
     */
    public void ekle(String kelime, String dersKod) {
        if (kelime == null || dersKod == null) {
            return;
        }
        String k = kucult(kelime);
        if (k.isEmpty()) {
            return;
        }
        TrieDugumu gezen = kok;
        for (int i = 0; i < k.length(); i++) {
            gezen = gezen.cocukBulYaDaEkle(k.charAt(i));
        }
        if (!iceriyor(gezen.dersKodlari, dersKod)) {
            gezen.dersKodlari.ekle(dersKod);
        }
    }

    /**
     * Önekle başlayan bütün kelimelerin ders kodları (her kod bir kez).
     * Önce önekin sonuna iner (O(m)), sonra oradan DFS ile alt ağacı gezer.
     * Önek boşsa ya da hiçbir kelime bu önekle başlamıyorsa boş liste döner.
     */
    public BagliListe<String> oneriGetir(String onek) {
        BagliListe<String> sonuc = new BagliListe<>();
        if (onek == null) {
            return sonuc;
        }
        String k = kucult(onek);
        if (k.isEmpty()) {
            return sonuc;
        }
        // 1) Önekin son harfine in
        TrieDugumu gezen = kok;
        for (int i = 0; i < k.length(); i++) {
            gezen = gezen.cocukBul(k.charAt(i));
            if (gezen == null) {
                return sonuc; // bu önekle başlayan kelime yok
            }
        }
        // 2) Oradan aşağısını DFS ile gez
        topla(gezen, sonuc);
        return sonuc;
    }

    /** DFS: düğümdeki ve altındaki bütün ders kodlarını sonuca ekler (tekrarsız). */
    private void topla(TrieDugumu dugum, BagliListe<String> sonuc) {
        for (String kod : dugum.dersKodlari) {
            if (!iceriyor(sonuc, kod)) {
                sonuc.ekle(kod);
            }
        }
        TrieDugumu cocuk = dugum.ilkCocuk;
        while (cocuk != null) {
            topla(cocuk, sonuc);
            cocuk = cocuk.kardes;
        }
    }

    /** Ağacı boşaltır. Ders silinince ya da adı değişince ağaç baştan kurulur. */
    public void temizle() {
        kok = new TrieDugumu(' ');
    }

    private boolean iceriyor(BagliListe<String> liste, String deger) {
        for (String s : liste) {
            if (s.equals(deger)) {
                return true;
            }
        }
        return false;
    }
}
