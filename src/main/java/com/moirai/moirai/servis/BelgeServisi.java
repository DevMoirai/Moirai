package com.moirai.moirai.servis;

import com.moirai.moirai.model.NotKaydi;
import com.moirai.moirai.model.Ogrenci;

import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.net.SocketException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Enumeration;

/**
 * QR'lı öğrenci belgesi: öğrencinin o anki bilgileri ve notlarından bir doğrulama kodu üretir.
 * Belgedeki QR, kodu ve numarayı taşıyan doğrulama adresidir. Telefonla okutulunca kod
 * yeniden hesaplanır; not ya da bilgi değiştiyse kod tutmaz ve belge geçersiz sayılır.
 */
public final class BelgeServisi {

    /** Doğrulama sunucusunun portu; ana web arayüzü 8080'de kalır. */
    public static final int DOGRULAMA_PORTU = 8081;

    /** Kodu tahmin etmeyi zorlaştıran gizli ek. Gerçek sistemde dosyada/ortamda saklanırdı. */
    private static final String GIZLI = "Moirai-OBS-2026";

    private BelgeServisi() {
    }

    /**
     * Belgenin doğrulama kodu: 12 karakter onaltılık.
     * Öğrenci bulunamazsa IslemHatasi.
     */
    public static String dogrulamaKodu(String ogrNo) {
        Ogrenci o = OgrenciServisi.bul(ogrNo == null ? "" : ogrNo.trim());
        if (o == null) {
            throw new IslemHatasi("Öğrenci bulunamadı: " + ogrNo);
        }
        String ozet = belgeIcerigi(o);
        // İki farklı tabanla polinom hash: 64 + 64 bit, ilk 48 biti kullanılır
        long h1 = polinomHash(ozet, 31, 1125899906842597L);
        long h2 = polinomHash(ozet, 131, 7);
        String kod = String.format("%016X", h1 ^ Long.rotateLeft(h2, 21));
        return kod.substring(0, 12);
    }

    /** Okutulan kod, öğrencinin şu anki bilgileriyle üretilen kodla aynı mı? */
    public static boolean dogrula(String ogrNo, String kod) {
        if (ogrNo == null || kod == null) {
            return false;
        }
        Ogrenci o = OgrenciServisi.bul(ogrNo.trim());
        if (o == null) {
            return false;
        }
        return dogrulamaKodu(o.getNo()).equalsIgnoreCase(kod.trim());
    }

    /** QR'ın içine yazılan adres: telefondan açılabilsin diye bilgisayarın ağ IP'si kullanılır. */
    public static String dogrulamaAdresi(String ogrNo) {
        String kod = dogrulamaKodu(ogrNo);
        return "http://" + agAdresi() + ":" + DOGRULAMA_PORTU + "/dogrula?no="
                + URLEncoder.encode(ogrNo.trim(), StandardCharsets.UTF_8) + "&kod=" + kod;
    }

    /**
     * Bilgisayarın yerel ağdaki IPv4 adresi (192.168.x.x gibi). Ağ yoksa 127.0.0.1;
     * o durumda QR sadece bu bilgisayarda açılır.
     */
    public static String agAdresi() {
        String yedek = null;
        try {
            Enumeration<NetworkInterface> kartlar = NetworkInterface.getNetworkInterfaces();
            while (kartlar != null && kartlar.hasMoreElements()) {
                NetworkInterface kart = kartlar.nextElement();
                if (!kart.isUp() || kart.isLoopback() || kart.isVirtual()) {
                    continue;
                }
                String ad = (kart.getDisplayName() + " " + kart.getName()).toLowerCase();
                boolean sanal = ad.contains("virtual") || ad.contains("vmware") || ad.contains("hyper-v")
                        || ad.contains("vethernet") || ad.contains("wsl") || ad.contains("docker");
                Enumeration<InetAddress> adresler = kart.getInetAddresses();
                while (adresler.hasMoreElements()) {
                    InetAddress a = adresler.nextElement();
                    if (a instanceof Inet4Address && a.isSiteLocalAddress()) {
                        if (!sanal && a.getHostAddress().startsWith("192.168.")) {
                            return a.getHostAddress();
                        }
                        if (!sanal && yedek == null) {
                            yedek = a.getHostAddress();
                        }
                    }
                }
            }
        } catch (SocketException e) {
            // ağ kartları okunamadı, yerel adrese düş
        }
        return yedek != null ? yedek : "127.0.0.1";
    }

    /** Koda giren her şey: numara, ad, bölüm, sınıf, GNO ve tüm notlar. */
    private static String belgeIcerigi(Ogrenci o) {
        StringBuilder sb = new StringBuilder(GIZLI);
        sb.append('|').append(o.getNo()).append('|').append(o.getAd()).append('|').append(o.getSoyad())
                .append('|').append(o.getBolum()).append('|').append(o.getSinif())
                .append('|').append(String.format("%.2f", o.getGno()));
        for (NotKaydi n : NotServisi.ogrencininNotlari(o.getNo())) {
            sb.append('|').append(n.getDersKod()).append(':').append(n.getPuan()).append(':').append(n.getDonem());
        }
        return sb.toString();
    }

    /** h = h * taban + karakter (taşma = mod 2^64). Hash tablosundaki fonksiyonun 64 bitlik hali. */
    private static long polinomHash(String metin, long taban, long baslangic) {
        long h = baslangic;
        for (int i = 0; i < metin.length(); i++) {
            h = h * taban + metin.charAt(i);
        }
        // son karıştırma: yakın metinlerin kodları da birbirinden uzak olsun
        h ^= (h >>> 33);
        h *= 0xff51afd7ed558ccdL;
        h ^= (h >>> 33);
        return h;
    }
}
