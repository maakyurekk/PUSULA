package com.pusula.map;

import com.pusula.service.OperasyonService;
import javafx.scene.control.Alert;
import javafx.scene.paint.Color;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

final class HaritaBaglami {
    private final List<MapMarker> markers = new ArrayList<>();
    private final List<SearchArea> areas = new ArrayList<>();
    private MapCoordinate merkez;

    static HaritaBaglami yukle() {
        HaritaBaglami b = new HaritaBaglami();
        try {
            var veri = new OperasyonService().tumVerileriGetir();
            for (var k : veri.kisiler()) {
                var c = new MapCoordinate(k.getEnlem(), k.getBoylam());
                b.markers.add(new MapMarker(c, k.getTamAd(), Color.web(
                    "BULUNDU".equals(k.getDurum()) ? "#55b881" : "#e65c5c")));
                if (b.merkez == null && "ARANIYOR".equals(k.getDurum())) b.merkez = c;
            }
            for (var e : veri.ekipler()) {
                if (e.konumuVarMi()) b.markers.add(new MapMarker(
                    new MapCoordinate(e.getEnlem(), e.getBoylam()), e.getEkipAdi(), Color.web("#579bdf")));
            }
            for (var a : veri.bolgeler()) {
                var area = new SearchArea(a.getBolgeAdi(),
                    new MapCoordinate(a.getKuzey(), a.getBati()),
                    new MapCoordinate(a.getGuney(), a.getDogu()));
                area.setVertices(PolygonGeometry.decode(a.getPolygon()));
            area.setStatus(a.getDurum());
                b.areas.add(area);
            }
            for (var f : veri.bulgular()) b.markers.add(new MapMarker(
                new MapCoordinate(f.getEnlem(), f.getBoylam()), f.getBaslik(), Color.web("#e4c454")));
            if (b.merkez == null && !b.markers.isEmpty()) b.merkez = b.markers.get(0).getCoordinate();
            if (b.merkez == null && !b.areas.isEmpty()) b.merkez = b.areas.get(0).getCenter();
        } catch (SQLException ex) {
            new Alert(Alert.AlertType.WARNING, "Mevcut operasyon verileri yüklenemedi. Konum seçimi yine kullanılabilir.").showAndWait();
        }
        return b;
    }

    void ciz(MapView map) {
        map.clearAll();
        areas.forEach(map::addSearchArea);
        markers.forEach(map::addMarker);
    }

    void odakla(MapView map) {
        if (merkez != null) {
            map.setCenter(merkez.getLatitude(), merkez.getLongitude());
            map.setZoom(14);
        }
    }
}
