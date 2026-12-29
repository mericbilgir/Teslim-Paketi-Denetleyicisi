import java.util.*;
public class DenetimAyarlari {
    private static final DenetimAyarlari TEK = new DenetimAyarlari();
    public record Ayar(long sinir, Set<String> gereksiz) {
        public Ayar {
            if (sinir<=0) throw new IllegalArgumentException("Boyut sınırı pozitif olmalı.");
            gereksiz=Set.copyOf(gereksiz);
        }
    }
    private final Map<Profil,Ayar> ayarlar=new EnumMap<>(Profil.class);
    private DenetimAyarlari() {
        ayarlar.put(Profil.JAVA,new Ayar(50*1024*1024L,Set.of("target","build","out",".idea")));
        ayarlar.put(Profil.WEB,new Ayar(20*1024*1024L,Set.of("node_modules","dist",".git")));
    }
    public static DenetimAyarlari getInstance() { return TEK; }
    public synchronized Ayar al(Profil p) { return ayarlar.get(p); }
    public synchronized void guncelle(Profil p,long sinir,Set<String> gereksiz) {
        ayarlar.put(p,new Ayar(sinir,gereksiz));
    }
}
