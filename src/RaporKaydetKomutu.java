import java.io.*;
import java.nio.file.*;
public class RaporKaydetKomutu implements Komut {
    private final RaporUretici uretici; private final DenetimSonucu sonuc; private final Path hedef;
    public RaporKaydetKomutu(RaporUretici uretici,DenetimSonucu sonuc,Path hedef) {
        this.uretici=uretici; this.sonuc=sonuc; this.hedef=hedef;
    }
    public void calistir() throws IOException { uretici.kaydet(sonuc,hedef); }
}
