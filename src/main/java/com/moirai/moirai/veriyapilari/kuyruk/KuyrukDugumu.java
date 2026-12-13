package com.moirai.moirai.veriyapilari.kuyruk;

/**
 * Kuyruğun tek bir elemanını düğümünü temsil eder.
 *
 * @param <T> düğümde tutulan verinin türü
 */
class KuyrukDugumu<T> {

    /** Düğümde saklanan eleman. */
    T veri;

    /** Kuyruktaki bir sonraki düğüm; sonuncu düğümde null. */
    KuyrukDugumu<T> sonraki;

    /**yeni bir düğüm oluşturur.
     *
     * @param veri düğümde saklanacak eleman
     */
    KuyrukDugumu(T veri) {
        this.veri = veri;
        this.sonraki = null;
    }
}