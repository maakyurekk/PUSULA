
package com.pusula.dao;

import com.pusula.model.AramaBolgesi;
import com.pusula.util.Database;
import com.pusula.service.LogService;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class AramaBolgesiDAO {

    private static final String SELECT_SQL = """
        SELECT a.*,
               CONCAT(k.ad, ' ', k.soyad) AS kayip_kisi_adi,
               e.ekip_adi AS ekip_adi
        FROM arama_bolgeleri a
        INNER JOIN kayip_kisiler k
            ON a.kayip_kisi_id = k.id
        LEFT JOIN arama_ekipleri e
            ON a.ekip_id = e.id
        """;

    // BOLGE OLUSTURMA

    public boolean ekle(AramaBolgesi bolge)
            throws SQLException {

        bolgeyiDogrula(bolge);

        String sql = """
            INSERT INTO arama_bolgeleri
            (
                bolge_adi,
                kayip_kisi_id,
                ekip_id,
                kuzey,
                guney,
                dogu,
                bati,
                oncelik,
                durum,
                aciklama
            )
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            """;

        boolean sonuc;

        try (
            Connection conn = Database.getConnection();

            PreparedStatement ps = conn.prepareStatement(
                sql, Statement.RETURN_GENERATED_KEYS
            )
        ) {

            parametreleriAyarla(ps, bolge);

            sonuc = ps.executeUpdate() > 0;

            if (sonuc) {

                try (ResultSet rs = ps.getGeneratedKeys()) {

                    if (rs.next()) {
                        bolge.setId(rs.getInt(1));
                    }
                }
            }
        }

        if (sonuc) {

            LogService.olustur(
                "ARAMA_BOLGESI",
                bolge.getId(),
                "Yeni arama bölgesi oluşturuldu."
            );
        }

        return sonuc;
    }

    // TUM BOLGELERI LISTELEME

    public List<AramaBolgesi> listele()
            throws SQLException {

        List<AramaBolgesi> bolgeler =
            new ArrayList<>();

        String sql = SELECT_SQL
            + " ORDER BY a.olusturma_tarihi DESC, a.id DESC";

        try (
            Connection conn = Database.getConnection();

            PreparedStatement ps =
                conn.prepareStatement(sql);

            ResultSet rs = ps.executeQuery()
        ) {

            while (rs.next()) {

                bolgeler.add(
                    bolgeOlustur(rs)
                );
            }
        }

        return bolgeler;
    }

    // KAYIP KISIYE GORE LISTELEME

    public List<AramaBolgesi> kisiyeGoreListele(
            int kayipKisiId)
            throws SQLException {

        List<AramaBolgesi> bolgeler =
            new ArrayList<>();

        String sql = SELECT_SQL + """
            WHERE a.kayip_kisi_id = ?
            ORDER BY a.olusturma_tarihi DESC, a.id DESC
            """;

        try (
            Connection conn = Database.getConnection();

            PreparedStatement ps =
                conn.prepareStatement(sql)
        ) {

            ps.setInt(1, kayipKisiId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    bolgeler.add(
                        bolgeOlustur(rs)
                    );
                }
            }
        }

        return bolgeler;
    }

    // BOLGE GUNCELLEME

    public boolean guncelle(AramaBolgesi bolge)
            throws SQLException {

        bolgeyiDogrula(bolge);

        String sql = """
            UPDATE arama_bolgeleri SET

                bolge_adi = ?,
                kayip_kisi_id = ?,
                ekip_id = ?,
                kuzey = ?,
                guney = ?,
                dogu = ?,
                bati = ?,
                oncelik = ?,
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

            parametreleriAyarla(ps, bolge);

            ps.setInt(11, bolge.getId());

            sonuc = ps.executeUpdate() > 0;
        }

        if (sonuc) {

            LogService.guncelle(
                "ARAMA_BOLGESI",
                bolge.getId(),
                "Arama bölgesi güncellendi. "
                + "Durum: " + bolge.getDurum()
                + " | Öncelik: " + bolge.getOncelik()
            );
        }

        return sonuc;
    }

    // BOLGE SILME

    public boolean sil(int id)
            throws SQLException {

        String sql =
            "DELETE FROM arama_bolgeleri WHERE id = ?";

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
                "ARAMA_BOLGESI",
                id,
                "Arama bölgesi silindi."
            );
        }

        return sonuc;
    }

    // EKIP GOREVLENDIRME

    public boolean ekipAta(
            int bolgeId,
            Integer ekipId)
            throws SQLException {

        if (ekipId != null && ekipId <= 0) {

            throw new IllegalArgumentException(
                "Geçersiz ekip ID."
            );
        }

        String sql = """
            UPDATE arama_bolgeleri
            SET ekip_id = ?
            WHERE id = ?
            AND (? IS NOT NULL OR durum <> 'ARANIYOR')
            """;

        boolean sonuc;

        try (
            Connection conn = Database.getConnection();

            PreparedStatement ps =
                conn.prepareStatement(sql)
        ) {

            if (ekipId == null) {

                ps.setNull(1, Types.INTEGER);
                ps.setNull(3, Types.INTEGER);

            } else {

                ps.setInt(1, ekipId);
                ps.setInt(3, ekipId);
            }

            ps.setInt(2, bolgeId);

            sonuc = ps.executeUpdate() > 0;
        }

        if (sonuc) {

            String aciklama = ekipId == null

                ? "Bölgenin ekip görevlendirmesi kaldırıldı."

                : "Bölgeye ekip atandı. Ekip ID: "
                    + ekipId;

            LogService.gorevlendir(
                bolgeId,
                aciklama
            );
        }

        return sonuc;
    }

    // BOLGE DURUMUNU DEGISTIRME

    public boolean durumGuncelle(
            int id,
            String durum)
            throws SQLException {

        if (durum == null || !Set.of(
                "BEKLIYOR",
                "ARANIYOR",
                "TAMAMLANDI"
            ).contains(durum)) {

            throw new IllegalArgumentException(
                "Geçersiz bölge durumu."
            );
        }

        String sql = """
            UPDATE arama_bolgeleri
            SET durum = ?
            WHERE id = ?
            AND (? <> 'ARANIYOR' OR ekip_id IS NOT NULL)
            """;

        boolean sonuc;

        try (
            Connection conn = Database.getConnection();

            PreparedStatement ps =
                conn.prepareStatement(sql)
        ) {

            ps.setString(1, durum);
            ps.setInt(2, id);
            ps.setString(3, durum);

            sonuc = ps.executeUpdate() > 0;
        }

        if (sonuc) {

            LogService.durumDegistir(
                "ARAMA_BOLGESI",
                id,
                "Yeni bölge durumu: " + durum
            );
        }

        return sonuc;
    }

    // RESULTSET -> JAVA NESNESI

    private AramaBolgesi bolgeOlustur(
            ResultSet rs)
            throws SQLException {

        AramaBolgesi bolge =
            new AramaBolgesi();

        bolge.setId(
            rs.getInt("id")
        );

        bolge.setBolgeAdi(
            rs.getString("bolge_adi")
        );

        bolge.setKayipKisiId(
            rs.getInt("kayip_kisi_id")
        );

        bolge.setEkipId(
            rs.getObject("ekip_id", Integer.class)
        );

        bolge.setKayipKisiAdi(
            rs.getString("kayip_kisi_adi")
        );

        bolge.setEkipAdi(
            rs.getString("ekip_adi")
        );

        bolge.setKuzey(
            rs.getDouble("kuzey")
        );

        bolge.setGuney(
            rs.getDouble("guney")
        );

        bolge.setDogu(
            rs.getDouble("dogu")
        );

        bolge.setBati(
            rs.getDouble("bati")
        );

        bolge.setOncelik(
            rs.getString("oncelik")
        );

        bolge.setDurum(
            rs.getString("durum")
        );

        bolge.setAciklama(
            rs.getString("aciklama")
        );

        return bolge;
    }

    // SQL PARAMETRELERI

    private void parametreleriAyarla(
            PreparedStatement ps,
            AramaBolgesi bolge)
            throws SQLException {

        ps.setString(1, bolge.getBolgeAdi());

        ps.setInt(2, bolge.getKayipKisiId());

        if (bolge.getEkipId() == null) {

            ps.setNull(3, Types.INTEGER);

        } else {

            ps.setInt(3, bolge.getEkipId());
        }

        ps.setDouble(4, bolge.getKuzey());
        ps.setDouble(5, bolge.getGuney());
        ps.setDouble(6, bolge.getDogu());
        ps.setDouble(7, bolge.getBati());

        ps.setString(8, bolge.getOncelik());
        ps.setString(9, bolge.getDurum());
        ps.setString(10, bolge.getAciklama());
    }

    // VERI DOGRULAMA

    private void bolgeyiDogrula(
            AramaBolgesi bolge) {

        if (bolge == null) {

            throw new IllegalArgumentException(
                "Bölge boş olamaz."
            );
        }

        if (bolge.getBolgeAdi() == null
                || bolge.getBolgeAdi().isBlank()
                || bolge.getBolgeAdi().length() > 100) {

            throw new IllegalArgumentException(
                "Geçersiz bölge adı."
            );
        }

        if (bolge.getKayipKisiId() <= 0) {

            throw new IllegalArgumentException(
                "Kayıp kişi seçilmelidir."
            );
        }

        if (!bolge.koordinatlarGecerliMi()) {

            throw new IllegalArgumentException(
                "Bölge koordinatları geçersiz."
            );
        }

        if (bolge.getOncelik() == null
                || !Set.of(
                    "DUSUK",
                    "NORMAL",
                    "YUKSEK",
                    "KRITIK"
                ).contains(bolge.getOncelik())) {

            throw new IllegalArgumentException(
                "Geçersiz öncelik."
            );
        }

        if (bolge.getDurum() == null
                || !Set.of(
                    "BEKLIYOR",
                    "ARANIYOR",
                    "TAMAMLANDI"
                ).contains(bolge.getDurum())) {

            throw new IllegalArgumentException(
                "Geçersiz bölge durumu."
            );
        }

        if (bolge.getEkipId() != null
                && bolge.getEkipId() <= 0) {

            throw new IllegalArgumentException(
                "Geçersiz ekip ID."
            );
        }

        if ("ARANIYOR".equals(bolge.getDurum())
                && bolge.getEkipId() == null) {

            throw new IllegalArgumentException(
                "Aranan bölgeye ekip atanmalıdır."
            );
        }
    }
}
