package com.moirai.moirai.servis;

import com.moirai.moirai.model.Ders;
import com.moirai.moirai.model.Kayit;
import com.moirai.moirai.model.Sube;
import com.moirai.moirai.veriyapilari.BagliListe;
import com.moirai.moirai.veriyapilari.MergeSort;
import com.moirai.moirai.veriyapilari.kuyruk.Kuyruk;

import java.util.Comparator;

public class KayitServisi {

    public static final int KREDI_SINIRI = 30;

    // ---------- yardımcılar ----------

    /** Öğrencinin bu dönemki KAYITLI derslerinin kredi toplamı (yok sayılan şube hariç). */
    private static int krediToplami(String ogrNo, String donem, String yokSayilanSube) {
        int toplam = 0;
        for (Kayit k : VeriDeposu.al().kayitlar) {
            if (!k.getOgrNo().equals(ogrNo) || !k.getDonem().equals(donem)) continue;
            if (!Kayit.KAYITLI.equals(k.getDurum())) continue;
            if (k.getSubeKod().equals(yokSayilanSube)) continue;
            Sube s = SubeServisi.bul(k.getSubeKod());
            if (s == null) continue;
            Ders d = DersServisi.bul(s.getDersKod());
            if (d != null) toplam += d.getKredi();
        }
        return toplam;
    }

    /** Yeni şube ile çakışan KAYITLI şubeyi döndürür, yoksa null. */
    private static Sube cakisanSube(String ogrNo, String donem, Sube yeni, String yokSayilanSube) {
        for (Kayit k : VeriDeposu.al().kayitlar) {
            if (!k.getOgrNo().equals(ogrNo) || !k.getDonem().equals(donem)) continue;
            if (!Kayit.KAYITLI.equals(k.getDurum())) continue;
            if (k.getSubeKod().equals(yokSayilanSube)) continue;
            Sube s = SubeServisi.bul(k.getSubeKod());
            if (s != null && SubeServisi.cakisiyor(s, yeni)) return s;
        }
        return null;
    }

    private static Kayit kayitBul(String ogrNo, String subeKod, String donem) {
        for (Kayit k : VeriDeposu.al().kayitlar) {
            if (k.getOgrNo().equals(ogrNo) && k.getSubeKod().equals(subeKod)
                    && (donem == null || k.getDonem().equals(donem))) {
                return k;
            }
        }
        return null;
    }

    // ---------- kayıt ----------

    public static Kayit kaydet(String ogrNo, String subeKod, String donem) {
        return kaydetIc(ogrNo, subeKod, donem, null);
    }

    private static Kayit kaydetIc(String ogrNo, String subeKod, String donem, String yokSayilanSube) {
        VeriDeposu d = VeriDeposu.al();
        ogrNo = ogrNo == null ? "" : ogrNo.trim();
        subeKod = Kurallar.kod(subeKod);
        donem = Kurallar.donem(donem); // 2026-GUZ / 2026-BAHAR / 2026-YAZ, yıl 2020-2030

        // 1) öğrenci ve şube var mı
        if (OgrenciServisi.bul(ogrNo) == null) {
            throw new IslemHatasi("Böyle bir öğrenci yok: " + ogrNo);
        }
        Sube sube = SubeServisi.bul(subeKod);
        if (sube == null) {
            throw new IslemHatasi("Böyle bir şube yok: " + subeKod);
        }
        Ders ders = DersServisi.bul(sube.getDersKod());
        if (ders == null) {
            throw new IslemHatasi("Şubenin dersi bulunamadı: " + sube.getDersKod());
        }

        // 2) aynı derse tekrar kayıt
        for (Kayit k : d.kayitlar) {
            if (!k.getOgrNo().equals(ogrNo) || !k.getDonem().equals(donem)) continue;
            if (k.getSubeKod().equals(yokSayilanSube)) continue;
            Sube ks = SubeServisi.bul(k.getSubeKod());
            if (ks != null && ks.getDersKod().equals(sube.getDersKod())) {
                throw new IslemHatasi(sube.getDersKod() + " dersine bu dönem zaten kayıtlı veya bekleme listesinde.");
            }
        }

        // 2b) geçtiği dersi tekrar alamaz
        if (NotServisi.dersiGectiMi(ogrNo, sube.getDersKod())) {
            throw new IslemHatasi(ogrNo + " numaralı öğrenci " + sube.getDersKod() + " dersini zaten geçmiş.");
        }

        // 3) ön koşul
        for (String ok : DersServisi.onKosullariGetir(sube.getDersKod())) {
            if (!NotServisi.dersiGectiMi(ogrNo, ok)) {
                throw new IslemHatasi(ok + " dersini geçmeden " + sube.getDersKod() + " alınamaz.");
            }
        }

        // 4) kredi sınırı
        int mevcut = krediToplami(ogrNo, donem, yokSayilanSube);
        if (mevcut + ders.getKredi() > KREDI_SINIRI) {
            throw new IslemHatasi("Kredi sınırı aşılıyor (" + (mevcut + ders.getKredi()) + " > " + KREDI_SINIRI + ").");
        }

        // 5) saat çakışması
        Sube cakisan = cakisanSube(ogrNo, donem, sube, yokSayilanSube);
        if (cakisan != null) {
            throw new IslemHatasi(cakisan.getSubeKod() + " ile saat çakışıyor.");
        }

        // 6) kontenjan
        Kayit kayit;
        if (SubeServisi.doluMu(subeKod)) {
            kayit = new Kayit(ogrNo, subeKod, donem, Kayit.BEKLEMEDE);
            d.beklemeListeleri.bul(subeKod).enqueue(ogrNo);
        } else {
            kayit = new Kayit(ogrNo, subeKod, donem, Kayit.KAYITLI);
        }

        // 7) kaydet
        d.kayitlar.ekle(kayit);
        d.degistiIsaretle();
        return kayit;
    }

    public static void sil(String ogrNo, String subeKod, String donem) {
        VeriDeposu d = VeriDeposu.al();
        subeKod = Kurallar.kod(subeKod);
        if (ogrNo == null || subeKod == null || donem == null) {
            throw new IslemHatasi("Böyle bir kayıt yok.");
        }
        Kayit k = null;
        for (Kayit x : d.kayitlar) {
            if (x.getOgrNo().equals(ogrNo) && x.getSubeKod().equals(subeKod) && x.getDonem().equals(donem)) {
                k = x;
                break;
            }
        }
        if (k == null) {
            throw new IslemHatasi("Böyle bir kayıt yok.");
        }
        boolean beklemedeydi = Kayit.BEKLEMEDE.equals(k.getDurum());
        d.kayitlar.sil(k);
        if (beklemedeydi) {
            Kuyruk<String> kuyruk = d.beklemeListeleri.bul(subeKod);
            if (kuyruk != null) kuyruk.sil(ogrNo);
        } else {
            beklemedenYerlestir(subeKod);
        }
        d.degistiIsaretle();
    }

    public static void beklemedenYerlestir(String subeKod) {
        VeriDeposu d = VeriDeposu.al();
        Sube sube = SubeServisi.bul(subeKod);
        Kuyruk<String> kuyruk = d.beklemeListeleri.bul(subeKod);
        if (sube == null || kuyruk == null) return;
        Ders ders = DersServisi.bul(sube.getDersKod());

        while (!SubeServisi.doluMu(subeKod) && !kuyruk.isEmpty()) {
            String ogrNo = kuyruk.dequeue();
            Kayit k = null;
            for (Kayit x : d.kayitlar) {
                if (x.getOgrNo().equals(ogrNo) && x.getSubeKod().equals(subeKod)
                        && Kayit.BEKLEMEDE.equals(x.getDurum())) {
                    k = x;
                    break;
                }
            }
            if (k == null) continue;

            boolean uygun = ders != null
                    && krediToplami(ogrNo, k.getDonem(), null) + ders.getKredi() <= KREDI_SINIRI
                    && cakisanSube(ogrNo, k.getDonem(), sube, null) == null;
            if (uygun) {
                k.setDurum(Kayit.KAYITLI);
            } else {
                d.kayitlar.sil(k);
            }
        }
        d.degistiIsaretle();
    }

    public static void subeDegistir(String ogrNo, String eskiSube, String yeniSube, String donem) {
        if (kayitBul(ogrNo, eskiSube, donem) == null) {
            throw new IslemHatasi("Eski şubede kayıt bulunamadı.");
        }
        Sube eski = SubeServisi.bul(eskiSube);
        Sube yeni = SubeServisi.bul(yeniSube);
        if (yeni == null) {
            throw new IslemHatasi("Böyle bir şube yok: " + yeniSube);
        }
        if (yeni.getSubeKod().equals(eski.getSubeKod())) {
            throw new IslemHatasi("Öğrenci zaten bu şubede.");
        }
        if (!yeni.getDersKod().equals(eski.getDersKod())) {
            throw new IslemHatasi("Sadece aynı dersin başka şubesine geçilebilir.");
        }
        kaydetIc(ogrNo, yeniSube, donem, eskiSube);
        sil(ogrNo, eskiSube, donem);
    }

    // ---------- sorgulama ----------

    public static BagliListe<Kayit> ogrencininKayitlari(String ogrNo) {
        BagliListe<Kayit> sonuc = new BagliListe<>();
        for (Kayit k : VeriDeposu.al().kayitlar) {
            if (k.getOgrNo().equals(ogrNo)) sonuc.ekle(k);
        }
        return sonuc;
    }

    public static BagliListe<Kayit> subeninKayitlari(String subeKod) {
        BagliListe<Kayit> sonuc = new BagliListe<>();
        for (Kayit k : VeriDeposu.al().kayitlar) {
            if (k.getSubeKod().equals(subeKod)) sonuc.ekle(k);
        }
        return sonuc;
    }

    public static BagliListe<String> beklemeListesi(String subeKod) {
        Kuyruk<String> kuyruk = VeriDeposu.al().beklemeListeleri.bul(subeKod);
        if (kuyruk == null) return new BagliListe<>();
        return kuyruk.listele();
    }

    public static int beklemeSirasi(String ogrNo, String subeKod) {
        int sira = 1;
        for (String no : beklemeListesi(subeKod)) {
            if (no.equals(ogrNo)) return sira;
            sira++;
        }
        return -1;
    }

    public static BagliListe<Kayit> tumBekleyenler() {
        BagliListe<Kayit> sonuc = new BagliListe<>();
        for (Kayit k : VeriDeposu.al().kayitlar) {
            if (Kayit.BEKLEMEDE.equals(k.getDurum())) sonuc.ekle(k);
        }
        return sonuc;
    }

    public static BagliListe<Kayit> sirala(String olcut) {
        Comparator<Kayit> c;
        if ("SUBE".equals(olcut)) {
            c = (a, b) -> a.getSubeKod().compareTo(b.getSubeKod());
        } else if ("DURUM".equals(olcut)) {
            c = (a, b) -> a.getDurum().compareTo(b.getDurum());
        } else {
            c = (a, b) -> a.getOgrNo().compareTo(b.getOgrNo());
        }
        return MergeSort.sirala(VeriDeposu.al().kayitlar, c);
    }

    public static BagliListe<Kayit> tumu() {
        return VeriDeposu.al().kayitlar;
    }

    public static void ogrenciKayitlariniSil(String ogrNo) {
        BagliListe<Kayit> liste = ogrencininKayitlari(ogrNo);
        // önce bekleyenler, sonra kayıtlılar (gereksiz yerleştirme olmasın)
        for (Kayit k : liste) {
            if (Kayit.BEKLEMEDE.equals(k.getDurum())) sil(k.getOgrNo(), k.getSubeKod(), k.getDonem());
        }
        for (Kayit k : liste) {
            if (Kayit.KAYITLI.equals(k.getDurum())) sil(k.getOgrNo(), k.getSubeKod(), k.getDonem());
        }
    }

    public static void dosyadanEkle(Kayit k) {
        VeriDeposu d = VeriDeposu.al();
        d.kayitlar.ekle(k);
        if (Kayit.BEKLEMEDE.equals(k.getDurum())) {
            Kuyruk<String> kuyruk = d.beklemeListeleri.bul(k.getSubeKod());
            if (kuyruk == null) {
                kuyruk = new Kuyruk<>();
                d.beklemeListeleri.ekle(k.getSubeKod(), kuyruk);
            }
            kuyruk.enqueue(k.getOgrNo());
        }
    }
}