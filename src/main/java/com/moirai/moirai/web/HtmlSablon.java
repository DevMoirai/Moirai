package com.moirai.moirai.web;

import com.moirai.moirai.veriyapilari.BagliListe;

public final class HtmlSablon {
    private HtmlSablon(){

    }

    public static String kacis(String metin){
        if (metin==null){
            return "";
        }
        return metin.replace("&","&amp;")
                .replace("<","&lt;")
                .replace(">","&gt;")
                .replace("\"","&quot;")
                .replace("'","&#39;");
    }

    public static String tablo(String[] basliklar, BagliListe<String[]>satirlar){
        StringBuilder sb=new StringBuilder();
        sb.append("<table><thead><tr>");
        for (String b : basliklar){
            sb.append("<th>").append(kacis(b)).append("</th>");
        }
        sb.append("</tr></thead><tbody>");
        if (satirlar!=null){
            for (String[] satir : satirlar){
                sb.append("<tr>");
                for (String hucre:satir){
                    sb.append("<td>").append(kacis(hucre)).append("</td>");
                }
                sb.append("</tr>");
            }
        }
        sb.append("</tbody></table>");
        return sb.toString();
    }
    public static String sayfa(String baslik,String govde,String menuHtml){
        return """
                 <!DOCTYPE html>
                  <html lang="tr">
                  <head>
                      <meta charset="UTF-8">
                      <meta name="viewport" content="width=device-width, initial-scale=1">
                      <title>%s - Moirai OBS</title>
                      <style>
                          body { font-family: "Segoe UI", sans-serif; margin: 0; background: #f4f6fb; color: #1e293b; }
                          nav { background: #1e293b; padding: 12px 24px; display: flex; gap: 16px; align-items: center; }
                          nav a { color: #cbd5e1; text-decoration: none; font-weight: 600; font-size: 14px; }
                          nav a:hover { color: white; }
                          main { max-width: 960px; margin: 24px auto; padding: 0 16px; }
                          .kart { background: white; border: 1px solid #e2e8f0; border-radius: 10px; padding: 20px; margin-bottom: 16px; }
                          h1 { margin-top: 0; font-size: 22px; }
                          table { width: 100%%; border-collapse: collapse; margin-top: 12px; }
                          th, td { border-bottom: 1px solid #e2e8f0; padding: 8px 10px; text-align: left; font-size: 14px; }
                          th { background: #f8fafc; color: #475569; }
                          input, select { padding: 7px 10px; border: 1px solid #cbd5e1; border-radius: 6px; margin-right: 8px; }
                          button { background: #2f5be7; color: white; border: none; padding: 8px 14px; border-radius: 6px; cursor: pointer; font-weight: 600; }
                          button:hover { background: #2449c4; }
                          .hata { background: #fee2e2; color: #dc2626; border: 1px solid #fca5a5; padding: 12px; border-radius: 8px; margin-bottom: 12px; }
                          .bilgi { background: #dcfce7; color: #166534; border: 1px solid #86efac; padding: 12px; border-radius: 8px; margin-bottom: 12px; }
                      </style>
                    </head>
                    <body>
                        <nav>%s</nav>
                        <main>
                             <div class="kart">
                                 <h1>%s</h1>
                                 %s
                             </div>
                        </main>
                    </body>
                    </html>
                    """.formatted(kacis(baslik), menuHtml, kacis(baslik), govde);



    }
}
