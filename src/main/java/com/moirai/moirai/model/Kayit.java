package com.moirai.moirai.model;

public class Kayit {

    public static final String KAYITLI = "KAYITLI";
    public static final String BEKLEMEDE = "BEKLEMEDE";

    private String ogrNo;
    private String subeKod;
    private String donem;
    private String durum;

    public Kayit(String ogrNo, String subeKod, String donem, String durum) {
        this.ogrNo = ogrNo;
        this.subeKod = subeKod;
        this.donem = donem;
        this.durum = durum;
    }

    public String getOgrNo() { return ogrNo; }
    public void setOgrNo(String ogrNo) { this.ogrNo = ogrNo; }

    public String getSubeKod() { return subeKod; }
    public void setSubeKod(String subeKod) { this.subeKod = subeKod; }

    public String getDonem() { return donem; }
    public void setDonem(String donem) { this.donem = donem; }

    public String getDurum() { return durum; }
    public void setDurum(String durum) { this.durum = durum; }

    public static Kayit satirdanOku(String satir) {
        String[] p = satir.split(";");
        if (p.length != 4) {
            throw new IllegalArgumentException("Hatalı kayıt satırı: " + satir);
        }
        String durum = p[3].trim();
        if (!durum.equals(KAYITLI) && !durum.equals(BEKLEMEDE)) {
            throw new IllegalArgumentException("Hatalı durum: " + satir);
        }
        return new Kayit(p[0].trim(), p[1].trim(), p[2].trim(), durum);
    }

    public String satiraCevir() {
        return ogrNo + ";" + subeKod + ";" + donem + ";" + durum;
    }

    @Override
    public String toString() {
        return ogrNo + " -> " + subeKod + " (" + donem + ", " + durum + ")";
    }
}