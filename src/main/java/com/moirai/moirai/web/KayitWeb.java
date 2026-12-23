package com.moirai.moirai.web;

import com.moirai.moirai.model.Kayit;
import com.moirai.moirai.model.Sube;
import com.moirai.moirai.servis.IslemHatasi;
import com.moirai.moirai.servis.KayitServisi;
import com.moirai.moirai.servis.SubeServisi;
import com.moirai.moirai.veriyapilari.HashTablosu;

/** /kayit sayfası: ders kaydı formu ve "bekleme sıram" sorgusu. */
public class KayitWeb implements WebSayfasi {

    private static String al(HashTablosu<String> p, String anahtar) {
        String v = p.bul(anahtar);
        return v == null ? "" : v.trim();
    }

    @Override
    public String isle(HashTablosu<String> parametreler, boolean postMu) {
        String sonuc = "";

        if (postMu) {
            String islem = al(parametreler, "islem");
            String no = al(parametreler, "no");
            String sube = al(parametreler, "sube");
            String donem = al(parametreler, "donem");
            if (donem.isEmpty()) {
                donem = "2026-GUZ";
            }
            try {
                if ("sorgu".equals(islem)) {
                    int sira = KayitServisi.beklemeSirasi(no, sube);
                    if (sira < 0) {
                        sonuc = "<div class=\"bilgi\">" + HtmlSablon.kacis(no)
                                + " numarası " + HtmlSablon.kacis(sube)
                                + " bekleme listesinde değil.</div>";
                    } else {
                        sonuc = "<div class=\"bilgi\">Bekleme sıranız: " + sira + "</div>";
                    }
                } else {
                    Kayit k = KayitServisi.kaydet(no, sube, donem);
                    if (Kayit.BEKLEMEDE.equals(k.getDurum())) {
                        int sira = KayitServisi.beklemeSirasi(no, sube);
                        sonuc = "<div class=\"bilgi\">Bekleme listesine alındınız, sıranız " + sira + "</div>";
                    } else {
                        sonuc = "<div class=\"bilgi\">Kaydınız alındı</div>";
                    }
                }
            } catch (IslemHatasi e) {
                sonuc = "<div class=\"hata\">" + HtmlSablon.kacis(e.getMessage()) + "</div>";
            }
        }

        StringBuilder secenekler = new StringBuilder();
        for (Sube s : SubeServisi.tumu()) {
            String kod = HtmlSablon.kacis(s.getSubeKod());
            secenekler.append("<option value=\"").append(kod).append("\">")
                    .append(kod).append("</option>");
        }

        String kayitFormu = "<h3>Ders kaydı</h3>"
                + "<form method=\"post\" action=\"/kayit\">"
                + "<input type=\"hidden\" name=\"islem\" value=\"kayit\">"
                + "<input name=\"no\" placeholder=\"Öğrenci no\">"
                + "<select name=\"sube\">" + secenekler + "</select>"
                + "<input name=\"donem\" value=\"2026-GUZ\">"
                + "<button type=\"submit\">Kaydet</button>"
                + "</form>";

        String sorguFormu = "<h3>Bekleme sıram</h3>"
                + "<form method=\"post\" action=\"/kayit\">"
                + "<input type=\"hidden\" name=\"islem\" value=\"sorgu\">"
                + "<input name=\"no\" placeholder=\"Öğrenci no\">"
                + "<select name=\"sube\">" + secenekler + "</select>"
                + "<button type=\"submit\">Sorgula</button>"
                + "</form>";

        return sonuc + kayitFormu + sorguFormu;
    }
}