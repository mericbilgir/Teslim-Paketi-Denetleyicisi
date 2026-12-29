import java.io.*;
import java.nio.file.*;
import java.util.*;
public class KlasorAdaptoru implements ProjeKaynagi {
    private final Path kok;
    public KlasorAdaptoru(Path kok) { this.kok = kok.toAbsolutePath().normalize(); }
    public KlasorOgesi agacOlustur() throws IOException { return gez(kok); }
    private KlasorOgesi gez(Path klasor) throws IOException {
        KlasorOgesi sonuc = new KlasorOgesi(kok.relativize(klasor).toString().replace('\\','/'));
        try (var akim = Files.list(klasor)) {
            for (Path dosya : akim.sorted().toList()) {
                if (Files.isSymbolicLink(dosya)) continue;
                if (Files.isDirectory(dosya)) sonuc.ekle(gez(dosya));
                else if (Files.isRegularFile(dosya))
                    sonuc.ekle(new DosyaOgesi(kok.relativize(dosya).toString().replace('\\','/'), Files.size(dosya)));
            }
        }
        return sonuc;
    }
    public InputStream dosyaOku(String yol) throws IOException {
        Path hedef = kok.resolve(yol).normalize();
        if (!hedef.startsWith(kok) || !hedef.toRealPath().startsWith(kok.toRealPath()))
            throw new IOException("Paket dışındaki dosya okunamaz.");
        return Files.newInputStream(hedef);
    }
    public void close() {}
}
