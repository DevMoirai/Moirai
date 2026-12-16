package com.moirai.moirai.veriyapilari;

import static org.junit.jupiter.api.Assertions.*;

import com.moirai.moirai.model.Ogrenci;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Random;
import org.junit.jupiter.api.Test;

/** Not: Arrays.sort yalnızca burada, doğru sonucu bilen referans olarak kullanılır. */
class MergeSortTest {

    @Test
    void rastgele5000SayiReferanslaAyni() {
        Random r = new Random(42);
        Integer[] dizi = new Integer[5000];
        for (int i = 0; i < dizi.length; i++) {
            dizi[i] = r.nextInt(1000);
        }
        Integer[] beklenen = dizi.clone();
        Arrays.sort(beklenen);

        MergeSort.sirala(dizi, Comparator.naturalOrder());
        assertArrayEquals(beklenen, dizi);
    }

    @Test
    void kucukBoyutlar() {
        for (int n = 0; n <= 5; n++) {
            Integer[] dizi = new Integer[n];
            Integer[] beklenen = new Integer[n];
            for (int i = 0; i < n; i++) {
                dizi[i] = n - i;
                beklenen[i] = i + 1;
            }
            MergeSort.sirala(dizi, Comparator.naturalOrder());
            assertArrayEquals(beklenen, dizi);
        }
    }

    /** Aynı ada sahip öğrencilerin ilk sırası bozulmamalı. */
    @Test
    void kararlidir() {
        Ogrenci[] dizi = {
                new Ogrenci("2026003", "Veli", "A", "Bilgisayar", 1),
                new Ogrenci("2026009", "Ali", "B", "Bilgisayar", 1),
                new Ogrenci("2026001", "Ali", "C", "Bilgisayar", 1),
                new Ogrenci("2026005", "Ali", "D", "Bilgisayar", 1),
        };
        MergeSort.sirala(dizi, Comparator.comparing(Ogrenci::getAd));
        assertEquals("2026009", dizi[0].getNo());
        assertEquals("2026001", dizi[1].getNo());
        assertEquals("2026005", dizi[2].getNo());
        assertEquals("2026003", dizi[3].getNo());
    }

    @Test
    void gnoBuyuktenKucuge() {
        double[] gnolar = {2.10, 3.90, 1.50, 3.00};
        Ogrenci[] dizi = new Ogrenci[gnolar.length];
        for (int i = 0; i < gnolar.length; i++) {
            dizi[i] = new Ogrenci("202600" + i, "Ad", "Soyad", "Bilgisayar", 1);
            dizi[i].setGno(gnolar[i]);
        }
        MergeSort.sirala(dizi, (a, b) -> Double.compare(b.getGno(), a.getGno()));
        assertEquals(3.90, dizi[0].getGno());
        assertEquals(3.00, dizi[1].getGno());
        assertEquals(2.10, dizi[2].getGno());
        assertEquals(1.50, dizi[3].getGno());
    }
}
