
package com.pusula.dao;

import com.pusula.model.OperasyonLog;
import com.pusula.util.Database;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.time.LocalDate;

public class OperasyonLogDAO {

    public boolean ekle(OperasyonLog log)
            throws SQLException {

        String sql = """
            INSERT INTO operasyon_loglari
            (
                kullanici_id,
                kullanici_adi,
                modul,
                islem,
                hedef_id,
                aciklama
            )
            VALUES (?, ?, ?, ?, ?, ?)
            """;

        try (
            Connection conn =
                Database.getConnection();

            PreparedStatement ps =
                conn.prepareStatement(sql)
        ) {

            if (log.getKullaniciId() == null) {

                ps.setNull(1, Types.INTEGER);

            } else {

                ps.setInt(
                    1, log.getKullaniciId()
                );
            }

            ps.setString(
                2, log.getKullaniciAdi()
            );

            ps.setString(
                3, log.getModul()
            );

            ps.setString(
                4, log.getIslem()
            );

            if (log.getHedefId() == null) {

                ps.setNull(5, Types.INTEGER);

            } else {

                ps.setInt(
                    5, log.getHedefId()
                );
            }

            ps.setString(
                6, log.getAciklama()
            );

            return ps.executeUpdate() > 0;
        }
    }

    public List<OperasyonLog> listele()
            throws SQLException {

        return filtrele(
            null, null, null, null
        );
    }

    public List<OperasyonLog> filtrele(

            String modul,

            String islem,

            LocalDate baslangic,

            LocalDate bitis

    ) throws SQLException {

        List<OperasyonLog> loglar =
            new ArrayList<>();

        List<Object> parametreler =
            new ArrayList<>();

        StringBuilder sql = new StringBuilder(
            "SELECT * FROM operasyon_loglari "
            + "WHERE 1 = 1 "
        );

        if (modul != null
                && !modul.isBlank()
                && !"TUMU".equals(modul)) {

            sql.append("AND modul = ? ");

            parametreler.add(modul);
        }

        if (islem != null
                && !islem.isBlank()
                && !"TUMU".equals(islem)) {

            sql.append("AND islem = ? ");

            parametreler.add(islem);
        }

        if (baslangic != null) {

            sql.append(
                "AND islem_tarihi >= ? "
            );

            parametreler.add(

                Timestamp.valueOf(
                    baslangic.atStartOfDay()
                )
            );
        }

        if (bitis != null) {

            sql.append(
                "AND islem_tarihi < ? "
            );

            parametreler.add(

                Timestamp.valueOf(
                    bitis.plusDays(1)
                        .atStartOfDay()
                )
            );
        }

        sql.append(
            "ORDER BY islem_tarihi DESC, id DESC"
        );

        try (
            Connection conn =
                Database.getConnection();

            PreparedStatement ps =
                conn.prepareStatement(
                    sql.toString()
                )
        ) {

            for (int i = 0;
                    i < parametreler.size();
                    i++) {

                ps.setObject(
                    i + 1,
                    parametreler.get(i)
                );
            }

            try (ResultSet rs =
                    ps.executeQuery()) {

                while (rs.next()) {

                    loglar.add(
                        logOlustur(rs)
                    );
                }
            }
        }

        return loglar;
    }

    public long toplamKayitSayisi()
            throws SQLException {

        String sql = """
            SELECT COUNT(*)
            FROM operasyon_loglari
            """;

        try (
            Connection conn =
                Database.getConnection();

            PreparedStatement ps =
                conn.prepareStatement(sql);

            ResultSet rs =
                ps.executeQuery()
        ) {

            return rs.next()
                ? rs.getLong(1)
                : 0;
        }
    }

    public long bugunkuKayitSayisi()
            throws SQLException {

        String sql = """
            SELECT COUNT(*)
            FROM operasyon_loglari

            WHERE islem_tarihi >= CURRENT_DATE

            AND islem_tarihi <
                CURRENT_DATE + INTERVAL 1 DAY
            """;

        try (
            Connection conn =
                Database.getConnection();

            PreparedStatement ps =
                conn.prepareStatement(sql);

            ResultSet rs =
                ps.executeQuery()
        ) {

            return rs.next()
                ? rs.getLong(1)
                : 0;
        }
    }

    private OperasyonLog logOlustur(
            ResultSet rs) throws SQLException {

        OperasyonLog log =
            new OperasyonLog();

        log.setId(
            rs.getLong("id")
        );

        log.setKullaniciId(
            rs.getObject(
                "kullanici_id",
                Integer.class
            )
        );

        log.setKullaniciAdi(
            rs.getString("kullanici_adi")
        );

        log.setModul(
            rs.getString("modul")
        );

        log.setIslem(
            rs.getString("islem")
        );

        log.setHedefId(
            rs.getObject(
                "hedef_id",
                Integer.class
            )
        );

        log.setAciklama(
            rs.getString("aciklama")
        );

        log.setIslemTarihi(

            rs.getTimestamp("islem_tarihi")
                .toLocalDateTime()
        );

        return log;
    }
}
