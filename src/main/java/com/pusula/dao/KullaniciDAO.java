
package com.pusula.dao;

import com.pusula.model.Kullanici;
import com.pusula.util.Database;
import com.pusula.util.SifreUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class KullaniciDAO {

    public boolean kayitOl(
            String ad,
            String soyad,
            String kullaniciAdi,
            String eposta,
            String sifre) throws SQLException {

        String sql = """
            INSERT INTO kullanicilar
            (ad, soyad, kullanici_adi, eposta, sifre_hash)
            VALUES (?, ?, ?, ?, ?)
            """;

        String sifreHash = SifreUtil.hashle(sifre);

        try (
            Connection conn = Database.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql)
        ) {

            ps.setString(1, ad);
            ps.setString(2, soyad);
            ps.setString(3, kullaniciAdi);
            ps.setString(4, eposta);
            ps.setString(5, sifreHash);

            return ps.executeUpdate() > 0;
        }
    }

    public Kullanici girisYap(
            String kullaniciAdi,
            String sifre) throws SQLException {

        String sql = """
            SELECT * FROM kullanicilar
            WHERE kullanici_adi = ?
            """;

        try (
            Connection conn = Database.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql)
        ) {

            ps.setString(1, kullaniciAdi);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    String kayitliHash =
                        rs.getString("sifre_hash");

                    if (SifreUtil.dogrula(
                            sifre, kayitliHash)) {

                        return new Kullanici(
                            rs.getInt("id"),
                            rs.getString("ad"),
                            rs.getString("soyad"),
                            rs.getString("kullanici_adi"),
                            rs.getString("eposta"),
                            rs.getString("rol")
                        );
                    }
                }
            }
        }

        return null;
    }
}
