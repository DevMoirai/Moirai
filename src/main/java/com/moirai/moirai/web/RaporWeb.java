package com.moirai.moirai.web;

import com.moirai.moirai.model.Ogrenci;
import com.moirai.moirai.servis.OgrenciServisi;
import com.moirai.moirai.veriyapilari.BagliListe;
import com.moirai.moirai.veriyapilari.HashTablosu;

/** /rapor: GNO'su en yüksek 10 öğrenci. */
public class RaporWeb implements WebSayfasi {

    @Override
    public String isle(HashTablosu<String> parametreler, boolean postMu) {
        BagliListe<String[]> satirlar = new BagliListe<>();
        int sira = 1;
        for (Ogrenci o : OgrenciServisi.enYuksekGno(10)) {
            satirlar.ekle(new String[] {String.valueOf(sira++), o.getNo(), o.getAd() + " " + o.getSoyad(),
                    o.getBolum(), String.format("%.2f", o.getGno())});
        }
        return "<p>GNO'su en yüksek 10 öğrenci</p>"
                + HtmlSablon.tablo(new String[] {"Sıra", "No", "Ad Soyad", "Bölüm", "GNO"}, satirlar);
    }
}
