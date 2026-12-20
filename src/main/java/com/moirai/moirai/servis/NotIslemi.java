package com.moirai.moirai.servis;

import com.moirai.moirai.model.NotKaydi;

public class NotIslemi {
    public final String tur;
    public final NotKaydi kayit;
    public final int eskiPuan;

    public NotIslemi(String tur, NotKaydi kayit, int eskiPuan){
        this.tur=tur;
        this.kayit=kayit;
        this.eskiPuan=eskiPuan;
    }
}
