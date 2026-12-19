package com.moirai.moirai.veriyapilari;
import com.moirai.moirai.veriyapilari.kuyruk.Kuyruk;
/** Grafları oluşturuyoruz: Her düğüm bir dersi, her kenar bir ön koşul ilişkisini temsil eder. */

public class Graf {

    private String[]dersler;
    private GrafDugumu[]komsular;
    private int dersSayisi = 0;

    public Graf(int kapasite){
        if (kapasite < 1) {
            kapasite = 1;
        }
        dersler = new String[kapasite];
        komsular = new GrafDugumu[kapasite];
    }
    /**Dersin indeksini döner, ders yoksa -1 döner. O(V) */
    private int indeksBul(String kod) {
        for (int i = 0; i < dersSayisi; i++) {
            if (dersler[i].equals(kod)) {
                return i;
            }
        }
        return -1;
    }
    /** Diziler dolunca kapasiteyi iki katına çıkarır. O(V) */
    private void buyut() {
        int yeniKapasite = dersler.length * 2;
        String[] yeniDersler = new String[yeniKapasite];
        GrafDugumu[] yeniKomsular = new GrafDugumu[yeniKapasite];

        for (int i = 0; i < dersSayisi; i++) {
            yeniDersler[i] = dersler[i];
            yeniKomsular[i] = komsular[i];
        }

        dersler = yeniDersler;
        komsular = yeniKomsular;
    }
    /** Bir kenar listesinde verilen ders var mı? O(liste uzunluğu) */
    private boolean listedeVarMi(GrafDugumu bas, String ders) {
        GrafDugumu gezen = bas;
        while (gezen != null) {
            if (gezen.ders.equals(ders)) {
                return true;
            }
            gezen = gezen.sonraki;
        }
        return false;
    }
    /** Listeden verilen dersin düğümünü çıkarır, listenin yeni başını döner. O(liste uzunluğu) */
    private GrafDugumu listedenCikar(GrafDugumu bas, String ders) {
        GrafDugumu onceki = null;
        GrafDugumu gezen = bas;
        while (gezen != null) {
            if (gezen.ders.equals(ders)) {
                if (onceki == null) {
                    return gezen.sonraki;
                }
                onceki.sonraki = gezen.sonraki;
                return bas;
            }
            onceki = gezen;
            gezen = gezen.sonraki;
        }
        return bas;
    }
    /** Dersi ekler. Ders zaten varsa false döner. Dizi doluysa önce büyütür. O(V) (indeksBul yüzünden) */
    public boolean dersEkle(String kod) {
        if (indeksBul(kod) != -1) {
            return false;
        }
        if (dersSayisi == dersler.length) {
            buyut();
        }
        dersler[dersSayisi] = kod;
        dersSayisi++;
        return true;
    }

    /** Dersi ve ona bağlı bütün kenarları siler. Ders yoksa false döner. O(V + E) */
    public boolean dersSil(String kod) {
        int i = indeksBul(kod);
        if (i == -1) {
            return false;
        }
        // 1) Diğer derslerin listelerinden bu derse giden kenarları sil
        for (int k = 0; k < dersSayisi; k++) {
            komsular[k] = listedenCikar(komsular[k], kod);
        }
        // 2) Son dersi silinen dersin yerine taşı, dizide boşluk kalmasın
        int son = dersSayisi - 1;
        dersler[i] = dersler[son];
        komsular[i] = komsular[son];
        dersler[son] = null;
        komsular[son] = null;
        dersSayisi--;
        return true;
    }

    /** Ders yoksa, iki ders aynıysa ya da kenar zaten varsa false döner. */
    public boolean kenarEkle(String onKosul, String ders) {
        int i = indeksBul(onKosul);
        int j = indeksBul(ders);
        if (i == -1 || j == -1 || i == j) {
            return false;
        }
        GrafDugumu gezen = komsular[i];
        while (gezen != null) {
            if (gezen.ders.equals(ders)) {
                return false;
            }
            gezen = gezen.sonraki;
        }
        GrafDugumu yeni = new GrafDugumu(ders);
        yeni.sonraki = komsular[i];
        komsular[i] = yeni;
        return true;
    }

    /** Silerse true, kenar yoksa false döner. */
    public boolean kenarSil(String onKosul, String ders) {
        int i = indeksBul(onKosul);
        if (i == -1) {
            return false;
        }
        GrafDugumu onceki = null;
        GrafDugumu gezen = komsular[i];
        while (gezen != null) {
            if (gezen.ders.equals(ders)) {
                if (onceki == null) {
                    komsular[i] = gezen.sonraki;
                } else {
                    onceki.sonraki = gezen.sonraki;
                }
                return true;
            }
            onceki = gezen;
            gezen = gezen.sonraki;
        }
        return false;
    }

    /** Dersin açtığı dersleri dizi olarak döner. Ders yoksa boş dizi döner. */
    public String[] komsulariGetir(String kod) {
        int i = indeksBul(kod);
        if (i == -1) {
            return new String[0];
        }
        int adet = 0;
        GrafDugumu gezen = komsular[i];
        while (gezen != null) {
            adet++;
            gezen = gezen.sonraki;
        }
        String[] sonuc = new String[adet];
        gezen = komsular[i];
        for (int k = 0; k < adet; k++) {
            sonuc[k] = gezen.ders;
            gezen = gezen.sonraki;
        }
        return sonuc;
    }

    /** Dersin doğrudan ön koşullarını döner (ok bu derse gelen dersler). Ders yoksa boş dizi. O(V + E) */
    public String[] onKosullariGetir(String ders) {
        if (indeksBul(ders) == -1) {
            return new String[0];
        }
        int adet = 0;
        for (int k = 0; k < dersSayisi; k++) {
            if (listedeVarMi(komsular[k], ders)) {
                adet++;
            }
        }
        String[] sonuc = new String[adet];
        int j = 0;
        for (int k = 0; k < dersSayisi; k++) {
            if (listedeVarMi(komsular[k], ders)) {
                sonuc[j] = dersler[k];
                j++;
            }
        }
        return sonuc;
    }

    /** Graftaki ders sayısı. O(1) */
    public int dersSayisi() {
        return dersSayisi;
    }

    /** Bütün derslerin kodları. O(V) */
    public String[] tumDersler() {
        String[] sonuc = new String[dersSayisi];
        for (int i = 0; i < dersSayisi; i++) {
            sonuc[i] = dersler[i];
        }
        return sonuc;
    }

    /**
     * onKosul → ders kenarı eklenirse döngü oluşur mu?
     * ders'ten onKosul'a zaten bir yol varsa, yeni kenar döngüyü kapatır.
     * Örnek: BM101 → BM102 → BM201 varken BM201 → BM101 eklemek döngü olur.
     * DFS ile gezer. O(V + E) kenar gezer; komşunun indeksi indeksBul ile bulunduğu için
     * en kötü durumda O(V · (V + E)).
     */
    public boolean donguOlusturur(String onKosul, String ders) {
        if (onKosul.equals(ders)) {
            return true;
        }
        int baslangic = indeksBul(ders);
        if (baslangic == -1 || indeksBul(onKosul) == -1) {
            return false;
        }
        boolean[] ziyaret = new boolean[dersSayisi];
        return yolVarMi(baslangic, onKosul, ziyaret);
    }

    /** DFS: i numaralı dersten hedef derse giden bir yol var mı? (özyinelemeli) */
    private boolean yolVarMi(int i, String hedef, boolean[] ziyaret) {
        ziyaret[i] = true;
        GrafDugumu gezen = komsular[i];
        while (gezen != null) {
            if (gezen.ders.equals(hedef)) {
                return true;
            }
            int k = indeksBul(gezen.ders);
            if (!ziyaret[k] && yolVarMi(k, hedef, ziyaret)) {
                return true;
            }
            gezen = gezen.sonraki;
        }
        return false;
    }

    /**
     * Dersin bütün ön koşulları: doğrudan olanlar ve onların ön koşulları (zincirin tamamı).
     * Ders yoksa boş dizi. Ters yönde DFS.
     */
    public String[] tumOnKosulZinciri(String ders) {
        if (indeksBul(ders) == -1) {
            return new String[0];
        }
        boolean[] isaretli = new boolean[dersSayisi];
        geriyeGez(ders, isaretli);

        int adet = 0;
        for (int k = 0; k < dersSayisi; k++) {
            if (isaretli[k]) {
                adet++;
            }
        }
        String[] sonuc = new String[adet];
        int j = 0;
        for (int k = 0; k < dersSayisi; k++) {
            if (isaretli[k]) {
                sonuc[j] = dersler[k];
                j++;
            }
        }
        return sonuc;
    }

    /** Ters yönde DFS: dersin ön koşullarını işaretler, sonra onların ön koşullarına iner. */
    private void geriyeGez(String ders, boolean[] isaretli) {
        String[] onKosullar = onKosullariGetir(ders);
        for (int a = 0; a < onKosullar.length; a++) {
            int k = indeksBul(onKosullar[a]);
            if (!isaretli[k]) {
                isaretli[k] = true;
                geriyeGez(onKosullar[a], isaretli);
            }
        }
    }
    /**
     * Topolojik sıralama (Kahn algoritması): her ders, bütün ön koşullarından SONRA gelir.
     * 1) Her dersin giriş derecesini (kaç ön koşulu olduğunu) say.
     * 2) Derecesi 0 olanları (ön koşulu olmayanları) kuyruğa koy.
     * 3) Kuyruktan çek, sonuca yaz, açtığı derslerin derecesini 1 azalt; 0'a düşeni kuyruğa koy.
     * 4) Sonuçtaki ders sayısı dersSayisi'nden azsa grafta döngü var: null döner.
     * O(V + E) adım; komşunun indeksi indeksBul ile bulunduğu için en kötü O(V · (V + E)).
     */
    public String[] topolojikSirala() {
        // 1) Giriş dereceleri
        int[] girisDerecesi = new int[dersSayisi];
        for (int i = 0; i < dersSayisi; i++) {
            GrafDugumu gezen = komsular[i];
            while (gezen != null) {
                girisDerecesi[indeksBul(gezen.ders)]++;
                gezen = gezen.sonraki;
            }
        }

        // 2) Ön koşulu olmayanlar kuyruğa
        Kuyruk<String> kuyruk = new Kuyruk<>();
        for (int i = 0; i < dersSayisi; i++) {
            if (girisDerecesi[i] == 0) {
                kuyruk.enqueue(dersler[i]);
            }
        }

        // 3) Kuyruk boşalana kadar
        String[] sonuc = new String[dersSayisi];
        int adet = 0;
        while (!kuyruk.isEmpty()) {
            String ders = kuyruk.dequeue();
            sonuc[adet] = ders;
            adet++;

            GrafDugumu gezen = komsular[indeksBul(ders)];
            while (gezen != null) {
                int k = indeksBul(gezen.ders);
                girisDerecesi[k]--;
                if (girisDerecesi[k] == 0) {
                    kuyruk.enqueue(gezen.ders);
                }
                gezen = gezen.sonraki;
            }
        }

        // 4) Hepsi sıralanamadıysa döngü var
        if (adet < dersSayisi) {
            return null;
        }
        return sonuc;
    }
}