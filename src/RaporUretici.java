import java.io.*;
import java.nio.file.*;
import java.nio.charset.StandardCharsets;
public abstract class RaporUretici {
    protected abstract Rapor raporOlustur();
    public final void kaydet(DenetimSonucu sonuc,Path hedef) throws IOException {
        Path cikti=hedef.toAbsolutePath().normalize();
        Path paket=Path.of(sonuc.paket()).toAbsolutePath().normalize();
        Path gercekUst=cikti.getParent().toRealPath();
        if (Files.isDirectory(paket)&&gercekUst.startsWith(paket.toRealPath()))
            throw new IOException("Raporu denetlenen klasörün dışına kaydedin.");
        Files.writeString(cikti,raporOlustur().bicimlendir(sonuc),StandardCharsets.UTF_8,StandardOpenOption.CREATE_NEW);
    }
}
