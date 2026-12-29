public class HtmlRapor implements Rapor {
    public String bicimlendir(DenetimSonucu sonuc) {
        String guvenli=sonuc.metin().replace("&","&amp;").replace("<","&lt;").replace(">","&gt;");
        return "<!doctype html><html lang='tr'><meta charset='UTF-8'><title>Teslim raporu</title>"+
            "<style>body{font:16px system-ui;margin:40px;color:#183047}pre{white-space:pre-wrap}</style>"+
            "<h1>Teslim paketi raporu</h1><pre>"+guvenli+"</pre></html>";
    }
}
