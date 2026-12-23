package com.moirai.moirai.model;

public class Sube {

    private String subeKod;
    private String dersKod;
    private int kontenjan;
    private String gun;
    private String baslangic;
    private String bitis;

    public Sube(String subeKod, String dersKod, int kontenjan, String gun, String baslangic, String bitis) {
        this.subeKod = subeKod;
        this.dersKod = dersKod;
        this.kontenjan = kontenjan;
        this.gun = gun;
        this.baslangic = baslangic;
        this.bitis = bitis;
    }

    public String getSubeKod() { return subeKod; }
    public void setSubeKod(String subeKod) { this.subeKod = subeKod; }

    public String getDersKod() { return dersKod; }
    public void setDersKod(String dersKod) { this.dersKod = dersKod; }

    public int getKontenjan() { return kontenjan; }
    public void setKontenjan(int kontenjan) { this.kontenjan = kontenjan; }

    public String getGun() { return gun; }
    public void setGun(String gun) { this.gun = gun; }

    public String getBaslangic() { return baslangic; }
    public void setBaslangic(String baslangic) { this.baslangic = baslangic; }

    public String getBitis() { return bitis; }
    public void setBitis(String bitis) { this.bitis = bitis; }

    /** "10:30" -> 630 */
    public int baslangicDakika() {
        return dakikayaCevir(baslangic);
    }

    /** "12:00" -> 720 */
    public int bitisDakika() {
        return dakikayaCevir(bitis);
    }

    private static int dakikayaCevir(String saat) {
        String[] p = saat.trim().split(":");
        if (p.length != 2) {
            throw new IllegalArgumentException("Hatalı saat: " + saat);
        }
        try {
            return Integer.parseInt(p[0]) * 60 + Integer.parseInt(p[1]);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Hatalı saat: " + saat);
        }
    }

    public static Sube satirdanOku(String satir) {
        String[] p = satir.split(";");
        if (p.length != 6) {
            throw new IllegalArgumentException("Hatalı şube satırı: " + satir);
        }
        try {
            return new Sube(p[0].trim(), p[1].trim(), Integer.parseInt(p[2].trim()),
                    p[3].trim(), p[4].trim(), p[5].trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Hatalı kontenjan: " + satir);
        }
    }

    public String satiraCevir() {
        return subeKod + ";" + dersKod + ";" + kontenjan + ";" + gun + ";" + baslangic + ";" + bitis;
    }

    @Override
    public String toString() {
        return subeKod + " (" + dersKod + ") " + gun + " " + baslangic + "-" + bitis;
    }
}