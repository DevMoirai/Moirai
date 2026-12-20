package com.moirai.moirai.veriyapilari.kuyruk;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayDeque;
import java.util.NoSuchElementException;
import java.util.Random;
import org.junit.jupiter.api.Test;

/**
 * Kuyruk sınıfı için JUnit 5 testleri.
 * Not: ArrayDeque yalnızca bu test dosyasında, doğru sonucu bilen bir
 * "referans" olarak kullanılır. Kuyruk.java içinde hazır koleksiyon yoktur.
 */
class KuyrukTest {

    @Test
    void yeniKuyrukBostur() {
        Kuyruk<Integer> k = new Kuyruk<>();
        assertTrue(k.isEmpty());
        assertEquals(0, k.size());
    }

    @Test
    void elemanlarEklenmeSirasiylaCikar() {
        Kuyruk<String> k = new Kuyruk<>();
        k.enqueue("a");
        k.enqueue("b");
        k.enqueue("c");
        assertEquals(3, k.size());
        assertEquals("a", k.dequeue());
        assertEquals("b", k.dequeue());
        assertEquals("c", k.dequeue());
        assertTrue(k.isEmpty());
    }

    @Test
    void peekElemaniCikarmaz() {
        Kuyruk<Integer> k = new Kuyruk<>();
        k.enqueue(10);
        k.enqueue(20);
        assertEquals(10, k.peek());
        assertEquals(10, k.peek());
        assertEquals(2, k.size());
    }

    @Test
    void bostanDequeueIstisnaVerir() {
        Kuyruk<Integer> k = new Kuyruk<>();
        assertThrows(NoSuchElementException.class, k::dequeue);
    }

    @Test
    void bostanPeekIstisnaVerir() {
        Kuyruk<Integer> k = new Kuyruk<>();
        assertThrows(NoSuchElementException.class, k::peek);
    }

    @Test
    void nullEklemeReddedilir() {
        Kuyruk<String> k = new Kuyruk<>();
        assertThrows(NullPointerException.class, () -> k.enqueue(null));
        assertEquals(0, k.size());
        assertTrue(k.isEmpty());
    }

    @Test
    void tekElemanCikincaYapiTemizlenir() {
        Kuyruk<Integer> k = new Kuyruk<>();
        k.enqueue(1);
        assertEquals(1, k.dequeue());
        assertEquals(0, k.size());
        assertTrue(k.isEmpty());
        assertThrows(NoSuchElementException.class, k::peek);

        // bas/son doğru sıfırlandıysa yeniden kullanım sorunsuz çalışır.
        k.enqueue(2);
        k.enqueue(3);
        assertEquals(2, k.dequeue());
        assertEquals(3, k.dequeue());
        assertTrue(k.isEmpty());
    }

    @Test
    void clearKuyruguBosaltirVeYenidenKullanilir() {
        Kuyruk<Integer> k = new Kuyruk<>();
        k.enqueue(1);
        k.enqueue(2);
        k.clear();
        assertTrue(k.isEmpty());
        assertEquals(0, k.size());
        assertThrows(NoSuchElementException.class, k::dequeue);

        k.enqueue(5);
        assertEquals(5, k.peek());
        assertEquals(1, k.size());
    }

    @Test
    void rastgeleIslemlerReferansaGoreAyniSonucuVerir() {
        Random rnd = new Random(42);
        Kuyruk<Integer> k = new Kuyruk<>();
        ArrayDeque<Integer> referans = new ArrayDeque<>();

        for (int i = 0; i < 5000; i++) {
            int islem = rnd.nextInt(4);
            if (islem <= 1) {
                int deger = rnd.nextInt(100);
                k.enqueue(deger);
                referans.addLast(deger);
            } else if (islem == 2) {
                if (referans.isEmpty()) {
                    assertThrows(NoSuchElementException.class, k::dequeue);
                } else {
                    assertEquals(referans.pollFirst(), k.dequeue());
                }
            } else {
                if (referans.isEmpty()) {
                    assertThrows(NoSuchElementException.class, k::peek);
                } else {
                    assertEquals(referans.peekFirst(), k.peek());
                }
            }
            // Her işlemden sonra invariant: boyut ve boşluk durumu aynı olmalı.
            assertEquals(referans.size(), k.size());
            assertEquals(referans.isEmpty(), k.isEmpty());
        }
    }

    @Test
    void silBastakiElemani() {
        Kuyruk<Integer> k = new Kuyruk<>();
        k.enqueue(1);
        k.enqueue(2);
        k.enqueue(3);
        assertTrue(k.sil(1));
        assertEquals(2, k.size());
        assertEquals(2, k.dequeue());
        assertEquals(3, k.dequeue());
    }

    @Test
    void silOrtadakiElemani() {
        Kuyruk<Integer> k = new Kuyruk<>();
        k.enqueue(1);
        k.enqueue(2);
        k.enqueue(3);
        assertTrue(k.sil(2));
        assertEquals(2, k.size());
        assertEquals(1, k.dequeue());
        assertEquals(3, k.dequeue());
    }

    @Test
    void silSondakiElemaniSonuGuncellenir() {
        Kuyruk<Integer> k = new Kuyruk<>();
        k.enqueue(1);
        k.enqueue(2);
        k.enqueue(3);
        assertTrue(k.sil(3));
        k.enqueue(4);
        assertEquals(3, k.size());
        assertEquals(1, k.dequeue());
        assertEquals(2, k.dequeue());
        assertEquals(4, k.dequeue());
    }

    @Test
    void silTekElemanliKuyruk() {
        Kuyruk<Integer> k = new Kuyruk<>();
        k.enqueue(1);
        assertTrue(k.sil(1));
        assertTrue(k.isEmpty());
        k.enqueue(5);
        assertEquals(5, k.dequeue());
    }

    @Test
    void silOlmayanBosVeNull() {
        Kuyruk<Integer> k = new Kuyruk<>();
        assertFalse(k.sil(1));
        k.enqueue(1);
        assertFalse(k.sil(9));
        assertFalse(k.sil(null));
        assertEquals(1, k.size());
    }

    @Test
    void listeleKuyruguBozmaz() {
        Kuyruk<Integer> k = new Kuyruk<>();
        k.enqueue(1);
        k.enqueue(2);
        k.enqueue(3);
        var liste = k.listele();
        assertEquals(3, liste.boyut());
        assertEquals(1, liste.get(0));
        assertEquals(2, liste.get(1));
        assertEquals(3, liste.get(2));
        assertEquals(3, k.size());
        assertEquals(1, k.peek());
    }
}