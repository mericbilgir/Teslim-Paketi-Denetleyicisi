import java.io.*;
import java.nio.file.*;
public class DenetimBaslatKomutu implements Komut {
    private final DenetimServisi servis;
    private final Path paket; private final Profil profil;
    private DenetimSonucu sonuc;
    public DenetimBaslatKomutu(DenetimServisi servis,Path paket,Profil profil) {
        this.servis=servis; this.paket=paket; this.profil=profil;
    }
    public void calistir() throws IOException { sonuc=servis.denetle(paket,profil); }
    public DenetimSonucu sonuc() { return sonuc; }
}
