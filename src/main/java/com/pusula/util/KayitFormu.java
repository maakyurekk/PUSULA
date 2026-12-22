package com.pusula.util;

import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.SVGPath;
import javafx.stage.StageStyle;
import javafx.stage.Window;
import javafx.util.converter.LocalDateStringConverter;
import java.time.format.DateTimeFormatter;

/** Kayıt ekranlarının düzeni. Alanları doğrulama ve kaydetme işlemleri ilgili controller'da kalır. */
public final class KayitFormu {
    public enum Tur {
        EKIP("ARAMA EKİPLERİ", "Yeni arama ekibi", "Arama ekibini düzenle", "Ekibi oluştur",
            "M12 8 A4 4 0 1 1 4 8 A4 4 0 1 1 12 8 Z M1 21 V20 Q1 15 8 15 Q15 15 15 20 V21 M16 4 Q22 8 16 12 M18 15 Q23 16 23 21"),
        KISI("KAYIP KİŞİLER", "Yeni kayıp kişi", "Kişi kaydını düzenle", "Kişiyi kaydet",
            "M16 7 A4 4 0 1 1 8 7 A4 4 0 1 1 16 7 Z M4 21 Q4 14 12 14 Q20 14 20 21"),
        BOLGE("ARAMA BÖLGELERİ", "Yeni arama bölgesi", "Arama bölgesini düzenle", "Bölgeyi oluştur",
            "M2 8 L13 2 L22 8 L18 21 L6 21 Z M8 12 L11 15 L16 9"),
        BULGU("BULGU KAYITLARI", "Yeni bulgu", "Bulgu kaydını düzenle", "Bulguyu kaydet",
            "M18 10 A8 8 0 1 1 2 10 A8 8 0 1 1 18 10 Z M16 16 L22 22");

        final String grup, yeni, duzenle, eylem, simge;
        Tur(String grup, String yeni, String duzenle, String eylem, String simge) {
            this.grup = grup;
            this.yeni = yeni;
            this.duzenle = duzenle;
            this.eylem = eylem;
            this.simge = simge;
        }
    }

    private final Dialog<ButtonType> dialog = new Dialog<>();
    private final DialogPane panel = dialog.getDialogPane();
    private final VBox alanlar = new VBox(15);
    private final ScrollPane icerik = new ScrollPane(alanlar);
    private final Label hata = new Label();
    private final ButtonType kaydet;
    private final ButtonType iptal = new ButtonType("İptal", ButtonBar.ButtonData.CANCEL_CLOSE);
    private final double genislik;
    private final double azamiYukseklik;
    private double ofsetX, ofsetY;

    public KayitFormu(Window sahip, Tur tur, boolean duzenleme) {
        String baslik = duzenleme ? tur.duzenle : tur.yeni;
        dialog.setTitle("PUSULA · " + baslik);
        dialog.initOwner(sahip);
        dialog.initStyle(StageStyle.TRANSPARENT);
        panel.getScene().setFill(Color.TRANSPARENT);
        panel.getStyleClass().add("entry-dialog");
        kaydet = new ButtonType(duzenleme ? "Değişiklikleri kaydet" : tur.eylem, ButtonBar.ButtonData.OK_DONE);
        panel.getButtonTypes().setAll(iptal, kaydet);
        Tema.pencere(panel);
        kaydetDugmesi().getStyleClass().add("save-action");
        kaydetDugmesi().setGraphic(simge("M1 7 L5 11 L14 2"));
        panel.setHeader(ustPanel(tur, baslik));
        if (panel.lookup(".button-bar") instanceof ButtonBar alt) {
            alt.setButtonOrder("L+CO");
            Label ipucu = new Label("*  Zorunlu alan");
            ipucu.getStyleClass().add("form-hint");
            ButtonBar.setButtonData(ipucu, ButtonBar.ButtonData.LEFT);
            ButtonBar.setButtonUniformSize(ipucu, false);
            alt.getButtons().add(0, ipucu);
            ButtonBar.setButtonUniformSize(panel.lookupButton(iptal), false);
        }
        var ekran = Tema.ekran(sahip);
        genislik = Math.min(tur == Tur.KISI || tur == Tur.BULGU ? 768 : 680, ekran.getWidth() - 30);
        azamiYukseklik = ekran.getHeight() - 40;
        alanlar.getStyleClass().add("entry-grid");
        icerik.getStyleClass().add("entry-scroll");
        icerik.setFitToWidth(true);
        icerik.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        icerik.setMinHeight(60);
        icerik.setFocusTraversable(false);
        hata.getStyleClass().add("form-error");
        hata.setWrapText(true);
        hata.setMaxWidth(Double.MAX_VALUE);
        hata.visibleProperty().bind(hata.textProperty().isNotEmpty());
        hata.managedProperty().bind(hata.visibleProperty());
        VBox govde = new VBox(icerik, hata);
        govde.getStyleClass().add("entry-body");
        VBox.setVgrow(icerik, Priority.ALWAYS);
        panel.setContent(govde);
    }

    private HBox ustPanel(Tur tur, String baslik) {
        StackPane rozet = new StackPane(simge(tur.simge));
        rozet.getStyleClass().add("form-badge");
        Label grup = new Label(tur.grup);
        grup.getStyleClass().add("form-section");
        Label ad = new Label(baslik);
        ad.getStyleClass().add("form-title");
        VBox metin = new VBox(2, grup, ad);
        HBox.setHgrow(metin, Priority.ALWAYS);
        Button kapat = new Button();
        kapat.setGraphic(simge("M1 1 L13 13 M1 13 L13 1"));
        kapat.setAccessibleText("Kapat");
        kapat.setTooltip(new Tooltip("Kapat (Esc)"));
        kapat.getStyleClass().add("close-action");
        kapat.setOnAction(e -> dialog.close());
        HBox ust = new HBox(14, rozet, metin, kapat);
        ust.setAlignment(Pos.CENTER_LEFT);
        ust.getStyleClass().add("form-heading");
        ust.setOnMousePressed(e -> {
            ofsetX = e.getScreenX() - dialog.getX();
            ofsetY = e.getScreenY() - dialog.getY();
        });
        ust.setOnMouseDragged(e -> {
            if (!e.isPrimaryButtonDown()) return;
            dialog.setX(e.getScreenX() - ofsetX);
            dialog.setY(e.getScreenY() - ofsetY);
        });
        return ust;
    }

    private static SVGPath simge(String cizim) {
        SVGPath simge = new SVGPath();
        simge.getStyleClass().add("form-icon");
        simge.setContent(cizim);
        simge.setMouseTransparent(true);
        return simge;
    }

    public static VBox alan(String ad, Region kontrol) {
        boolean gerekli = ad.endsWith("*");
        String metin = gerekli ? ad.substring(0, ad.length() - 1).trim() : ad;
        Label etiket = new Label(metin);
        etiket.setLabelFor(kontrol);
        etiket.getStyleClass().add("field-name");
        if (gerekli) {
            Label yildiz = new Label("*");
            yildiz.getStyleClass().add("field-required");
            etiket.setGraphic(yildiz);
            etiket.setContentDisplay(ContentDisplay.RIGHT);
        }
        kontrol.setAccessibleText(metin + (gerekli ? ", zorunlu" : ""));
        kontrol.setMinWidth(0);
        kontrol.setMaxWidth(Double.MAX_VALUE);
        if (kontrol instanceof DatePicker tarih) {
            var bicim = DateTimeFormatter.ofPattern("dd.MM.uuuu");
            tarih.setConverter(new LocalDateStringConverter(bicim, bicim));
            tarih.setPromptText("GG.AA.YYYY");
        }
        if (kontrol instanceof TextArea not) not.setPrefRowCount(2);
        VBox grup = new VBox(6, etiket, kontrol);
        grup.setMinWidth(0);
        return grup;
    }

    public void satir(Region... hucreler) {
        GridPane satir = new GridPane();
        satir.setHgap(18);
        for (int i = 0; i < hucreler.length; i++) {
            ColumnConstraints sutun = new ColumnConstraints();
            sutun.setPercentWidth(100.0 / hucreler.length);
            satir.getColumnConstraints().add(sutun);
            satir.add(hucreler[i], i, 0);
        }
        alanlar.getChildren().add(satir);
    }

    public void konum(String metin, Label bilgi, Button sec, Button... kaldir) {
        SVGPath isaret = simge("M16 7 C16 13 9 20 9 20 C9 20 2 13 2 7 A7 7 0 1 1 16 7 Z M11.5 7 A2.5 2.5 0 1 1 6.5 7 A2.5 2.5 0 1 1 11.5 7 Z");
        Label ad = new Label(metin);
        ad.getStyleClass().add("field-name");
        ad.setLabelFor(sec);
        bilgi.getStyleClass().add("location-info");
        VBox etiket = new VBox(3, ad, bilgi);
        etiket.setMinWidth(0);
        HBox.setHgrow(etiket, Priority.ALWAYS);
        HBox kart = new HBox(12, isaret, etiket);
        kart.getStyleClass().add("location-card");
        kart.setAlignment(Pos.CENTER_LEFT);
        for (Button b : kaldir) {
            b.visibleProperty().bind(b.disabledProperty().not());
            b.managedProperty().bind(b.visibleProperty());
            b.getStyleClass().add("remove-location");
            kart.getChildren().add(b);
        }
        sec.getStyleClass().setAll("button", "map-action");
        sec.setMinWidth(Region.USE_PREF_SIZE);
        sec.setMaxWidth(Region.USE_PREF_SIZE);
        kart.getChildren().add(sec);
        alanlar.getChildren().add(kart);
    }

    public Window pencere() { return panel.getScene().getWindow(); }
    public Button kaydetDugmesi() { return (Button) panel.lookupButton(kaydet); }
    public Label hata() { return hata; }

    public boolean goster() {
        panel.setPrefWidth(genislik);
        panel.applyCss();
        double yukseklik = Math.ceil(alanlar.prefHeight(genislik - 4)) + 2;
        icerik.setPrefViewportHeight(yukseklik);
        panel.setPrefHeight(Math.min(azamiYukseklik, Math.ceil(panel.prefHeight(genislik)) + 2));
        dialog.setOnShown(e -> {
            Node ilk = alanlar.lookup(".text-field");
            if (ilk != null) ilk.requestFocus();
        });
        return dialog.showAndWait().orElse(iptal) == kaydet;
    }
}
