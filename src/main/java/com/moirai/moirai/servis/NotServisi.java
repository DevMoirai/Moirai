package com.moirai.moirai.servis;

import com.moirai.moirai.model.Ders;
import com.moirai.moirai.model.NotKaydi;
import com.moirai.moirai.model.Ogrenci;
import com.moirai.moirai.veriyapilari.BagliListe;
import com.moirai.moirai.veriyapilari.HashTablosu;
import com.moirai.moirai.veriyapilari.MergeSort;

import java.util.Comparator;

public final class NotServisi {
    private NotServisi() {

    }

    public static String harfNotu(int puan) {
        if (puan >= 90) return "AA";
        if (puan >= 85) return "BA";
        if (puan >= 80) return "BB";
        if (puan >= 75) return "CB";
        if (puan >= 70) return "CC";
        if (puan >= 65) return "DC";
        if (puan >= 60) return "DD";
        if (puan >= 50) return "FD";
        return "FF";

    }

    public static double katsayi(String harf) {
        if (harf == null) {
            return 0.0;
        }
        return switch (harf) {
            case "AA" -> 4.0;
            case "BA" -> 3.5;
            case "BB" -> 3.0;
            case "CB" -> 2.5;
            case "CC" -> 2.0;
            case "DC" -> 1.5;
            case "DD" -> 1.0;
            case "FD" -> 0.5;
            default -> 0.0;

        };
    }

    public static void dosyadanEkle(NotKaydi n) {
        if (n != null) {
            VeriDeposu.al().notlar.ekle(n);
        }
    }

    public static BagliListe<NotKaydi> tumu() {
        return VeriDeposu.al().notlar;
    }

    public static BagliListe<NotKaydi> ogrencininNotlari(String ogrNo) {
        BagliListe<NotKaydi> sonuc = new BagliListe<>();
        if (ogrNo == null) {
            return sonuc;
        }
        for (NotKaydi n : VeriDeposu.al().notlar) {
            if (n.getOgrNo().equals(ogrNo)) {
                sonuc.ekle(n);
            }
        }
        return sonuc;
    }

    public static BagliListe<NotKaydi> dersinNotlari(String dersKod) {
        BagliListe<NotKaydi> sonuc = new BagliListe<>();
        if (dersKod == null) {
            return sonuc;
        }
        for (NotKaydi n : VeriDeposu.al().notlar) {
            if (n.getDersKod().equals(dersKod)) {
                sonuc.ekle(n);
            }
        }
        return sonuc;
    }

    public static boolean dersiGectiMi(String ogrNo, String dersKod) {
        if (ogrNo == null || dersKod == null) {
            return false;
        }
        for (NotKaydi n : VeriDeposu.al().notlar) {
            if (n.getOgrNo().equals(ogrNo) && n.getDersKod().equals(dersKod) && n.getPuan() >= 60) {
                return true;
            }
        }
        return false;
    }

    public static void ogrenciNotlariniSil(String ogrNo) {
        if (ogrNo == null) {
            return;
        }
        BagliListe<NotKaydi> notlar = VeriDeposu.al().notlar;
        boolean silindi = false;
        for (int i = notlar.boyut() - 1; i >= 0; i--) {
            if (notlar.get(i).getOgrNo().equals(ogrNo)) {
                notlar.silIndeks(i);
                silindi = true;
            }
        }
        if (silindi) {
            VeriDeposu.al().degistiIsaretle();
        }
    }

    public static void gnoHesapla(String ogrNo) {
        Ogrenci ogrenci = VeriDeposu.al().ogrenciler.bul(ogrNo);
        if (ogrenci == null) {
            return;
        }
        //Aynı ders birden cok kez girilmişse sadece son girileni tutmak icin
        HashTablosu<NotKaydi> sonNotlar = new HashTablosu<>();
        for (NotKaydi n : VeriDeposu.al().notlar) {
            if (n.getOgrNo().equals(ogrNo)) {
                if (sonNotlar.varMi(n.getDersKod())) {
                    sonNotlar.guncelle(n.getDersKod(), n);
                } else {
                    sonNotlar.ekle(n.getDersKod(), n);
                }
            }
        }


        double toplamAgirlikli = 0.0;
        int toplamKredi = 0;

        for (NotKaydi n : sonNotlar.tumDegerler()) {
            Ders ders = VeriDeposu.al().dersler.bul(n.getDersKod());
            if (ders != null) {
                double katsayi = katsayi(harfNotu(n.getPuan()));
                toplamAgirlikli += katsayi * ders.getKredi();
                toplamKredi += ders.getKredi();
            }
        }

        if (toplamKredi == 0) {
            ogrenci.setGno(0.0);
        } else {
            ogrenci.setGno(toplamAgirlikli / toplamKredi);
        }
    }
    public static void tumGnolariHesapla(){
        for (Ogrenci o:VeriDeposu.al().ogrenciler.tumDegerler()){
            gnoHesapla(o.getNo());
        }
    }

    private static NotKaydi kayitbul(String ogrNo,String dersKod,String donem){
        if (ogrNo==null || dersKod==null || donem==null){
            return null;
        }
        for (NotKaydi n:VeriDeposu.al().notlar){
            if (n.getOgrNo().equals(ogrNo) && n.getDersKod().equals(dersKod) && n.getDonem().equals(donem)){
                return n;
            }
        }
        return null;
    }

    private static void puanKontrol(int puan){
        if (puan<Kurallar.PUAN_EN_AZ || puan>Kurallar.PUAN_EN_COK){
            throw new IslemHatasi("Puan 0 ile 100 arasında olmalıdır.");
        }
    }

    public static void notGir(String ogrNo,String dersKod,int puan,String donem){
        ogrNo = ogrNo == null ? "" : ogrNo.trim();
        if (VeriDeposu.al().ogrenciler.bul(ogrNo)==null){
            throw new IslemHatasi("Ogrenci Bulunamadı: " +ogrNo);
        }
        Ders ders = DersServisi.bul(dersKod); // "bm201" de bulunur
        if (ders==null){
            throw new IslemHatasi("Ders Bulunamadı: " +dersKod);
        }
        dersKod = ders.getKod();
        puanKontrol(puan);
        String temizDonem=Kurallar.donem(donem); // 2026-GUZ biçimi, yıl 2020-2030
        if (kayitbul(ogrNo, dersKod, temizDonem) != null){
            throw new IslemHatasi("Bu öğrencinin bu ders ve dönemde zaten notu var.");
        }

        NotKaydi yeni= new NotKaydi(ogrNo, dersKod, puan, temizDonem);
        VeriDeposu.al().notlar.ekle(yeni);
        VeriDeposu.al().geriAlYigini.it(new NotIslemi("EKLE",yeni,0));
        gnoHesapla(ogrNo);
        VeriDeposu.al().degistiIsaretle();
    }

    public static void notDuzelt(String ogrNo,String dersKod,String donem,int yeniPuan){
        puanKontrol(yeniPuan);
        NotKaydi kayit=kayitbul(ogrNo, dersKod, donem);
        if (kayit==null){
            throw new IslemHatasi("Düzeltilecek not kaydı bulunamadı.");
        }
        int eskiPuan=kayit.getPuan();
        kayit.setPuan(yeniPuan);
        VeriDeposu.al().geriAlYigini.it(new NotIslemi("DUZELT",kayit,eskiPuan));
        gnoHesapla(ogrNo);
        VeriDeposu.al().degistiIsaretle();
    }
    public static void notSil(String ogrNo,String dersKod,String donem){
        NotKaydi kayit=kayitbul(ogrNo, dersKod, donem);
        if (kayit==null){
            throw new IslemHatasi("Silinecek not kaydı bulunamadı.");
        }
        VeriDeposu.al().notlar.sil(kayit);
        VeriDeposu.al().geriAlYigini.it(new NotIslemi("SIL",kayit,kayit.getPuan()));
        gnoHesapla(ogrNo);
        VeriDeposu.al().degistiIsaretle();
    }
    public static String geriAl(){
        if (VeriDeposu.al().geriAlYigini.bosMu()){
            throw new IslemHatasi("Geri Alınacak işlem yok");
        }
        NotIslemi islem=VeriDeposu.al().geriAlYigini.cek();
        switch (islem.tur){
            case "EKLE" -> VeriDeposu.al().notlar.sil(islem.kayit);
            case "SIL" -> VeriDeposu.al().notlar.ekle(islem.kayit);
            case "DUZELT" -> islem.kayit.setPuan(islem.eskiPuan);
        }
        gnoHesapla(islem.kayit.getOgrNo());
        VeriDeposu.al().degistiIsaretle();
        return islem.kayit.getDersKod() + " notu geri alındı";
    }

    public static BagliListe<NotKaydi> sirala(String olcut){
        BagliListe<NotKaydi> tum = VeriDeposu.al().notlar;
        NotKaydi[] dizi= new NotKaydi[tum.boyut()];
        int i=0;
        for (NotKaydi n:tum){
            dizi[i++]=n;
        }
        Comparator<NotKaydi> karsilastirici = switch (olcut==null ? "": olcut){
            case "PUAN" -> (a,b) -> Integer.compare(b.getPuan(), a.getPuan());
            case "OGRENCI" -> (a,b) -> a.getOgrNo().compareTo(b.getOgrNo());
            case "DERS" -> (a,b) -> a.getDersKod().compareTo(b.getDersKod());
            default -> throw new IslemHatasi("Gecersiz sıralama ölçütü kullandınız: "+ olcut);
        };
        MergeSort.sirala(dizi,karsilastirici);

        BagliListe<NotKaydi> sonuc= new BagliListe<>();
        for (NotKaydi n:dizi){
            sonuc.ekle(n);
        }
        return sonuc;
    }
}

