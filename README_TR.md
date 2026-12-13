# momentum's perfect pvp mode

**Hedef:** Minecraft Java 1.21.11 · Fabric · Java 21 · İstemci tarafı

## Derleme

Gerekli: JDK 21, Gradle 9.2.1 veya uyumlu sürüm ve internet bağlantısı.

```bash
gradle --no-daemon clean build
```

Kurulabilir JAR `build/libs/` klasöründe oluşur. Telefon üzerinden derlemek için `README_BUILD_TR.md` içindeki GitHub Actions adımlarını kullan.

## Alpha 08 özellikleri

- Right Shift ile ayarlar menüsü.
- JSON dosyasına kalıcı ayar kaydı.
- Klavye tuşu + isteğe bağlı fare tuşu + Shift/Ctrl/Alt/Super kombinasyonları.
- Ekrandan tuş yakalama ve yinelenen kombinasyonu engelleme.
- Makro düzenleyici: adım ekleme, tür değiştirme, gecikme ve hotbar yuvası ayarı, adım silme ve sıralama.
- Makrolar otomatik kaydedilir; başlatma/iptal ve orijinal hotbar yuvasını geri yükleme.
- Antrenman hedef göstergesi: ayarlanan menzildeki en yakın görünür hedefi ve mesafesini gösterir.

## Güvenli çalışma sınırları

Makrolar yalnızca bekleme, hotbar yuvası seçme ve ana eldeki eşyayı kullanma işlemlerini yapar. Oyunculara veya varlıklara otomatik saldırı yoktur. Antrenman ekranı salt okunurdur; kukla oluşturmaz ve dünyadaki varlıkları değiştirmez.

## Henüz bulunmayanlar

- Birden fazla isimli makro profili ve içe/dışa aktarma.
- Her tuş kombinasyonuna özel eylem/yuva düzenleme ekranı ve Minecraft yerel tuş atamalarıyla tam çakışma analizi.
- Kukla oluşturma ve senaryo editörü.
- Gerçek oyun içinde test ve derleme doğrulaması.
