package com.moirai.moirai.dosya;

import static org.junit.jupiter.api.Assertions.*;

import com.moirai.moirai.model.Kayit;
import com.moirai.moirai.model.Sube;
import com.moirai.moirai.servis.KayitServisi;
import com.moirai.moirai.servis.SubeServisi;
import com.moirai.moirai.servis.VeriDeposu;
import org.junit.jupiter.api.Test;

/** Sunumda kullanılan veriler.obl kendi kurallarımızı bozmamalı. */
class OrnekVeriTest {

    @Test
    void ornekVeridekiKayitlarKurallaraUyar() {
        VeriDeposu d = VeriDeposu.al();
        d.kayitlar.temizle();
        for (Sube s : d.subeler.tumDegerler()) {
            d.subeler.sil(s.getSubeKod());
            d.beklemeListeleri.sil(s.getSubeKod());
        }
        assertEquals(0, OblDosyasi.yukle(), "dosyada hatalı satır olmamalı");

        for (Sube s : SubeServisi.tumu()) {
            assertTrue(SubeServisi.kayitliSayisi(s.getSubeKod()) <= s.getKontenjan(),
                    s.getSubeKod() + " kontenjanı aşılmış");
        }
        for (Kayit a : KayitServisi.tumu()) {
            for (Kayit b : KayitServisi.tumu()) {
                if (a == b || !a.getOgrNo().equals(b.getOgrNo()) || !a.getDonem().equals(b.getDonem())
                        || !Kayit.KAYITLI.equals(a.getDurum()) || !Kayit.KAYITLI.equals(b.getDurum())) {
                    continue;
                }
                assertFalse(SubeServisi.cakisiyor(SubeServisi.bul(a.getSubeKod()), SubeServisi.bul(b.getSubeKod())),
                        a.getOgrNo() + ": " + a.getSubeKod() + " ile " + b.getSubeKod() + " çakışıyor");
            }
        }
    }
}
