package com.pusula.util;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.sql.*;

final class DemoDatabase {
    private DemoDatabase() {}

    static void initialize(Connection c) throws SQLException {
        try (InputStream in = DemoDatabase.class.getResourceAsStream("/database/schema.sql")) {
            if (in == null) throw new SQLException("Sunum şeması bulunamadı.");
            String schema = new String(in.readAllBytes(), StandardCharsets.UTF_8);
            try (Statement s = c.createStatement()) {
                for (String sql : schema.split(";")) if (!sql.isBlank()) s.execute(sql);
                s.execute("CREATE TABLE IF NOT EXISTS sunum_kurulumu (id INT PRIMARY KEY)");
                try (ResultSet rs = s.executeQuery("SELECT id FROM sunum_kurulumu WHERE id=1")) {
                    if (rs.next()) return;
                }
            }
        } catch (IOException e) { throw new SQLException("Sunum veritabanı okunamadı.", e); }
        c.setAutoCommit(false);
        try {
            try (PreparedStatement p = c.prepareStatement("INSERT INTO kullanicilar(ad,soyad,kullanici_adi,eposta,sifre_hash) VALUES(?,?,?,?,?)")) {
                p.setString(1,"Sunum"); p.setString(2,"Kullanıcısı"); p.setString(3,"demo");
                p.setString(4,"demo@example.invalid"); p.setString(5,SifreUtil.hashle("PusulaDemo2026!")); p.executeUpdate();
            }
            int kisi = insert(c, "INSERT INTO kayip_kisiler(ad,soyad,yas,cinsiyet,kaybolma_tarihi,son_gorulen_yer,enlem,boylam,durum,aciklama) VALUES('Örnek','Kişi',35,'ERKEK',CURRENT_TIMESTAMP,'Bolu - eğitim senaryosu',40.735,31.59,'ARANIYOR','Tamamen kurgusal sunum kaydı')");
            int ekip = insert(c, "INSERT INTO arama_ekipleri(ekip_adi,ekip_lideri,personel_sayisi,ekip_turu,durum,enlem,boylam,aciklama) VALUES('Örnek Arama Ekibi','Örnek Ekip Lideri',5,'KARA','HAZIR',40.736,31.591,'Kurgusal eğitim ekibi')");
            int bolge = insert(c, "INSERT INTO arama_bolgeleri(bolge_adi,kayip_kisi_id,ekip_id,kuzey,guney,dogu,bati,oncelik,durum,aciklama,polygon) VALUES('Eğitim Bölgesi A',"+kisi+","+ekip+",40.738,40.732,31.594,31.586,'NORMAL','BEKLIYOR','Kurgusal örnek bölge','40.738,31.586;40.738,31.594;40.732,31.594;40.732,31.586')");
            try (Statement s = c.createStatement()) {
                s.executeUpdate("INSERT INTO bulgular(baslik,bulgu_turu,kayip_kisi_id,ekip_id,bolge_id,enlem,boylam,tespit_tarihi,aciklama) VALUES('Örnek gözlem','DIGER',"+kisi+","+ekip+","+bolge+",40.735,31.59,CURRENT_TIMESTAMP,'Kurgusal eğitim bulgusu')");
                s.executeUpdate("INSERT INTO operasyon_loglari(kullanici_adi,modul,islem,aciklama) VALUES('Sunum','SISTEM','KURULUM','Kurgusal örnek operasyon hazırlandı.')");
                s.executeUpdate("INSERT INTO sunum_kurulumu VALUES(1)");
            }
            c.commit();
        } catch (SQLException e) { c.rollback(); throw e; }
        finally { c.setAutoCommit(true); }
    }

    private static int insert(Connection c,String sql) throws SQLException {
        try (Statement s=c.createStatement()) {
            s.executeUpdate(sql,Statement.RETURN_GENERATED_KEYS);
            try(ResultSet r=s.getGeneratedKeys()){ if(r.next())return r.getInt(1); }
        }
        throw new SQLException("Örnek kaydın kimliği alınamadı.");
    }
}
