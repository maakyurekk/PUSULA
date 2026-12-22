-- Temiz kurulum. Kişisel veri içermez; mevcut tablolar silinmez.
CREATE DATABASE IF NOT EXISTS pusula_v2_db CHARACTER SET utf8mb4 COLLATE utf8mb4_turkish_ci;
USE pusula_v2_db;
CREATE TABLE IF NOT EXISTS `kullanicilar` (
  `id` int NOT NULL AUTO_INCREMENT,
  `ad` varchar(50) NOT NULL,
  `soyad` varchar(50) NOT NULL,
  `kullanici_adi` varchar(50) NOT NULL,
  `eposta` varchar(100) NOT NULL,
  `sifre_hash` varchar(255) NOT NULL,
  `rol` varchar(20) NOT NULL DEFAULT 'OPERATOR',
  `kayit_tarihi` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE (`kullanici_adi`),
  UNIQUE (`eposta`)
);

CREATE TABLE IF NOT EXISTS `kayip_kisiler` (
  `id` int NOT NULL AUTO_INCREMENT,
  `ad` varchar(50) NOT NULL,
  `soyad` varchar(50) NOT NULL,
  `yas` int NOT NULL,
  `cinsiyet` varchar(20) DEFAULT NULL,
  `boy` int DEFAULT NULL,
  `kilo` int DEFAULT NULL,
  `fiziksel_ozellikler` text,
  `kiyafet` text,
  `kaybolma_tarihi` datetime NOT NULL,
  `son_gorulen_yer` varchar(255) DEFAULT NULL,
  `enlem` double NOT NULL,
  `boylam` double NOT NULL,
  `durum` varchar(30) DEFAULT 'ARANIYOR',
  `aciklama` text,
  `kayit_tarihi` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
);

CREATE TABLE IF NOT EXISTS `arama_ekipleri` (
  `id` int NOT NULL AUTO_INCREMENT,
  `ekip_adi` varchar(100) NOT NULL,
  `ekip_lideri` varchar(100) NOT NULL,
  `personel_sayisi` int NOT NULL,
  `ekip_turu` varchar(50) NOT NULL,
  `telefon` varchar(20) DEFAULT NULL,
  `durum` varchar(30) DEFAULT 'HAZIR',
  `enlem` double DEFAULT NULL,
  `boylam` double DEFAULT NULL,
  `aciklama` text,
  `kayit_tarihi` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
);

CREATE TABLE IF NOT EXISTS `arama_bolgeleri` (
  `id` int NOT NULL AUTO_INCREMENT,
  `bolge_adi` varchar(100) NOT NULL,
  `kayip_kisi_id` int NOT NULL,
  `ekip_id` int DEFAULT NULL,
  `kuzey` double NOT NULL,
  `guney` double NOT NULL,
  `dogu` double NOT NULL,
  `bati` double NOT NULL,
  `oncelik` varchar(20) NOT NULL DEFAULT 'NORMAL',
  `durum` varchar(30) NOT NULL DEFAULT 'BEKLIYOR',
  `aciklama` text,
  `polygon` text,
  `olusturma_tarihi` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  CONSTRAINT `arama_bolgeleri_ibfk_1` FOREIGN KEY (`kayip_kisi_id`) REFERENCES `kayip_kisiler` (`id`) ON DELETE RESTRICT,
  CONSTRAINT `arama_bolgeleri_ibfk_2` FOREIGN KEY (`ekip_id`) REFERENCES `arama_ekipleri` (`id`) ON DELETE SET NULL
);

CREATE TABLE IF NOT EXISTS `bulgular` (
  `id` int NOT NULL AUTO_INCREMENT,
  `baslik` varchar(100) NOT NULL,
  `bulgu_turu` varchar(40) NOT NULL,
  `kayip_kisi_id` int NOT NULL,
  `ekip_id` int DEFAULT NULL,
  `bolge_id` int DEFAULT NULL,
  `enlem` double NOT NULL,
  `boylam` double NOT NULL,
  `onem` varchar(20) NOT NULL DEFAULT 'NORMAL',
  `durum` varchar(30) NOT NULL DEFAULT 'INCELENMEDI',
  `tespit_tarihi` datetime NOT NULL,
  `aciklama` text,
  `kayit_tarihi` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  CONSTRAINT `bulgular_ibfk_1` FOREIGN KEY (`kayip_kisi_id`) REFERENCES `kayip_kisiler` (`id`) ON DELETE RESTRICT,
  CONSTRAINT `bulgular_ibfk_2` FOREIGN KEY (`ekip_id`) REFERENCES `arama_ekipleri` (`id`) ON DELETE SET NULL,
  CONSTRAINT `bulgular_ibfk_3` FOREIGN KEY (`bolge_id`) REFERENCES `arama_bolgeleri` (`id`) ON DELETE SET NULL
);

CREATE TABLE IF NOT EXISTS `operasyon_loglari` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `kullanici_id` int DEFAULT NULL,
  `kullanici_adi` varchar(100) NOT NULL,
  `modul` varchar(50) NOT NULL,
  `islem` varchar(50) NOT NULL,
  `hedef_id` int DEFAULT NULL,
  `aciklama` text,
  `islem_tarihi` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  CONSTRAINT `operasyon_loglari_ibfk_1` FOREIGN KEY (`kullanici_id`) REFERENCES `kullanicilar` (`id`) ON DELETE SET NULL
);
