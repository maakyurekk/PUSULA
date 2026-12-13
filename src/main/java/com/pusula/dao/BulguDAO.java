
package com.pusula.dao;

import com.pusula.model.Bulgu;
import com.pusula.util.Database;
import com.pusula.service.LogService;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.time.LocalDateTime;

public class BulguDAO {

    private static final String SELECT_SQL = """
        SELECT b.*,
               CONCAT(k.ad, ' ', k.soyad) AS kayip_kisi_adi,
               e.ekip_adi AS ekip_adi,
               a.bolge_adi AS bolge_adi

        FROM bulgular b

        INNER JOIN kayip_kisiler k
            ON b.kayip_kisi_id = k.id

        LEFT JOIN arama_ekipleri e
            ON b.ekip_id = e.id

        LEFT JOIN arama_bolgeleri a
            ON b.bolge_id = a.id
        """;

    // BULGU OLUSTURMA

    public boolean ekle(Bulgu bulgu)
            throws SQLException {

        dogrula(bulgu);

        String sql = """
            INSERT INTO bulgular
            (
                baslik,
                bulgu_turu,
                kayip_kisi_id,
                ekip_id,
                bolge_id,
                enlem,
                boylam,
                onem,
                durum,
                tespit_tarihi,
                aciklama
            )
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            """;

        boolean sonuc;

        try (
            Connection conn = Database.getConnection();

            PreparedStatement ps = conn.prepareStatement(
                sql, Statement.RETURN_GENERATED_KEYS
            )
        ) {

            bolgeIliskisiniDogrula(conn, bulgu);

            parametreleriAyarla(ps, bulgu);

            sonuc = ps.executeUpdate() > 0;

            if (sonuc) {

                try (ResultSet rs = ps.getGeneratedKeys()) {

                    if (rs.next()) {

                        bulgu.setId(rs.getInt(1));
                    }
                }
            }
        }

        if (sonuc) {

            LogService.olustur(
                "BULGU",
                bulgu.getId(),
                "Yeni bulgu oluşturuldu. "
                + "Tür: " + bulgu.getBulguTuru()
                + " | Önem: " + bulgu.getOnem()
            );
        }

        return sonuc;
    }

    // TUM BULGULARI LISTELEME

    public List<Bulgu> listele()
            throws SQLException {

        List<Bulgu> bulgular =
            new ArrayList<>();

        String sql = SELECT_SQL
            + " ORDER BY b.tespit_tarihi DESC, b.id DESC";

        try (
            Connection conn = Database.getConnection();

            PreparedStatement ps =
                conn.prepareStatement(sql);

            ResultSet rs = ps.executeQuery()
        ) {

            while (rs.next()) {

                bulgular.add(
                    bulguOlustur(rs)
                );
            }
        }

        return bulgular;
    }

    // KAYIP KISIYE GORE BULGULAR

    public List<Bulgu> kisiyeGoreListele(
            int kayipKisiId)
            throws SQLException {

        List<Bulgu> bulgular =
            new ArrayList<>();

        String sql = SELECT_SQL + """
            WHERE b.kayip_kisi_id = ?
            ORDER BY b.tespit_tarihi DESC, b.id DESC
            """;

        try (
            Connection conn = Database.getConnection();

            PreparedStatement ps =
                conn.prepareStatement(sql)
        ) {

            ps.setInt(1, kayipKisiId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    bulgular.add(
                        bulguOlustur(rs)
                    );
                }
            }
        }

        return bulgular;
    }

    // BULGU GUNCELLEME

    public boolean guncelle(Bulgu bulgu)
            throws SQLException {

        dogrula(bulgu);

        String sql = """
            UPDATE bulgular SET

                baslik = ?,
                bulgu_turu = ?,
                kayip_kisi_id = ?,
                ekip_id = ?,
                bolge_id = ?,
                enlem = ?,
                boylam = ?,
                onem = ?,
                durum = ?,
                tespit_tarihi = ?,
                aciklama = ?

            WHERE id = ?
            """;

        boolean sonuc;

        try (
            Connection conn = Database.getConnection();

            PreparedStatement ps =
                conn.prepareStatement(sql)
        ) {

            bolgeIliskisiniDogrula(conn, bulgu);

            parametreleriAyarla(ps, bulgu);

            ps.setInt(12, bulgu.getId());

            sonuc = ps.executeUpdate() > 0;
        }

        if (sonuc) {

            LogService.guncelle(
                "BULGU",
                bulgu.getId(),
                "Bulgu güncellendi. "
                + "Önem: " + bulgu.getOnem()
                + " | Durum: " + bulgu.getDurum()
            );
        }

        return sonuc;
    }

    // BULGU SILME

    public boolean sil(int id)
            throws SQLException {

        String sql =
            "DELETE FROM bulgular WHERE id = ?";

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
                "BULGU",
                id,
                "Bulgu kaydı silindi."
            );
        }

        return sonuc;
    }

    // BULGU DURUMU DEGISTIRME

    public boolean durumGuncelle(
            int id,
            String durum)
            throws SQLException {

        if (durum == null || !Set.of(
                "INCELENMEDI",
                "INCELENIYOR",
                "ILISKILI",
                "ILISKISIZ"
            ).contains(durum)) {

            throw new IllegalArgumentException(
                "Geçersiz bulgu durumu."
            );
        }

        String sql = """
            UPDATE bulgular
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
                "BULGU",
                id,
                "Yeni bulgu durumu: " + durum
            );
        }

        return sonuc;
    }

    // RESULTSET -> BULGU NESNESI

    private Bulgu bulguOlustur(
            ResultSet rs)
            throws SQLException {

        Bulgu bulgu = new Bulgu();

        bulgu.setId(
            rs.getInt("id")
        );

        bulgu.setBaslik(
            rs.getString("baslik")
        );

        bulgu.setBulguTuru(
            rs.getString("bulgu_turu")
        );

        bulgu.setKayipKisiId(
            rs.getInt("kayip_kisi_id")
        );

        bulgu.setEkipId(
            rs.getObject("ekip_id", Integer.class)
        );

        bulgu.setBolgeId(
            rs.getObject("bolge_id", Integer.class)
        );

        bulgu.setKayipKisiAdi(
            rs.getString("kayip_kisi_adi")
        );

        bulgu.setEkipAdi(
            rs.getString("ekip_adi")
        );

        bulgu.setBolgeAdi(
            rs.getString("bolge_adi")
        );

        bulgu.setEnlem(
            rs.getDouble("enlem")
        );

        bulgu.setBoylam(
            rs.getDouble("boylam")
        );

        bulgu.setOnem(
            rs.getString("onem")
        );

        bulgu.setDurum(
            rs.getString("durum")
        );

        bulgu.setTespitTarihi(

            rs.getTimestamp("tespit_tarihi")
                .toLocalDateTime()
        );

        bulgu.setAciklama(
            rs.getString("aciklama")
        );

        return bulgu;
    }

    // SQL PARAMETRELERI

    private void parametreleriAyarla(
            PreparedStatement ps,
            Bulgu bulgu)
            throws SQLException {

        ps.setString(1, bulgu.getBaslik());

        ps.setString(2, bulgu.getBulguTuru());

        ps.setInt(3, bulgu.getKayipKisiId());

        if (bulgu.getEkipId() == null) {

            ps.setNull(4, Types.INTEGER);

        } else {

            ps.setInt(4, bulgu.getEkipId());
        }

        if (bulgu.getBolgeId() == null) {

            ps.setNull(5, Types.INTEGER);

        } else {

            ps.setInt(5, bulgu.getBolgeId());
        }

        ps.setDouble(6, bulgu.getEnlem());

        ps.setDouble(7, bulgu.getBoylam());

        ps.setString(8, bulgu.getOnem());

        ps.setString(9, bulgu.getDurum());

        ps.setTimestamp(

            10,

            Timestamp.valueOf(
                bulgu.getTespitTarihi()
            )
        );

        ps.setString(11, bulgu.getAciklama());
    }

    // BOLGE VE KAYIP KISI ILISKISI

    private void bolgeIliskisiniDogrula(
            Connection conn,
            Bulgu bulgu)
            throws SQLException {

        if (bulgu.getBolgeId() == null) {
            return;
        }

        String sql = """
            SELECT id
            FROM arama_bolgeleri
            WHERE id = ?
            AND kayip_kisi_id = ?
            """;

        try (
            PreparedStatement ps =
                conn.prepareStatement(sql)
        ) {

            ps.setInt(
                1, bulgu.getBolgeId()
            );

            ps.setInt(
                2, bulgu.getKayipKisiId()
            );

            try (ResultSet rs = ps.executeQuery()) {

                if (!rs.next()) {

                    throw new IllegalArgumentException(
                        "Seçilen bölge bu kayıp kişiye ait değil."
                    );
                }
            }
        }
    }

    // VERI DOGRULAMA

    private void dogrula(Bulgu bulgu) {

        if (bulgu == null) {

            throw new IllegalArgumentException(
                "Bulgu boş olamaz."
            );
        }

        if (bulgu.getBaslik() == null
                || bulgu.getBaslik().isBlank()
                || bulgu.getBaslik().length() > 100) {

            throw new IllegalArgumentException(
                "Geçersiz bulgu başlığı."
            );
        }

        if (bulgu.getKayipKisiId() <= 0) {

            throw new IllegalArgumentException(
                "Kayıp kişi seçilmelidir."
            );
        }

        if (!bulgu.koordinatlarGecerliMi()) {

            throw new IllegalArgumentException(
                "Geçersiz bulgu koordinatları."
            );
        }

        if (bulgu.getBulguTuru() == null
                || !Set.of(
                    "AYAK_IZI",
                    "KIYAFET",
                    "KISISEL_ESYA",
                    "GOZLEM",
                    "DIGER"
                ).contains(bulgu.getBulguTuru())) {

            throw new IllegalArgumentException(
                "Geçersiz bulgu türü."
            );
        }

        if (bulgu.getOnem() == null
                || !Set.of(
                    "DUSUK",
                    "NORMAL",
                    "YUKSEK",
                    "KRITIK"
                ).contains(bulgu.getOnem())) {

            throw new IllegalArgumentException(
                "Geçersiz önem seviyesi."
            );
        }

        if (bulgu.getDurum() == null
                || !Set.of(
                    "INCELENMEDI",
                    "INCELENIYOR",
                    "ILISKILI",
                    "ILISKISIZ"
                ).contains(bulgu.getDurum())) {

            throw new IllegalArgumentException(
                "Geçersiz bulgu durumu."
            );
        }

        if (bulgu.getTespitTarihi() == null
                || bulgu.getTespitTarihi()
                    .isAfter(LocalDateTime.now())) {

            throw new IllegalArgumentException(
                "Geçersiz tespit tarihi."
            );
        }

        if (bulgu.getEkipId() != null
                && bulgu.getEkipId() <= 0) {

            throw new IllegalArgumentException(
                "Geçersiz ekip ID."
            );
        }

        if (bulgu.getBolgeId() != null
                && bulgu.getBolgeId() <= 0) {

            throw new IllegalArgumentException(
                "Geçersiz bölge ID."
            );
        }
    }
}
