import java.io.*;
import java.nio.file.*;
public class TeslimFacade {
    private final DenetimServisi servis;
    private final KomutYoneticisi yonetici;
    public TeslimFacade(DenetimServisi servis,KomutYoneticisi yonetici) {
        this.servis=servis; this.yonetici=yonetici;
    }
    public DenetimSonucu denetleVeRaporla(Path paket,Profil profil,RaporUretici uretici,Path hedef) throws IOException {
        var komut=new DenetimBaslatKomutu(servis,paket,profil);
        yonetici.calistir(komut);
        yonetici.calistir(new RaporKaydetKomutu(uretici,komut.sonuc(),hedef));
        return komut.sonuc();
    }
}
