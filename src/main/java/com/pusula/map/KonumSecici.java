
package com.pusula.map;

import com.pusula.util.Tema;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;

import java.util.Locale;
import java.util.Optional;

public final class KonumSecici {

    private KonumSecici() {
    }

    public static Optional<MapCoordinate> sec(
            Window owner,
            MapCoordinate mevcutKonum) {

        Stage stage = new Stage();

        stage.setTitle("PUSULA - Konum Seçimi");
        stage.initModality(Modality.APPLICATION_MODAL);

        if (owner != null) {
            stage.initOwner(owner);
        }

        MapCoordinate[] secilen = {mevcutKonum};
        boolean[] onaylandi = {false};

        MapView mapView = new MapView();

        mapView.setCenter(39.0, 35.0);
        mapView.setZoom(6);
        HaritaBaglami baglam = HaritaBaglami.yukle();
        baglam.odakla(mapView);
        baglam.ciz(mapView);

        Label baslik = new Label("HARİTADAN KONUM SEÇ");

        baslik.setStyle(
            "-fx-font-size: 18px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: -pusula-vurgu;"
        );

        Label aciklama = new Label(
            "Haritayı hareket ettirin ve ilgili noktaya tıklayın."
        );

        aciklama.setStyle(
            "-fx-text-fill: -pusula-soluk;"
        );

        Label koordinatLabel = new Label(
            "Henüz konum seçilmedi."
        );

        koordinatLabel.setStyle(
            "-fx-text-fill: -pusula-vurgu;" +
            "-fx-font-family: Consolas;" +
            "-fx-font-size: 14px;"
        );

        Button onayButton = new Button(
            "Konumu onayla"
        );

        onayButton.getStyleClass().add(
            "primary-button"
        );

        onayButton.setDisable(true);

        Button iptalButton = new Button("İptal");

        iptalButton.getStyleClass().add(
            "tool-button"
        );

        Button artiButton = new Button("+");

        artiButton.getStyleClass().add(
            "tool-button"
        );

        Button eksiButton = new Button("-");

        eksiButton.getStyleClass().add(
            "tool-button"
        );

        artiButton.setOnAction(
            e -> mapView.zoomIn()
        );

        eksiButton.setOnAction(
            e -> mapView.zoomOut()
        );

        mapView.setOnCoordinateSelected(coordinate -> {

            secilen[0] = coordinate;

            baglam.ciz(mapView);

            mapView.addMarker(
                new MapMarker(
                    coordinate,
                    "Seçilen konum",
                    Color.web("#a66bea")
                )
            );

            koordinatLabel.setText(
                String.format(
                    Locale.US,
                    "Enlem: %.6f   Boylam: %.6f",
                    coordinate.getLatitude(),
                    coordinate.getLongitude()
                )
            );

            onayButton.setDisable(false);
        });

        if (mevcutKonum != null) {

            mapView.setCenter(
                mevcutKonum.getLatitude(),
                mevcutKonum.getLongitude()
            );

            mapView.setZoom(15);

            mapView.addMarker(
                new MapMarker(
                    mevcutKonum,
                    "Mevcut konum",
                    Color.web("#a66bea")
                )
            );

            koordinatLabel.setText(
                String.format(
                    Locale.US,
                    "Enlem: %.6f   Boylam: %.6f",
                    mevcutKonum.getLatitude(),
                    mevcutKonum.getLongitude()
                )
            );

            onayButton.setDisable(false);
        }

        onayButton.setOnAction(e -> {

            if (secilen[0] != null) {

                onaylandi[0] = true;
                stage.close();
            }
        });

        iptalButton.setOnAction(
            e -> stage.close()
        );

        VBox baslikPaneli = new VBox(
            6,
            baslik,
            aciklama
        );

        Region ustBosluk = new Region();

        HBox.setHgrow(
            ustBosluk,
            Priority.ALWAYS
        );

        HBox ustPanel = new HBox(
            10,
            baslikPaneli,
            ustBosluk,
            artiButton,
            eksiButton
        );

        ustPanel.setAlignment(Pos.CENTER_LEFT);
        ustPanel.setPadding(new Insets(15));

        ustPanel.setStyle(
            "-fx-background-color: -pusula-panel;"
        );

        Region altBosluk = new Region();

        HBox.setHgrow(
            altBosluk,
            Priority.ALWAYS
        );

        HBox altPanel = new HBox(
            12,
            koordinatLabel,
            altBosluk,
            iptalButton,
            onayButton
        );

        altPanel.setAlignment(Pos.CENTER_LEFT);
        altPanel.setPadding(new Insets(15));

        altPanel.setStyle(
            "-fx-background-color: -pusula-panel;"
        );

        BorderPane root = new BorderPane();

        root.setTop(ustPanel);
        root.setCenter(mapView);
        root.setBottom(altPanel);

        root.setStyle(
            "-fx-background-color: -pusula-zemin;"
        );

        Tema.uygula(root);
        var ekran = Tema.ekran(owner);
        Scene scene = new Scene(root, Math.min(1000, ekran.getWidth() - 40),
            Math.min(680, ekran.getHeight() - 70));

        var css = KonumSecici.class.getResource(
            "/css/dashboard.css"
        );

        if (css != null) {
            scene.getStylesheets().add(
                css.toExternalForm()
            );
        }

        stage.setScene(scene);

        stage.setMinWidth(700);
        stage.setMinHeight(500);

        stage.showAndWait();

        if (onaylandi[0]) {
            return Optional.ofNullable(secilen[0]);
        }

        return Optional.empty();
    }
}
