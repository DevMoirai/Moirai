package com.moirai.moirai.web;

import com.moirai.moirai.model.NotKaydi;
import com.moirai.moirai.servis.IslemHatasi;
import com.moirai.moirai.servis.NotServisi;
import com.moirai.moirai.veriyapilari.BagliListe;
import com.moirai.moirai.veriyapilari.HashTablosu;

public class NotWeb implements WebSayfasi {
    @Override
    public String isle(HashTablosu<String> parametreler,boolean postMu){
        String mesajHtml = "";

        if (postMu){
            try {
                String ogrNo = parametreler.bul("ogrNo");
                String dersKod = parametreler.bul("dersKod");
                String puanStr = parametreler.bul("puan");
                String donem = parametreler.bul("donem");
                int puan = Integer.parseInt(puanStr==null ? "" : puanStr.trim());
                NotServisi.notGir(ogrNo,dersKod,puan,donem);
                mesajHtml="<div class='bilgi'>Not başarıyla kaydedildi.</div>";
            }catch (NumberFormatException e){
                mesajHtml="<div class ='hata'>Puan Tam Sayı Olmalıdır.</div>";
            }catch (IslemHatasi e){
                mesajHtml="<div class='hata'>" + HtmlSablon.kacis(e.getMessage()) + "</div>";
            }
        }

        String formHtml= """
                <form method="post" action="/not">
                    <input name="ogrNo" placeholder="Öğrenci No" required>
                    <input name="dersKod" placeholder="Ders Kodu" required>
                    <input name="puan" type="number" min="0" max="100" placeholder="Puan" required>
                    <input name="donem" placeholder="Dönem (2026-GUZ)" required>
                    <button type="submit">Not Gir</button>
                </form>
                """;

        String[] basliklar ={"Öğrenci","Ders","Puan","Harf","Dönem"};
        BagliListe<String[]> satirlar=new BagliListe<>();
        for (NotKaydi n: NotServisi.tumu()){
            satirlar.ekle(new String[]{
                    n.getOgrNo(),
                    n.getDersKod(),
                    String.valueOf(n.getPuan()),
                    NotServisi.harfNotu(n.getPuan()),
                    n.getDonem()
            });
        }
        return mesajHtml+formHtml+HtmlSablon.tablo(basliklar,satirlar);
    
    }
    
}
