
# PUSULA
### Arama Kurtarma Koordinasyon Sistemi
### Search and Rescue Coordination System

![Version](https://img.shields.io/badge/Version-1.0.0-orange)
![Java](https://img.shields.io/badge/Java-21+-red)
![JavaFX](https://img.shields.io/badge/JavaFX-21-blue)
![MySQL](https://img.shields.io/badge/MySQL-8.0-blue)
![Platform](https://img.shields.io/badge/Platform-Windows-lightgrey)

## Proje Hakkında

PUSULA, arama kurtarma operasyonlarının dijital ortamda
planlanması, yönetilmesi ve takip edilmesi amacıyla
geliştirilmiş bir masaüstü yazılımıdır.

Nesne tabanlı programlama prensipleri kullanılarak
Java ile geliştirilmiştir.

## Özellikler

- Kullanıcı kayıt ve giriş sistemi
- Kayıp kişi kayıt ve takip sistemi
- Arama kurtarma ekiplerinin yönetimi
- OpenStreetMap tabanlı interaktif harita
- Harita üzerinden konum seçimi
- Arama bölgelerinin oluşturulması
- Ekiplere görev atanması
- Bulgu ve delil kayıtlarının yönetimi
- Operasyon geçmişinin görüntülenmesi
- CSV formatında dışa aktarma
- İstatistik ve kontrol paneli
- Koyu temalı kullanıcı arayüzü

## Kullanılan Teknolojiler

| Teknoloji | Kullanım Alanı |
|---|---|
| Java | Uygulama geliştirme |
| JavaFX | Grafiksel kullanıcı arayüzü |
| FXML | Arayüz tasarımı |
| CSS | Görsel tasarım |
| MySQL | Veritabanı yönetimi |
| JDBC | Veritabanı bağlantısı |
| Maven | Bağımlılık ve derleme yönetimi |
| OpenStreetMap | Harita altyapısı |
| PBKDF2 | Parola özetleme |
| jpackage | Windows paketleme |
| WiX Toolset | Kurulum dosyası oluşturma |

## Kurulum

### Gereksinimler

- Java JDK 21 veya üzeri
- Apache Maven
- MySQL Server 8.0
- Harita verileri için internet bağlantısı

### Veritabanı

MySQL Workbench üzerinden aşağıdaki SQL dosyasını
çalıştırın:

    database/pusula_db.sql

PowerShell üzerinden MySQL bağlantı ayarlarını tanımlayın:

    $env:PUSULA_DB_USER = "root"
    $env:PUSULA_DB_PASSWORD = "MYSQL_SIFRENIZ"

### Uygulamayı Çalıştırma

    mvn clean javafx:run

## Proje Yapısı

    Pusula/
    ├── src/
    │   └── main/
    │       ├── java/
    │       └── resources/
    ├── database/
    │   └── pusula_db.sql
    ├── screenshots/
    ├── pom.xml
    ├── .gitignore
    └── README.md

## Windows Kurulum Paketi

Windows kurulum paketi yayınlandığında GitHub Releases
bölümünden indirilebilir.

Paket Java çalışma ortamını içerir.
MySQL Server ayrıca kurulmalıdır.

## About the Project

PUSULA is a desktop-based search and rescue coordination
system developed using Java and object-oriented
programming principles.

The application provides missing person management,
rescue team coordination, interactive mapping,
search area management, findings tracking and
operation history.

## Developer

**Muhammed Akyürek**

Computer Engineering Student

Bolu Abant Izzet Baysal University

## Project Status

Version: 1.0.0

Developed as an academic software engineering project.

## Disclaimer

This application is an educational prototype.
It is not certified for real-world emergency operations.

Map data © OpenStreetMap contributors.
