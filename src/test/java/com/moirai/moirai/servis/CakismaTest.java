package com.moirai.moirai.servis;

import static org.junit.jupiter.api.Assertions.*;

import com.moirai.moirai.model.Sube;
import org.junit.jupiter.api.Test;

class CakismaTest {

    private Sube s(String gun, String bas, String bit) {
        return new Sube("X-1", "X", 10, gun, bas, bit);
    }

    @Test
    void farkliGunCakismaz() {
        assertFalse(SubeServisi.cakisiyor(s("SALI", "10:00", "12:00"), s("CARSAMBA", "10:00", "12:00")));
    }

    @Test
    void icIceCakisir() {
        assertTrue(SubeServisi.cakisiyor(s("SALI", "09:00", "13:00"), s("SALI", "10:00", "12:00")));
    }

    @Test
    void kismiOrtusmeCakisir() {
        assertTrue(SubeServisi.cakisiyor(s("SALI", "10:00", "12:00"), s("SALI", "11:00", "13:00")));
    }

    @Test
    void ucUcaCakismaz() {
        assertFalse(SubeServisi.cakisiyor(s("SALI", "10:00", "12:00"), s("SALI", "12:00", "14:00")));
        assertFalse(SubeServisi.cakisiyor(s("SALI", "12:00", "14:00"), s("SALI", "10:00", "12:00")));
    }

    @Test
    void ayniSaatCakisir() {
        assertTrue(SubeServisi.cakisiyor(s("SALI", "10:00", "12:00"), s("SALI", "10:00", "12:00")));
    }
}