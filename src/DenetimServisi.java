import java.io.*;
import java.nio.file.*;
import java.util.*;
public class DenetimServisi {
    public DenetimSonucu denetle(Path paket,Profil profil) throws IOException {
        ProjeKaynagi kaynak;
        if(Files.isDirectory(paket)) kaynak=new KlasorAdaptoru(paket);
        else if(Files.isRegularFile(paket)&&paket.toString().toLowerCase(Locale.ROOT).endsWith(".zip"))
            kaynak=new ZipAdaptoru(paket);
        else throw new IOException("Geçerli klasör veya ZIP seçin.");
        try(kaynak) {
            var agac=kaynak.agacOlustur();
            var bulgular=new ArrayList<String>();
            var ayar=DenetimAyarlari.getInstance().al(profil);
            if(agac.toplamBoyut()>ayar.sinir())
                bulgular.add("Toplam boyut profil sınırını aşıyor: "+ayar.sinir()+" bayt.");
            klasorKontrol(agac,ayar.gereksiz(),bulgular);
            TeslimStratejisi strateji=profil==Profil.JAVA?new JavaTeslimStratejisi():new WebTeslimStratejisi();
            strateji.kontrolEt(kaynak,agac,bulgular);
            return new DenetimSonucu(paket.toAbsolutePath().toString(),profil,agac,bulgular);
        }
    }
    private void klasorKontrol(KlasorOgesi k,Set<String> gereksiz,List<String> bulgular) {
        String ad=k.yol().substring(k.yol().lastIndexOf('/')+1);
        if(gereksiz.contains(ad)) bulgular.add("Gereksiz klasör: "+k.yol());
        for(var oge:k.ogeler()) if(oge instanceof KlasorOgesi alt) klasorKontrol(alt,gereksiz,bulgular);
    }
}
