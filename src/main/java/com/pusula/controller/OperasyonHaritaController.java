
package com.pusula.controller;

import com.pusula.map.*;
import com.pusula.model.*;
import com.pusula.service.OperasyonService;
import com.pusula.service.OperasyonService.OperasyonVerisi;

import javafx.application.Platform;
import javafx.concurrent.Task;

import javafx.geometry.Insets;

import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;

import java.util.List;
import java.util.Locale;
import java.util.Objects;

public class OperasyonHaritaController {

    private final MapView mapView;

    private final OperasyonService service =
        new OperasyonService();

    private OperasyonVerisi tumVeriler;

    private final VBox panel = new VBox(10);

    private final HBox istatistikPaneli =
        new HBox(10);

    private final ComboBox<KisiSecenegi> kisiCombo =
        new ComboBox<>();

    private final CheckBox kisiCheck =
        new CheckBox("Kayıp kişiler");

    private final CheckBox ekipCheck =
        new CheckBox("Arama ekipleri");

    private final CheckBox bolgeCheck =
        new CheckBox("Arama bölgeleri");

    private final CheckBox bulguCheck =
        new CheckBox("Bulgu noktaları");

    private final Label kisiLabel = new Label("0");

    private final Label ekipLabel = new Label("0");

    private final Label personelLabel = new Label("0");

    private final Label bulguLabel = new Label("0");

    private final Label ilerlemeLabel =
        new Label("%0");

    private final Label bolgeLabel =
        new Label("0 / 0 bölge");

    private final Label alanLabel =
        new Label("0 km²");

    private final Label kritikLabel =
        new Label("Kritik bulgu: 0");

    private final Label durumLabel =
        new Label("Veriler henüz yüklenmedi.");

    private final ProgressBar ilerlemeBar =
        new ProgressBar(0);

    private final Button yenileButton =
        new Button("Verileri yenile");

    private final Button gosterButton =
        new Button("Katmanları göster");

    private Task<OperasyonVerisi> aktifTask;

    private boolean yukleniyor;

    private boolean kapali;

    private record KisiSecenegi(
        Integer id,
        String ad
    ) {

        @Override
        public String toString() {
            return ad;
        }
    }

    public OperasyonHaritaController(
            MapView mapView) {

        this.mapView = mapView;

        panelOlustur();

        istatistikleriOlustur();
    }

    private void panelOlustur() {

        panel.getStyleClass().add(
            "operasyon-panel"
        );

        panel.setPadding(new Insets(12));

        Label baslik =
            new Label("OPERASYON FİLTRESİ");

        baslik.getStyleClass().add(
            "section-title"
        );

        kisiCombo.setMaxWidth(Double.MAX_VALUE);

        kisiCombo.getItems().add(
            new KisiSecenegi(
                null, "Tüm operasyonlar"
            )
        );

        kisiCombo.getSelectionModel().selectFirst();

        kisiCombo.setOnAction(e -> {

            if (!yukleniyor) {
                haritayiGuncelle();
            }
        });

        Label katmanBaslik =
            new Label("HARİTA KATMANLARI");

        katmanBaslik.getStyleClass().add(
            "section-title"
        );

        katmanAyarla(kisiCheck, "#e65c5c");
        katmanAyarla(ekipCheck, "#579bdf");
        katmanAyarla(bolgeCheck, "#55b881");
        katmanAyarla(bulguCheck, "#e4c454");

        yenileButton.setMaxWidth(Double.MAX_VALUE);

        yenileButton.getStyleClass().add(
            "primary-button"
        );

        yenileButton.setOnAction(
            e -> verileriYenile()
        );

        gosterButton.setMaxWidth(Double.MAX_VALUE);

        gosterButton.getStyleClass().add(
            "tool-button"
        );

        gosterButton.setOnAction(
            e -> haritayiGuncelle()
        );

        Label ilerlemeBaslik =
            new Label("ARAMA İLERLEMESİ");

        ilerlemeBaslik.getStyleClass().add(
            "section-title"
        );

        ilerlemeLabel.getStyleClass().add(
            "operasyon-ilerleme"
        );

        ilerlemeBar.setMaxWidth(Double.MAX_VALUE);

        ilerlemeBar.setPrefHeight(8);

        bolgeLabel.getStyleClass().add(
            "muted-label"
        );

        alanLabel.getStyleClass().add(
            "muted-label"
        );

        kritikLabel.setStyle(
            "-fx-text-fill: #e4c454;"
        );

        durumLabel.setWrapText(true);

        durumLabel.getStyleClass().add(
            "muted-label"
        );

        panel.getChildren().addAll(

            baslik,

            kisiCombo,

            new Separator(),

            katmanBaslik,

            kisiCheck,

            ekipCheck,

            bolgeCheck,

            bulguCheck,

            gosterButton,

            yenileButton,

            new Separator(),

            ilerlemeBaslik,

            ilerlemeLabel,

            ilerlemeBar,

            bolgeLabel,

            alanLabel,

            kritikLabel,

            durumLabel
        );
    }

    private void katmanAyarla(
            CheckBox check,
            String renk) {

        check.setSelected(true);

        check.setStyle(
            "-fx-text-fill: " + renk + ";"
        );

        check.setOnAction(
            e -> haritayiGuncelle()
        );
    }

    private void istatistikleriOlustur() {

        istatistikPaneli.setPadding(
            new Insets(10)
        );

        istatistikPaneli.getStyleClass().add(
            "operasyon-istatistikler"
        );

        istatistikPaneli.getChildren().addAll(

            istatistikKutusu(
                "ARANAN KİŞİ",
                kisiLabel,
                "#e65c5c"
            ),

            istatistikKutusu(
                "GÖREVDEKİ EKİP",
                ekipLabel,
                "#579bdf"
            ),

            istatistikKutusu(
                "GÖREVDEKİ PERSONEL",
                personelLabel,
                "#e1e5e9"
            ),

            istatistikKutusu(
                "TOPLAM BULGU",
                bulguLabel,
                "#e4c454"
            )
        );
    }

    private VBox istatistikKutusu(
            String baslik,
            Label deger,
            String renk) {

        VBox kutu = new VBox(6);

        kutu.setPadding(new Insets(12));

        kutu.setMaxWidth(Double.MAX_VALUE);

        kutu.getStyleClass().add(
            "operasyon-stat"
        );

        Label baslikLabel =
            new Label(baslik);

        baslikLabel.getStyleClass().add(
            "muted-label"
        );

        deger.setStyle(

            "-fx-font-size: 26px;"

            + "-fx-font-weight: bold;"

            + "-fx-text-fill: " + renk + ";"
        );

        kutu.getChildren().addAll(
            baslikLabel, deger
        );

        HBox.setHgrow(
            kutu, Priority.ALWAYS
        );

        return kutu;
    }

    // ASENKRON VERI TABANI YUKLEME

    public void verileriYenile() {

        if (kapali || yukleniyor) {
            return;
        }

        yukleniyor = true;

        yenileButton.setDisable(true);

        gosterButton.setDisable(true);

        durumLabel.setText(
            "Operasyon verileri yükleniyor..."
        );

        KisiSecenegi secili =
            kisiCombo.getValue();

        Integer oncekiId = secili == null

            ? null

            : secili.id();

        Task<OperasyonVerisi> task =
            new Task<>() {

                @Override
                protected OperasyonVerisi call()
                        throws Exception {

                    return service
                        .tumVerileriGetir();
                }
            };

        aktifTask = task;

        task.setOnSucceeded(e -> {

            if (kapali) {
                return;
            }

            tumVeriler = task.getValue();

            kisiSecenekleriniYukle(oncekiId);

            yukleniyor = false;

            yenileButton.setDisable(false);

            gosterButton.setDisable(false);

            aktifTask = null;

            haritayiGuncelle();

            durumLabel.setText(
                "Operasyon verileri güncellendi."
            );
        });

        task.setOnFailed(e -> {

            if (kapali) {
                return;
            }

            yukleniyor = false;

            yenileButton.setDisable(false);

            gosterButton.setDisable(false);

            aktifTask = null;

            durumLabel.setText(
                "Veri tabanı bağlantısı veya sorgu hatası."
            );

            if (task.getException() != null) {

                task.getException()
                    .printStackTrace();
            }
        });

        Thread thread = new Thread(
            task, "pusula-operasyon-loader"
        );

        thread.setDaemon(true);

        thread.start();
    }

    private void kisiSecenekleriniYukle(
            Integer oncekiId) {

        kisiCombo.getItems().clear();

        kisiCombo.getItems().add(

            new KisiSecenegi(
                null, "Tüm operasyonlar"
            )
        );

        for (KayipKisi kisi :
                tumVeriler.kisiler()) {

            kisiCombo.getItems().add(

                new KisiSecenegi(
                    kisi.getId(),
                    kisi.getTamAd()
                )
            );
        }

        for (KisiSecenegi secenek :
                kisiCombo.getItems()) {

            if (Objects.equals(
                    secenek.id(), oncekiId)) {

                kisiCombo.setValue(secenek);

                return;
            }
        }

        kisiCombo.getSelectionModel()
            .selectFirst();
    }

    // HARITA KATMANLARI

    public void haritayiGuncelle() {

        if (kapali || tumVeriler == null
                || yukleniyor) {

            return;
        }

        KisiSecenegi secili =
            kisiCombo.getValue();

        Integer kisiId = secili == null

            ? null

            : secili.id();

        OperasyonVerisi veri =
            service.filtrele(
                tumVeriler, kisiId
            );

        mapView.clearMarkers();

        mapView.clearSearchAreas();

        if (bolgeCheck.isSelected()) {

            bolgeleriGoster(
                veri.bolgeler()
            );
        }

        if (kisiCheck.isSelected()) {

            kisileriGoster(
                veri.kisiler()
            );
        }

        if (ekipCheck.isSelected()) {

            ekipleriGoster(
                veri.ekipler()
            );
        }

        if (bulguCheck.isSelected()) {

            bulgulariGoster(
                veri.bulgular()
            );
        }

        istatistikleriGuncelle(veri);

        mapView.drawMap();
    }

    private void kisileriGoster(
            List<KayipKisi> kisiler) {

        for (KayipKisi kisi : kisiler) {

            Color renk =
                "BULUNDU".equals(kisi.getDurum())

                ? Color.web("#55b881")

                : Color.web("#e65c5c");

            mapView.addMarker(

                new MapMarker(

                    new MapCoordinate(
                        kisi.getEnlem(),
                        kisi.getBoylam()
                    ),

                    kisi.getTamAd(),

                    renk
                )
            );
        }
    }

    private void ekipleriGoster(
            List<AramaEkibi> ekipler) {

        for (AramaEkibi ekip : ekipler) {

            if (!ekip.konumuVarMi()) {
                continue;
            }

            mapView.addMarker(

                new MapMarker(

                    new MapCoordinate(
                        ekip.getEnlem(),
                        ekip.getBoylam()
                    ),

                    ekip.getEkipAdi(),

                    Color.web("#579bdf")
                )
            );
        }
    }

    private void bolgeleriGoster(
            List<AramaBolgesi> bolgeler) {

        for (AramaBolgesi bolge : bolgeler) {

            SearchArea area = new SearchArea(

                bolge.getBolgeAdi(),

                new MapCoordinate(
                    bolge.getKuzey(),
                    bolge.getBati()
                ),

                new MapCoordinate(
                    bolge.getGuney(),
                    bolge.getDogu()
                )
            );

            area.setStatus(
                bolge.getDurum()
            );

            mapView.addSearchArea(area);
        }
    }

    private void bulgulariGoster(
            List<Bulgu> bulgular) {

        for (Bulgu bulgu : bulgular) {

            mapView.addMarker(

                new MapMarker(

                    new MapCoordinate(
                        bulgu.getEnlem(),
                        bulgu.getBoylam()
                    ),

                    bulgu.getBaslik(),

                    Color.web("#e4c454")
                )
            );
        }
    }

    // OPERASYON ISTATISTIKLERI

    private void istatistikleriGuncelle(
            OperasyonVerisi veri) {

        kisiLabel.setText(
            String.valueOf(
                veri.arananKisiSayisi()
            )
        );

        ekipLabel.setText(
            String.valueOf(
                veri.gorevdekiEkipSayisi()
            )
        );

        personelLabel.setText(
            String.valueOf(
                veri.gorevdekiPersonel()
            )
        );

        bulguLabel.setText(
            String.valueOf(
                veri.bulgular().size()
            )
        );

        double oran =
            veri.tamamlanmaOrani();

        ilerlemeBar.setProgress(oran);

        ilerlemeLabel.setText(

            String.format(
                Locale.US,
                "%%%.0f",
                oran * 100
            )
        );

        bolgeLabel.setText(

            veri.tamamlananBolgeSayisi()

            + " / "

            + veri.bolgeler().size()

            + " bölge tamamlandı"
        );

        alanLabel.setText(

            String.format(

                Locale.forLanguageTag("tr-TR"),

                "Toplam sektör alanı: %.2f km²",

                veri.toplamAlan()
            )
        );

        kritikLabel.setText(

            "Kritik bulgu: "

            + veri.kritikBulguSayisi()
        );
    }

    public VBox getPanel() {
        return panel;
    }

    public HBox getIstatistikPaneli() {
        return istatistikPaneli;
    }

    public void kapat() {

        kapali = true;

        if (aktifTask != null) {

            aktifTask.cancel();

            aktifTask = null;
        }
    }
}
