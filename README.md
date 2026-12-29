# Ders Projeleri İçin Teslim Paketi Denetleyicisi

Tasarım Kalıpları dersi dönem projesi. Java ve Swing ile hazırlanan bu uygulama öğrencinin teslim edeceği klasör veya ZIP dosyasını kontrol eder. Proje dosyaları çalıştırılmaz, değiştirilmez ve ZIP arşivi diske açılmaz.

## Kurulum ve çalıştırma

- JDK 21 kurulu olmalıdır (yalnızca JRE yeterli değildir).
- Ek kütüphane gerektirmez.
- Projeyi indirin, ZIP ise çıkartın ve projenin ana klasöründe terminal açın.

Windows Komut İstemi:

    mkdir out
    javac -encoding UTF-8 -d out src\*.java
    java -cp out Main

Linux/macOS:

    mkdir -p out
    javac -encoding UTF-8 -d out src/*.java
    java -cp out Main

Hazır çalıştırılabilir JAR da eklenmiştir. Java 21 kuruluysa proje klasöründen `java -jar TeslimDenetleyicisi.jar` komutuyla doğrudan açılabilir.

Arayüzde paket seçilir, Java veya Web profili belirlenir ve **Denetle** tıklanır. Bulgular sol tarafta, uzantıya göre filtrelenebilen dosya listesi sağ tarafta gösterilir. Rapor TXT veya HTML olarak paket dışındaki yeni bir dosyaya kaydedilebilir. Ayarlardan boyut sınırı ve gereksiz klasörler güncellenebilir. Son Denetimi Tekrarla aynı paket ve profili yeni ayarlarla denetler. Denetle ve Raporla iki işlemi birleştirir.

## Tasarım kalıpları

| Kalıp | Tür | Katılımcılar | Kullanım |
|---|---|---|---|
| Factory Method | Yaratımsal | RaporUretici, TxtUretici, HtmlUretici, Rapor, TxtRapor, HtmlRapor | Rapor türüne göre ürün oluşturur. |
| Singleton | Yaratımsal | DenetimAyarlari | Profil ayarlarını tek nesnede saklar. |
| Adapter | Yapısal | ProjeKaynagi, KlasorAdaptoru, ZipAdaptoru | İki farklı kaynak türünü ortak arayüze uyarlar. |
| Composite | Yapısal | ProjeOgesi, DosyaOgesi, KlasorOgesi | Dosya ve klasörleri ortak ağaç yapısında tutar. |
| Facade | Yapısal | TeslimFacade | Denetim ve raporlama işlemlerini tek çağrıda birleştirir. |
| Strategy | Davranışsal | TeslimStratejisi, JavaTeslimStratejisi, WebTeslimStratejisi, DenetimServisi | Profile göre kontrol algoritmasını değiştirir. |
| Command | Davranışsal | Komut, DenetimBaslatKomutu, RaporKaydetKomutu, KomutYoneticisi | İşlemleri komut nesneleri olarak çalıştırır ve denetimi tekrarlar. |
| Iterator | Davranışsal | DosyaGezgini, DosyaIterator, DosyaOgesi | Dosya ağacını derinlik öncelikli dolaşır, dosyaları filtreler. |

## Kontroller

Java: en az bir .java kaynak dosyası. Web: index.html ve HTML içindeki yerel img src yolları. Her iki profil: toplam dosya boyutu ve ayarlanan gereksiz klasörler. Varsayılan sınırlar Java 50 MiB ve Web 20 MiB. Ayarlar uygulama kapanınca sıfırlanır.

HTML görsel denetimi basit img/src özniteliklerine yöneliktir, CSS görsellerini veya dinamik JavaScript yollarını kontrol etmez. UTF-8 HTML dosyaları desteklenir; 2 MiB üzerindeki HTML içeriği için atlama uyarısı verilir. Sembolik bağlantılar klasör okumasında atlanır.

## Test

Windows:

    javac -encoding UTF-8 -cp out -d out tests\DenetimTesti.java
    java -cp out DenetimTesti

Linux/macOS:

    javac -encoding UTF-8 -cp out -d out tests/DenetimTesti.java
    java -cp out DenetimTesti

Testler ağ kullanmadan geçici klasör ve ZIP üretir. Ayrıntılı test sonuçları, sınıf ilişkileri ve elle test adımları docs klasöründedir.
