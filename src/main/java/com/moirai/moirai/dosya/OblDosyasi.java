package com.moirai.moirai.dosya;

import com.moirai.moirai.model.Ders;
import com.moirai.moirai.servis.SubeServisi;
import com.moirai.moirai.servis.KayitServisi;
import com.moirai.moirai.model.Sube;
import com.moirai.moirai.model.Kayit;
import com.moirai.moirai.model.NotKaydi;
import com.moirai.moirai.model.Ogrenci;
import com.moirai.moirai.servis.DersServisi;
import com.moirai.moirai.servis.NotServisi;
import com.moirai.moirai.servis.OgrenciServisi;
import com.moirai.moirai.servis.VeriDeposu;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.SplittableRandom;

public final class OblDosyasi {
    public static final Path YOL = Paths.get("veriler", "veriler.obl");

    private OblDosyasi() {
    }

    public static int yukle() {
        if (!Files.exists(YOL)) {
            try {
                Files.createDirectories(YOL.getParent());
            } catch (IOException ignored) {
            }
            return 0;
        }
        int hataliSatir = 0;
        String bolum = "";
        try {
            List<String> satirlar = Files.readAllLines(YOL, StandardCharsets.UTF_8);
            for (String ham : satirlar) {
                String s = ham.trim();
                if (s.isEmpty() || s.startsWith("#")) {
                    continue;
                }
                if (s.startsWith("[") && s.endsWith("]")) {
                    bolum = s.substring(1, s.length() - 1).trim();
                    continue;
                }
                try {
                    switch (bolum) {

                        //Ogrenci servisi ve ders servisi veri deposuna baglanınca dosyadan ekleye geri al!!
                        case "OGRENCI" -> {
                            Ogrenci o=Ogrenci.satirdanOku(s);
                            OgrenciServisi.dosyadanEkle(o);
                        }
                        case "DERS" -> {
                            Ders d = Ders.satirdanOku(s);
                            DersServisi.dosyadanEkle(d);
                        }
                        case "ONKOSUL" -> {
                            String[] p = s.split(";");
                            if (p.length != 2) {
                                throw new IllegalArgumentException("Ön koşul 2 alan olmalı: " + s);
                            }
                            DersServisi.dosyadanOnKosulEkle(p[1].trim(), p[0].trim());
                        }
                        case "SUBE" -> SubeServisi.dosyadanEkle(Sube.satirdanOku(s));
                        case "KAYIT" -> KayitServisi.dosyadanEkle(Kayit.satirdanOku(s));
                        case "NOT" -> NotServisi.dosyadanEkle(NotKaydi.satirdanOku(s));
                        default -> hataliSatir++;
                    }
                } catch (RuntimeException e) {
                    hataliSatir++;
                }
            }
        } catch (IOException e) {
            return hataliSatir;
        }

        NotServisi.tumGnolariHesapla();
        VeriDeposu.al().kaydedildi();
        return hataliSatir;

    }

    public static String metneCevir() {
        StringBuilder sb = new StringBuilder();

        sb.append("[OGRENCI]\n");
        for (Ogrenci o : VeriDeposu.al().ogrenciler.tumDegerler()) {
            sb.append(o.satiraCevir()).append('\n');
        }

        sb.append("\n[DERS]\n");
        for (Ders d : VeriDeposu.al().dersler.tumDegerler()) {
            sb.append(d.satiraCevir()).append('\n');
        }

        sb.append("\n[ONKOSUL]\n");
        for (String satir : DersServisi.onKosulSatirlari()) {
            sb.append(satir).append('\n');
        }

        sb.append("\n[SUBE]\n");
        for (Sube s : SubeServisi.tumu()) {
            sb.append(s.satiraCevir()).append('\n');
        }

        sb.append("\n[KAYIT]\n");
        for (Kayit k : KayitServisi.tumu()) {
            sb.append(k.satiraCevir()).append('\n');
        }

        sb.append("\n[NOT]\n");
        for (NotKaydi n:NotServisi.tumu()){
            sb.append(n.satiraCevir()).append('\n');
        }
        return sb.toString();
    }

    public static void metniYaz(String metin) throws IOException{
        Files.createDirectories(YOL.getParent());
        Path tmp = YOL.resolveSibling("veriler.obl.tmp");
        Files.writeString(tmp,metin,StandardCharsets.UTF_8);
        Files.move(tmp,YOL, StandardCopyOption.REPLACE_EXISTING,StandardCopyOption.ATOMIC_MOVE);
    }

    public static void kaydet() throws IOException{
        metniYaz(metneCevir());
        VeriDeposu.al().kaydedildi();
    }
}

