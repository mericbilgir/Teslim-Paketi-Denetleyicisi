import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.nio.file.*;
import java.util.*;
import java.util.List;
import java.util.concurrent.Callable;
public class Main extends JFrame {
    private final DenetimServisi servis=new DenetimServisi();
    private final KomutYoneticisi yonetici=new KomutYoneticisi();
    private final TeslimFacade facade=new TeslimFacade(servis,yonetici);
    private final JComboBox<Profil> profil=new JComboBox<>(Profil.values());
    private final JComboBox<String> format=new JComboBox<>(new String[]{"TXT","HTML"});
    private final JTextField paketAlani=new JTextField();
    private final JTextArea sonucAlani=new JTextArea();
    private final JComboBox<String> filtre=new JComboBox<>(new String[]{"Tümü",".java",".html",".css",".js",".png",".jpg"});
    private final DefaultListModel<String> liste=new DefaultListModel<>();
    private final List<JButton> butonlar=new ArrayList<>();
    private final JLabel durum=new JLabel("Denetlemek için klasör veya ZIP seçin.");
    private DenetimSonucu son;
    private Path paket;
    public Main() {
        super("Teslim Paketi Denetleyicisi");
        setDefaultCloseOperation(EXIT_ON_CLOSE); setSize(840,570); setLocationRelativeTo(null);
        JPanel ana=new JPanel(new BorderLayout(10,12)); ana.setBorder(new EmptyBorder(17,17,17,17));
        JPanel ust=new JPanel(new GridLayout(2,1,6,6));
        JPanel secim=new JPanel(new BorderLayout(8,0));
        paketAlani.setEditable(false); secim.add(paketAlani);
        secim.add(buton("Paket seç",this::paketSec),BorderLayout.EAST); ust.add(secim);
        JPanel arac=new JPanel(new FlowLayout(FlowLayout.LEFT));
        arac.add(new JLabel("Profil:")); arac.add(profil); arac.add(new JLabel("Rapor:")); arac.add(format);
        arac.add(buton("Ayarlar",this::ayarlar)); ust.add(arac); ana.add(ust,BorderLayout.NORTH);
        sonucAlani.setEditable(false); sonucAlani.setLineWrap(true); sonucAlani.setWrapStyleWord(true);
        JPanel dosyalar=new JPanel(new BorderLayout(4,6));
        dosyalar.add(filtre,BorderLayout.NORTH); dosyalar.add(new JScrollPane(new JList<>(liste)));
        filtre.addActionListener(e->dosyaListele());
        JSplitPane bolme=new JSplitPane(JSplitPane.HORIZONTAL_SPLIT,new JScrollPane(sonucAlani),dosyalar);
        bolme.setResizeWeight(0.6); ana.add(bolme);
        JPanel alt=new JPanel(new BorderLayout());
        JPanel islemler=new JPanel(new FlowLayout(FlowLayout.LEFT));
        islemler.add(buton("Denetle",this::denetle));
        islemler.add(buton("Son Denetimi Tekrarla",()->islem(yonetici::tekrarla)));
        islemler.add(buton("Rapor Kaydet",this::kaydet));
        islemler.add(buton("Denetle ve Raporla",this::birlikte));
        alt.add(islemler,BorderLayout.NORTH); alt.add(durum,BorderLayout.SOUTH); ana.add(alt,BorderLayout.SOUTH);
        setContentPane(ana);
    }
    private JButton buton(String ad,Runnable r) {
        JButton b=new JButton(ad); b.addActionListener(e->r.run()); butonlar.add(b); return b;
    }
    private void paketSec() {
        JFileChooser c=new JFileChooser(); c.setFileSelectionMode(JFileChooser.FILES_AND_DIRECTORIES);
        if(c.showOpenDialog(this)==JFileChooser.APPROVE_OPTION) {
            paket=c.getSelectedFile().toPath(); paketAlani.setText(paket.toString());
        }
    }
    private void denetle() {
        if(!paketVar())return;
        var k=new DenetimBaslatKomutu(servis,paket,(Profil)profil.getSelectedItem());
        islem(()->{yonetici.calistir(k);return k.sonuc();});
    }
    private boolean paketVar() { if(paket!=null)return true; hata("Önce paket seçin.");return false; }
    private RaporUretici uretici() {return format.getSelectedIndex()==0?new TxtUretici():new HtmlUretici();}
    private Path kayitYolu() {
        String ext=format.getSelectedIndex()==0?".txt":".html";
        JFileChooser c=new JFileChooser(); c.setSelectedFile(new java.io.File("denetim-raporu"+ext));
        if(c.showSaveDialog(this)!=JFileChooser.APPROVE_OPTION)return null;
        Path h=c.getSelectedFile().toPath();
        if(!h.toString().toLowerCase(Locale.ROOT).endsWith(ext))h=Path.of(h+ext);
        return h;
    }
    private void kaydet() {
        if(son==null){hata("Önce denetim yapın.");return;}
        Path h=kayitYolu(); if(h==null)return; var u=uretici();
        islem(()->{var s=yonetici.sonSonuc();yonetici.calistir(new RaporKaydetKomutu(u,s,h));return s;});
    }
    private void birlikte() {
        if(!paketVar())return; Path h=kayitYolu(); if(h==null)return;
        Path p=paket; Profil pr=(Profil)profil.getSelectedItem(); var u=uretici();
        islem(()->facade.denetleVeRaporla(p,pr,u,h));
    }
    private void islem(Callable<DenetimSonucu> gorev) {
        butonlar.forEach(b->b.setEnabled(false)); profil.setEnabled(false); format.setEnabled(false);
        durum.setText("İşlem sürüyor...");
        new SwingWorker<DenetimSonucu,Void>() {
            protected DenetimSonucu doInBackground() throws Exception {return gorev.call();}
            protected void done() {
                try {son=get();sonucAlani.setText(son.metin());dosyaListele();durum.setText("İşlem tamamlandı.");}
                catch(Exception e){try{son=yonetici.sonSonuc();sonucAlani.setText(son.metin());dosyaListele();}catch(Exception yok){} durum.setText("İşlem tamamlanamadı.");hata(e.getCause()==null?e.getMessage():e.getCause().getMessage());}
                finally{butonlar.forEach(b->b.setEnabled(true));profil.setEnabled(true);format.setEnabled(true);}
            }
        }.execute();
    }
    private void dosyaListele() {
        liste.clear(); if(son==null)return;
        String uzanti=filtre.getSelectedIndex()==0?"":String.valueOf(filtre.getSelectedItem());
        for(var d:new DosyaGezgini(son.agac(),uzanti))liste.addElement(d.yol());
    }
    private void ayarlar() {
        Profil p=(Profil)profil.getSelectedItem();var ayar=DenetimAyarlari.getInstance().al(p);
        JTextField boyut=new JTextField(String.valueOf(ayar.sinir()/1048576.0));
        JTextField klasorler=new JTextField(String.join(",",ayar.gereksiz()));
        JPanel panel=new JPanel(new GridLayout(0,1));panel.add(new JLabel(p+" profil sınırı (MiB)"));
        panel.add(boyut);panel.add(new JLabel("Gereksiz klasörler (virgülle ayırın)"));panel.add(klasorler);
        if(JOptionPane.showConfirmDialog(this,panel,"Profil ayarları",JOptionPane.OK_CANCEL_OPTION)!=JOptionPane.OK_OPTION)return;
        try {
            double mb=Double.parseDouble(boyut.getText().replace(',','.'));
            if(!Double.isFinite(mb)||mb<=0||mb>Long.MAX_VALUE/1048576.0)throw new IllegalArgumentException("Geçerli bir sınır girin.");
            Set<String> adlar=new HashSet<>();for(String ad:klasorler.getText().split(","))if(!ad.isBlank())adlar.add(ad.trim());
            DenetimAyarlari.getInstance().guncelle(p,(long)(mb*1048576),adlar);
            durum.setText("Ayarlar kaydedildi. Sonraki denetimde uygulanacak.");
        }catch(Exception e){hata(e.getMessage());}
    }
    private void hata(String s){JOptionPane.showMessageDialog(this,s,"Uyarı",JOptionPane.WARNING_MESSAGE);}
    public static void main(String[] args){SwingUtilities.invokeLater(()->new Main().setVisible(true));}
}
