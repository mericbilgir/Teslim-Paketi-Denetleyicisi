import java.util.*;
public class DosyaIterator implements Iterator<DosyaOgesi> {
    private final Deque<ProjeOgesi> yigin = new ArrayDeque<>();
    private final String uzanti;
    private DosyaOgesi siradaki;
    public DosyaIterator(KlasorOgesi kok, String uzanti) {
        this.uzanti = uzanti.toLowerCase(Locale.ROOT);
        yigin.push(kok); ilerle();
    }
    private void ilerle() {
        siradaki = null;
        while (!yigin.isEmpty()) {
            var oge = yigin.pop();
            if (oge instanceof KlasorOgesi k) {
                var liste = k.ogeler();
                for (int i=liste.size()-1;i>=0;i--) yigin.push(liste.get(i));
            } else if (oge instanceof DosyaOgesi d && d.yol().toLowerCase(Locale.ROOT).endsWith(uzanti)) {
                siradaki = d; return;
            }
        }
    }
    public boolean hasNext() { return siradaki!=null; }
    public DosyaOgesi next() {
        if (!hasNext()) throw new NoSuchElementException();
        var sonuc=siradaki; ilerle(); return sonuc;
    }
}
