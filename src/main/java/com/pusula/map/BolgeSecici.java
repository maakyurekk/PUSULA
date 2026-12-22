
package com.pusula.map;

import com.pusula.util.Tema;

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
        MapCoordinate ikinci, java.util.List<MapCoordinate> vertices
    ) {
        public Sonuc(MapCoordinate a, MapCoordinate b){this(a,b,java.util.List.of());}
        public static Sonuc polygon(java.util.List<MapCoordinate> p){return new Sonuc(new MapCoordinate(p.stream().mapToDouble(MapCoordinate::getLatitude).max().orElseThrow(),p.stream().mapToDouble(MapCoordinate::getLongitude).min().orElseThrow()),new MapCoordinate(p.stream().mapToDouble(MapCoordinate::getLatitude).min().orElseThrow(),p.stream().mapToDouble(MapCoordinate::getLongitude).max().orElseThrow()),java.util.List.copyOf(p));}
    }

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
        HaritaBaglami baglam = HaritaBaglami.yukle();
        baglam.odakla(map);
        baglam.ciz(map);

        if (merkez != null) {
            map.setCenter(
                merkez.getLatitude(),
                merkez.getLongitude()
            );
            map.setZoom(14);
        }

        var noktalar = new java.util.ArrayList<MapCoordinate>();
        CheckBox polygon = new CheckBox("Çokgen çizimi"); polygon.setSelected(true); polygon.setStyle("-fx-text-fill:white;");
        Button geri = new Button("Geri al");
        boolean[] onaylandi = {false};

        Label baslik = new Label(
            "ARAMA BÖLGESİ SEÇİMİ"
        );

        baslik.setStyle(
            "-fx-font-size: 18px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: -pusula-vurgu;"
        );

        Label bilgi = new Label(
            "Köşe noktalarını seçin."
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
            baglam.ciz(map); onay.setDisable(true);
            for(int i=0;i<noktalar.size();i++) map.addMarker(new MapMarker(noktalar.get(i),""+(i+1),Color.web("#a66bea")));
            if(noktalar.size()<2){bilgi.setText("Köşe noktalarını seçin.");return;}
            Sonuc r=Sonuc.polygon(noktalar);
            SearchArea a=new SearchArea("Yeni bölge",r.birinci(),r.ikinci());
            if(polygon.isSelected()) a.setVertices(noktalar);
            map.addSearchArea(a);
            boolean valid=polygon.isSelected()?PolygonGeometry.valid(noktalar):r.birinci().getLatitude()>r.ikinci().getLatitude()&&r.ikinci().getLongitude()>r.birinci().getLongitude()&&r.ikinci().getLongitude()-r.birinci().getLongitude()<180;
            onay.setDisable(!valid);
            bilgi.setText(polygon.isSelected()?String.format(java.util.Locale.US,"%d nokta | %.3f km² | %.2f km%s",noktalar.size(),PolygonGeometry.area(noktalar),PolygonGeometry.perimeter(noktalar),valid?"":" (geçersiz/eksik)"):"Dikdörtgen seçimi");
        };
        map.setOnCoordinateSelected(c->{if(!polygon.isSelected()&&noktalar.size()==2)noktalar.clear();noktalar.add(c);ciz.run();});
        if(mevcut!=null){polygon.setSelected(!mevcut.vertices().isEmpty());if(polygon.isSelected())noktalar.addAll(mevcut.vertices());else {noktalar.add(mevcut.birinci());noktalar.add(mevcut.ikinci());}ciz.run();}
        polygon.setOnAction(e->{noktalar.clear();ciz.run();});
        geri.setOnAction(e->{if(!noktalar.isEmpty())noktalar.remove(noktalar.size()-1);ciz.run();});
        temizle.setOnAction(e->{noktalar.clear();ciz.run();});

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
            12, baslik, polygon, bosluk, arti, eksi
        );

        ust.setAlignment(Pos.CENTER_LEFT);
        ust.setPadding(new Insets(15));
        ust.setStyle(
            "-fx-background-color: -pusula-panel;"
        );

        Region altBosluk = new Region();
        HBox.setHgrow(altBosluk, Priority.ALWAYS);

        HBox alt = new HBox(
            10, bilgi, altBosluk,
            geri, temizle, iptal, onay
        );

        alt.setAlignment(Pos.CENTER_LEFT);
        alt.setPadding(new Insets(15));
        alt.setStyle(
            "-fx-background-color: -pusula-panel;"
        );

        BorderPane root = new BorderPane();

        root.setTop(ust);
        root.setCenter(map);
        root.setBottom(alt);

        root.setStyle(
            "-fx-background-color: -pusula-zemin;"
        );

        Tema.uygula(root);
        var ekran = Tema.ekran(owner);
        Scene scene = new Scene(root, Math.min(1100, ekran.getWidth() - 40),
            Math.min(700, ekran.getHeight() - 70));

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

        if(onaylandi[0]) return Optional.of(polygon.isSelected()?Sonuc.polygon(noktalar):new Sonuc(noktalar.get(0),noktalar.get(1)));
        return Optional.empty();
    }
}
