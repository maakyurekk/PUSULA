
package com.pusula.dao;

import com.pusula.model.AramaEkibi;
import com.pusula.util.Database;
import com.pusula.service.LogService;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AramaEkibiDAO {

    public boolean ekle(AramaEkibi ekip)
            throws SQLException {

        String sql = """
            INSERT INTO arama_ekipleri
            (
                ekip_adi, ekip_lideri,
                personel_sayisi, ekip_turu,
                telefon, durum,
                enlem, boylam, aciklama
            )
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
            """;

        boolean sonuc;

        try (
            Connection conn = Database.getConnection();

            PreparedStatement ps = conn.prepareStatement(
                sql, Statement.RETURN_GENERATED_KEYS
            )
        ) {

            parametreleriAyarla(ps, ekip);

            sonuc = ps.executeUpdate() > 0;

            if (sonuc) {

                try (ResultSet rs = ps.getGeneratedKeys()) {

                    if (rs.next()) {
                        ekip.setId(rs.getInt(1));
                    }
                }
            }
        }

        if (sonuc) {

            LogService.olustur(
                "ARAMA_EKIBI",
                ekip.getId(),
                "Yeni arama ekibi oluşturuldu."
            );
        }

        return sonuc;
    }

    public List<AramaEkibi> listele()
            throws SQLException {

        List<AramaEkibi> ekipler = new ArrayList<>();

        String sql = """
            SELECT * FROM arama_ekipleri
            ORDER BY kayit_tarihi DESC
            """;

        try (
            Connection conn = Database.getConnection();

            PreparedStatement ps =
                conn.prepareStatement(sql);

            ResultSet rs = ps.executeQuery()
        ) {

            while (rs.next()) {

                AramaEkibi ekip = new AramaEkibi();

                ekip.setId(rs.getInt("id"));
                ekip.setEkipAdi(rs.getString("ekip_adi"));
                ekip.setEkipLideri(rs.getString("ekip_lideri"));

                ekip.setPersonelSayisi(
                    rs.getInt("personel_sayisi")
                );

                ekip.setEkipTuru(rs.getString("ekip_turu"));
                ekip.setTelefon(rs.getString("telefon"));
                ekip.setDurum(rs.getString("durum"));

                ekip.setEnlem(
                    rs.getObject("enlem", Double.class)
                );

                ekip.setBoylam(
                    rs.getObject("boylam", Double.class)
                );

                ekip.setAciklama(
                    rs.getString("aciklama")
                );

                ekipler.add(ekip);
            }
        }

        return ekipler;
    }

    public boolean guncelle(AramaEkibi ekip)
            throws SQLException {

        String sql = """
            UPDATE arama_ekipleri SET

                ekip_adi = ?,
                ekip_lideri = ?,
                personel_sayisi = ?,
                ekip_turu = ?,
                telefon = ?,
                durum = ?,
                enlem = ?,
                boylam = ?,
                aciklama = ?

            WHERE id = ?
            """;

        boolean sonuc;

        try (
            Connection conn = Database.getConnection();

            PreparedStatement ps =
                conn.prepareStatement(sql)
        ) {

            parametreleriAyarla(ps, ekip);

            ps.setInt(10, ekip.getId());

            sonuc = ps.executeUpdate() > 0;
        }

        if (sonuc) {

            LogService.guncelle(
                "ARAMA_EKIBI",
                ekip.getId(),
                "Arama ekibi güncellendi. "
                + "Mevcut durum: " + ekip.getDurum()
            );
        }

        return sonuc;
    }

    public boolean sil(int id)
            throws SQLException {

        String sql =
            "DELETE FROM arama_ekipleri WHERE id = ?";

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
                "ARAMA_EKIBI",
                id,
                "Arama ekibi silindi."
            );
        }

        return sonuc;
    }

    public boolean durumGuncelle(
            int id,
            String durum)
            throws SQLException {

        if (durum == null || !List.of(
                "HAZIR",
                "GOREVDE",
                "DINLENIYOR",
                "PASIF"
            ).contains(durum)) {

            throw new IllegalArgumentException(
                "Geçersiz ekip durumu."
            );
        }

        String sql = """
            UPDATE arama_ekipleri
            SET durum = ?
            WHERE id = ?
            """;

        boolean sonuc;

        try (
            Connection conn = Database.getConnection();

            PreparedStatement ps =
                conn.prepareStatement(sql)
        ) {

            ps.setString(1, durum);
            ps.setInt(2, id);

            sonuc = ps.executeUpdate() > 0;
        }

        if (sonuc) {

            LogService.durumDegistir(
                "ARAMA_EKIBI",
                id,
                "Yeni ekip durumu: " + durum
            );
        }

        return sonuc;
    }

    private void parametreleriAyarla(
            PreparedStatement ps,
            AramaEkibi ekip)
            throws SQLException {

        ps.setString(1, ekip.getEkipAdi());
        ps.setString(2, ekip.getEkipLideri());
        ps.setInt(3, ekip.getPersonelSayisi());
        ps.setString(4, ekip.getEkipTuru());
        ps.setString(5, ekip.getTelefon());
        ps.setString(6, ekip.getDurum());

        if (ekip.getEnlem() == null) {
            ps.setNull(7, Types.DOUBLE);
        } else {
            ps.setDouble(7, ekip.getEnlem());
        }

        if (ekip.getBoylam() == null) {
            ps.setNull(8, Types.DOUBLE);
        } else {
            ps.setDouble(8, ekip.getBoylam());
        }

        ps.setString(9, ekip.getAciklama());
    }
}
