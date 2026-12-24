package com.moirai.moirai.servis;

import com.moirai.moirai.model.Kayit;
import com.moirai.moirai.model.Sube;
import com.moirai.moirai.veriyapilari.BagliListe;
import com.moirai.moirai.veriyapilari.MergeSort;
import com.moirai.moirai.veriyapilari.kuyruk.Kuyruk;

import java.util.Comparator;

public class SubeServisi {

    private static final String[] GUNLER = {"PAZARTESI", "SALI", "CARSAMBA", "PERSEMBE", "CUMA"};

    private static int gunSirasi(String gun) {
        for (int i = 0; i < GUNLER.length; i++) {
            if (GUNLER[i].equals(gun)) {
                return i;
            }
        }
        return -1;
    }

    public static boolean cakisiyor(Sube a, Sube b) {
        if (!a.getGun().equals(b.getGun())) return false;
        return a.baslangicDakika() < b.bitisDakika() && b.baslangicDakika() < a.bitisDakika();
    }

    private static void kontrolEt(Sube s) {
        if (s.getKontenjan() <= 0) {
            throw new IslemHatasi("Kontenjan 0'dan büyük olmalı.");
        }
        if (gunSirasi(s.getGun()) < 0) {
            throw new IslemHatasi("Geçersiz gün: " + s.getGun());
        }
        try {
            if (s.baslangicDakika() >= s.bitisDakika()) {
                throw new IslemHatasi("Başlangıç saati bitiş saatinden önce olmalı.");
            }
        } catch (IllegalArgumentException e) {
            throw new IslemHatasi("Saat biçimi hatalı (örnek: 10:30).");
        }
    }

    public static void ac(Sube s) {
        VeriDeposu d = VeriDeposu.al();
        if (DersServisi.bul(s.getDersKod()) == null) {
            throw new IslemHatasi("Böyle bir ders yok.");
        }
        kontrolEt(s);
        if (d.subeler.varMi(s.getSubeKod())) {
            throw new IslemHatasi("Bu şube kodu zaten var.");
        }
        d.subeler.ekle(s.getSubeKod(), s);
        d.beklemeListeleri.ekle(s.getSubeKod(), new Kuyruk<>());
        d.degistiIsaretle();
    }

    public static void sil(String subeKod) {
        VeriDeposu d = VeriDeposu.al();
        if (!d.subeler.varMi(subeKod)) {
            throw new IslemHatasi("Böyle bir şube yok.");
        }
        for (Kayit k : d.kayitlar) {
            if (k.getSubeKod().equals(subeKod)) {
                throw new IslemHatasi("Önce kayıtları silin.");
            }
        }
        d.subeler.sil(subeKod);
        d.beklemeListeleri.sil(subeKod);
        d.degistiIsaretle();
    }

    public static void guncelle(Sube s) {
        VeriDeposu d = VeriDeposu.al();
        Sube eski = d.subeler.bul(s.getSubeKod());
        if (eski == null) {
            throw new IslemHatasi("Böyle bir şube yok.");
        }
        kontrolEt(s);
        int kayitli = kayitliSayisi(s.getSubeKod());
        if (s.getKontenjan() < kayitli) {
            throw new IslemHatasi("Kontenjan kayıtlı öğrenci sayısının (" + kayitli + ") altına inemez.");
        }
        // Gün/saat değiştiyse kayıtlı öğrencilerde çakışma oluşuyor mu?
        for (Kayit k : d.kayitlar) {
            if (!k.getSubeKod().equals(s.getSubeKod()) || !Kayit.KAYITLI.equals(k.getDurum())) continue;
            for (Kayit o : d.kayitlar) {
                if (!o.getOgrNo().equals(k.getOgrNo())) continue;
                if (!Kayit.KAYITLI.equals(o.getDurum())) continue;
                if (!o.getDonem().equals(k.getDonem())) continue;
                if (o.getSubeKod().equals(s.getSubeKod())) continue;
                Sube diger = d.subeler.bul(o.getSubeKod());
                if (diger != null && cakisiyor(s, diger)) {
                    throw new IslemHatasi(k.getOgrNo() + " numaralı öğrencide " + diger.getSubeKod() + " ile saat çakışması oluşur.");
                }
            }
        }
        d.subeler.guncelle(s.getSubeKod(), s);
        d.degistiIsaretle();
        if (s.getKontenjan() > eski.getKontenjan()) {
            KayitServisi.beklemedenYerlestir(s.getSubeKod());
        }
    }

    public static Sube bul(String subeKod) {
        return VeriDeposu.al().subeler.bul(subeKod);
    }

    public static BagliListe<Sube> tumu() {
        return sirala("KOD");
    }

    public static BagliListe<Sube> dersinSubeleri(String dersKod) {
        BagliListe<Sube> sonuc = new BagliListe<>();
        for (Sube s : VeriDeposu.al().subeler.tumDegerler()) {
            if (s.getDersKod().equals(dersKod)) {
                sonuc.ekle(s);
            }
        }
        return sonuc;
    }

    public static BagliListe<Sube> gunGore(String gun) {
        BagliListe<Sube> sonuc = new BagliListe<>();
        for (Sube s : VeriDeposu.al().subeler.tumDegerler()) {
            if (s.getGun().equals(gun)) {
                sonuc.ekle(s);
            }
        }
        return sonuc;
    }

    public static BagliListe<Sube> sirala(String olcut) {
        BagliListe<Sube> liste = VeriDeposu.al().subeler.tumDegerler();
        Comparator<Sube> c;
        if ("DOLULUK".equals(olcut)) {
            c = (a, b) -> Long.compare(
                    (long) kayitliSayisi(a.getSubeKod()) * b.getKontenjan(),
                    (long) kayitliSayisi(b.getSubeKod()) * a.getKontenjan());
        } else if ("GUN".equals(olcut)) {
            c = (a, b) -> {
                int fark = Integer.compare(gunSirasi(a.getGun()), gunSirasi(b.getGun()));
                if (fark != 0) return fark;
                return Integer.compare(a.baslangicDakika(), b.baslangicDakika());
            };
        } else {
            c = (a, b) -> a.getSubeKod().compareTo(b.getSubeKod());
        }
        return MergeSort.sirala(liste, c);
    }

    public static int kayitliSayisi(String subeKod) {
        int sayac = 0;
        for (Kayit k : VeriDeposu.al().kayitlar) {
            if (k.getSubeKod().equals(subeKod) && Kayit.KAYITLI.equals(k.getDurum())) {
                sayac++;
            }
        }
        return sayac;
    }

    public static boolean doluMu(String subeKod) {
        Sube s = bul(subeKod);
        return s != null && kayitliSayisi(subeKod) >= s.getKontenjan();
    }

    public static boolean dersinSubeleriVarMi(String dersKod) {
        for (Sube s : VeriDeposu.al().subeler.tumDegerler()) {
            if (s.getDersKod().equals(dersKod)) {
                return true;
            }
        }
        return false;
    }

    public static void dosyadanEkle(Sube s) {
        VeriDeposu d = VeriDeposu.al();
        d.subeler.ekle(s.getSubeKod(), s);
        d.beklemeListeleri.ekle(s.getSubeKod(), new Kuyruk<>());
    }
}