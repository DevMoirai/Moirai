package com.moirai.moirai.servis;
import com.moirai.moirai.model.Sube;
import com.moirai.moirai.model.Kayit;
import com.moirai.moirai.model.Ders;
import com.moirai.moirai.model.NotKaydi;
import com.moirai.moirai.model.Ogrenci;
import com.moirai.moirai.veriyapilari.AVLAgaci;
import com.moirai.moirai.veriyapilari.BagliListe;
import com.moirai.moirai.veriyapilari.Graf;
import com.moirai.moirai.veriyapilari.HashTablosu;
import com.moirai.moirai.veriyapilari.Yigin;
import com.moirai.moirai.veriyapilari.kuyruk.Kuyruk;


public final class VeriDeposu {
    private static final VeriDeposu ORNEK = new VeriDeposu();

    private VeriDeposu(){
    }
    public static VeriDeposu al(){
        return ORNEK;
    }
    public final HashTablosu<Ogrenci> ogrenciler=new HashTablosu<>();
    public final AVLAgaci ogrenciAgaci = new AVLAgaci();
    public final HashTablosu<Ders> dersler = new HashTablosu<>();
    public final Graf onKosulGrafi = new Graf(16);
    public final HashTablosu<Kuyruk<String>> beklemeListeleri=new HashTablosu<>();
    public final HashTablosu<Sube> subeler = new HashTablosu<>();
    public final BagliListe<Kayit> kayitlar = new BagliListe<>();
    public final BagliListe<NotKaydi> notlar=new BagliListe<>();
    public final Yigin<NotIslemi> geriAlYigini=new Yigin<>();

    private boolean degisti=false;

    public void degistiIsaretle(){
        degisti=true;
    }
    public boolean degistiMi(){
        return degisti;
    }
    public void kaydedildi(){
        degisti=false;
    }
}
