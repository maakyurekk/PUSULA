package com.pusula.util;

import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Window;

/** Uzun notlar ve adlar satıra sığmadığında metni kaybetmeden alt satıra geçirir. */
public final class DetayPenceresi {
    private final Dialog<ButtonType> dialog = new Dialog<>();
    private final VBox satirlar = new VBox();

    public DetayPenceresi(Window sahip, String baslik) {
        dialog.initOwner(sahip);
        dialog.setTitle("PUSULA");
        dialog.setHeaderText(baslik);
        DialogPane panel = dialog.getDialogPane();
        panel.getButtonTypes().add(new ButtonType("Kapat", ButtonBar.ButtonData.CANCEL_CLOSE));
        Tema.pencere(panel);
        panel.getStyleClass().add("info-dialog");
        ScrollPane icerik = new ScrollPane(satirlar);
        icerik.setFitToWidth(true);
        icerik.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        icerik.setMinHeight(80);
        icerik.setFocusTraversable(false);
        panel.setContent(icerik);
        panel.setPrefWidth(Math.min(560, Tema.ekran(sahip).getWidth() - 42));
    }

    public DetayPenceresi satir(String ad, Object deger) {
        Label etiket = new Label(ad);
        etiket.getStyleClass().add("info-key");
        etiket.setWrapText(true);
        etiket.setMinWidth(152);
        etiket.setPrefWidth(152);
        Label metin = new Label(deger == null || deger.toString().isBlank()
            ? "Belirtilmedi" : deger.toString());
        metin.setWrapText(true);
        metin.setMinWidth(0);
        metin.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(metin, Priority.ALWAYS);
        HBox satir = new HBox(15, etiket, metin);
        satir.getStyleClass().add("info-row");
        satirlar.getChildren().add(satir);
        return this;
    }

    public void goster() {
        DialogPane panel = dialog.getDialogPane();
        panel.applyCss();
        double azami = Tema.ekran(dialog.getOwner()).getHeight() - 85;
        ScrollPane icerik = (ScrollPane) panel.getContent();
        icerik.setPrefViewportHeight(Math.ceil(satirlar.prefHeight(panel.getPrefWidth() - 16)) + 2);
        panel.setPrefHeight(Math.min(azami, Math.ceil(panel.prefHeight(panel.getPrefWidth())) + 2));
        dialog.showAndWait();
    }
}
