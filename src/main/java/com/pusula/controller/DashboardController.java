package com.pusula.controller;

import com.pusula.map.*;
import com.pusula.model.*;
import com.pusula.service.LogService;
import com.pusula.util.Gorunum;
import com.pusula.util.Oturum;
import com.pusula.util.Tema;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.awt.Desktop;
import java.io.IOException;
import java.net.URI;
import java.util.List;
import java.util.Locale;

public class DashboardController {
    @FXML private BorderPane dashboardRoot;
    @FXML private MenuButton temaMenu;
    @FXML private Label kullaniciLabel;
    @FXML private Label latitudeLabel;
    @FXML private Label longitudeLabel;
    @FXML private Label statusLabel;
    @FXML private Button operasyonButton;
    @FXML private Button kayipKisilerButton;
    @FXML private Button aramaEkipleriButton;
    @FXML private Button aramaBolgeleriButton;
    @FXML private Button bulgularButton;
    @FXML private Button operasyonGecmisiButton;
    @FXML private StackPane mapContainer;
    @FXML private VBox haritaWorkspace;
    @FXML private VBox operasyonPanelContainer;
    @FXML private HBox istatistikContainer;

    private MapView mapView;
    private OperasyonHaritaController operasyonHarita;
    @FXML private VBox ilerlemeContainer;
    @FXML private ToggleButton detayToggle;
    @FXML private ScrollPane sagKaydir;
    private MapCoordinate seciliKonum;
    private MapMarker geciciIsaret;
    private Timeline zamanlayici;
    private boolean katmanModu = true;

    @FXML
    private void initialize() {
        Tema.menu(temaMenu, dashboardRoot, statusLabel);
        sagKaydir.visibleProperty().bind(detayToggle.selectedProperty());
        sagKaydir.managedProperty().bind(sagKaydir.visibleProperty());
        detayToggle.selectedProperty().addListener((o,a,b) -> detayToggle.setText(
            b ? "Katmanlar ve konum   ▴" : "Katmanlar ve konum   ▾"));
        sagKaydir.maxHeightProperty().bind(javafx.beans.binding.Bindings.max(65, mapContainer.heightProperty().subtract(196)));
        mapView = new MapView();
        mapView.enableMarkerDetails();
        mapView.setCenter(40.735, 31.606);
        mapView.setZoom(12);
        mapContainer.getChildren().add(mapView);
        mapView.setOnCoordinateSelected(konum -> {
            konumSec(konum);
            statusLabel.setText("Seçili konum  " + konum);
        });
        aktifMenu(operasyonButton);

        operasyonHarita = new OperasyonHaritaController(mapView);
        HBox kartlar = operasyonHarita.getIstatistikPaneli();
        HBox.setHgrow(kartlar, Priority.ALWAYS);
        istatistikContainer.getChildren().add(kartlar);
        operasyonPanelContainer.getChildren().add(operasyonHarita.getPanel());
        ilerlemeContainer.getChildren().add(operasyonHarita.getIlerlemePaneli());
        operasyonHarita.setRefreshAllowed(this::yenilenebilir);
        operasyonHarita.setOnKatmanSecimi(() -> {
            katmanModu = true;
            geciciIsaret = null;
            statusLabel.setText("Seçili katmanlar gösteriliyor.");
        });

        // Liste ve tek kayıt görünümünde otomatik yenileme haritayı değiştirmesin.
        zamanlayici = new Timeline(new KeyFrame(Duration.seconds(15), e -> {
            if (yenilenebilir()) operasyonHarita.verileriYenile();
        }));
        zamanlayici.setCycleCount(Timeline.INDEFINITE);
        dashboardRoot.sceneProperty().addListener((obs, eski, yeni) -> {
            if (yeni == null) {
                zamanlayici.stop();
                operasyonHarita.kapat();
            } else {
                zamanlayici.play();
                operasyonHarita.verileriYenile();
            }
        });
    }

    private boolean yenilenebilir() {
        return katmanModu && dashboardRoot.getScene() != null
            && dashboardRoot.getCenter() == haritaWorkspace;
    }

    public void setKullanici(Kullanici kullanici) {
        Oturum.baslat(kullanici);
        kullaniciLabel.setText(kullanici.getTamAd());
        kullaniciLabel.setTooltip(new Tooltip(kullanici.getTamAd()));
        if (!LogService.giris()) statusLabel.setText("Giriş yapıldı ancak işlem geçmişi yazılamadı.");
    }

    private void aktifMenu(Button secilen) {
        for (Button b : List.of(operasyonButton, kayipKisilerButton, aramaEkipleriButton,
                aramaBolgeleriButton, bulgularButton, operasyonGecmisiButton)) {
            b.getStyleClass().removeAll("nav-active", "nav-button");
            b.getStyleClass().add(b == secilen ? "nav-active" : "nav-button");
        }
    }

    private FXMLLoader yukleyici(String dosya) throws IOException {
        var kaynak = getClass().getResource("/fxml/" + dosya);
        if (kaynak == null) throw new IOException("Ekran dosyası bulunamadı: " + dosya);
        return new FXMLLoader(kaynak);
    }

    private <T> T listeAc(String dosya, Button menu, Class<T> tur) {
        try {
            FXMLLoader loader = yukleyici(dosya);
            Parent ekran = loader.load();
            T controller = tur.cast(loader.getController());

            dashboardRoot.setCenter(ekran);
            aktifMenu(menu);
            statusLabel.setText(menu.getText());
            return controller;
        } catch (IOException | ClassCastException e) {
            hataGoster(menu.getText() + " ekranı açılamadı.", e);
            return null;
        }
    }

    @FXML private void kayipKisileriAc() {
        var c = listeAc("kayip-kisiler.fxml", kayipKisilerButton, KayipKisiController.class);
        if (c == null) return;
        c.setHaritaListener(k -> noktaGoster(k.getEnlem(), k.getBoylam(), k.getTamAd(),
            "BULUNDU".equals(k.getDurum()) ? "#55b881" : "#e65c5c",
            "Kayıp kişi · " + Gorunum.ad(k.getDurum())));
        if (seciliKonum != null) c.setSeciliKonum(seciliKonum.getLatitude(), seciliKonum.getLongitude());
    }

    @FXML private void aramaEkipleriniAc() {
        var c = listeAc("arama-ekipleri.fxml", aramaEkipleriButton, AramaEkibiController.class);
        if (c == null) return;
        c.setHaritaListener(ekip -> {
            if (!ekip.konumuVarMi()) {
                statusLabel.setText("Ekibin kayıtlı konumu bulunmuyor.");
                return;
            }
            noktaGoster(ekip.getEnlem(), ekip.getBoylam(), ekip.getEkipAdi(), "#579bdf",
                ekip.getPersonelSayisi() + " personel · " + Gorunum.ad(ekip.getDurum()));
        });
        if (seciliKonum != null) c.setSeciliKonum(seciliKonum.getLatitude(), seciliKonum.getLongitude());
    }

    @FXML private void aramaBolgeleriniAc() { bolgeEkraniniYukle(); }

    private AramaBolgesiController bolgeEkraniniYukle() {
        var c = listeAc("arama-bolgeleri.fxml", aramaBolgeleriButton, AramaBolgesiController.class);
        if (c == null) return null;
        c.setHaritaListener(b -> {
            ozelGorunum();
            bolgeEkle(b);
            konumSec(new MapCoordinate(b.getMerkezEnlem(), b.getMerkezBoylam()));
            goruneneOdaklan();
            statusLabel.setText(String.format(Locale.forLanguageTag("tr-TR"),
                "%s  ·  %.3f km²  ·  %s", b.getBolgeAdi(), b.getAlanKm2(), Gorunum.ad(b.getDurum())));
        });
        c.setTumHaritaListener(bolgeler -> {
            ozelGorunum();
            bolgeler.forEach(this::bolgeEkle);
            goruneneOdaklan();
            statusLabel.setText(bolgeler.size() + " arama bölgesi gösteriliyor.");
        });
        c.setCizimListener(() -> bolgeSec(c));
        return c;
    }

    private void bolgeEkle(AramaBolgesi b) {
        var alan = new SearchArea(b.getBolgeAdi(),
            new MapCoordinate(b.getKuzey(), b.getBati()),
            new MapCoordinate(b.getGuney(), b.getDogu()));
        alan.setVertices(PolygonGeometry.decode(b.getPolygon()));
        alan.setStatus(b.getDurum());
        mapView.addSearchArea(alan);
    }

    @FXML private void bolgeCiziminiBaslat() { bolgeSec(null); }

    private void bolgeSec(AramaBolgesiController mevcut) {
        var sonuc = BolgeSecici.sec(dashboardRoot.getScene().getWindow(), seciliKonum, null);
        if (sonuc.isEmpty()) {
            statusLabel.setText("Bölge seçimi iptal edildi.");
            return;
        }
        var controller = mevcut != null ? mevcut : bolgeEkraniniYukle();
        if (controller != null) controller.polygonOlustur(sonuc.get());
    }

    // Önceki dashboard.fxml dosyasıyla geçiş sırasında uyumluluk.
    @FXML private void bolgeCiziminiIptalEt() {
        statusLabel.setText("Çizimi kapatmak için seçim penceresindeki İptal düğmesini kullanın.");
    }

    @FXML private void bulgulariAc() {
        var c = listeAc("bulgular.fxml", bulgularButton, BulguController.class);
        if (c == null) return;
        c.setHaritaListener(b -> noktaGoster(b.getEnlem(), b.getBoylam(), b.getBaslik(), "#e4c454",
            Gorunum.ad(b.getOnem()) + " · " + Gorunum.ad(b.getDurum())));
        c.setTumHaritaListener(bulgular -> {
            ozelGorunum();
            for (Bulgu b : bulgular) {
                var nokta = new MapCoordinate(b.getEnlem(), b.getBoylam());
                mapView.addMarker(new MapMarker(nokta, b.getBaslik(), Color.web("#e4c454")),
                    Gorunum.ad(b.getOnem()) + " · " + Gorunum.ad(b.getDurum()) + "\n" + nokta);
            }
            goruneneOdaklan();
            statusLabel.setText(bulgular.size() + " bulgu gösteriliyor.");
        });
        if (seciliKonum != null) c.setSeciliKonum(seciliKonum.getLatitude(), seciliKonum.getLongitude());
    }

    @FXML private void operasyonGecmisiniAc() {
        listeAc("operasyon-gecmisi.fxml", operasyonGecmisiButton, OperasyonLogController.class);
    }

    private void haritayiAc() {
        dashboardRoot.setCenter(haritaWorkspace);

        aktifMenu(operasyonButton);
    }

    @FXML private void operasyonMerkeziniAc() {
        haritayiAc();
        operasyonuYenile();
    }

    @FXML private void operasyonuYenile() {
        tumOperasyonuGoster();
        operasyonHarita.verileriYenile();
    }

    @FXML private void tumOperasyonuGoster() {
        katmanModu = true;
        geciciIsaret = null;
        operasyonHarita.haritayiGuncelle();
        statusLabel.setText("Operasyon görünümü · Seçili katmanlar");
    }

    private void ozelGorunum() {
        katmanModu = false;
        geciciIsaret = null;
        haritayiAc();
        mapView.clearAll();
        konumSec(null);
    }

    private void goruneneOdaklan() {
        // Harita yeniden yerleşince gerçek boyutuyla hesapla.
        Platform.runLater(() -> {
            if (!katmanModu && dashboardRoot.getCenter() == haritaWorkspace) {
                dashboardRoot.applyCss();
                dashboardRoot.layout();
                mapView.fitOperation();
            }
        });
    }

    private void noktaGoster(double enlem, double boylam, String ad, String renk, String detay) {
        ozelGorunum();
        konumSec(new MapCoordinate(enlem, boylam));
        mapView.setCenter(enlem, boylam);
        mapView.addMarker(new MapMarker(seciliKonum, ad, Color.web(renk)), detay + "\n" + seciliKonum);
        statusLabel.setText(ad + " · " + detay);
    }

    private void konumSec(MapCoordinate konum) {
        seciliKonum = konum;
        latitudeLabel.setText(konum == null ? "—" : String.format(Locale.US, "%.6f", konum.getLatitude()));
        longitudeLabel.setText(konum == null ? "—" : String.format(Locale.US, "%.6f", konum.getLongitude()));
    }

    @FXML private void konumuIsaretle() {
        if (seciliKonum == null) {
            statusLabel.setText("Önce haritada bir noktaya tıklayın.");
            return;
        }
        katmanModu = false;
        if (geciciIsaret != null) mapView.removeMarker(geciciIsaret);
        geciciIsaret = new MapMarker(seciliKonum, "Seçili konum", Color.web("#ffab52"));
        mapView.addMarker(geciciIsaret);
        statusLabel.setText("Geçici konum işaretlendi. Katmanlara dönerek işareti kaldırabilirsiniz.");
    }

    @FXML private void isaretleriTemizle() {
        ozelGorunum();
        statusLabel.setText("Harita temizlendi. Kayıtlar korundu. Geri dönmek için Katmanlar’a basın.");
    }

    @FXML private void operasyonaSigdir() {
        if (mapView.getMarkers().isEmpty() && mapView.getSearchAreas().isEmpty()) {
            statusLabel.setText("Sığdırılacak işaret veya bölge yok.");
            return;
        }
        mapView.fitOperation();
        statusLabel.setText("Görünür işaretler ve bölgeler haritaya sığdırıldı.");
    }

    @FXML private void yakinlastir() {
        mapView.zoomIn();
        statusLabel.setText("Yakınlaştırma düzeyi  " + mapView.getZoom());
    }

    @FXML private void uzaklastir() {
        mapView.zoomOut();
        statusLabel.setText("Yakınlaştırma düzeyi  " + mapView.getZoom());
    }

    @FXML private void merkezeDon() {
        mapView.setCenter(40.735, 31.606);
        mapView.setZoom(12);
        statusLabel.setText("Bolu merkezine dönüldü.");
    }

    @FXML private void haritaAtfiAc() {
        try {
            if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) {
                Desktop.getDesktop().browse(URI.create("https://www.openstreetmap.org/copyright"));
            } else statusLabel.setText("Varsayılan tarayıcı açılamadı.");
        } catch (Exception e) {
            hataGoster("OpenStreetMap sayfası açılamadı.", e);
        }
    }

    @FXML private void cikisYap() {
        Stage stage = (Stage) dashboardRoot.getScene().getWindow();
        ButtonType cikis = new ButtonType("Çıkış yap", ButtonBar.ButtonData.OK_DONE);
        ButtonType iptal = new ButtonType("İptal", ButtonBar.ButtonData.CANCEL_CLOSE);
        Alert onay = new Alert(Alert.AlertType.CONFIRMATION, "Giriş ekranına döneceksiniz.", cikis, iptal);
        onay.initOwner(stage);
        onay.setTitle("PUSULA");
        onay.setHeaderText("Oturum kapatılsın mı?");
        Tema.pencere(onay.getDialogPane());
        if (onay.showAndWait().orElse(iptal) != cikis) return;
        try {
            Parent giris = yukleyici("login.fxml").load();
            boolean kaydedildi = LogService.cikis();
            Oturum.kapat();
            stage.setMaximized(false);
            stage.setResizable(false);
            stage.getScene().setRoot(giris);
            stage.setTitle("PUSULA");
            stage.sizeToScene();
            stage.centerOnScreen();
            if (!kaydedildi) {
                Alert uyari = new Alert(Alert.AlertType.WARNING, "Oturum kapatıldı ancak işlem geçmişi yazılamadı.");
                uyari.setHeaderText("Kayıt uyarısı");
                Tema.pencere(uyari.getDialogPane());
                uyari.showAndWait();
            }
        } catch (IOException e) {
            hataGoster("Giriş ekranı açılamadı.", e);
        }
    }

    private void hataGoster(String mesaj, Exception e) {
        statusLabel.setText(mesaj);
        e.printStackTrace();
        Alert hata = new Alert(Alert.AlertType.ERROR, mesaj);
        hata.initOwner(dashboardRoot.getScene().getWindow());
        hata.setTitle("PUSULA");
        hata.setHeaderText("İşlem başarısız");
        Tema.pencere(hata.getDialogPane());
        hata.showAndWait();
    }
}
