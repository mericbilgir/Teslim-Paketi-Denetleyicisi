import java.util.*;
public class JavaTeslimStratejisi implements TeslimStratejisi {
    public void kontrolEt(ProjeKaynagi kaynak,KlasorOgesi agac,List<String> bulgular) {
        if (!new DosyaGezgini(agac,".java").iterator().hasNext())
            bulgular.add("Zorunlu Java kaynak dosyası (.java) bulunamadı.");
    }
}
