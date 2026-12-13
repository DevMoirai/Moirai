package com.moirai.moirai.veriyapilari.kuyruk;

import java.util.NoSuchElementException;

/**
 * İlk giren ilk çıkar (FIFO) mantığıyla çalışan, tek bağlı düğümlerden
 * oluşan generic kuyruk.
 */
public class Kuyruk<T> {

    /** Çıkarılacak ilk düğüm; kuyruk boşsa null. */
    private KuyrukDugumu<T> bas;

    /** Eklenen son düğüm; kuyruk boşsa null. */
    private KuyrukDugumu<T> son;

    /** Kuyruktaki eleman sayısı. */
    private int boyut;

    /**
     * Elemanı kuyruğun sonuna ekler.
     * Zaman: O(1), ek alan: O(1).
     * @param eleman eklenecek eleman, null olamaz
     * @throws NullPointerException eleman null ise
     */
    public void enqueue(T eleman) {
        if (eleman == null) {
            throw new NullPointerException("Kuyruğa null eleman eklenemez.");
        }
        KuyrukDugumu<T> yeni = new KuyrukDugumu<>(eleman);
        if (son == null) {
            // Kuyruk boştu: yeni düğüm hem baş hem son olur.
            bas = yeni;
            son = yeni;
        } else {
            son.sonraki = yeni;
            son = yeni;
        }
        boyut++;
    }

    /**
     * Kuyruğun başındaki elemanı çıkarır ve döndürür.
     * @return baştaki eleman
     * @throws NoSuchElementException kuyruk boşsa
     */
    public T dequeue() {
        if (bas == null) {
            throw new NoSuchElementException("Kuyruk boş.");
        }
        T veri = bas.veri;
        bas = bas.sonraki;
        if (bas == null) {
            // Son eleman çıktı: iki referans da null olmalı.
            son = null;
        }
        boyut--;
        return veri;
    }

    /**
     * Baştaki elemanı çıkarmadan döndürür.
     * @return baştaki eleman
     * @throws NoSuchElementException kuyruk boşsa
     */
    public T peek() {
        if (bas == null) {
            throw new NoSuchElementException("Kuyruk boş.");
        }
        return bas.veri;
    }

    /**
     * Kuyruğun boş olup olmadığını söyler.
     * @return kuyruk boşsa true
     */
    public boolean isEmpty() {
        return boyut == 0;
    }

    /**
     * Kuyruktaki eleman sayısını döndürür.
     * @return eleman sayısı
     */
    public int size() {
        return boyut;
    }

    /** Kuyruğu tamamen boşaltır.*/
    public void clear() {
        bas = null;
        son = null;
        boyut = 0;
    }
}