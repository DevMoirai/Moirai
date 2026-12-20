package com.moirai.moirai.web;

import com.moirai.moirai.model.Ders;
import com.moirai.moirai.servis.DersServisi;
import com.moirai.moirai.veriyapilari.BagliListe;
import com.moirai.moirai.veriyapilari.HashTablosu;

/** /plan sayfası: kredi sınırlı dönem planı tablosu (?kredi=30). */
public class PlanWeb implements WebSayfasi {

    @Override
    public String isle(HashTablosu<String> parametreler, boolean postMu) {
        int sinir = DersServisi.VARSAYILAN_KREDI_SINIRI;
        String mesajHtml = "";
        String krediYazi = parametreler.bul("kredi");
        if (krediYazi != null && !krediYazi.isBlank()) {
            try {
                sinir = Integer.parseInt(krediYazi.trim());
                if (sinir < 1) {
                    throw new NumberFormatException();
                }
            } catch (NumberFormatException e) {
                sinir = DersServisi.VARSAYILAN_KREDI_SINIRI;
                mesajHtml = "<div class='hata'>Kredi sınırı pozitif bir tam sayı olmalı. "
                        + sinir + " kullanıldı.</div>";
            }
        }

        String formHtml = """
                <form method="get" action="/plan">
                    <input name="kredi" type="number" min="1" max="60" value="%d">
                    <button type="submit">Plan oluştur</button>
                </form>
                """.formatted(sinir);

        BagliListe<BagliListe<Ders>> plan = DersServisi.donemPlaniOlustur(sinir);
        if (plan == null) {
            return mesajHtml + formHtml
                    + "<div class='hata'>Ön koşullarda döngü var, dönem planı oluşturulamadı.</div>";
        }

        String[] basliklar = {"Dönem", "Dersler", "Kredi"};
        BagliListe<String[]> satirlar = new BagliListe<>();
        int donemNo = 1;
        for (BagliListe<Ders> donem : plan) {
            String dersYazisi = "";
            int kredi = 0;
            for (Ders d : donem) {
                if (!dersYazisi.isEmpty()) {
                    dersYazisi += ", ";
                }
                dersYazisi += d.getKod() + " (" + d.getAd() + ")";
                kredi += d.getKredi();
            }
            satirlar.ekle(new String[]{donemNo + ". Dönem", dersYazisi, String.valueOf(kredi)});
            donemNo++;
        }

        String ozet = "<p>" + (donemNo - 1) + " dönem · dönem kredi sınırı " + sinir + "</p>";
        return mesajHtml + formHtml + ozet + HtmlSablon.tablo(basliklar, satirlar);
    }
}