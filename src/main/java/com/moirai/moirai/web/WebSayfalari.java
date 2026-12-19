package com.moirai.moirai.web;

public final class WebSayfalari {
    private WebSayfalari(){

    }
    public static void kaydet(){
        WebSunucusu.sayfaEkle("/","Ana Sayfa",new AnaSayfaWeb());
        WebSunucusu.sayfaEkle("/not","Notlar",new NotWeb());

    }

}
