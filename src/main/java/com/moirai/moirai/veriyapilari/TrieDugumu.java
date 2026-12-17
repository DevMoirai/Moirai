package com.moirai.moirai.veriyapilari;

/**
 * Trie'nin bir düğümü: bir harf.
 * Çocuklar bağlı liste olarak tutulur: ilkCocuk ilk çocuğu, kardes aynı ebeveynin bir sonraki çocuğunu gösterir.
 * Böylece Türkçe harfler (ç, ğ, ı, ö, ş, ü) için 29 kutulu dizi gerekmez.
 */
class TrieDugumu {
    char harf;                    // bu düğümün harfi
    TrieDugumu ilkCocuk;          // altındaki ilk harf
    TrieDugumu kardes;            // aynı seviyedeki bir sonraki harf
    BagliListe<String> dersKodlari = new BagliListe<>(); // burada biten kelimelerin ders kodları

    TrieDugumu(char harf) {
        this.harf = harf;
    }

    /** Bu düğümün altında verilen harfi taşıyan çocuğu döner, yoksa null. O(çocuk sayısı) */
    TrieDugumu cocukBul(char h) {
        TrieDugumu gezen = ilkCocuk;
        while (gezen != null) {
            if (gezen.harf == h) {
                return gezen;
            }
            gezen = gezen.kardes;
        }
        return null;
    }

    /** Verilen harfin çocuğunu döner; yoksa oluşturup çocuk listesinin başına ekler. */
    TrieDugumu cocukBulYaDaEkle(char h) {
        TrieDugumu cocuk = cocukBul(h);
        if (cocuk == null) {
            cocuk = new TrieDugumu(h);
            cocuk.kardes = ilkCocuk;
            ilkCocuk = cocuk;
        }
        return cocuk;
    }
}
