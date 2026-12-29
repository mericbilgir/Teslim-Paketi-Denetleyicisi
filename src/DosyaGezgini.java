import java.util.*;
public class DosyaGezgini implements Iterable<DosyaOgesi> {
    private final KlasorOgesi kok; private final String uzanti;
    public DosyaGezgini(KlasorOgesi kok, String uzanti) {
        this.kok=kok; this.uzanti=uzanti;
    }
    public Iterator<DosyaOgesi> iterator() { return new DosyaIterator(kok,uzanti); }
}
