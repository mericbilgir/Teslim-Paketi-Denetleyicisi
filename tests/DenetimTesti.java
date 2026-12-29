import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.zip.*;

public class DenetimTesti {
    private static int sayac=0;
    private static void kontrol(boolean kosul,String ad) {
        if(!kosul) throw new AssertionError(ad);
        System.out.println("BAŞARILI: "+ad); sayac++;
    }
    private static Set<String> yollar(DenetimSonucu sonuc,String uzanti) {
        Set<String> yollar=new TreeSet<>();
        for(var d:new DosyaGezgini(sonuc.agac(),uzanti)) yollar.add(d.yol());
        return yollar;
    }
    public static void main(String[] args) throws Exception {
        Path tmp=Files.createTempDirectory("teslim-test");
        Path paket=Files.createDirectory(tmp.resolve("paket"));
        var servis=new DenetimServisi();
        var yonetici=new KomutYoneticisi();
        var facade=new TeslimFacade(servis,yonetici);
        var ayarlar=DenetimAyarlari.getInstance();
        kontrol(ayarlar==DenetimAyarlari.getInstance(),"Singleton tek örnek");
        kontrol(!servis.denetle(paket,Profil.JAVA).bulgular().isEmpty(),"Eksik Java kaynak dosyası");
        Path src=Files.createDirectory(paket.resolve("src"));
        Files.writeString(src.resolve("Main.java"),"class Main {}");
        kontrol(servis.denetle(paket,Profil.JAVA).bulgular().isEmpty(),"Geçerli Java projesi");
        Files.createDirectory(paket.resolve("build"));
        kontrol(servis.denetle(paket,Profil.JAVA).bulgular().stream().anyMatch(x->x.contains("build")),"Gereksiz boş klasör");
        Files.delete(paket.resolve("build"));
        var komut=new DenetimBaslatKomutu(servis,paket,Profil.JAVA);
        yonetici.calistir(komut);
        ayarlar.guncelle(Profil.JAVA,1,Set.of());
        kontrol(yonetici.tekrarla().bulgular().stream().anyMatch(x->x.contains("boyut")),"Command tekrar ve güncel Singleton ayarı");
        ayarlar.guncelle(Profil.JAVA,50*1024*1024L,Set.of("build"));
        kontrol(yonetici.tekrarla().bulgular().isEmpty(),"Tekrar denetimde güncel sonuç");
        Files.writeString(paket.resolve("index.html"),"<img src='assets/resim.png'>");
        var eksik=servis.denetle(paket,Profil.WEB);
        kontrol(eksik.bulgular().stream().anyMatch(x->x.contains("Eksik görsel")),"Web Strategy eksik görsel");
        Path assets=Files.createDirectory(paket.resolve("assets"));
        Files.write(assets.resolve("resim.png"),new byte[]{1,2,3});
        Path zip=tmp.resolve("paket.zip");
        try(var out=new ZipOutputStream(Files.newOutputStream(zip));var walk=Files.walk(paket)) {
            for(Path d:walk.filter(Files::isRegularFile).toList()) {
                out.putNextEntry(new ZipEntry(paket.relativize(d).toString().replace('\\','/')));
                Files.copy(d,out);out.closeEntry();
            }
        }
        var a=servis.denetle(paket,Profil.WEB);
        var b=servis.denetle(zip,Profil.WEB);
        kontrol(a.bulgular().isEmpty()&&a.bulgular().equals(b.bulgular()),"Klasör ve ZIP Adapter eş sonuç");
        kontrol(a.agac().toplamBoyut()==b.agac().toplamBoyut(),"Composite toplam boyut eşitliği");
        kontrol(yollar(a,".java").equals(yollar(b,".java"))&&yollar(a,".java").equals(Set.of("src/Main.java")),"Iterator alt klasör filtresi");
        kontrol(yollar(a,".html").equals(yollar(b,".html")),"Iterator HTML filtresi");
        Path txt=tmp.resolve("rapor.txt"); Path html=tmp.resolve("rapor.html");
        var sonuc=facade.denetleVeRaporla(zip,Profil.WEB,new TxtUretici(),txt);
        new HtmlUretici().kaydet(sonuc,html);
        kontrol(Files.readString(txt).equals(sonuc.metin())&&Files.readString(html).contains("Kontroller başarılı"),"Facade ve Factory Method TXT/HTML");
        Path yok=tmp.resolve("yok.txt");
        try { facade.denetleVeRaporla(tmp.resolve("olmayan.zip"),Profil.WEB,new TxtUretici(),yok); throw new AssertionError("Hata bekleniyordu"); }
        catch(IOException beklenen) { kontrol(!Files.exists(yok),"Denetim hatasında rapor oluşturulmaz"); }
        try { new TxtUretici().kaydet(a,paket.resolve("rapor.txt"));throw new AssertionError("Hata bekleniyordu");}
        catch(IOException beklenen) {kontrol(!Files.exists(paket.resolve("rapor.txt")),"Kaynak paket değiştirilmez");}
        try { new TxtUretici().kaydet(sonuc,txt);throw new AssertionError("Hata bekleniyordu");}
        catch(IOException beklenen) {kontrol(Files.readString(txt).equals(sonuc.metin()),"Mevcut rapor üzerine yazılmaz");}
        System.out.println("Toplam: "+sayac+" kontrol başarılı.");
        try(var walk=Files.walk(tmp)) {for(var d:walk.sorted(Comparator.reverseOrder()).toList()) Files.delete(d);}
    }
}
