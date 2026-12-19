package com.moirai.moirai.web;

import com.moirai.moirai.servis.VeriDeposu;
import com.moirai.moirai.veriyapilari.HashTablosu;

public class AnaSayfaWeb  implements WebSayfasi{

    @Override
    public String isle(HashTablosu<String> parametreler,boolean postMu){
        VeriDeposu depo = VeriDeposu.al();
        int ogrenciSayisi= depo.ogrenciler.getBoyut();
        int dersSayisi=depo.dersler.getBoyut();
        int notSatisi = depo.notlar.boyut();
        return """
                 <p>Moirai OBS Web Arayüzüne Hoş Geldiniz.</p>
                 <ul>
                     <li><strong>Kayıtlı Öğrenci:</strong> %d</li>
                     <li><strong>Tanımlı Ders:</strong> %d</li>
                     <li><strong>Girilen Not:</strong> %d</li>
                 </ul>
                 <p><a href="/not">Not Yönetimi Sayfasına Git →</a></p>
                 """.formatted(ogrenciSayisi,dersSayisi,notSatisi);

    }
    
}
