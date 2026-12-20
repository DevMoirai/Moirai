package com.moirai.moirai.web;

import com.moirai.moirai.model.NotKaydi;
import com.moirai.moirai.model.Ogrenci;
import com.moirai.moirai.servis.IslemHatasi;
import com.moirai.moirai.servis.NotServisi;
import com.moirai.moirai.servis.OgrenciServisi;
import com.moirai.moirai.veriyapilari.BagliListe;
import com.moirai.moirai.veriyapilari.HashTablosu;

/** /ogrenci: numarası girilen öğrencinin bilgileri, GNO'su ve notları. */
public class OgrenciWeb implements WebSayfasi {

    private static final String FORM = """
            <form method="post" action="/ogrenci">
                <input name="no" placeholder="Öğrenci No (2026001)" required>
                <button type="submit">Göster</button>
            </form>
            """;

    @Override
    public String isle(HashTablosu<String> parametreler, boolean postMu) {
        String no = parametreler.bul("no");
        if (no == null) {
            return FORM;
        }
        try {
            return FORM + ogrenciHtml(no.trim());
        } catch (IslemHatasi e) {
            return FORM + "<div class='hata'>" + HtmlSablon.kacis(e.getMessage()) + "</div>";
        }
    }

    private String ogrenciHtml(String no) {
        Ogrenci o = OgrenciServisi.bul(no);
        if (o == null) {
            throw new IslemHatasi("Öğrenci bulunamadı: " + no);
        }
        BagliListe<String[]> notlar = new BagliListe<>();
        for (NotKaydi n : NotServisi.ogrencininNotlari(no)) {
            notlar.ekle(new String[] {n.getDersKod(), String.valueOf(n.getPuan()),
                    NotServisi.harfNotu(n.getPuan()), n.getDonem()});
        }
        return "<h2>" + HtmlSablon.kacis(o.getAd() + " " + o.getSoyad()) + "</h2>"
                + "<p>" + HtmlSablon.kacis(o.getNo() + " · " + o.getBolum() + " · " + o.getSinif() + ". sınıf")
                + " · <strong>GNO: " + String.format("%.2f", o.getGno()) + "</strong></p>"
                + HtmlSablon.tablo(new String[] {"Ders", "Puan", "Harf", "Dönem"}, notlar);
    }
}
