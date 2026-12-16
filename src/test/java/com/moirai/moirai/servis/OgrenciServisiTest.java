package com.moirai.moirai.servis;

import static org.junit.jupiter.api.Assertions.*;

import com.moirai.moirai.model.Ogrenci;
import org.junit.jupiter.api.Test;

class OgrenciServisiTest {

    @Test
    void dosyadanEkleVeBul() {
        Ogrenci o = new Ogrenci("2026001", "Ali", "Yilmaz", "Bilgisayar", 3);
        OgrenciServisi.dosyadanEkle(o);
        assertSame(o, OgrenciServisi.bul("2026001"));
        assertNull(OgrenciServisi.bul("2026999"));
    }
}
