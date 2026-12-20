package com.moirai.moirai.dosya;

import com.moirai.moirai.servis.NotServisi;
import com.moirai.moirai.servis.OgrenciServisi;
import com.moirai.moirai.servis.VeriDeposu;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

import static org.junit.jupiter.api.Assertions.*;

class OblDosyasiTest {

    @Test
    void ornekVeriYuklenirVeMetneCevirCalistir(){
        OblDosyasi.yukle();
        assertEquals(20, VeriDeposu.al().ogrenciler.getBoyut());
        assertEquals(20, OgrenciServisi.tumu().boyut());
        assertEquals(10, VeriDeposu.al().dersler.getBoyut());
        assertEquals(40, NotServisi.tumu().boyut());

        String metin = OblDosyasi.metneCevir();
        assertTrue(metin.contains("[OGRENCI]"));
        assertTrue(metin.contains("[DERS]"));
        assertTrue(metin.contains("[NOT]"));
        assertTrue(metin.contains("2026001;Sude;Şen;Bilgisayar;3"));
    }

    @Test
    void bozukSatirdaCokmez() throws IOException{
        String yedek= Files.readString(OblDosyasi.YOL, StandardCharsets.UTF_8);
        try {
            String bozukIcerik= """
                    [OGRENCI]
                    2026001;Sude;Şen;Bilglsayar;3
                    BOZUK;SATIR
                    [NOT]
                    2026001;BM101;yazi_puan;2025-GUZ
                    """;
            Files.writeString(OblDosyasi.YOL,bozukIcerik,StandardCharsets.UTF_8);

            int hatali = OblDosyasi.yukle();
            assertEquals(2,hatali);
        }finally {
            Files.writeString(OblDosyasi.YOL,yedek,StandardCharsets.UTF_8);
        }
    }
}
