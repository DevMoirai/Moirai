package com.moirai.moirai.veriyapilari;


import org.junit.jupiter.api.Test;

import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;

class YiginTest {

    @Test
    void itCekBakBosMuSizeClearCalisir() {
        Yigin<String> yigin = new Yigin<>();
        assertTrue(yigin.bosMu());
        assertEquals(0, yigin.size());

        yigin.it("A");
        yigin.it("B");
        assertFalse(yigin.bosMu());
        assertEquals(2, yigin.size());
        assertEquals("B", yigin.bak());//cıkarmadan en üsteekini görür

        assertEquals("B", yigin.cek());//son giren ilk cıkar
        assertEquals("A", yigin.cek());
        assertTrue(yigin.bosMu());

        yigin.it("C");
        yigin.clear();
        assertTrue(yigin.bosMu());
        assertEquals(0, yigin.size());
    }

    @Test
    void bosYigindanCekVeBakIstisnaFirlatir() {
        Yigin<Integer> yigin = new Yigin<>();
        assertThrows(NoSuchElementException.class, yigin::cek);
        assertThrows(NoSuchElementException.class, yigin::bak);
        assertThrows(NoSuchElementException.class, () -> yigin.it(null));
    }
}

