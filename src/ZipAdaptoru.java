import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.zip.*;
public class ZipAdaptoru implements ProjeKaynagi {
    private final ZipFile zip;
    private final Map<String,ZipEntry> dosyalar = new HashMap<>();
    public ZipAdaptoru(Path yol) throws IOException { zip = new ZipFile(yol.toFile()); }
    public KlasorOgesi agacOlustur() throws IOException {
        var kok = new KlasorOgesi("");
        Map<String,KlasorOgesi> klasorler = new HashMap<>();
        klasorler.put("",kok);
        dosyalar.clear();
        var entries = zip.entries();
        while (entries.hasMoreElements()) {
            ZipEntry e = entries.nextElement();
            String ad = e.getName();
            if (ad.startsWith("/") || ad.contains("\\") || ad.matches("^[A-Za-z]:.*"))
                throw new IOException("Geçersiz ZIP yolu: " + ad);
            if (e.isDirectory() && ad.endsWith("/")) ad = ad.substring(0, ad.length()-1);
            if (ad.isEmpty()) continue;
            String[] parcalar = ad.split("/",-1);
            for (String parca : parcalar)
                if (parca.equals("..") || parca.equals(".") || parca.isEmpty())
                    throw new IOException("Geçersiz ZIP yolu: "+ad);
            KlasorOgesi ust = kok; String yol = "";
            int son = e.isDirectory() ? parcalar.length : parcalar.length-1;
            for (int i=0;i<son;i++) {
                yol = yol.isEmpty()?parcalar[i]:yol+"/"+parcalar[i];
                if (!klasorler.containsKey(yol)) {
                    var yeni = new KlasorOgesi(yol);
                    ust.ekle(yeni); klasorler.put(yol,yeni);
                }
                ust = klasorler.get(yol);
            }
            if (!e.isDirectory()) {
                if (dosyalar.putIfAbsent(ad,e)!=null) throw new IOException("Tekrarlı ZIP girdisi: "+ad);
                ust.ekle(new DosyaOgesi(ad,e.getSize()));
            }
        }
        return kok;
    }
    public InputStream dosyaOku(String yol) throws IOException {
        ZipEntry e = dosyalar.get(yol);
        if (e==null) throw new FileNotFoundException(yol);
        return zip.getInputStream(e);
    }
    public void close() throws IOException { zip.close(); }
}
