-- MySQL dump 10.13  Distrib 8.0.46, for Win64 (x86_64)
--
-- Host: localhost    Database: pusula_db
-- ------------------------------------------------------
-- Server version	8.0.46

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!50503 SET NAMES utf8mb4 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

--
-- Current Database: `pusula_db`
--

CREATE DATABASE /*!32312 IF NOT EXISTS*/ `pusula_db` /*!40100 DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_turkish_ci */ /*!80016 DEFAULT ENCRYPTION='N' */;

USE `pusula_db`;

--
-- Table structure for table `arama_bolgeleri`
--

DROP TABLE IF EXISTS `arama_bolgeleri`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `arama_bolgeleri` (
  `id` int NOT NULL AUTO_INCREMENT,
  `bolge_adi` varchar(100) COLLATE utf8mb4_turkish_ci NOT NULL,
  `kayip_kisi_id` int NOT NULL,
  `ekip_id` int DEFAULT NULL,
  `kuzey` double NOT NULL,
  `guney` double NOT NULL,
  `dogu` double NOT NULL,
  `bati` double NOT NULL,
  `oncelik` varchar(20) COLLATE utf8mb4_turkish_ci NOT NULL DEFAULT 'NORMAL',
  `durum` varchar(30) COLLATE utf8mb4_turkish_ci NOT NULL DEFAULT 'BEKLIYOR',
  `aciklama` text COLLATE utf8mb4_turkish_ci,
  `olusturma_tarihi` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `kayip_kisi_id` (`kayip_kisi_id`),
  KEY `ekip_id` (`ekip_id`),
  CONSTRAINT `arama_bolgeleri_ibfk_1` FOREIGN KEY (`kayip_kisi_id`) REFERENCES `kayip_kisiler` (`id`) ON DELETE RESTRICT,
  CONSTRAINT `arama_bolgeleri_ibfk_2` FOREIGN KEY (`ekip_id`) REFERENCES `arama_ekipleri` (`id`) ON DELETE SET NULL
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_turkish_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `arama_ekipleri`
--

DROP TABLE IF EXISTS `arama_ekipleri`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `arama_ekipleri` (
  `id` int NOT NULL AUTO_INCREMENT,
  `ekip_adi` varchar(100) COLLATE utf8mb4_turkish_ci NOT NULL,
  `ekip_lideri` varchar(100) COLLATE utf8mb4_turkish_ci NOT NULL,
  `personel_sayisi` int NOT NULL,
  `ekip_turu` varchar(50) COLLATE utf8mb4_turkish_ci NOT NULL,
  `telefon` varchar(20) COLLATE utf8mb4_turkish_ci DEFAULT NULL,
  `durum` varchar(30) COLLATE utf8mb4_turkish_ci DEFAULT 'HAZIR',
  `enlem` double DEFAULT NULL,
  `boylam` double DEFAULT NULL,
  `aciklama` text COLLATE utf8mb4_turkish_ci,
  `kayit_tarihi` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_turkish_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `bulgular`
--

DROP TABLE IF EXISTS `bulgular`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `bulgular` (
  `id` int NOT NULL AUTO_INCREMENT,
  `baslik` varchar(100) COLLATE utf8mb4_turkish_ci NOT NULL,
  `bulgu_turu` varchar(40) COLLATE utf8mb4_turkish_ci NOT NULL,
  `kayip_kisi_id` int NOT NULL,
  `ekip_id` int DEFAULT NULL,
  `bolge_id` int DEFAULT NULL,
  `enlem` double NOT NULL,
  `boylam` double NOT NULL,
  `onem` varchar(20) COLLATE utf8mb4_turkish_ci NOT NULL DEFAULT 'NORMAL',
  `durum` varchar(30) COLLATE utf8mb4_turkish_ci NOT NULL DEFAULT 'INCELENMEDI',
  `tespit_tarihi` datetime NOT NULL,
  `aciklama` text COLLATE utf8mb4_turkish_ci,
  `kayit_tarihi` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `kayip_kisi_id` (`kayip_kisi_id`),
  KEY `ekip_id` (`ekip_id`),
  KEY `bolge_id` (`bolge_id`),
  CONSTRAINT `bulgular_ibfk_1` FOREIGN KEY (`kayip_kisi_id`) REFERENCES `kayip_kisiler` (`id`) ON DELETE RESTRICT,
  CONSTRAINT `bulgular_ibfk_2` FOREIGN KEY (`ekip_id`) REFERENCES `arama_ekipleri` (`id`) ON DELETE SET NULL,
  CONSTRAINT `bulgular_ibfk_3` FOREIGN KEY (`bolge_id`) REFERENCES `arama_bolgeleri` (`id`) ON DELETE SET NULL
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_turkish_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `kayip_kisiler`
--

DROP TABLE IF EXISTS `kayip_kisiler`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `kayip_kisiler` (
  `id` int NOT NULL AUTO_INCREMENT,
  `ad` varchar(50) COLLATE utf8mb4_turkish_ci NOT NULL,
  `soyad` varchar(50) COLLATE utf8mb4_turkish_ci NOT NULL,
  `yas` int NOT NULL,
  `cinsiyet` varchar(20) COLLATE utf8mb4_turkish_ci DEFAULT NULL,
  `boy` int DEFAULT NULL,
  `kilo` int DEFAULT NULL,
  `fiziksel_ozellikler` text COLLATE utf8mb4_turkish_ci,
  `kiyafet` text COLLATE utf8mb4_turkish_ci,
  `kaybolma_tarihi` datetime NOT NULL,
  `son_gorulen_yer` varchar(255) COLLATE utf8mb4_turkish_ci DEFAULT NULL,
  `enlem` double NOT NULL,
  `boylam` double NOT NULL,
  `durum` varchar(30) COLLATE utf8mb4_turkish_ci DEFAULT 'ARANIYOR',
  `aciklama` text COLLATE utf8mb4_turkish_ci,
  `kayit_tarihi` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_turkish_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `kullanicilar`
--

DROP TABLE IF EXISTS `kullanicilar`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `kullanicilar` (
  `id` int NOT NULL AUTO_INCREMENT,
  `ad` varchar(50) COLLATE utf8mb4_turkish_ci NOT NULL,
  `soyad` varchar(50) COLLATE utf8mb4_turkish_ci NOT NULL,
  `kullanici_adi` varchar(50) COLLATE utf8mb4_turkish_ci NOT NULL,
  `eposta` varchar(100) COLLATE utf8mb4_turkish_ci NOT NULL,
  `sifre_hash` varchar(255) COLLATE utf8mb4_turkish_ci NOT NULL,
  `rol` varchar(20) COLLATE utf8mb4_turkish_ci NOT NULL DEFAULT 'OPERATOR',
  `kayit_tarihi` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `kullanici_adi` (`kullanici_adi`),
  UNIQUE KEY `eposta` (`eposta`)
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_turkish_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `operasyon_loglari`
--

DROP TABLE IF EXISTS `operasyon_loglari`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `operasyon_loglari` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `kullanici_id` int DEFAULT NULL,
  `kullanici_adi` varchar(100) COLLATE utf8mb4_turkish_ci NOT NULL,
  `modul` varchar(50) COLLATE utf8mb4_turkish_ci NOT NULL,
  `islem` varchar(50) COLLATE utf8mb4_turkish_ci NOT NULL,
  `hedef_id` int DEFAULT NULL,
  `aciklama` text COLLATE utf8mb4_turkish_ci,
  `islem_tarihi` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_log_tarih` (`islem_tarihi`),
  KEY `idx_log_modul` (`modul`),
  KEY `idx_log_kullanici` (`kullanici_id`),
  CONSTRAINT `operasyon_loglari_ibfk_1` FOREIGN KEY (`kullanici_id`) REFERENCES `kullanicilar` (`id`) ON DELETE SET NULL
) ENGINE=InnoDB AUTO_INCREMENT=17 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_turkish_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-12-13 19:35:43
