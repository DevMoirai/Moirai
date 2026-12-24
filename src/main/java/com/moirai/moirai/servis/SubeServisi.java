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

    /**
     * Şube kuralları (sınırlar Kurallar sınıfında):
     * kod "DERSKODU-n" biçiminde (BM201-1), kontenjan 1-200, gün Pazartesi-Cuma,
     * ders 08:00-22:00 arasında, süresi 30 dakika ile 4 saat arasında.
     */
    private static void kontrolEt(Sube s) {
        if (s.getSubeKod() == null || !s.getSubeKod().matches("[A-Z]{2,4}[0-9]{3}-[1-9][0-9]?")) {
            throw new IslemHatasi("Şube kodu ders kodu, tire ve şube numarasından oluşmalı (örnek: BM201-1).");
        }
        if (!s.getSubeKod().startsWith(s.getDersKod() + "-")) {
            throw new IslemHatasi("Şube kodu dersin koduyla başlamalı: " + s.getDersKod() + "-1 gibi.");
        }
        Kurallar.aralik(s.getKontenjan(), Kurallar.KONTENJAN_EN_AZ, Kurallar.KONTENJAN_EN_COK, "Kontenjan");
        if (gunSirasi(s.getGun()) < 0) {
            throw new IslemHatasi("Geçersiz gün: " + s.getGun());
        }
        int bas = Kurallar.saat(s.getBaslangic(), "Başlangıç");
        int bit = Kurallar.saat(s.getBitis(), "Bitiş");
        if (bas >= bit) {
            throw new IslemHatasi("Başlangıç saati bitiş saatinden önce olmalı.");
        }
        if (bas < Kurallar.GUN_BASLANGICI || bit > Kurallar.GUN_BITISI) {
            throw new IslemHatasi("Dersler 08:00 ile 22:00 arasında olmalı.");
        }
        int sure = bit - bas;
        if (sure < Kurallar.DERS_SURESI_EN_AZ || sure > Kurallar.DERS_SURESI_EN_COK) {
            throw new IslemHatasi("Ders süresi 30 dakika ile 4 saat arasında olmalı.");
        }
    }

    /** Kodları büyük harfe çevirir, dersin kayıtlı kodunu yazar ("bm201-1" → "BM201-1"). */
    private static void duzelt(Sube s) {
        if (s == null) {
            throw new IslemHatasi("Şube bilgisi boş.");
        }
        s.setSubeKod(Kurallar.kod(s.getSubeKod()));
        s.setGun(Kurallar.kod(s.getGun()));
        s.setBaslangic(s.getBaslangic() == null ? null : s.getBaslangic().trim());
        s.setBitis(s.getBitis() == null ? null : s.getBitis().trim());
        com.moirai.moirai.model.Ders ders = DersServisi.bul(s.getDersKod());
        if (ders == null) {
            throw new IslemHatasi("Böyle bir ders yok.");
        }
        s.setDersKod(ders.getKod());
    }

    public static void ac(Sube s) {
        VeriDeposu d = VeriDeposu.al();
        duzelt(s);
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
        subeKod = Kurallar.kod(subeKod);
        if (subeKod == null || !d.subeler.varMi(subeKod)) {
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
        duzelt(s);
        Sube eski = d.subeler.bul(s.getSubeKod());
        if (eski == null) {
            throw new IslemHatasi("Böyle bir şube yok.");
        }
        if (!eski.getDersKod().equals(s.getDersKod())) {
            throw new IslemHatasi("Şubenin dersi değiştirilemez. Yeni ders için yeni şube açın.");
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
        if (subeKod == null) {
            return null;
        }
        return VeriDeposu.al().subeler.bul(Kurallar.kod(subeKod));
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