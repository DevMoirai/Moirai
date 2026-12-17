package com.moirai.moirai.veriyapilari;

import java.util.Comparator;
import java.util.NoSuchElementException;

/**
 * Dizi tabanlı ikili heap. Karşılaştırıcıya göre en büyük eleman hep köktedir (indeks 0).
 * i'nin ebeveyni (i-1)/2, çocukları 2i+1 ve 2i+2. Ekle ve çıkar: O(log n)
 */
public class OncelikKuyrugu<T> {

    private Object[] dizi = new Object[16];
    private int boyut = 0;
    private final Comparator<? super T> k;

    public OncelikKuyrugu(Comparator<? super T> k) {
        this.k = k;
    }

    /** Listeden heap kurar. Tek tek eklemek O(n log n) olurdu, bu O(n). */
    public static <T> OncelikKuyrugu<T> kur(BagliListe<T> liste, Comparator<? super T> k) {
        OncelikKuyrugu<T> heap = new OncelikKuyrugu<>(k);
        heap.dizi = new Object[Math.max(16, liste.boyut())];
        for (T eleman : liste) {
            heap.dizi[heap.boyut++] = eleman;
        }
        // Yaprakların çocuğu yok; çocuğu olan son düğümden köke doğru düzelt.
        for (int i = heap.boyut / 2 - 1; i >= 0; i--) {
            heap.asagiTasi(i);
        }
        return heap;
    }

    public void ekle(T eleman) {
        if (boyut == dizi.length) {
            buyut();
        }
        dizi[boyut] = eleman;
        yukariTasi(boyut);
        boyut++;
    }

    /** En büyük elemanı siler ve döner. Boşsa NoSuchElementException. */
    public T enBuyuguCikar() {
        T enBuyuk = bak();
        boyut--;
        dizi[0] = dizi[boyut];
        dizi[boyut] = null;
        asagiTasi(0);
        return enBuyuk;
    }

    /** En büyük elemanı silmeden döner. O(1). Boşsa NoSuchElementException. */
    public T bak() {
        if (bosMu()) {
            throw new NoSuchElementException("Öncelik kuyruğu boş");
        }
        return al(0);
    }

    public int boyut() {
        return boyut;
    }

    public boolean bosMu() {
        return boyut == 0;
    }

    @SuppressWarnings("unchecked")
    private T al(int i) {
        return (T) dizi[i]; // diziye sadece T eklendiği için güvenli
    }

    private void yukariTasi(int i) {
        while (i > 0) {
            int ebeveyn = (i - 1) / 2;
            if (k.compare(al(i), al(ebeveyn)) <= 0) {
                return;
            }
            degistir(i, ebeveyn);
            i = ebeveyn;
        }
    }

    private void asagiTasi(int i) {
        while (true) {
            int enBuyuk = i;
            int sol = 2 * i + 1;
            int sag = 2 * i + 2;
            if (sol < boyut && k.compare(al(sol), al(enBuyuk)) > 0) {
                enBuyuk = sol;
            }
            if (sag < boyut && k.compare(al(sag), al(enBuyuk)) > 0) {
                enBuyuk = sag;
            }
            if (enBuyuk == i) {
                return;
            }
            degistir(i, enBuyuk);
            i = enBuyuk;
        }
    }

    private void degistir(int i, int j) {
        Object gecici = dizi[i];
        dizi[i] = dizi[j];
        dizi[j] = gecici;
    }

    private void buyut() {
        Object[] yeni = new Object[dizi.length * 2];
        for (int i = 0; i < boyut; i++) {
            yeni[i] = dizi[i];
        }
        dizi = yeni;
    }
}
