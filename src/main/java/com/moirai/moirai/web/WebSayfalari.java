package com.moirai.moirai.web;

public final class WebSayfalari {
    private WebSayfalari(){

    }
    public static void kaydet(){
        WebSunucusu.sayfaEkle("/","Ana Sayfa",new AnaSayfaWeb());
        WebSunucusu.sayfaEkle("/ogrenci", "Öğrenci", new OgrenciWeb());
        WebSunucusu.sayfaEkle("/rapor", "Rapor", new RaporWeb());
        WebSunucusu.sayfaEkle("/not","Notlar",new NotWeb());

        WebSunucusu.sayfaEkle("/dersler", "Dersler", new DersWeb());
        WebSunucusu.sayfaEkle("/plan", "Dönem Planı", new PlanWeb());
        WebSunucusu.sayfaEkle("/subeler", "Şubeler", new SubeWeb());
        WebSunucusu.sayfaEkle("/kayit", "Kayıt", new KayitWeb());
        WebSunucusu.sayfaEkle("/belge", "Belge (QR)", new BelgeWeb(false));
    }

}
