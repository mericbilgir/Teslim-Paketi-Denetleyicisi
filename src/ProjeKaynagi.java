import java.io.*;
public interface ProjeKaynagi extends AutoCloseable {
    KlasorOgesi agacOlustur() throws IOException;
    InputStream dosyaOku(String yol) throws IOException;
    void close() throws IOException;
}
