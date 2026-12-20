package com.moirai.moirai.servis;



import com.moirai.moirai.model.Ders;
import com.moirai.moirai.model.Ogrenci;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class NotServisiTest {
    @BeforeEach
    void hazirla(){
        VeriDeposu.al().notlar.temizle();
        VeriDeposu.al().geriAlYigini.clear();

        if (!VeriDeposu.al().ogrenciler.varMi("2026001")){
            VeriDeposu.al().ogrenciler.ekle("2026001",new Ogrenci("2026001","Ali","Yilmaz","Bilgisayar",2));
        }
        if (!VeriDeposu.al().dersler.varMi("BM201")){
            VeriDeposu.al().dersler.ekle("BM201",new Ders("BM201","Veri Yapilari",5,3));
        }
    }

    @Test
    void girDuzeltSilVeUcKezGeriAlBaslangicaDoner(){
        assertEquals(0,NotServisi.tumu().boyut());

        NotServisi.notGir("2026001","BM201",70,"2026-GUZ");
        assertEquals(1,NotServisi.tumu().boyut());
        assertEquals(70,NotServisi.tumu().get(0).getPuan());

        NotServisi.notDuzelt("2026001","BM201","2026-GUZ",90);
        assertEquals(90,NotServisi.tumu().get(0).getPuan());

        NotServisi.notSil("2026001","BM201","2026-GUZ");
        assertEquals(0,NotServisi.tumu().boyut());

        //1. geri al:silme geri alınıyor(90 geri gelir)
        NotServisi.geriAl();
        assertEquals(1,NotServisi.tumu().boyut());
        assertEquals(90,NotServisi.tumu().get(0).getPuan());

        //2.geri al:duzeltme geri doner(70e doner)
        NotServisi.geriAl();
        assertEquals(70,NotServisi.tumu().get(0).getPuan());

        //3.geri al:ekleme geri alınır(liste baştaki gibi boş)
        NotServisi.geriAl();
        assertEquals(0,NotServisi.tumu().boyut());

        //Yıgın artık bos
        assertThrows(IslemHatasi.class,NotServisi::geriAl);
    }

    @Test
    void harfNotuDersiGectiMiVeHataKontrolu(){
        assertEquals("AA",NotServisi.harfNotu(90));
        assertEquals("DD",NotServisi.harfNotu(60));
        assertEquals("FF",NotServisi.harfNotu(49));

        NotServisi.notGir("2026001","BM201",55,"2026-GUZ");
        assertFalse(NotServisi.dersiGectiMi("2026001","BM201"));

        NotServisi.notDuzelt("2026001","BM201","2026-GUZ",60);
        assertTrue(NotServisi.dersiGectiMi("2026001","BM201"));

        assertThrows(IslemHatasi.class, () -> NotServisi.notGir("2026001", "BM201", 105, "2026-BAHAR"));

    }















}
