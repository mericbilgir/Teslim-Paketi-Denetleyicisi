import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.net.URI;
import java.util.*;
import java.util.regex.*;
public class WebTeslimStratejisi implements TeslimStratejisi {
    private static final Pattern GORSEL = Pattern.compile("(?i)<img\\b[^>]*?\\s+src\\s*=\\s*(?:\"([^\"]*)\"|'([^']*)'|([^\\s>]+))");
    public void kontrolEt(ProjeKaynagi kaynak,KlasorOgesi agac,List<String> bulgular) throws IOException {
        Set<String> yollar=new HashSet<>();
        for(var d:new DosyaGezgini(agac,"")) yollar.add(d.yol());
        if(yollar.stream().noneMatch(y->y.equals("index.html")||y.endsWith("/index.html")))
            bulgular.add("Zorunlu index.html dosyası bulunamadı.");
        for(var d:new DosyaGezgini(agac,".html")) {
            try(var in=kaynak.dosyaOku(d.yol())) {
                byte[] veri=in.readNBytes(2*1024*1024+1);
                if(veri.length>2*1024*1024) {
                    bulgular.add("Görsel kontrolü atlandı (HTML 2 MB üzeri): "+d.yol()); continue;
                }
                var m=GORSEL.matcher(new String(veri,StandardCharsets.UTF_8));
                while(m.find()) {
                    String adres=Optional.ofNullable(m.group(1)).orElse(Optional.ofNullable(m.group(2)).orElse(m.group(3))).trim();
                    if(adres.isEmpty()||adres.startsWith("#")||adres.startsWith("//")||
                        adres.matches("^[A-Za-z][A-Za-z0-9+.-]*:.*")) continue;
                    try {
                        String temiz=adres.split("[?#]",2)[0];
                        String yol=new URI(temiz.replace(" ","%20")).getPath();
                        if(yol==null||yol.isEmpty()) continue;
                        Path ust=Path.of(d.yol()).getParent();
                        Path hedef=yol.startsWith("/")?Path.of(yol.substring(1)):
                            (ust==null?Path.of(yol):ust.resolve(yol));
                        String normal=hedef.normalize().toString().replace('\\','/');
                        if(!yollar.contains(normal)) bulgular.add("Eksik görsel: "+d.yol()+" -> "+adres);
                    } catch(Exception e) { bulgular.add("Geçersiz görsel yolu: "+d.yol()+" -> "+adres); }
                }
            }
        }
    }
}
