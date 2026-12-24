package com.moirai.moirai.web;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.WriterException;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.moirai.moirai.servis.IslemHatasi;

/**
 * QR kodu kare matrisi olarak üretir (true = siyah kare). Matrisi ZXing kütüphanesi hesaplar,
 * çizimi biz yaparız: webde SVG, uygulamada Canvas. Matrisin kenarında okuyucuların istediği
 * 4 karelik beyaz boşluk zaten vardır.
 */
public final class QrKod {

    private QrKod() {
    }

    public static boolean[][] matris(String metin) {
        try {
            BitMatrix bm = new QRCodeWriter().encode(metin, BarcodeFormat.QR_CODE, 0, 0);
            boolean[][] m = new boolean[bm.getHeight()][bm.getWidth()];
            for (int y = 0; y < m.length; y++) {
                for (int x = 0; x < m[y].length; x++) {
                    m[y][x] = bm.get(x, y);
                }
            }
            return m;
        } catch (WriterException e) {
            throw new IslemHatasi("QR kod üretilemedi: " + e.getMessage());
        }
    }

    /** Sayfaya gömülecek SVG: her siyah kare 1x1 birimlik bir kutu. */
    public static String svg(String metin, int piksel) {
        boolean[][] m = matris(metin);
        int n = m.length;
        StringBuilder sb = new StringBuilder();
        sb.append("<svg xmlns='http://www.w3.org/2000/svg' width='").append(piksel).append("' height='")
                .append(piksel).append("' viewBox='0 0 ").append(n).append(' ').append(n)
                .append("' shape-rendering='crispEdges'><rect width='100%' height='100%' fill='#fff'/><path fill='#000' d='");
        for (int y = 0; y < m.length; y++) {
            for (int x = 0; x < m[y].length; x++) {
                if (m[y][x]) {
                    sb.append('M').append(x).append(' ').append(y).append("h1v1h-1z");
                }
            }
        }
        sb.append("'/></svg>");
        return sb.toString();
    }
}
