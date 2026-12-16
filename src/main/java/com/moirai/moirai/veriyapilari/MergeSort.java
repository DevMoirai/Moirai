package com.moirai.moirai.veriyapilari;

import java.util.Comparator;

/** Kararlı birleştirmeli sıralama. Her durumda O(n log n) zaman, O(n) ek bellek. */
public final class MergeSort {

    private MergeSort() {
        // Bütün metotlar static, nesne oluşturulmaz.
    }

    /** Verilen diziyi yerinde sıralar. */
    @SuppressWarnings("unchecked")
    public static <T> void sirala(T[] dizi, Comparator<? super T> k) {
        T[] gecici = (T[]) new Object[dizi.length];
        bol(dizi, gecici, 0, dizi.length - 1, k);
    }

    private static <T> void bol(T[] dizi, T[] gecici, int sol, int sag, Comparator<? super T> k) {
        if (sol >= sag) {
            return; // 0 veya 1 eleman zaten sıralıdır
        }
        int orta = (sol + sag) / 2;
        bol(dizi, gecici, sol, orta, k);
        bol(dizi, gecici, orta + 1, sag, k);
        birlestir(dizi, gecici, sol, orta, sag, k);
    }

    /** Sıralı iki yarıyı (sol..orta ve orta+1..sag) tek sıralı parça yapar. */
    private static <T> void birlestir(T[] dizi, T[] gecici, int sol, int orta, int sag,
                                      Comparator<? super T> k) {
        for (int i = sol; i <= sag; i++) {
            gecici[i] = dizi[i];
        }
        int a = sol;
        int b = orta + 1;
        for (int i = sol; i <= sag; i++) {
            // Eşitse soldaki alınır (<=): kararlılığı sağlayan yer burası.
            if (b > sag || (a <= orta && k.compare(gecici[a], gecici[b]) <= 0)) {
                dizi[i] = gecici[a++];
            } else {
                dizi[i] = gecici[b++];
            }
        }
    }

    // BagliListe (Zelal) main'e girince yorumdan çıkar:
    // /** Listeyi değiştirmez, sıralı yeni bir liste döner. */
    // @SuppressWarnings("unchecked")
    // public static <T> BagliListe<T> sirala(BagliListe<T> liste, Comparator<? super T> k) {
    //     Object[] dizi = new Object[liste.boyut()];
    //     int i = 0;
    //     for (T eleman : liste) { // get(i) ile gezmek O(n^2) olurdu
    //         dizi[i++] = eleman;
    //     }
    //     sirala(dizi, (Comparator<Object>) k);
    //     BagliListe<T> sonuc = new BagliListe<>();
    //     for (Object eleman : dizi) {
    //         sonuc.ekle((T) eleman);
    //     }
    //     return sonuc;
    // }
}
