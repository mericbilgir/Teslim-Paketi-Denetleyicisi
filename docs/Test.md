# Test dokümanı

Otomatik test: tests/DenetimTesti.java. Test çalıştırma komutları ana README dosyasındadır.

## Elle test senaryoları

| İşlem | Beklenen sonuç |
|---|---|
| ornekler/java klasörünü Java profiliyle denetle | Kontroller başarılı |
| ornekler/web klasörünü Web profiliyle denetle | Kontroller başarılı |
| Web örneğinin bir kopyasında assets/resim.svg dosyasını kaldır | Eksik görsel bulgusu |
| Görseli geri ekle, Son Denetimi Tekrarla | Eksik görsel bulgusu kaybolur |
| Ayarlarda profil için çok küçük boyut sınırı belirle, tekrar denetle | Boyut sınırı bulgusu |
| Dosya filtresini .html olarak değiştir | Yalnızca HTML dosyaları |
| Rapor biçimini TXT ve ardından HTML yapıp farklı yeni dosyalara kaydet | Aynı denetim sonucu |
| Geçersiz ZIP ile Denetle ve Raporla | Hata uyarısı, yeni rapor yok |

Otomatik işlevsel testler çalıştırılmıştır. Grafik arayüzü bu test ortamında görüntülenemediği için elle test senaryoları kullanıcının bilgisayarında doğrulanmalıdır.
