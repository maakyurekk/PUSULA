
package com.pusula.dao;

import com.pusula.model.KayipKisi;
import com.pusula.util.Database;
import com.pusula.service.LogService;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class KayipKisiDAO {

    public boolean ekle(KayipKisi kisi)
            throws SQLException {

        String sql = """
            INSERT INTO kayip_kisiler
            (
                ad, soyad, yas, cinsiyet,
                boy, kilo, fiziksel_ozellikler,
                kiyafet, kaybolma_tarihi,
                son_gorulen_yer, enlem,
                boylam, durum, aciklama
            )
            VALUES (?, ?, ?, ?, ?, ?, ?, ?,
                    ?, ?, ?, ?, ?, ?)
            """;

        boolean sonuc;

        try (
            Connection conn = Database.getConnection();

            PreparedStatement ps = conn.prepareStatement(
                sql, Statement.RETURN_GENERATED_KEYS
            )
        ) {

            parametreleriAyarla(ps, kisi);

            sonuc = ps.executeUpdate() > 0;

            if (sonuc) {

                try (ResultSet rs = ps.getGeneratedKeys()) {

                    if (rs.next()) {
                        kisi.setId(rs.getInt(1));
                    }
                }
            }
        }

        if (sonuc) {

            LogService.olustur(
                "KAYIP_KISI",
                kisi.getId(),
                "Yeni kayıp kişi kaydı oluşturuldu."
            );
        }

        return sonuc;
    }

    public List<KayipKisi> listele()
            throws SQLException {

        List<KayipKisi> kisiler = new ArrayList<>();

        String sql = """
            SELECT * FROM kayip_kisiler
            ORDER BY kayit_tarihi DESC
            """;

        try (
            Connection conn = Database.getConnection();

            PreparedStatement ps =
                conn.prepareStatement(sql);

            ResultSet rs = ps.executeQuery()
        ) {

            while (rs.next()) {

                KayipKisi kisi = new KayipKisi();

                kisi.setId(rs.getInt("id"));
                kisi.setAd(rs.getString("ad"));
                kisi.setSoyad(rs.getString("soyad"));
                kisi.setYas(rs.getInt("yas"));
                kisi.setCinsiyet(rs.getString("cinsiyet"));
                kisi.setBoy(rs.getInt("boy"));
                kisi.setKilo(rs.getInt("kilo"));

                kisi.setFizikselOzellikler(
                    rs.getString("fiziksel_ozellikler")
                );

                kisi.setKiyafet(rs.getString("kiyafet"));

                kisi.setKaybolmaTarihi(
                    rs.getTimestamp("kaybolma_tarihi")
                        .toLocalDateTime()
                );

                kisi.setSonGorulenYer(
                    rs.getString("son_gorulen_yer")
                );

                kisi.setEnlem(rs.getDouble("enlem"));
                kisi.setBoylam(rs.getDouble("boylam"));
                kisi.setDurum(rs.getString("durum"));
                kisi.setAciklama(rs.getString("aciklama"));

                kisiler.add(kisi);
            }
        }

        return kisiler;
    }

    public boolean guncelle(KayipKisi kisi)
            throws SQLException {

        String sql = """
            UPDATE kayip_kisiler SET

                ad = ?,
                soyad = ?,
                yas = ?,
                cinsiyet = ?,
                boy = ?,
                kilo = ?,
                fiziksel_ozellikler = ?,
                kiyafet = ?,
                kaybolma_tarihi = ?,
                son_gorulen_yer = ?,
                enlem = ?,
                boylam = ?,
                durum = ?,
                aciklama = ?

            WHERE id = ?
            """;

        boolean sonuc;

        try (
            Connection conn = Database.getConnection();

            PreparedStatement ps =
                conn.prepareStatement(sql)
        ) {

            parametreleriAyarla(ps, kisi);

            ps.setInt(15, kisi.getId());

            sonuc = ps.executeUpdate() > 0;
        }

        if (sonuc) {

            LogService.guncelle(
                "KAYIP_KISI",
                kisi.getId(),
                "Kayıp kişi kaydı güncellendi. "
                + "Mevcut durum: " + kisi.getDurum()
            );
        }

        return sonuc;
    }

    public boolean sil(int id)
            throws SQLException {

        String sql =
            "DELETE FROM kayip_kisiler WHERE id = ?";

        boolean sonuc;

        try (
            Connection conn = Database.getConnection();

            PreparedStatement ps =
                conn.prepareStatement(sql)
        ) {

            ps.setInt(1, id);

            sonuc = ps.executeUpdate() > 0;
        }

        if (sonuc) {

            LogService.sil(
                "KAYIP_KISI",
                id,
                "Kayıp kişi kaydı silindi."
            );
        }

        return sonuc;
    }

    private void parametreleriAyarla(
            PreparedStatement ps,
            KayipKisi kisi)
            throws SQLException {

        ps.setString(1, kisi.getAd());
        ps.setString(2, kisi.getSoyad());
        ps.setInt(3, kisi.getYas());
        ps.setString(4, kisi.getCinsiyet());
        ps.setInt(5, kisi.getBoy());
        ps.setInt(6, kisi.getKilo());
        ps.setString(7, kisi.getFizikselOzellikler());
        ps.setString(8, kisi.getKiyafet());

        ps.setTimestamp(
            9,
            Timestamp.valueOf(kisi.getKaybolmaTarihi())
        );

        ps.setString(10, kisi.getSonGorulenYer());
        ps.setDouble(11, kisi.getEnlem());
        ps.setDouble(12, kisi.getBoylam());
        ps.setString(13, kisi.getDurum());
        ps.setString(14, kisi.getAciklama());
    }
}
