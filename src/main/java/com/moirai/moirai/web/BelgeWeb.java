package com.moirai.moirai.web;

import com.moirai.moirai.model.NotKaydi;
import com.moirai.moirai.model.Ogrenci;
import com.moirai.moirai.servis.BelgeServisi;
import com.moirai.moirai.servis.IslemHatasi;
import com.moirai.moirai.servis.NotServisi;
import com.moirai.moirai.servis.OgrenciServisi;
import com.moirai.moirai.veriyapilari.BagliListe;
import com.moirai.moirai.veriyapilari.HashTablosu;

/**
 * /belge: yazdırılabilir öğrenci belgesi (transkript) ve doğrulama QR'ı.
 * /dogrula: QR okutulunca açılan sayfa; ağa açık doğrulama sunucusunda da bu sınıf çalışır.
 */
public class BelgeWeb implements WebSayfasi {

    private static final String FORM = """
            <form method="get" action="/belge">
                <input name="no" placeholder="Öğrenci No (2026001)" required>
                <button type="submit">Belge oluştur</button>
            </form>
            """;

    /** true: QR'dan gelen doğrulama isteği; false: belge oluşturma sayfası. */
    private final boolean dogrulamaSayfasi;

    public BelgeWeb(boolean dogrulamaSayfasi) {
        this.dogrulamaSayfasi = dogrulamaSayfasi;
    }

    @Override
    public String isle(HashTablosu<String> parametreler, boolean postMu) {
        String no = parametreler.bul("no");
        if (dogrulamaSayfasi) {
            return dogrulamaHtml(no, parametreler.bul("kod"));
        }
        if (no == null) {
            return FORM;
        }
        try {
            return FORM + belgeHtml(no.trim());
        } catch (IslemHatasi e) {
            return FORM + "<div class='hata'>" + HtmlSablon.kacis(e.getMessage()) + "</div>";
        }
    }

    private String belgeHtml(String no) {
        Ogrenci o = OgrenciServisi.bul(no);
        if (o == null) {
            throw new IslemHatasi("Öğrenci bulunamadı: " + no);
        }
        String adres = BelgeServisi.dogrulamaAdresi(o.getNo());
        return "<div style='display:flex;gap:24px;align-items:flex-start;flex-wrap:wrap'>"
                + "<div style='flex:1;min-width:280px'>" + ogrenciBilgisi(o) + "</div>"
                + "<div style='text-align:center'>" + QrKod.svg(adres, 200)
                + "<div style='font-size:12px;color:#475569'>Doğrulama kodu<br><b style='font-size:16px'>"
                + BelgeServisi.dogrulamaKodu(o.getNo()) + "</b></div></div></div>"
                + "<p style='font-size:12px;color:#475569'>Telefonla QR'ı okutun (telefon aynı Wi-Fi ağında olmalı): "
                + HtmlSablon.kacis(adres) + "</p>"
                + notTablosu(o.getNo());
    }

    private String dogrulamaHtml(String no, String kod) {
        if (!BelgeServisi.dogrula(no, kod)) {
            return "<div class='hata'><b>Belge geçersiz.</b> Kod yanlış ya da belge basıldıktan sonra "
                    + "öğrencinin bilgileri veya notları değişmiş.</div>";
        }
        Ogrenci o = OgrenciServisi.bul(no.trim());
        return "<div class='bilgi'><b>✔ Belge geçerli.</b> Bilgiler Moirai OBS kayıtlarıyla eşleşiyor.</div>"
                + ogrenciBilgisi(o) + notTablosu(o.getNo());
    }

    private static String ogrenciBilgisi(Ogrenci o) {
        return "<h2 style='margin:0 0 6px'>" + HtmlSablon.kacis(o.getAd() + " " + o.getSoyad()) + "</h2>"
                + "<p style='margin:4px 0'>Numara: <b>" + HtmlSablon.kacis(o.getNo()) + "</b></p>"
                + "<p style='margin:4px 0'>Bölüm: " + HtmlSablon.kacis(o.getBolum()) + " · " + o.getSinif() + ". sınıf</p>"
                + "<p style='margin:4px 0'>Genel not ortalaması: <b>" + String.format("%.2f", o.getGno()) + "</b></p>";
    }

    private static String notTablosu(String no) {
        BagliListe<String[]> satirlar = new BagliListe<>();
        for (NotKaydi n : NotServisi.ogrencininNotlari(no)) {
            satirlar.ekle(new String[] {n.getDersKod(), n.getDonem(), String.valueOf(n.getPuan()),
                    NotServisi.harfNotu(n.getPuan())});
        }
        if (satirlar.boyut() == 0) {
            return "<p>Henüz girilmiş not yok.</p>";
        }
        return HtmlSablon.tablo(new String[] {"Ders", "Dönem", "Puan", "Harf"}, satirlar);
    }
}
