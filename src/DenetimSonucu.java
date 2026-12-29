import java.util.*;
public record DenetimSonucu(String paket, Profil profil, KlasorOgesi agac, List<String> bulgular) {
    public DenetimSonucu {
        bulgular = List.copyOf(bulgular);
    }
    public String metin() {
        StringBuilder s=new StringBuilder("Teslim Paketi Denetimi\nPaket: "+paket+"\nProfil: "+profil+
            "\nToplam boyut: "+agac.toplamBoyut()+" bayt\n");
        s.append(bulgular.isEmpty()?"Sonuç: Kontroller başarılı.\n":"Sonuç: "+bulgular.size()+" bulgu\n");
        for(String bulgu:bulgular) s.append("- ").append(bulgu).append("\n");
        return s.toString();
    }
}
