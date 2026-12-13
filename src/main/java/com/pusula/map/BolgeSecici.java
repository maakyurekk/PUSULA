
package com.pusula.map;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.stage.*;

import java.util.Optional;

public final class BolgeSecici {

    private BolgeSecici() {}

    public record Sonuc(
        MapCoordinate birinci,
        MapCoordinate ikinci
    ) {}

    public static Optional<Sonuc> sec(
            Window owner,
            MapCoordinate merkez,
            Sonuc mevcut) {

        Stage stage = new Stage();
        stage.setTitle("PUSULA - Arama Bölgesi Seçimi");
        stage.initModality(Modality.APPLICATION_MODAL);

        if (owner != null) {
            stage.initOwner(owner);
        }

        MapView map = new MapView();

        map.setCenter(39.0, 35.0);
        map.setZoom(6);

        if (merkez != null) {
            map.setCenter(
                merkez.getLatitude(),
                merkez.getLongitude()
            );
            map.setZoom(14);
        }

        MapCoordinate[] noktalar = new MapCoordinate[2];
        boolean[] onaylandi = {false};

        Label baslik = new Label(
            "ARAMA BÖLGESİ SEÇİMİ"
        );

        baslik.setStyle(
            "-fx-font-size: 18px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #d99546;"
        );

        Label bilgi = new Label(
            "Bölgenin ilk köşesine tıklayın."
        );

        bilgi.setStyle("-fx-text-fill: #dce1e6;");

        Button onay = new Button("Bölgeyi onayla");
        Button iptal = new Button("İptal");
        Button temizle = new Button("Yeniden seç");
        Button arti = new Button("+");
        Button eksi = new Button("-");

        onay.setDisable(true);
        onay.getStyleClass().add("primary-button");

        for (Button b : new Button[]{
                iptal, temizle, arti, eksi}) {
            b.getStyleClass().add("tool-button");
        }

        Runnable ciz = () -> {

            map.clearMarkers();
            map.clearSearchAreas();
            onay.setDisable(true);

            if (noktalar[0] == null) {
                bilgi.setText(
                    "Bölgenin ilk köşesine tıklayın."
                );
                return;
            }

            map.addMarker(new MapMarker(
                noktalar[0],
                "İlk köşe",
                Color.web("#d99546")
            ));

            if (noktalar[1] == null) {
                bilgi.setText(
                    "Şimdi karşı köşeye tıklayın."
                );
                return;
            }

            double kuzey = Math.max(
                noktalar[0].getLatitude(),
                noktalar[1].getLatitude()
            );

            double guney = Math.min(
                noktalar[0].getLatitude(),
                noktalar[1].getLatitude()
            );

            double dogu = Math.max(
                noktalar[0].getLongitude(),
                noktalar[1].getLongitude()
            );

            double bati = Math.min(
                noktalar[0].getLongitude(),
                noktalar[1].getLongitude()
            );

            if (kuzey <= guney ||
                dogu <= bati ||
                dogu - bati >= 180) {

                bilgi.setText(
                    "Geçersiz bölge. Yeniden seçin."
                );

                return;
            }

            map.addSearchArea(new SearchArea(
                "Seçilen arama bölgesi",
                new MapCoordinate(kuzey, bati),
                new MapCoordinate(guney, dogu)
            ));

            map.addMarker(new MapMarker(
                noktalar[1],
                "Karşı köşe",
                Color.web("#d99546")
            ));

            bilgi.setText(
                "Bölge seçildi. Onaylayabilirsiniz."
            );

            onay.setDisable(false);
        };

        map.setOnCoordinateSelected(coordinate -> {

            if (noktalar[0] == null ||
                noktalar[1] != null) {

                noktalar[0] = coordinate;
                noktalar[1] = null;

            } else {
                noktalar[1] = coordinate;
            }

            ciz.run();
        });

        if (mevcut != null) {
            noktalar[0] = mevcut.birinci();
            noktalar[1] = mevcut.ikinci();
            ciz.run();
        }

        temizle.setOnAction(e -> {
            noktalar[0] = null;
            noktalar[1] = null;
            ciz.run();
        });

        arti.setOnAction(e -> map.zoomIn());
        eksi.setOnAction(e -> map.zoomOut());

        iptal.setOnAction(e -> stage.close());

        onay.setOnAction(e -> {
            onaylandi[0] = true;
            stage.close();
        });

        Region bosluk = new Region();
        HBox.setHgrow(bosluk, Priority.ALWAYS);

        HBox ust = new HBox(
            12, baslik, bosluk, arti, eksi
        );

        ust.setAlignment(Pos.CENTER_LEFT);
        ust.setPadding(new Insets(15));
        ust.setStyle(
            "-fx-background-color: #20262d;"
        );

        Region altBosluk = new Region();
        HBox.setHgrow(altBosluk, Priority.ALWAYS);

        HBox alt = new HBox(
            10, bilgi, altBosluk,
            temizle, iptal, onay
        );

        alt.setAlignment(Pos.CENTER_LEFT);
        alt.setPadding(new Insets(15));
        alt.setStyle(
            "-fx-background-color: #20262d;"
        );

        BorderPane root = new BorderPane();

        root.setTop(ust);
        root.setCenter(map);
        root.setBottom(alt);

        root.setStyle(
            "-fx-background-color: #181d23;"
        );

        Scene scene = new Scene(root, 1100, 700);

        var css = BolgeSecici.class.getResource(
            "/css/dashboard.css"
        );

        if (css != null) {
            scene.getStylesheets().add(
                css.toExternalForm()
            );
        }

        stage.setScene(scene);
        stage.setMinWidth(800);
        stage.setMinHeight(500);

        stage.showAndWait();

        if (onaylandi[0] &&
            noktalar[0] != null &&
            noktalar[1] != null) {

            return Optional.of(new Sonuc(
                noktalar[0], noktalar[1]
            ));
        }

        return Optional.empty();
    }
}
