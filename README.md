# PUSULA – Arama Kurtarma Koordinasyon Sistemi

Muhammed Akyürek · Bolu Abant İzzet Baysal Üniversitesi · Bilgisayar Mühendisliği

PUSULA, kayıp kişi bilgilerini, arama ekiplerini, harita tabanlı arama bölgelerini, bulguları ve operasyon geçmişini tek bir masaüstü uygulamasında yönetmeyi amaçlayan akademik bir projedir.

## Öğretim elemanı için hızlı başlangıç (Windows 10/11, 64 bit)

[Releases](https://github.com/maakyurekk/PUSULA/releases) bölümünde Windows paketi yayımlandığında:
1. `PUSULA-1.1.0.exe` kurulum dosyasını indirin ve çalıştırın. Alternatif olarak `PUSULA-Windows-x64.zip` dosyasını tamamen çıkarıp içindeki `PUSULA.exe` dosyasını çift tıklayın.
2. Kullanıcı adı: **demo**, parola: **PusulaDemo2026!**
3. Kurgusal kayıp kişiyi, ekip, arama bölgesi, bulgu ve operasyon geçmişini inceleyin; yeni kayıtlar da ekleyebilirsiniz.

Sunum paketi kendi Java çalışma ortamına ve gömülü H2 veritabanına sahiptir. MySQL, Maven veya IDE kurulumu gerekmez. İlk açılışta tamamen kurgusal kayıtlar otomatik oluşturulur. Değişiklikler Windows kullanıcısının `%LOCALAPPDATA%\PUSULA\Sunum` klasöründe kalıcı olarak saklanır. Harita döşemeleri için internet gerekir. Sunum veritabanını gerçek kişisel verilerle kullanmayın.

## Kaynak kodları ve orijinal MySQL modu

- Java 21+, JavaFX 21, FXML, CSS, Maven, JDBC, MySQL, OpenStreetMap.
- Ekranlar: kullanıcı kaydı ve giriş, kontrol paneli, kayıp kişiler, ekipler, arama bölgeleri, bulgular, operasyon geçmişi.
- Nesne yönelimli yapı: controller, DAO, model, service, map ve util paketleri.

### MySQL ile çalıştırma
1. Java JDK 21+, Maven ve MySQL Server kurulu olmalıdır.
2. MySQL Workbench üzerinden `database/kurulum.sql` çalıştırın. Bu betik `pusula_v2_db` oluşturur; mevcut tabloları silmez.
3. Mevcut bir V2 veritabanınız varsa önce yedek alın, ardından `database/polygon_gecis.sql` çalıştırın.
4. PowerShell'de bağlantı bilgilerini girip başlatın:

```powershell
$env:PUSULA_DB_USER = "pusula_app" # kendi MySQL kullanıcınız
$env:PUSULA_DB_PASSWORD = "kendi-parolaniz"
$env:PUSULA_MODE = "mysql"
mvn clean javafx:run
```

MySQL yöneticisi, uygulama kullanıcısına yalnızca `pusula_v2_db` için SELECT, INSERT, UPDATE, DELETE yetkisi vermelidir; şema kurulumu yönetici hesabıyla yapılır. Gerekirse `PUSULA_V2_DB_URL` değişkeniyle bağlantı adresini belirleyin. Eski `pusula_db` verileri otomatik taşınmaz.

### Kaynaktan sunum modunu çalıştırma
```powershell
$env:PUSULA_MODE = "demo"
mvn clean javafx:run
```

### Windows kurulum paketi oluşturma
Windows x64 bilgisayarda Java 21 JDK, Maven ve WiX Toolset 3.x kurulu iken `powershell -ExecutionPolicy Bypass -File scripts/build-windows.ps1` çalıştırın. Paketler `release` klasöründe hazırlanır. GitHub Actions iş akışı aynı derlemeyi yapar.

## Güvenlik ve kullanım sınırları

Sunum profili kişisel veri içermeyen yerel eğitim örneğidir; gerçek operasyonlarda veya gerçek kayıp kişi verilerinde kullanılmamalıdır. MySQL modu orijinal çalışma şeklini korur. Gerçek operasyonlarda kullanmadan önce saha, güvenlik ve sistem doğrulaması gerekir. Git deposunda özel veritabanı yedekleri, parolalar ve kişisel dosyalar tutulmaz.

Harita verileri © OpenStreetMap contributors.
