package com.moirai.moirai.web;

import com.moirai.moirai.servis.IslemHatasi;
import com.moirai.moirai.veriyapilari.BagliListe;
import com.moirai.moirai.veriyapilari.HashTablosu;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import javafx.application.Platform;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Executors;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;

public final class WebSunucusu {
    private static HttpServer sunucu;
    /** Ağa açık, sadece /dogrula sayfasını sunan ikinci sunucu (telefondan QR okutmak için). */
    private static HttpServer dogrulamaSunucusu;
    private static final BagliListe<String[]>menuler=new BagliListe<>();

    private WebSunucusu(){

    }
    public static void baslat(int port) throws IOException{
        menuler.temizle();
        sunucu=HttpServer.create(new InetSocketAddress("127.0.0.1",port),0);
        sunucu.setExecutor(Executors.newFixedThreadPool(4));
        WebSayfalari.kaydet();
        sunucu.start();
    }

    public static void sayfaEkle(String yol,String menuAdi,WebSayfasi s){
        menuler.ekle(new String[]{yol,menuAdi});
        sunucu.createContext(yol,istek -> cevapla(istek,yol,menuAdi,s,null));
    }

    /**
     * Doğrulama sunucusu bütün ağ kartlarını dinler ki aynı Wi-Fi'daki telefon bağlanabilsin.
     * Üzerinde sadece okuma yapan /dogrula vardır; not ve kayıt formları 127.0.0.1'de kalır.
     */
    public static void dogrulamaBaslat(int port) throws IOException{
        dogrulamaSunucusu=HttpServer.create(new InetSocketAddress("0.0.0.0",port),0);
        dogrulamaSunucusu.setExecutor(Executors.newFixedThreadPool(2));
        WebSayfasi s=new BelgeWeb(true);
        dogrulamaSunucusu.createContext("/dogrula",istek -> cevapla(istek,"/dogrula","Belge Doğrulama",s,""));
        dogrulamaSunucusu.start();
    }

    public static void durdur(){
        if (sunucu!=null){
            sunucu.stop(0);
            sunucu=null;
        }
        if (dogrulamaSunucusu!=null){
            dogrulamaSunucusu.stop(0);
            dogrulamaSunucusu=null;
        }
    }

    /** menuHtml null ise ana menü kullanılır; doğrulama sayfasında menü gösterilmez. */
    private static void cevapla(HttpExchange istek,String yol,String menuAdi,WebSayfasi s,String menuHtml) throws IOException{
        String menu = menuHtml != null ? menuHtml : menuOlustur();
        String istekYolu = istek.getRequestURI().getPath();
        if (yol.equals("/") && !istekYolu.equals("/")){
            gonder(istek,404,HtmlSablon.sayfa("Bulunamadı","<div class='hata'>404 - Sayfa Bulunamadı.</div>",menu));
            return;
        }

        boolean postMu=istek.getRequestMethod().equalsIgnoreCase("POST");
        String ham= postMu ? new String(istek.getRequestBody().readAllBytes(), StandardCharsets.UTF_8):istek.getRequestURI().getRawQuery();

        HashTablosu<String> parametreler = parametreCoz(ham);
        String govde;
        try {
            FutureTask<String> is =new FutureTask<>(() -> s.isle(parametreler,postMu));
            Platform.runLater(is);
            govde=is.get(5, TimeUnit.SECONDS);
        } catch (ExecutionException e) {
            String mesaj = (e.getCause() instanceof IslemHatasi) ? e.getCause().getMessage():"Sunucu Hatası:" + e.getCause().getMessage();
            govde="<div class='hata'>" + HtmlSablon.kacis(mesaj) + "</div>";
        }
        catch (Exception e){
            govde="<div class='hata'>Zaman aşımı veya sunucu hatası.</div>";
        }

        String tamHtml = HtmlSablon.sayfa(menuAdi, govde, menu);
        gonder(istek, 200, tamHtml);

    }

    private static HashTablosu<String > parametreCoz(String ham){
        HashTablosu<String > tablo=new HashTablosu<>();
        if (ham==null || ham.isEmpty()){
            return tablo;
        }
        for (String parca:ham.split("&")){
            String[] kv = parca.split("=",2);
            String anahtar= URLDecoder.decode(kv[0],StandardCharsets.UTF_8);
            String deger= kv.length>1 ? URLDecoder.decode(kv[1],StandardCharsets.UTF_8) : "";
            if (tablo.varMi(anahtar)){
                tablo.guncelle(anahtar,deger);
            }
            else {
                tablo.ekle(anahtar,deger);
            }
        }
        return tablo;
    }
    public static String menuOlustur(){
        StringBuilder sb= new StringBuilder();
        for (String[] m:menuler){
            sb.append("<a href='").append(HtmlSablon.kacis(m[0])).append("'>").append(HtmlSablon.kacis(m[1])).append("</a>");
        }
        return sb.toString();
    }

    private static void gonder(HttpExchange istek,int durum,String html)throws IOException{
        byte[] bytes= html.getBytes(StandardCharsets.UTF_8);
        istek.getResponseHeaders().set("Content-Type","text/html; charset=utf-8");
        istek.sendResponseHeaders(durum,bytes.length);
        try(OutputStream os= istek.getResponseBody()) {
            os.write(bytes);
        }
    }
}
