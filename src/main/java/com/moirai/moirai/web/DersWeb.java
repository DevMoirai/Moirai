package com.moirai.moirai.web;

import com.moirai.moirai.model.Ders;
import com.moirai.moirai.servis.DersServisi;
import com.moirai.moirai.veriyapilari.BagliListe;
import com.moirai.moirai.veriyapilari.HashTablosu;

/** /dersler sayfası: ders tablosu, ?ara= ile Trie önek araması (ad ya da kod). */
public class DersWeb implements WebSayfasi {

    @Override
    public String isle(HashTablosu<String> parametreler, boolean postMu) {
        String ara = parametreler.bul("ara");
        if (ara == null) {
            ara = "";
        }
        ara = ara.trim();

        BagliListe<Ders> dersler = ara.isEmpty() ? DersServisi.tumu() : DersServisi.oneri(ara);

        String formHtml = """
                <form method="get" action="/dersler">
                    <input name="ara" value="%s" placeholder="Ad ya da kodun başı (örn. ver, bm2)">
                    <button type="submit">Ara</button>
                </form>
                """.formatted(HtmlSablon.kacis(ara));

        String bilgi = ara.isEmpty()
                ? "<p>Toplam " + dersler.boyut() + " ders.</p>"
                : "<p>\"" + HtmlSablon.kacis(ara) + "\" ile başlayan " + dersler.boyut() + " ders bulundu.</p>";

        String[] basliklar = {"Kod", "Ad", "Kredi", "Yarıyıl", "Ön koşullar"};
        BagliListe<String[]> satirlar = new BagliListe<>();
        for (Ders d : dersler) {
            String[] onKosullar = DersServisi.onKosullariGetir(d.getKod());
            satirlar.ekle(new String[]{
                    d.getKod(),
                    d.getAd(),
                    String.valueOf(d.getKredi()),
                    String.valueOf(d.getYariyil()),
                    onKosullar.length == 0 ? "-" : String.join(", ", onKosullar)
            });
        }
        return formHtml + bilgi + HtmlSablon.tablo(basliklar, satirlar);
    }
}