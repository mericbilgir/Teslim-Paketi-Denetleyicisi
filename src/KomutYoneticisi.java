import java.io.*;
public class KomutYoneticisi {
    private DenetimBaslatKomutu son;
    public void calistir(Komut komut) throws IOException {
        komut.calistir();
        if(komut instanceof DenetimBaslatKomutu d) son=d;
    }
    public DenetimSonucu tekrarla() throws IOException {
        if(son==null) throw new IOException("Önce denetim yapın.");
        son.calistir(); return son.sonuc();
    }
    public DenetimSonucu sonSonuc() throws IOException {
        if(son==null) throw new IOException("Önce denetim yapın.");
        return son.sonuc();
    }
}
