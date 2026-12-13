
package com.pusula.controller;

import com.pusula.model.*;
import com.pusula.map.*;
import com.pusula.util.Oturum;
import com.pusula.service.LogService;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.stage.Stage;

import java.awt.Desktop;
import java.net.URI;
import java.io.IOException;
import java.util.List;
import java.util.Locale;

public class DashboardController {

    @FXML private BorderPane dashboardRoot;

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

    private Kullanici aktifKullanici;

    private MapView mapView;

    private MapCoordinate seciliKonum;

    private OperasyonHaritaController operasyonHarita;

    private Node haritaEkrani;
    private Node sagPanel;

    private boolean bolgeCizimModu = false;

    private MapCoordinate ilkKose;

    // BASLANGIC

    @FXML
    private void initialize() {

        haritaEkrani = dashboardRoot.getCenter();
        sagPanel = dashboardRoot.getRight();

        mapView = new MapView();

        mapContainer.getChildren().add(mapView);

        mapView.setCenter(40.735, 31.606);
        mapView.setZoom(12);

        mapView.setOnCoordinateSelected(
            this::haritaTiklandi
        );

        aktifMenu(operasyonButton);

        operasyonHarita =
            new OperasyonHaritaController(mapView);

        istatistikContainer.getChildren().add(
            operasyonHarita.getIstatistikPaneli()
        );

        HBox.setHgrow(
            operasyonHarita.getIstatistikPaneli(),
            Priority.ALWAYS
        );

        operasyonPanelContainer.getChildren().add(
            operasyonHarita.getPanel()
        );

        statusLabel.setText(
            "Operasyon merkezi hazır"
        );

        operasyonHarita.verileriYenile();
    }

    // OTURUM YONETIMI

    public void setKullanici(Kullanici kullanici) {

        aktifKullanici = kullanici;

        Oturum.baslat(kullanici);

        kullaniciLabel.setText(
            kullanici.getTamAd()
        );

        if (!LogService.giris()) {

            statusLabel.setText(
                "Giriş başarılı ancak log oluşturulamadı."
            );
        }
    }

    // MENU YONETIMI

    private void aktifMenu(Button secilen) {

        Button[] butonlar = {

            operasyonButton,
            kayipKisilerButton,
            aramaEkipleriButton,
            aramaBolgeleriButton,
            bulgularButton,
            operasyonGecmisiButton
        };

        for (Button button : butonlar) {

            if (button == null) {
                continue;
            }

            button.getStyleClass().removeAll(
                "nav-active",
                "nav-button"
            );

            button.getStyleClass().add(

                button == secilen

                    ? "nav-active"

                    : "nav-button"
            );
        }
    }

    private FXMLLoader ekranYukleyici(
            String dosya) {

        return new FXMLLoader(

            getClass().getResource(
                "/fxml/" + dosya
            )
        );
    }

    private void ekranGoster(
            Parent root,
            Button button,
            String mesaj) {

        cizimiIptalEt();

        dashboardRoot.setCenter(root);
        dashboardRoot.setRight(null);

        aktifMenu(button);

        statusLabel.setText(mesaj);
    }

    private void haritaEkraniniGoster() {

        cizimiIptalEt();

        dashboardRoot.setCenter(haritaEkrani);
        dashboardRoot.setRight(sagPanel);

        aktifMenu(operasyonButton);

        mapView.drawMap();
    }

    // OPERASYON MERKEZI

    @FXML
    private void operasyonMerkeziniAc() {

        haritaEkraniniGoster();

        operasyonHarita.haritayiGuncelle();

        operasyonHarita.verileriYenile();

        statusLabel.setText(
            "Operasyon merkezi hazır"
        );
    }

    @FXML
    private void operasyonuYenile() {

        cizimiIptalEt();

        operasyonHarita.verileriYenile();

        statusLabel.setText(
            "Operasyon verileri yenileniyor..."
        );
    }

    @FXML
    private void tumOperasyonuGoster() {

        haritaEkraniniGoster();

        operasyonHarita.haritayiGuncelle();

        statusLabel.setText(
            "Seçili operasyon katmanları gösteriliyor."
        );
    }

    // KAYIP KISILER

    @FXML
    private void kayipKisileriAc() {

        try {

            FXMLLoader loader =
                ekranYukleyici(
                    "kayip-kisiler.fxml"
                );

            Parent root = loader.load();

            KayipKisiController controller =
                loader.getController();

            controller.setHaritaListener(
                this::kayipKisiyiHaritadaGoster
            );

            if (seciliKonum != null) {

                controller.setSeciliKonum(
                    seciliKonum.getLatitude(),
                    seciliKonum.getLongitude()
                );
            }

            ekranGoster(

                root,

                kayipKisilerButton,

                "Kayıp kişi yönetimi"
            );

        } catch (IOException e) {

            hataGoster(
                "Kayıp kişi ekranı açılamadı.", e
            );
        }
    }

    private void kayipKisiyiHaritadaGoster(
            KayipKisi kisi) {

        Color renk =

            "BULUNDU".equals(kisi.getDurum())

                ? Color.web("#55b881")

                : Color.web("#e65c5c");

        noktaGoster(

            kisi.getEnlem(),

            kisi.getBoylam(),

            kisi.getTamAd(),

            renk
        );

        statusLabel.setText(

            "Kayıp kişi: " + kisi.getTamAd()

            + " | Durum: " + kisi.getDurum()
        );
    }

    // ARAMA EKIPLERI

    @FXML
    private void aramaEkipleriniAc() {

        try {

            FXMLLoader loader =
                ekranYukleyici(
                    "arama-ekipleri.fxml"
                );

            Parent root = loader.load();

            AramaEkibiController controller =
                loader.getController();

            controller.setHaritaListener(
                this::ekibiHaritadaGoster
            );

            if (seciliKonum != null) {

                controller.setSeciliKonum(

                    seciliKonum.getLatitude(),

                    seciliKonum.getLongitude()
                );
            }

            ekranGoster(

                root,

                aramaEkipleriButton,

                "Arama ekibi yönetimi"
            );

        } catch (IOException e) {

            hataGoster(
                "Arama ekibi ekranı açılamadı.", e
            );
        }
    }

    private void ekibiHaritadaGoster(
            AramaEkibi ekip) {

        if (!ekip.konumuVarMi()) {

            statusLabel.setText(
                "Ekibin kayıtlı konumu bulunmuyor."
            );

            return;
        }

        noktaGoster(

            ekip.getEnlem(),

            ekip.getBoylam(),

            ekip.getEkipAdi(),

            Color.web("#579bdf")
        );

        statusLabel.setText(

            "Ekip: " + ekip.getEkipAdi()

            + " | Personel: "
            + ekip.getPersonelSayisi()

            + " | Durum: "
            + ekip.getDurum()
        );
    }

    // ARAMA BOLGELERI

    @FXML
    private void aramaBolgeleriniAc() {

        cizimiIptalEt();

        bolgeEkraniniYukle();
    }

    private AramaBolgesiController
            bolgeEkraniniYukle() {

        try {

            FXMLLoader loader =
                ekranYukleyici(
                    "arama-bolgeleri.fxml"
                );

            Parent root = loader.load();

            AramaBolgesiController controller =
                loader.getController();

            controller.setHaritaListener(
                this::bolgeyiHaritadaGoster
            );

            controller.setTumHaritaListener(
                this::tumBolgeleriHaritadaGoster
            );

            controller.setCizimListener(
                this::bolgeCiziminiBaslat
            );

            ekranGoster(

                root,

                aramaBolgeleriButton,

                "Arama bölgesi yönetimi"
            );

            return controller;

        } catch (IOException e) {

            hataGoster(
                "Arama bölgesi ekranı açılamadı.", e
            );

            return null;
        }
    }

    private SearchArea haritaBolgesiOlustur(
            AramaBolgesi bolge) {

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

        return area;
    }

    private void bolgeyiHaritadaGoster(
            AramaBolgesi bolge) {

        haritaEkraniniGoster();

        mapView.clearMarkers();

        mapView.clearSearchAreas();

        mapView.addSearchArea(
            haritaBolgesiOlustur(bolge)
        );

        mapView.setCenter(

            bolge.getMerkezEnlem(),

            bolge.getMerkezBoylam()
        );

        seciliKonum = new MapCoordinate(

            bolge.getMerkezEnlem(),

            bolge.getMerkezBoylam()
        );

        koordinatlariGuncelle(seciliKonum);

        statusLabel.setText(

            String.format(

                Locale.US,

                "Bölge: %s | Alan: %.2f km² | Durum: %s",

                bolge.getBolgeAdi(),

                bolge.getAlanKm2(),

                bolge.getDurum()
            )
        );
    }

    private void tumBolgeleriHaritadaGoster(
            List<AramaBolgesi> bolgeler) {

        haritaEkraniniGoster();

        mapView.clearMarkers();

        mapView.clearSearchAreas();

        for (AramaBolgesi bolge : bolgeler) {

            mapView.addSearchArea(
                haritaBolgesiOlustur(bolge)
            );
        }

        if (!bolgeler.isEmpty()) {

            AramaBolgesi ilk = bolgeler.get(0);

            mapView.setCenter(

                ilk.getMerkezEnlem(),

                ilk.getMerkezBoylam()
            );
        }

        statusLabel.setText(

            bolgeler.size()

            + " arama bölgesi haritada gösteriliyor."
        );
    }

    // BOLGE CIZIM SISTEMI

    private void haritaTiklandi(
            MapCoordinate coordinate) {

        seciliKonum = coordinate;

        koordinatlariGuncelle(coordinate);

        if (!bolgeCizimModu) {

            statusLabel.setText(

                "Seçili konum: " + coordinate
            );

            return;
        }

        if (ilkKose == null) {

            ilkKose = coordinate;

            mapView.addMarker(

                new MapMarker(

                    coordinate,

                    "1. Köşe",

                    Color.web("#d99546")
                )
            );

            statusLabel.setText(
                "İlk köşe seçildi. Karşı köşeyi seçin."
            );

            return;
        }

        MapCoordinate birinci = ilkKose;

        MapCoordinate ikinci = coordinate;

        AramaBolgesi gecici =
            new AramaBolgesi();

        gecici.koordinatlariAyarla(

            birinci.getLatitude(),

            birinci.getLongitude(),

            ikinci.getLatitude(),

            ikinci.getLongitude()
        );

        if (!gecici.koordinatlarGecerliMi()) {

            statusLabel.setText(
                "Geçersiz bölge. Farklı bir köşe seçin."
            );

            return;
        }

        bolgeCizimModu = false;

        ilkKose = null;

        mapView.clearMarkers();

        katmanPaneliniEtkinlestir(true);

        AramaBolgesiController controller =
            bolgeEkraniniYukle();

        if (controller != null) {

            controller.koordinatlardanOlustur(

                birinci,

                ikinci
            );
        }
    }

    @FXML
    private void bolgeCiziminiBaslat() {

        haritaEkraniniGoster();

        mapView.clearMarkers();

        bolgeCizimModu = true;

        ilkKose = null;

        katmanPaneliniEtkinlestir(false);

        statusLabel.setText(
            "Bölge çizim modu aktif. İlk köşeyi seçin."
        );
    }

    private void cizimiIptalEt() {

        if (bolgeCizimModu) {

            mapView.clearMarkers();
        }

        bolgeCizimModu = false;

        ilkKose = null;

        katmanPaneliniEtkinlestir(true);
    }

    private void katmanPaneliniEtkinlestir(
            boolean etkin) {

        if (operasyonPanelContainer != null) {

            operasyonPanelContainer.setDisable(
                !etkin
            );
        }
    }

    @FXML
    private void bolgeCiziminiIptalEt() {

        cizimiIptalEt();

        operasyonHarita.haritayiGuncelle();

        statusLabel.setText(
            "Bölge çizimi iptal edildi."
        );
    }

    // BULGU KAYITLARI

    @FXML
    private void bulgulariAc() {

        try {

            FXMLLoader loader =
                ekranYukleyici(
                    "bulgular.fxml"
                );

            Parent root = loader.load();

            BulguController controller =
                loader.getController();

            controller.setHaritaListener(
                this::bulguyuHaritadaGoster
            );

            controller.setTumHaritaListener(
                this::tumBulgulariHaritadaGoster
            );

            if (seciliKonum != null) {

                controller.setSeciliKonum(

                    seciliKonum.getLatitude(),

                    seciliKonum.getLongitude()
                );
            }

            ekranGoster(

                root,

                bulgularButton,

                "Bulgu kayıt yönetimi"
            );

        } catch (IOException e) {

            hataGoster(
                "Bulgu ekranı açılamadı.", e
            );
        }
    }

    private void bulguyuHaritadaGoster(
            Bulgu bulgu) {

        noktaGoster(

            bulgu.getEnlem(),

            bulgu.getBoylam(),

            bulgu.getBaslik(),

            Color.web("#e4c454")
        );

        statusLabel.setText(

            "Bulgu: " + bulgu.getBaslik()

            + " | Önem: " + bulgu.getOnem()

            + " | Durum: " + bulgu.getDurum()
        );
    }

    private void tumBulgulariHaritadaGoster(
            List<Bulgu> bulgular) {

        haritaEkraniniGoster();

        mapView.clearMarkers();

        mapView.clearSearchAreas();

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

        if (!bulgular.isEmpty()) {

            Bulgu ilk = bulgular.get(0);

            mapView.setCenter(

                ilk.getEnlem(),

                ilk.getBoylam()
            );
        }

        statusLabel.setText(

            bulgular.size()

            + " bulgu haritada gösteriliyor."
        );
    }

    // OPERASYON GECMISI

    @FXML
    private void operasyonGecmisiniAc() {

        try {

            FXMLLoader loader =
                ekranYukleyici(
                    "operasyon-gecmisi.fxml"
                );

            Parent root = loader.load();

            ekranGoster(

                root,

                operasyonGecmisiButton,

                "Operasyon geçmişi ve raporlama"
            );

        } catch (IOException e) {

            hataGoster(
                "Operasyon geçmişi açılamadı.", e
            );
        }
    }

    // ORTAK HARITA METOTLARI

    private void noktaGoster(

            double enlem,

            double boylam,

            String baslik,

            Color renk) {

        haritaEkraniniGoster();

        seciliKonum =
            new MapCoordinate(enlem, boylam);

        mapView.clearMarkers();

        mapView.clearSearchAreas();

        mapView.setCenter(enlem, boylam);

        mapView.addMarker(

            new MapMarker(

                seciliKonum,

                baslik,

                renk
            )
        );

        koordinatlariGuncelle(seciliKonum);
    }

    private void koordinatlariGuncelle(
            MapCoordinate coordinate) {

        latitudeLabel.setText(

            String.format(

                Locale.US,

                "%.6f",

                coordinate.getLatitude()
            )
        );

        longitudeLabel.setText(

            String.format(

                Locale.US,

                "%.6f",

                coordinate.getLongitude()
            )
        );
    }

    @FXML
    private void yakinlastir() {

        mapView.zoomIn();

        statusLabel.setText(

            "Yakınlaştırma seviyesi: "

            + mapView.getZoom()
        );
    }

    @FXML
    private void uzaklastir() {

        mapView.zoomOut();

        statusLabel.setText(

            "Yakınlaştırma seviyesi: "

            + mapView.getZoom()
        );
    }

    @FXML
    private void merkezeDon() {

        mapView.setCenter(40.735, 31.606);

        mapView.setZoom(12);

        statusLabel.setText(
            "Harita Bolu merkezine getirildi."
        );
    }

    @FXML
    private void konumuIsaretle() {

        if (bolgeCizimModu) {

            statusLabel.setText(
                "Önce bölge çizimini tamamlayın."
            );

            return;
        }

        if (seciliKonum == null) {

            statusLabel.setText(
                "Önce haritadan bir konum seçin."
            );

            return;
        }

        mapView.addMarker(

            new MapMarker(

                seciliKonum,

                "Seçili konum",

                Color.web("#d99546")
            )
        );

        statusLabel.setText(
            "Seçili konum işaretlendi."
        );
    }

    @FXML
    private void isaretleriTemizle() {

        cizimiIptalEt();

        mapView.clearMarkers();

        mapView.clearSearchAreas();

        seciliKonum = null;

        latitudeLabel.setText("--");

        longitudeLabel.setText("--");

        statusLabel.setText(
            "Harita işaretleri temizlendi."
        );
    }

    @FXML
    private void haritaAtfiAc() {

        try {

            if (Desktop.isDesktopSupported()

                    && Desktop.getDesktop()

                        .isSupported(
                            Desktop.Action.BROWSE
                        )) {

                Desktop.getDesktop().browse(

                    URI.create(

                        "https://www.openstreetmap.org/copyright"
                    )
                );

            } else {

                statusLabel.setText(
                    "Tarayıcı açılamıyor."
                );
            }

        } catch (Exception e) {

            hataGoster(
                "OpenStreetMap sayfası açılamadı.", e
            );
        }
    }

    // CIKIS YAPMA

    @FXML
    private void cikisYap() {

        Alert onay = new Alert(
            Alert.AlertType.CONFIRMATION
        );

        onay.setTitle("PUSULA");

        onay.setHeaderText(
            "Oturum kapatılsın mı?"
        );

        onay.setContentText(
            "Giriş ekranına döneceksiniz."
        );

        if (onay.showAndWait()
                .orElse(ButtonType.CANCEL)
                != ButtonType.OK) {

            return;
        }

        try {

            FXMLLoader loader =
                ekranYukleyici("login.fxml");

            Parent root = loader.load();

            Stage stage = (Stage)

                dashboardRoot.getScene()
                    .getWindow();

            cizimiIptalEt();

            boolean logBasarili =
                LogService.cikis();

            if (operasyonHarita != null) {

                operasyonHarita.kapat();
            }

            Oturum.kapat();

            aktifKullanici = null;

            stage.setMaximized(false);

            stage.getScene().setRoot(root);

            stage.setWidth(960);

            stage.setHeight(620);

            stage.setResizable(false);

            stage.setTitle("PUSULA");

            stage.centerOnScreen();

            if (!logBasarili) {

                Alert alert = new Alert(
                    Alert.AlertType.WARNING
                );

                alert.setContentText(
                    "Çıkış yapıldı ancak log yazılamadı."
                );

                alert.showAndWait();
            }

        } catch (IOException e) {

            hataGoster(
                "Oturum kapatılamadı.", e
            );
        }
    }

    // HATA YONETIMI

    private void hataGoster(

            String mesaj,

            Exception e) {

        statusLabel.setText(mesaj);

        if (e != null) {

            e.printStackTrace();
        }

        Alert alert = new Alert(
            Alert.AlertType.ERROR
        );

        alert.setTitle("PUSULA");

        alert.setHeaderText(
            "İşlem başarısız"
        );

        alert.setContentText(mesaj);

        alert.showAndWait();
    }
}
