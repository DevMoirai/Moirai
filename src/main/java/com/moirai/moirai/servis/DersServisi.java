package com.moirai.moirai.servis;

import com.moirai.moirai.model.Ders;
import com.moirai.moirai.veriyapilari.BagliListe;
import com.moirai.moirai.veriyapilari.Graf;
import com.moirai.moirai.veriyapilari.HashTablosu;
import com.moirai.moirai.veriyapilari.kuyruk.Kuyruk;

/**
 * Ders işlemleri.
 * Diğer üyelerin kullandığı bul ve onKosullariGetir hazır.
 * NOT: VeriDeposu main'e gelince dersler ve onKosulGrafi oraya taşınacak.
 */
public final class DersServisi {

    /** Ekranda değiştirilmezse kullanılacak dönem kredi sınırı. */
    public static final int VARSAYILAN_KREDI_SINIRI = 30;

    private static HashTablosu<Ders> dersler = new HashTablosu<>();
    private static Graf onKosulGrafi = new Graf(16);

    private DersServisi() {
        // Bütün metotlar static, nesne oluşturulmaz.
    }

    /** Kodu verilen dersi döner, yoksa null. Ortalama O(1) */
    public static Ders bul(String kod) {
        return dersler.bul(kod);
    }

    /** Dersin doğrudan ön koşullarının kodları. Ders yoksa boş dizi. O(V + E) */
    public static String[] onKosullariGetir(String dersKod) {
        return onKosulGrafi.onKosullariGetir(dersKod);
    }

    /** Dosyadan okunan dersi kontrol yapmadan ekler (açılışta kullanılır). */
    public static void dosyadanEkle(Ders d) {
        dersler.ekle(d.getKod(), d);
        onKosulGrafi.dersEkle(d.getKod());
    }

    /** Dosyadan okunan ön koşulu kontrol yapmadan ekler. onKosul → ders */
    public static void dosyadanOnKosulEkle(String onKosul, String ders) {
        onKosulGrafi.kenarEkle(onKosul, ders);
    }

    /**
     * Dönem planı: kredi sınırlı, dönem dönem Kahn algoritması.
     * Her dersin bütün ön koşulları ondan ÖNCEKİ dönemlerde olur (aynı dönemde olamaz).
     * Bir dönemin toplam kredisi krediSiniri'ni aşmaz; tek başına sınırı aşan ders kendi dönemine konur.
     * Grafta döngü varsa (bütün dersler yerleşemezse) null döner.
     * O(V + E) adım (her ders bir kez dönemlere girer, her kenar bir kez azaltılır).
     */
    public static BagliListe<BagliListe<Ders>> donemPlaniOlustur(int krediSiniri) {
        String[] tumDersler = onKosulGrafi.tumDersler();

        // 1) Giriş dereceleri (kaç ön koşulu kaldı) ve ön koşulu olmayanların kuyruğu
        HashTablosu<Integer> kalanOnKosul = new HashTablosu<>();
        Kuyruk<String> acilabilir = new Kuyruk<>();
        for (int i = 0; i < tumDersler.length; i++) {
            int derece = onKosulGrafi.onKosullariGetir(tumDersler[i]).length;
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
                String[] acilanlar = onKosulGrafi.komsulariGetir(alinan.getKod());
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

    /** Sadece testler için: bütün dersleri ve ön koşulları siler. */
    static void sifirla() {
        dersler = new HashTablosu<>();
        onKosulGrafi = new Graf(16);
    }
}