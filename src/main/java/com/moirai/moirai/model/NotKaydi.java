package com.moirai.moirai.model;

public class NotKaydi {
    private final String ogrNo;
    private final String dersKod;
    private int puan;
    private final String donem;

    public NotKaydi(String ogrNo, String dersKod, int puan, String donem) {
        this.ogrNo = ogrNo;
        this.dersKod = dersKod;
        this.puan = puan;
        this.donem = donem;
    }

    public String getOgrNo() {
        return ogrNo;
    }

    public String getDersKod() {
        return dersKod;
    }

    public String getDonem() {
        return donem;
    }

    public int getPuan() {
        return puan;
    }

    public void setPuan(int puan) {
        this.puan = puan;
    }

    public static NotKaydi satirdanOku(String satir) {
        if (satir == null) {
            throw new IllegalArgumentException("Not Kaydı satırı boş olamaz.");
        }
        String[] parcalar = satir.split(";");
        if (parcalar.length != 4) {
            throw new IllegalArgumentException("Not Kaydı satırı 4 alan içermelidir." + satir);
        }
        try {
            String ogrNo = parcalar[0].trim();
            String dersKod = parcalar[1].trim();
            int puan = Integer.parseInt(parcalar[2].trim());
            String donem = parcalar[3].trim();
            return new NotKaydi(ogrNo, dersKod, puan, donem);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Puan sayı olmalı: " + satir);
        }
    }

    public String satiraCevir() {
        return ogrNo + ";" + dersKod + ";" + puan + ";" + donem;
    }

    @Override
    public String toString() {
        return ogrNo + "-" + dersKod + ":" + puan + "(" + donem + ")";
    }

}
