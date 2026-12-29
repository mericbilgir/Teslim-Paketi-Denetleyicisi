import java.util.*;
public class KlasorOgesi implements ProjeOgesi {
    private final String yol;
    private final List<ProjeOgesi> altOgeler = new ArrayList<>();
    public KlasorOgesi(String yol) { this.yol = yol; }
    public String yol() { return yol; }
    public void ekle(ProjeOgesi oge) { altOgeler.add(oge); }
    public List<ProjeOgesi> ogeler() { return Collections.unmodifiableList(altOgeler); }
    public long toplamBoyut() {
        return altOgeler.stream().mapToLong(ProjeOgesi::toplamBoyut).sum();
    }
}
