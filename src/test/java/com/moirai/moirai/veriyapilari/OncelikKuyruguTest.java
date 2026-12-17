package com.moirai.moirai.veriyapilari;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Comparator;
import java.util.NoSuchElementException;
import java.util.PriorityQueue;
import java.util.Random;
import org.junit.jupiter.api.Test;

/** Not: PriorityQueue yalnızca burada, doğru sonucu bilen referans olarak kullanılır. */
class OncelikKuyruguTest {

    private static void azalanSiradaCikar(OncelikKuyrugu<Integer> heap, int adet) {
        assertEquals(adet, heap.boyut());
        int onceki = Integer.MAX_VALUE;
        for (int i = 0; i < adet; i++) {
            int x = heap.enBuyuguCikar();
            assertTrue(x <= onceki, x + ", " + onceki + " sayısından sonra çıktı");
            onceki = x;
        }
        assertTrue(heap.bosMu());
    }

    @Test
    void rastgele1000SayiAzalanSiradaCikar() {
        Random r = new Random(42);
        OncelikKuyrugu<Integer> heap = new OncelikKuyrugu<>(Comparator.naturalOrder());
        for (int i = 0; i < 1000; i++) {
            heap.ekle(r.nextInt(500));
        }
        azalanSiradaCikar(heap, 1000);
    }

    /** Boş, tek elemanlı, tek ve çift sayıda elemanlı listeler dahil. */
    @Test
    void kurListedenHeapYaparListeyiBozmaz() {
        Random r = new Random(42);
        for (int n : new int[] {0, 1, 2, 3, 16, 17, 1000}) {
            BagliListe<Integer> liste = new BagliListe<>();
            for (int i = 0; i < n; i++) {
                liste.ekle(r.nextInt(500));
            }
            azalanSiradaCikar(OncelikKuyrugu.kur(liste, Comparator.naturalOrder()), n);
            assertEquals(n, liste.boyut());
        }
    }

    @Test
    void karisikEkleCikarReferanslaAyni() {
        Random r = new Random(7);
        OncelikKuyrugu<Integer> heap = new OncelikKuyrugu<>(Comparator.naturalOrder());
        PriorityQueue<Integer> referans = new PriorityQueue<>(Comparator.reverseOrder());
        for (int i = 0; i < 5000; i++) {
            if (referans.isEmpty() || r.nextInt(3) > 0) {
                int x = r.nextInt(300);
                heap.ekle(x);
                referans.add(x);
            } else {
                assertEquals(referans.poll(), heap.enBuyuguCikar());
            }
            assertEquals(referans.size(), heap.boyut());
        }
    }

    @Test
    void tersKarsilastiriciylaEnKucukOnde() {
        OncelikKuyrugu<Integer> heap = new OncelikKuyrugu<>(Comparator.reverseOrder());
        heap.ekle(5);
        heap.ekle(1);
        heap.ekle(3);
        assertEquals(1, heap.bak());
        assertEquals(3, heap.boyut(), "bak elemanı silmemeli");
        assertEquals(1, heap.enBuyuguCikar());
        assertEquals(3, heap.enBuyuguCikar());
    }

    @Test
    void bosKuyruktaHataVerir() {
        OncelikKuyrugu<Integer> heap = new OncelikKuyrugu<>(Comparator.naturalOrder());
        assertTrue(heap.bosMu());
        assertThrows(NoSuchElementException.class, heap::bak);
        assertThrows(NoSuchElementException.class, heap::enBuyuguCikar);
        assertEquals(0, heap.boyut());
    }
}
