package com.moirai.moirai.veriyapilari;
import java.util.Arrays;
import java.util.NoSuchElementException;

/**
 * Dört yapının testleri. Çalıştırma: javac *.java && java Testler
 */
public class Testler {

    private static int hata = 0;

    private static void kontrol(String ad, Object beklenen, Object gelen) {
        boolean tamam = beklenen == null ? gelen == null : beklenen.equals(gelen);
        System.out.println((tamam ? "TAMAM " : "HATA  ") + ad + " -> " + gelen);
        if (!tamam) {
            hata++;
        }
    }

    public static void main(String[] args) {
        yiginTesti();
        // Hash tablosu testleri: src/test/.../HashTablosuTest.java (JUnit)
        grafTesti();
        System.out.println(hata == 0 ? "\nTüm testler geçti." : "\nHatalı test sayısı: " + hata);
    }

    private static void yiginTesti() {
        System.out.println("--- Yığın ---");
        Yigin<Integer> y = new Yigin<>();
        y.it(1);
        y.it(2);
        y.it(3);
        kontrol("bak", 3, y.bak());
        kontrol("cek", 3, y.cek());
        kontrol("cek", 2, y.cek());
        kontrol("cek", 1, y.cek());
        try {
            y.cek();
            System.out.println("HATA: istisna bekleniyordu");
            hata++;

        } catch (NoSuchElementException e) {
            System.out.println("bos yiginda cek: OK");
        }

        kontrol("bosMu", true, y.bosMu());
    }



    private static void grafTesti() {
        System.out.println("--- Graf ---");
        Graf g = new Graf(10);
        g.dersEkle("BM101");
        g.dersEkle("BM102");
        g.dersEkle("BM201");
        g.dersEkle("BM203");
        kontrol("aynı ders reddi", false, g.dersEkle("BM101"));
        kontrol("kenar", true, g.kenarEkle("BM101", "BM102"));
        kontrol("kenar", true, g.kenarEkle("BM102", "BM201"));
        kontrol("kenar", true, g.kenarEkle("BM201", "BM203"));
        kontrol("aynı kenar reddi", false, g.kenarEkle("BM101", "BM102"));
        kontrol("kendine kenar reddi", false, g.kenarEkle("BM101", "BM101"));
        kontrol("olmayan ders reddi", false, g.kenarEkle("BM101", "BM999"));
        kontrol("komşular BM101", "[BM102]", Arrays.toString(g.komsulariGetir("BM101")));
        kontrol("komşular BM201", "[BM203]", Arrays.toString(g.komsulariGetir("BM201")));
        kontrol("kenar sil", true, g.kenarSil("BM201", "BM203"));
        kontrol("olmayan kenar sil", false, g.kenarSil("BM201", "BM203"));
        kontrol("silince komşular BM201", "[]", Arrays.toString(g.komsulariGetir("BM201")));
    }
}