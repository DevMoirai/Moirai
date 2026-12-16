package com.moirai.moirai.veriyapilari;

import java.util.NoSuchElementException;

/*
* son giren ilk cıkar
*tüm islemler tepe ile ugrastıgı ıcın O(1) surededir
*/
public class Yigin<T> {

    private static class Dugum<T> {
        T veri;
        Dugum<T> sonraki;


        Dugum(T veri) {
            this.veri = veri;
        }
    }

    private Dugum<T> tepe = null;
    private int boyut = 0;


    /**
    *elemanı yıgının tepesine ekler
    *Zaman:O(1) cunku yalnızca tepe degisir,zincirde gezilmez
    *Alan: O(1) ek alan (tek yeni dugum olusur)
    */
    public void it(T x) {
        if (x == null) {
            throw new NullPointerException("Yigina null eklenemez");
        }
        Dugum<T> yeni = new Dugum<>(x);
        yeni.sonraki = tepe;
        tepe = yeni;
        boyut++;
    }


    /**
    *tepedeki elemanı yıgından cikarir ve dondurur
    *Zaman: O(1),tepe bir alta kaydirilir. Alan O(1)
    */
    public T cek() {
        if (bosMu()) {
            throw new NoSuchElementException("Yigin bos");
        }
        T veri = tepe.veri;
        tepe = tepe.sonraki;
        boyut--;
        return veri;
    }


    /**
    *tepedeki elemanı cikarmadan dondurur,yıgın degismez
    *Zaman:O(1) Alan:O(1)
     */
    public T bak() {
        if (bosMu()) {
            throw new NoSuchElementException("Yigin bos");
        }
        return tepe.veri;
    }

    /**
    *tıgın bos mu diye kontrol eder
    *Zaman: O(1), yalnizca tepenin null olup olmadigina bakilir. Alan: O(1).
     */
    public boolean bosMu() {
        return tepe == null;
    }


    /**
    *yıgındaki eleman sayısını dondurur
    *Zaman: O(1), cunku sayac (boyut) tutuluyor, zincir gezilmez. Alan: O(1).
    */
    public int size() {
        return boyut;
    }


    /**
    *yıgının tum elemanlarını siler
    *Zaman:O(1),tepe null yapılınca tum zincir erisilmez olur
    *dugumleri Javanın cop toplayıcısı temizler.ALan O(1)
     */
    public void clear() {
        tepe = null;
        boyut = 0;
    }
}
