package com.moirai.moirai.servis;

import com.moirai.moirai.model.Ders;
import com.moirai.moirai.veriyapilari.BagliListe;
import com.moirai.moirai.veriyapilari.Graf;
import com.moirai.moirai.veriyapilari.HashTablosu;
import com.moirai.moirai.veriyapilari.MergeSort;
import com.moirai.moirai.veriyapilari.Trie;
import com.moirai.moirai.veriyapilari.kuyruk.Kuyruk;
import java.util.Comparator;
import java.util.Locale;

/**
 * Ders işlemleri. Veriler VeriDeposu'nda: dersler (HashTablosu) ve onKosulGrafi (Graf).
 * Ders adı önerisi için ayrıca bir Trie tutulur.
 * Kurala aykırı işlemlerde IslemHatasi fırlatılır, mesajı ekranda gösterilir.
 */
public final class DersServisi {

    /** Ekranda değiştirilmezse kullanılacak dönem kredi sınırı. */
    public static final int VARSAYILAN_KREDI_SINIRI = 30;

    private static final Trie oneriAgaci = new Trie();

    private DersServisi() {
        // Bütün metotlar static, nesne oluşturulmaz.
    }

    private static HashTablosu<Ders> dersler() {
        return VeriDeposu.al().dersler;
    }

    private static Graf graf() {
        return VeriDeposu.al().onKosulGrafi;
    }

    // ---------------- Ders ekleme / silme / güncelleme ----------------

    /** Kontrollü ekleme: kod biçimi, ad 3-60 karakter, kredi 1-10, yarıyıl 1-8 ve aynı kod kontrol edilir. */
    public static void ekle(Ders d) {
        dogrula(d);
        if (dersler().varMi(d.getKod())) {
            throw new IslemHatasi("Bu kodda bir ders zaten var: " + d.getKod());
        }
        dersler().ekle(d.getKod(), d);
        graf().dersEkle(d.getKod());
        oneriAgacinaEkle(d);
        VeriDeposu.al().degistiIsaretle();
    }

    /** Dersi ve bütün ön koşul ilişkilerini siler. */
    public static void sil(String kod) {
        kod = kodDuzelt(kod);
        if (!kayitli(kod)) {
            throw new IslemHatasi("Ders bulunamadı: " + kod);
        }
        if (SubeServisi.dersinSubeleriVarMi(kod)) {
            throw new IslemHatasi("Önce " + kod + " dersinin şubelerini silin");
        }
        dersler().sil(kod);
        graf().dersSil(kod);
        oneriAgaciniKur();
        VeriDeposu.al().degistiIsaretle();
    }

    /** Ad, kredi ve yarıyılı günceller. Kod değişmez. */
    public static void guncelle(Ders d) {
        dogrula(d);
        if (!dersler().guncelle(d.getKod(), d)) {
            throw new IslemHatasi("Ders bulunamadı: " + d.getKod());
        }
        oneriAgaciniKur();
        VeriDeposu.al().degistiIsaretle();
    }

    private static void dogrula(Ders d) {
        if (d == null || bosMu(d.getKod()) || bosMu(d.getAd())) {
            throw new IslemHatasi("Ders kodu ve adı boş olamaz.");
        }
        if (d.getKod().contains(";") || d.getAd().contains(";")) {
            throw new IslemHatasi("Ders kodu ve adında ';' karakteri kullanılamaz.");
        }
        // Kod: 2-4 harf + 3 rakam (BM201, MT101, FZ101)
        if (!d.getKod().matches("[A-Z]{2,4}[0-9]{3}")) {
            throw new IslemHatasi("Ders kodu 2-4 harf ve 3 rakamdan oluşmalı (örnek: BM201).");
        }
        Kurallar.metin(d.getAd(), "Ders adı", Kurallar.DERS_ADI_EN_AZ, Kurallar.DERS_ADI_EN_COK);
        Kurallar.aralik(d.getKredi(), Kurallar.KREDI_EN_AZ, Kurallar.KREDI_EN_COK, "Kredi");
        if (d.getYariyil() < 1 || d.getYariyil() > 8) {
            throw new IslemHatasi("Yarıyıl 1 ile 8 arasında olmalı.");
        }
    }

    /** Kod null olsa bile güvenli "ders kayıtlı mı?" kontrolü. */
    private static boolean kayitli(String kod) {
        return kod != null && dersler().varMi(kodDuzelt(kod));
    }

    /** Kodu ekrandan/dosyadan nasıl gelirse gelsin tek biçime getirir: boşluksuz, büyük harf. */
    private static String kodDuzelt(String kod) {
        return kod == null ? null : kod.trim().toUpperCase(Locale.ROOT);
    }

    private static boolean bosMu(String s) {
        return s == null || s.trim().isEmpty();
    }

    // ---------------- Okuma / listeleme ----------------

    /** Kodu verilen dersi döner, yoksa null. Ortalama O(1) */
    public static Ders bul(String kod) {
        if (kod == null) {
            return null;
        }
        return dersler().bul(kodDuzelt(kod));
    }

    /** Bütün dersler, koda göre sıralı. O(n log n) */
    public static BagliListe<Ders> tumu() {
        return sirala("KOD");
    }

    /** Bütün dersler, ölçüte göre MergeSort ile sıralı: "KOD", "AD", "KREDI", "YARIYIL". */
    public static BagliListe<Ders> sirala(String olcut) {
        Comparator<Ders> karsilastirici;
        if ("AD".equals(olcut)) {
            karsilastirici = Comparator.comparing(Ders::getAd);
        } else if ("KREDI".equals(olcut)) {
            karsilastirici = Comparator.comparingInt(Ders::getKredi);
        } else if ("YARIYIL".equals(olcut)) {
            karsilastirici = Comparator.comparingInt(Ders::getYariyil);
        } else {
            karsilastirici = Comparator.comparing(Ders::getKod);
        }

        String[] kodlar = graf().tumDersler();
        Ders[] dizi = new Ders[kodlar.length];
        for (int i = 0; i < kodlar.length; i++) {
            dizi[i] = bul(kodlar[i]);
        }
        MergeSort.sirala(dizi, karsilastirici);

        BagliListe<Ders> sonuc = new BagliListe<>();
        for (int i = 0; i < dizi.length; i++) {
            sonuc.ekle(dizi[i]);
        }
        return sonuc;
    }

    /** Ders kodu ya da adı önekle başlayan dersler (Trie). "ver" → Veri Yapilari, "bm2" → BM2xx. */
    public static BagliListe<Ders> oneri(String onek) {
        BagliListe<Ders> sonuc = new BagliListe<>();
        for (String kod : oneriAgaci.oneriGetir(onek)) {
            Ders d = bul(kod);
            if (d != null) {
                sonuc.ekle(d);
            }
        }
        return sonuc;
    }

    private static void oneriAgacinaEkle(Ders d) {
        oneriAgaci.ekle(d.getKod(), d.getKod());
        oneriAgaci.ekle(d.getAd(), d.getKod());
    }

    /** Silme ya da ad değişikliğinden sonra Trie'yi baştan kurar. O(toplam harf sayısı) */
    private static void oneriAgaciniKur() {
        oneriAgaci.temizle();
        String[] kodlar = graf().tumDersler();
        for (int i = 0; i < kodlar.length; i++) {
            Ders d = bul(kodlar[i]);
            if (d != null) {
                oneriAgacinaEkle(d);
            }
        }
    }

    // ---------------- Ön koşullar ----------------

    /** onKosul → ders ilişkisi ekler. Döngü oluşturacaksa reddeder (DFS). */
    public static void onKosulEkle(String onKosul, String ders) {
        onKosul = kodDuzelt(onKosul);
        ders = kodDuzelt(ders);
        if (!kayitli(onKosul) || !kayitli(ders)) {
            throw new IslemHatasi("İki ders de kayıtlı olmalı.");
        }
        if (graf().donguOlusturur(onKosul, ders)) {
            throw new IslemHatasi("Bu ön koşul döngü oluşturur");
        }
        if (!graf().kenarEkle(onKosul, ders)) {
            throw new IslemHatasi("Bu ön koşul zaten var.");
        }
        VeriDeposu.al().degistiIsaretle();
    }

    /** onKosul → ders ilişkisini kaldırır. */
    public static void onKosulKaldir(String onKosul, String ders) {
        onKosul = kodDuzelt(onKosul);
        ders = kodDuzelt(ders);
        if (!graf().kenarSil(onKosul, ders)) {
            throw new IslemHatasi("Böyle bir ön koşul yok.");
        }
        VeriDeposu.al().degistiIsaretle();
    }

    /** Dersin doğrudan ön koşullarının kodları. Ders yoksa boş dizi. O(V + E) */
    public static String[] onKosullariGetir(String dersKod) {
        return graf().onKosullariGetir(kodDuzelt(dersKod));
    }

    /** Dersin bütün ön koşulları: doğrudan + dolaylı (zincirin tamamı). Ters yönde DFS, O(V + E). */
    public static String[] tumOnKosullariGetir(String dersKod) {
        return graf().tumOnKosulZinciri(kodDuzelt(dersKod));
    }

    /** Kaydetme için "ders;onKosul" satırları (dikkat: dosyada ders önce). */
    public static BagliListe<String> onKosulSatirlari() {
        BagliListe<String> satirlar = new BagliListe<>();
        String[] kodlar = graf().tumDersler();
        for (int i = 0; i < kodlar.length; i++) {
            String[] acilanlar = graf().komsulariGetir(kodlar[i]);
            for (int j = 0; j < acilanlar.length; j++) {
                satirlar.ekle(acilanlar[j] + ";" + kodlar[i]);
            }
        }
        return satirlar;
    }

    // ---------------- Dosyadan yükleme ----------------

    /** Dosyadan okunan dersi kontrol yapmadan ekler (açılışta kullanılır). */
    public static void dosyadanEkle(Ders d) {
        dersler().ekle(d.getKod(), d);
        graf().dersEkle(d.getKod());
        oneriAgacinaEkle(d);
    }

    /** Dosyadan okunan ön koşulu kontrol yapmadan ekler. onKosul → ders */
    public static void dosyadanOnKosulEkle(String onKosul, String ders) {
        graf().kenarEkle(kodDuzelt(onKosul), kodDuzelt(ders));
    }

    // ---------------- Dönem planı ----------------

    /**
     * Dönem planı: kredi sınırlı, dönem dönem Kahn algoritması.
     * Her dersin bütün ön koşulları ondan ÖNCEKİ dönemlerde olur (aynı dönemde olamaz).
     * Bir dönemin toplam kredisi krediSiniri'ni aşmaz; tek başına sınırı aşan ders kendi dönemine konur.
     * Grafta döngü varsa (bütün dersler yerleşemezse) null döner.
     * O(V + E) adım (her ders bir kez dönemlere girer, her kenar bir kez azaltılır).
     */
    public static BagliListe<BagliListe<Ders>> donemPlaniOlustur(int krediSiniri) {
        String[] tumDersler = graf().tumDersler();

        // 1) Giriş dereceleri (kaç ön koşulu kaldı) ve ön koşulu olmayanların kuyruğu
        HashTablosu<Integer> kalanOnKosul = new HashTablosu<>();
        Kuyruk<String> acilabilir = new Kuyruk<>();
        for (int i = 0; i < tumDersler.length; i++) {
            int derece = graf().onKosullariGetir(tumDersler[i]).length;
            kalanOnKosul.ekle(tumDersler[i], derece);
            if (derece == 0) {
                acilabilir.enqueue(tumDersler[i]);
            }
        }

        BagliListe<BagliListe<Ders>> plan = new BagliListe<>();
        int yerlesen = 0;

        while (!acilabilir.isEmpty()) {
            // 2) Bu dönem: kuyruktakileri sırayla al, kredi sınırını aşanı sonraki döneme bırak
            BagliListe<Ders> donem = new BagliListe<>();
            Kuyruk<String> sonrakiDonem = new Kuyruk<>();
            int donemKredisi = 0;

            while (!acilabilir.isEmpty()) {
                Ders ders = bul(acilabilir.dequeue());
                // Dönem boşsa ders sınırı aşsa bile alınır, yoksa sonsuz döngüye girerdik
                if (donem.bosMu() || donemKredisi + ders.getKredi() <= krediSiniri) {
                    donem.ekle(ders);
                    donemKredisi += ders.getKredi();
                } else {
                    sonrakiDonem.enqueue(ders.getKod());
                }
            }
            plan.ekle(donem);
            yerlesen += donem.boyut();

            // 3) Dönem bitince: bu dönemde alınanların açtığı derslerin derecesini azalt.
            //    0'a düşenler BİR SONRAKİ döneme açılır (ön koşul aynı dönemde alınamaz).
            for (Ders alinan : donem) {
                String[] acilanlar = graf().komsulariGetir(alinan.getKod());
                for (int i = 0; i < acilanlar.length; i++) {
                    int yeniDerece = kalanOnKosul.bul(acilanlar[i]) - 1;
                    kalanOnKosul.guncelle(acilanlar[i], yeniDerece);
                    if (yeniDerece == 0) {
                        sonrakiDonem.enqueue(acilanlar[i]);
                    }
                }
            }
            acilabilir = sonrakiDonem;
        }

        // 4) Bazı dersler hiç açılamadıysa grafta döngü var
        if (yerlesen < tumDersler.length) {
            return null;
        }
        return plan;
    }

    /** Sadece testler için: VeriDeposu'ndaki bütün dersleri, ön koşulları ve derslere bağlı şube/kayıtları siler. */
    static void sifirla() {
        VeriDeposu depo = VeriDeposu.al();
        depo.kayitlar.temizle();
        for (com.moirai.moirai.model.Sube s : depo.subeler.tumDegerler()) {
            depo.subeler.sil(s.getSubeKod());
            depo.beklemeListeleri.sil(s.getSubeKod());
        }
        String[] kodlar = graf().tumDersler();
        for (int i = 0; i < kodlar.length; i++) {
            dersler().sil(kodlar[i]);
            graf().dersSil(kodlar[i]);
        }
        oneriAgaci.temizle();
    }
}