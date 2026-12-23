package com.moirai.moirai.web;

import com.moirai.moirai.model.Sube;
import com.moirai.moirai.servis.KayitServisi;
import com.moirai.moirai.servis.SubeServisi;
import com.moirai.moirai.veriyapilari.BagliListe;
import com.moirai.moirai.veriyapilari.HashTablosu;

/** /subeler sayfası: şube doluluk tablosu. */
public class SubeWeb implements WebSayfasi {

    @Override
    public String isle(HashTablosu<String> parametreler, boolean postMu) {
        String[] basliklar = {"Kod", "Ders", "Gün", "Saat", "Doluluk", "Bekleyen"};
        BagliListe<String[]> satirlar = new BagliListe<>();
        for (Sube s : SubeServisi.tumu()) {
            satirlar.ekle(new String[]{
                    s.getSubeKod(),
                    s.getDersKod(),
                    s.getGun(),
                    s.getBaslangic() + "-" + s.getBitis(),
                    SubeServisi.kayitliSayisi(s.getSubeKod()) + "/" + s.getKontenjan(),
                    String.valueOf(KayitServisi.beklemeListesi(s.getSubeKod()).boyut())
            });
        }
        return "<p>Toplam " + satirlar.boyut() + " şube.</p>"
                + HtmlSablon.tablo(basliklar, satirlar);
    }
}