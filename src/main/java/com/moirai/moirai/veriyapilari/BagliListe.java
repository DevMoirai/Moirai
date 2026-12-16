package com.moirai.moirai.veriyapilari;

import java.util.Iterator;

public class BagliListe<T> implements Iterable<T> {
    private static class Node<T> {
        T deger;
        Node<T> next;

        Node(T deger) {
            this.deger = deger;
        }
    }

    private Node<T> bas;
    private Node<T> tail;
    private int boyut;


    public void ekle(T x) {
        Node<T> newNode = new Node<>(x);
        if (bas == null) {
            bas = newNode;
            tail = newNode;
        } else {
            tail.next = newNode;
            tail = newNode;
        }
        boyut++;
    }

    public int boyut() {
        return boyut;
    }

    public boolean bosMu() {
        return bas == null;
    }

    public T get(int i) {
        if (i < 0 || i >= boyut) {
            throw new IndexOutOfBoundsException("Gecersiz indeks: " + i);
        }
        Node<T> gezen = bas;
        for (int k = 0; k < i; k++) {
            gezen = gezen.next;
        }
        return gezen.deger;
    }

    private class ListeGezgini implements Iterator<T> {
        private Node<T> gezen = bas;

        @Override
        public boolean hasNext() {
            return gezen != null;

        }

        @Override
        public T next() {
            T deger = gezen.deger;
            gezen = gezen.next;
            return deger;

        }
    }

    @Override
    public Iterator<T> iterator() {
        return new ListeGezgini();
    }

    public void temizle() {
        bas = null;
        tail = null;
        boyut = 0;
    }

    public boolean sil(T x) {
        Node<T> gezen = bas;
        Node<T> prevNode = null;

        while (gezen != null) {
            if (gezen.deger.equals(x)) {
                if (gezen == bas) {
                    bas = gezen.next;
                    if (gezen == tail) {
                        tail = null;
                    }
                } else if (gezen == tail) {
                    prevNode.next = null;
                    tail = prevNode;
                } else {
                    prevNode.next = gezen.next;
                }
                boyut--;
                return true;
            }
            prevNode = gezen;
            gezen = gezen.next;

        }
        return false;
    }

    public T silIndeks(int i) {
        if (i < 0 || i >= boyut) {
            throw new IndexOutOfBoundsException("Gecersiz indeks girdiniz: " + i);
        }
        Node<T> gezen = bas;
        Node<T> prevNode = null;
        for (int k = 0; k < i; k++) {
            prevNode = gezen;
            gezen = gezen.next;
        }
        if (gezen == bas) {
            bas = gezen.next;
            if (gezen == tail) {
                tail = null;
            }
        }else if (gezen == tail) {
                prevNode.next = null;
                tail = prevNode;
        } else {
                prevNode.next = gezen.next;
            }
            boyut--;
            return gezen.deger;

        }


}

