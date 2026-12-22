package com.pusula.controller;

import com.pusula.map.*;
import com.pusula.model.AramaBolgesi;
import com.pusula.service.OperasyonService;
import com.pusula.service.OperasyonService.OperasyonVerisi;
import com.pusula.util.Gorunum;
import javafx.concurrent.Task;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Objects;
import java.util.function.BooleanSupplier;

public class OperasyonHaritaController {
    private static final Locale TR = Locale.forLanguageTag("tr-TR");
    private static final DateTimeFormatter SAAT = DateTimeFormatter.ofPattern("HH:mm:ss");

    private final MapView mapView;
    private final OperasyonService service = new OperasyonService();
    private final VBox panel = new VBox(7);
    private final VBox ilerlemePaneli = new VBox(5);
    private final HBox istatistikPaneli = new HBox(10);
    private final ComboBox<KisiSecenegi> kisiCombo = new ComboBox<>();
    private final CheckBox kisiCheck = new CheckBox("Kişiler");
    private final CheckBox ekipCheck = new CheckBox("Ekipler");
    private final CheckBox bolgeCheck = new CheckBox("Bölgeler");
    private final CheckBox bulguCheck = new CheckBox("Bulgular");
    private final Label kisiLabel = new Label("—");
    private final Label ekipLabel = new Label("—");
    private final Label personelLabel = new Label("—");
    private final Label bulguLabel = new Label("—");
    private final Label bolgeLabel = new Label("Bölge bilgisi bekleniyor");
    private final Label alanLabel = new Label();
    private final Label alanYuzde = new Label("—");
    private final Label kritikLabel = new Label();
    private final Label durumLabel = new Label();
    private final ProgressBar bolgeBar = new ProgressBar(0);
    private final ProgressBar alanBar = new ProgressBar(0);

    private OperasyonVerisi tumVeriler;
    private Task<OperasyonVerisi> aktifTask;
    private boolean kapali;
    private boolean listeGuncelleniyor;
    private boolean tekrarYenile;
    private BooleanSupplier refreshAllowed = () -> true;
    private Runnable katmanSecildi = () -> {};

    private record KisiSecenegi(Integer id, String ad) {
        @Override public String toString() { return ad; }
    }

    public OperasyonHaritaController(MapView mapView) {
        this.mapView = mapView;
        panel.getStyleClass().add("operasyon-panel");
        istatistikPaneli.getStyleClass().add("operasyon-istatistikler");
        istatistikPaneli.getChildren().addAll(
            kart("Kayıp", kisiLabel, "#a43834"),
            kart("Ekip", ekipLabel, "#315d87"),
            kart("Personel", personelLabel, "#27443b"),
            kart("Bulgu", bulguLabel, "#8b5d1b")
        );

        kisiCombo.getItems().add(new KisiSecenegi(null, "Tüm operasyonlar"));
        kisiCombo.getSelectionModel().selectFirst();
        kisiCombo.setMinWidth(0);
        kisiCombo.setMaxWidth(Double.MAX_VALUE);
        kisiCombo.setAccessibleText("Operasyon filtresi");
        kisiCombo.setOnAction(e -> filtreDegisti());

        GridPane katmanlar = new GridPane();
        katmanlar.setVgap(5);
        for (int i = 0; i < 2; i++) {
            ColumnConstraints sutun = new ColumnConstraints();
            sutun.setPercentWidth(50);
            katmanlar.getColumnConstraints().add(sutun);
        }
        katmanlar.addRow(0, kisiCheck, ekipCheck);
        katmanlar.addRow(1, bolgeCheck, bulguCheck);
        for (CheckBox secim : new CheckBox[]{kisiCheck, ekipCheck, bolgeCheck, bulguCheck}) {
            secim.setSelected(true);
            secim.setOnAction(e -> filtreDegisti());
        }

        alanYuzde.getStyleClass().add("operasyon-ilerleme");
        Region ara = new Region();
        HBox.setHgrow(ara, Priority.ALWAYS);
        HBox ilerleme = new HBox(6, baslik("ALAN İLERLEMESİ"), ara, alanYuzde);
        ilerleme.setAlignment(Pos.CENTER_LEFT);
        for (ProgressBar cubuk : new ProgressBar[]{alanBar, bolgeBar}) {
            cubuk.setMaxWidth(Double.MAX_VALUE);
            cubuk.setPrefHeight(7);
        }
        bolgeBar.getStyleClass().add("bolge-bar");
        for (Label etiket : new Label[]{bolgeLabel, alanLabel, durumLabel, kritikLabel}) {
            etiket.getStyleClass().add("muted-label");
            etiket.setWrapText(true);
            etiket.setMinHeight(Region.USE_PREF_SIZE);
        }
        ilerlemePaneli.getStyleClass().add("progress-content");
        ilerlemePaneli.getChildren().addAll(ilerleme, alanBar, alanLabel, bolgeLabel, bolgeBar, kritikLabel, durumLabel);
        panel.getChildren().addAll(baslik("HARİTA KATMANLARI"), katmanlar, baslik("OPERASYON FİLTRESİ"), kisiCombo);
    }

    private Label baslik(String metin) {
        Label sonuc = new Label(metin);
        sonuc.getStyleClass().add("section-title");
        return sonuc;
    }

    private VBox kart(String ad, Label sayi, String renk) {
        Label etiket = new Label(ad);
        etiket.getStyleClass().add("muted-label");
        etiket.setTooltip(new Tooltip(ad));
        sayi.setStyle("-fx-font-size: 21px; -fx-font-weight: bold; -fx-text-fill: " + renk + ";");
        VBox kutu = new VBox(3, etiket, sayi);
        kutu.getStyleClass().add("operasyon-stat");
        kutu.setPrefWidth(0);
        kutu.setMinWidth(0);
        kutu.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(kutu, Priority.ALWAYS);
        return kutu;
    }

    public VBox getIlerlemePaneli() { return ilerlemePaneli; }
    public VBox getPanel() { return panel; }
    public HBox getIstatistikPaneli() { return istatistikPaneli; }
    public void setRefreshAllowed(BooleanSupplier izin) { refreshAllowed = izin; }
    public void setOnKatmanSecimi(Runnable islem) { katmanSecildi = islem; }

    private void filtreDegisti() {
        if (kapali || listeGuncelleniyor) return;
        katmanSecildi.run();
        haritayiGuncelle();
    }

    private Integer seciliId() {
        return kisiCombo.getValue() == null ? null : kisiCombo.getValue().id();
    }

    private void kisileriYukle() {
        // Sorgu sürerken yapılan son seçimi koru.
        Integer oncekiId = seciliId();
        listeGuncelleniyor = true;
        try {
            KisiSecenegi tumu = new KisiSecenegi(null, "Tüm operasyonlar");
            var liste = new java.util.ArrayList<KisiSecenegi>();
            liste.add(tumu);
            for (var kisi : tumVeriler.kisiler()) {
                liste.add(new KisiSecenegi(kisi.getId(), kisi.getTamAd() + " (#" + kisi.getId() + ")"));
            }
            if (!liste.equals(kisiCombo.getItems())) {
                kisiCombo.getItems().setAll(liste);
                kisiCombo.setValue(liste.stream()
                    .filter(k -> Objects.equals(k.id(), oncekiId)).findFirst().orElse(tumu));
            }
        } finally {
            listeGuncelleniyor = false;
        }
    }

    public void verileriYenile() {
        if (kapali) return;
        if (aktifTask != null) {
            tekrarYenile = true;
            return;
        }
        durumLabel.setText("Veriler güncelleniyor…");
        Task<OperasyonVerisi> sorgu = new Task<>() {
            @Override protected OperasyonVerisi call() throws Exception {
                return service.tumVerileriGetir();
            }
        };
        aktifTask = sorgu;
        sorgu.setOnSucceeded(e -> {
            if (kapali) return;
            try {
                tumVeriler = sorgu.getValue();
                kisileriYukle();
                if (refreshAllowed.getAsBoolean()) haritayiGuncelle();
                durumLabel.setText("Son güncelleme  " + SAAT.format(LocalTime.now()));
            } finally {
                sorguBitti();
            }
        });
        sorgu.setOnFailed(e -> {
            if (kapali) return;
            durumLabel.setText(tumVeriler == null
                ? "Veriler alınamadı. Bağlantıyı kontrol edip Yenile’ye basın."
                : "Güncelleme başarısız. Önceki veriler gösteriliyor.");
            sorgu.getException().printStackTrace();
            sorguBitti();
        });
        Thread isci = new Thread(sorgu, "pusula-operasyon");
        isci.setDaemon(true);
        isci.start();
    }

    private void sorguBitti() {
        aktifTask = null;
        if (tekrarYenile) {
            tekrarYenile = false;
            if (refreshAllowed.getAsBoolean()) verileriYenile();
        }
    }

    public void haritayiGuncelle() {
        if (kapali || tumVeriler == null) return;
        OperasyonVerisi veri = service.filtrele(tumVeriler, seciliId());
        mapView.clearAll();
        if (bolgeCheck.isSelected()) {
            for (AramaBolgesi b : veri.bolgeler()) {
                SearchArea alan = new SearchArea(b.getBolgeAdi(),
                    new MapCoordinate(b.getKuzey(), b.getBati()),
                    new MapCoordinate(b.getGuney(), b.getDogu()));
                alan.setVertices(PolygonGeometry.decode(b.getPolygon()));
                alan.setStatus(b.getDurum());
                mapView.addSearchArea(alan);
            }
        }
        if (kisiCheck.isSelected()) {
            for (var k : veri.kisiler()) {
                nokta(k.getEnlem(), k.getBoylam(), k.getTamAd(),
                    "BULUNDU".equals(k.getDurum()) ? "#55b881" : "#e65c5c",
                    "Kayıp kişi · " + Gorunum.ad(k.getDurum()));
            }
        }
        if (ekipCheck.isSelected()) {
            for (var e : veri.ekipler()) {
                if (e.konumuVarMi()) nokta(e.getEnlem(), e.getBoylam(), e.getEkipAdi(),
                    "#579bdf", e.getPersonelSayisi() + " personel · " + Gorunum.ad(e.getDurum()));
            }
        }
        if (bulguCheck.isSelected()) {
            for (var b : veri.bulgular()) {
                nokta(b.getEnlem(), b.getBoylam(), b.getBaslik(), "#e4c454",
                    "Bulgu · " + Gorunum.ad(b.getOnem()) + " · " + Gorunum.ad(b.getDurum()));
            }
        }
        istatistikleriGuncelle(veri);
    }

    private void nokta(double enlem, double boylam, String baslik, String renk, String bilgi) {
        var konum = new MapCoordinate(enlem, boylam);
        mapView.addMarker(new MapMarker(konum, baslik, Color.web(renk)), bilgi + "\n" + konum);
    }

    private void istatistikleriGuncelle(OperasyonVerisi veri) {
        kisiLabel.setText(String.valueOf(veri.arananKisiSayisi()));
        ekipLabel.setText(String.valueOf(veri.gorevdekiEkipSayisi()));
        personelLabel.setText(String.valueOf(veri.gorevdekiPersonel()));
        bulguLabel.setText(String.valueOf(veri.bulgular().size()));

        double toplam = veri.toplamAlan();
        double biten = veri.tamamlananAlan();
        double oran = toplam > 0 ? Math.min(1, biten / toplam) : 0;
        alanBar.setProgress(oran);
        alanYuzde.setText(toplam > 0 ? String.format(TR, "%%%.1f", 100 * oran) : "—");
        alanLabel.setText(toplam > 0
            ? String.format(TR, "%.3f / %.3f km² tamamlandı", biten, toplam)
            : "Tanımlı arama alanı yok.");
        bolgeBar.setProgress(veri.tamamlanmaOrani());
        bolgeLabel.setText(veri.tamamlananBolgeSayisi() + " / " + veri.bolgeler().size()
            + " bölge tamamlandı" + (veri.bolgeler().isEmpty() ? ""
                : String.format(TR, "  (%%%.0f)", 100 * veri.tamamlanmaOrani())));
        long kritik = veri.kritikBulguSayisi();
        kritikLabel.setText("Kritik bulgu  " + kritik);
        kritikLabel.setStyle(kritik > 0 ? "-fx-text-fill: #9b4f1c;" : "");
    }

    public void kapat() {
        kapali = true;
        tekrarYenile = false;
        if (aktifTask != null) aktifTask.cancel();
    }
}
