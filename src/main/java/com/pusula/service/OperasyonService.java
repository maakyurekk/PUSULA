
package com.pusula.service;

import com.pusula.dao.*;
import com.pusula.model.*;

import java.sql.SQLException;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

public class OperasyonService {

    private final KayipKisiDAO kisiDAO =
        new KayipKisiDAO();

    private final AramaEkibiDAO ekipDAO =
        new AramaEkibiDAO();

    private final AramaBolgesiDAO bolgeDAO =
        new AramaBolgesiDAO();

    private final BulguDAO bulguDAO =
        new BulguDAO();

    public record OperasyonVerisi(

        List<KayipKisi> kisiler,

        List<AramaEkibi> ekipler,

        List<AramaBolgesi> bolgeler,

        List<Bulgu> bulgular

    ) {

        public long arananKisiSayisi() {

            return kisiler.stream()

                .filter(k ->
                    "ARANIYOR".equals(k.getDurum())
                )

                .count();
        }

        public long gorevdekiEkipSayisi() {

            return ekipler.stream()

                .filter(e ->
                    "GOREVDE".equals(e.getDurum())
                )

                .count();
        }

        public long hazirEkipSayisi() {

            return ekipler.stream()

                .filter(e ->
                    "HAZIR".equals(e.getDurum())
                )

                .count();
        }

        public int toplamPersonel() {

            return ekipler.stream()

                .mapToInt(
                    AramaEkibi::getPersonelSayisi
                )

                .sum();
        }

        public int gorevdekiPersonel() {

            return ekipler.stream()

                .filter(e ->
                    "GOREVDE".equals(e.getDurum())
                )

                .mapToInt(
                    AramaEkibi::getPersonelSayisi
                )

                .sum();
        }

        public long tamamlananBolgeSayisi() {

            return bolgeler.stream()

                .filter(b ->
                    "TAMAMLANDI".equals(b.getDurum())
                )

                .count();
        }

        public long aktifBolgeSayisi() {

            return bolgeler.stream()

                .filter(b ->
                    "ARANIYOR".equals(b.getDurum())
                )

                .count();
        }

        public double toplamAlan() {

            return bolgeler.stream()

                .mapToDouble(
                    AramaBolgesi::getAlanKm2
                )

                .sum();
        }

        public double tamamlananAlan() {

            return bolgeler.stream()

                .filter(b ->
                    "TAMAMLANDI".equals(b.getDurum())
                )

                .mapToDouble(
                    AramaBolgesi::getAlanKm2
                )

                .sum();
        }

        public double tamamlanmaOrani() {

            if (bolgeler.isEmpty()) {
                return 0;
            }

            return (double) tamamlananBolgeSayisi()
                / bolgeler.size();
        }

        public long kritikBulguSayisi() {

            return bulgular.stream()

                .filter(b ->
                    "KRITIK".equals(b.getOnem())
                )

                .count();
        }

        public long incelenmemisBulguSayisi() {

            return bulgular.stream()

                .filter(b ->
                    "INCELENMEDI".equals(b.getDurum())
                )

                .count();
        }
    }

    public OperasyonVerisi tumVerileriGetir()
            throws SQLException {

        return new OperasyonVerisi(

            List.copyOf(kisiDAO.listele()),

            List.copyOf(ekipDAO.listele()),

            List.copyOf(bolgeDAO.listele()),

            List.copyOf(bulguDAO.listele())
        );
    }

    public OperasyonVerisi filtrele(
            OperasyonVerisi veri,
            Integer kayipKisiId) {

        if (kayipKisiId == null) {
            return veri;
        }

        List<KayipKisi> kisiler =
            veri.kisiler().stream()

                .filter(k ->
                    k.getId() == kayipKisiId
                )

                .toList();

        List<AramaBolgesi> bolgeler =
            veri.bolgeler().stream()

                .filter(b ->
                    b.getKayipKisiId() == kayipKisiId
                )

                .toList();

        List<Bulgu> bulgular =
            veri.bulgular().stream()

                .filter(b ->
                    b.getKayipKisiId() == kayipKisiId
                )

                .toList();

        Set<Integer> ekipIdleri =
            bolgeler.stream()

                .map(AramaBolgesi::getEkipId)

                .filter(Objects::nonNull)

                .collect(Collectors.toSet());

        bulgular.stream()

            .map(Bulgu::getEkipId)

            .filter(Objects::nonNull)

            .forEach(ekipIdleri::add);

        List<AramaEkibi> ekipler =
            veri.ekipler().stream()

                .filter(e ->
                    ekipIdleri.contains(e.getId())
                )

                .toList();

        return new OperasyonVerisi(
            kisiler,
            ekipler,
            bolgeler,
            bulgular
        );
    }
}
