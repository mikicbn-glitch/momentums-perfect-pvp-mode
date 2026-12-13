# Derleme ve JAR alma (telefonla)

Bu proje Minecraft Java **1.21.11**, Fabric ve **Java 21** içindir.

## En kolay yöntem: GitHub Actions

1. ZIP'i çıkarın. İçindeki proje dosyalarını GitHub deponuzun ana dizinine yükleyin.
   `.github/workflows/build.yml` yolunun aynen korunması gerekir.
2. GitHub deposunda **Actions** sekmesini açın.
3. Soldan **Build Fabric Mod** iş akışını seçin.
4. **Run workflow** düğmesine basıp tekrar **Run workflow** ile onaylayın.
5. Çalışma tamamlandığında yeşil tik görünmesini bekleyin.
6. Aynı çalıştırma sayfasında **Artifacts** bölümünden
   `momentums-perfect-pvp-mode-alpha07` dosyasını indirin.
7. İnen ZIP'i çıkarın. İçindeki `.jar` dosyasını telefonunuza aktarın.
8. MojoLauncher'da Minecraft **1.21.11 + Fabric** profiline bu JAR'ı ekleyin.

## Hata olursa

- Kırmızı X varsa çalıştırmayı açın ve **Build remapped mod** adımındaki ilk hata mesajını kopyalayın.
- `fabric-api` veya Minecraft sürüm hatası varsa profilinizin 1.21.11 olduğundan emin olun.
- Mod Fabric **client-side** olarak tanımlıdır; Forge/NeoForge için değildir.

## Bilgisayarda yerel derleme

JDK 21 ve Gradle 9.2.1 kuruluysa proje ana dizininde:

```bash
bash build.sh
```

Kurulabilir JAR `build/libs/` klasörüne çıkar. Bu kaynak paketinde Gradle Wrapper JAR bulunmadığından, `./gradlew` tek başına çalışmaz; GitHub Actions yöntemi telefondan kullanım için önerilir.
