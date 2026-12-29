# Tasarım ve sınıf ilişkileri

Uygulama katmanları:
- Arayüz: Main.
- Uygulama: DenetimServisi, TeslimFacade ve komutlar.
- Model: ProjeOgesi, KlasorOgesi, DosyaOgesi, DenetimSonucu.
- Kaynak ve rapor: adaptörler, rapor üreticileri.
- Profil kuralları: stratejiler ve DenetimAyarlari.

SwingWorker, denetim ve raporlamayı arka planda çalıştırır. Arayüz bu sırada işlem butonlarını devre dışı bırakır.

## Sınıf diyagramı

~~~mermaid
classDiagram
    ProjeOgesi <|.. DosyaOgesi
    ProjeOgesi <|.. KlasorOgesi
    KlasorOgesi o-- ProjeOgesi
    ProjeKaynagi <|.. KlasorAdaptoru
    ProjeKaynagi <|.. ZipAdaptoru
    ProjeKaynagi --> KlasorOgesi
    TeslimStratejisi <|.. JavaTeslimStratejisi
    TeslimStratejisi <|.. WebTeslimStratejisi
    DenetimServisi --> TeslimStratejisi
    DenetimServisi --> ProjeKaynagi
    DenetimServisi --> DenetimAyarlari
    DosyaGezgini --> DosyaIterator
    DosyaIterator --> KlasorOgesi
    DosyaIterator --> DosyaOgesi
    RaporUretici <|-- TxtUretici
    RaporUretici <|-- HtmlUretici
    RaporUretici --> Rapor
    Rapor <|.. TxtRapor
    Rapor <|.. HtmlRapor
    TxtUretici --> TxtRapor
    HtmlUretici --> HtmlRapor
    Komut <|.. DenetimBaslatKomutu
    Komut <|.. RaporKaydetKomutu
    KomutYoneticisi --> Komut
    DenetimBaslatKomutu --> DenetimServisi
    RaporKaydetKomutu --> RaporUretici
    TeslimFacade --> KomutYoneticisi
    TeslimFacade --> DenetimServisi
    Main --> TeslimFacade
~~~

## Denetim akışı

1. Paket ve profil seçilir.
2. DenetimBaslatKomutu, DenetimServisi'ni çağırır.
3. Servis uygun adaptörü kullanır ve Composite ağacını oluşturur.
4. Ortak boyut ve klasör kontrollerinin ardından profile uygun Strategy çalışır.
5. DosyaGezgini, Iterator aracılığıyla ağacı dolaşır.
6. DenetimSonucu ekrana yazılır; istenirse Factory Method ile rapor hazırlanır.
7. KomutYoneticisi son başarılı denetim komutunu saklar. Facade, denetim ve raporu tek çağrıda birleştirir.
