
package com.pusula.controller;

import com.pusula.dao.*;
import com.pusula.model.*;
import com.pusula.map.*;

import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.*;
import javafx.collections.transformation.*;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.sql.SQLException;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.time.format.ResolverStyle;
import java.util.*;
import java.util.function.Consumer;

public class BulguController {

    @FXML private Label toplamLabel;
    @FXML private Label kritikLabel;
    @FXML private Label incelenmediLabel;
    @FXML private Label iliskiliLabel;
    @FXML private Label messageLabel;

    @FXML private TextField aramaField;

    @FXML private TableView<Bulgu> bulguTable;

    @FXML private TableColumn<Bulgu, Number> idColumn;
    @FXML private TableColumn<Bulgu, String> baslikColumn;
    @FXML private TableColumn<Bulgu, String> turColumn;
    @FXML private TableColumn<Bulgu, String> kisiColumn;
    @FXML private TableColumn<Bulgu, String> bolgeColumn;
    @FXML private TableColumn<Bulgu, String> onemColumn;
    @FXML private TableColumn<Bulgu, String> durumColumn;
    @FXML private TableColumn<Bulgu, String> tarihColumn;

    private final BulguDAO dao = new BulguDAO();

    private final KayipKisiDAO kisiDAO =
        new KayipKisiDAO();

    private final AramaEkibiDAO ekipDAO =
        new AramaEkibiDAO();

    private final AramaBolgesiDAO bolgeDAO =
        new AramaBolgesiDAO();

    private final ObservableList<Bulgu> bulgular =
        FXCollections.observableArrayList();

    private final DateTimeFormatter tarihFormati =
        DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    private Consumer<Bulgu> haritaListener;

    private Consumer<List<Bulgu>> tumHaritaListener;

    private MapCoordinate seciliKonum;

    private record Secenek(Integer id, String ad) {

        @Override
        public String toString() {
            return ad;
        }
    }

    @FXML
    private void initialize() {

        idColumn.setCellValueFactory(d ->
            new SimpleIntegerProperty(d.getValue().getId()));

        baslikColumn.setCellValueFactory(d ->
            new SimpleStringProperty(d.getValue().getBaslik()));

        turColumn.setCellValueFactory(d ->
            new SimpleStringProperty(d.getValue().getBulguTuru()));

        kisiColumn.setCellValueFactory(d ->
            new SimpleStringProperty(d.getValue().getKayipKisiAdi()));

        bolgeColumn.setCellValueFactory(d ->
            new SimpleStringProperty(
                d.getValue().getBolgeAdi() == null
                    ? "-"
                    : d.getValue().getBolgeAdi()));

        onemColumn.setCellValueFactory(d ->
            new SimpleStringProperty(d.getValue().getOnem()));

        durumColumn.setCellValueFactory(d ->
            new SimpleStringProperty(d.getValue().getDurum()));

        tarihColumn.setCellValueFactory(d ->
            new SimpleStringProperty(
                d.getValue().getTespitTarihi() == null
                    ? "-"
                    : d.getValue().getTespitTarihi()
                        .format(tarihFormati)));

        onemColumn.setCellFactory(column ->
            new TableCell<>() {

                @Override
                protected void updateItem(String item, boolean empty) {

                    super.updateItem(item, empty);

                    if (empty || item == null) {
                        setText(null);
                        setStyle("");
                        return;
                    }

                    setText(item);

                    String renk = switch (item) {
                        case "KRITIK" -> "#e65c5c";
                        case "YUKSEK" -> "#d99546";
                        default -> "#dce1e6";
                    };

                    setStyle(
                        "-fx-text-fill:" + renk + ";" +
                        "-fx-font-weight:bold;"
                    );
                }
            });

        FilteredList<Bulgu> filtreli =
            new FilteredList<>(bulgular, b -> true);

        aramaField.textProperty().addListener((obs, eski, yeni) -> {

            String aranan = yeni == null
                ? ""
                : yeni.toLowerCase(Locale.forLanguageTag("tr-TR"));

            filtreli.setPredicate(b -> {

                String metin =
                    b.getBaslik() + " " +
                    b.getBulguTuru() + " " +
                    b.getKayipKisiAdi() + " " +
                    b.getBolgeAdi() + " " +
                    b.getDurum();

                return metin.toLowerCase(
                    Locale.forLanguageTag("tr-TR")
                ).contains(aranan);
            });
        });

        SortedList<Bulgu> sirali =
            new SortedList<>(filtreli);

        sirali.comparatorProperty().bind(
            bulguTable.comparatorProperty());

        bulguTable.setItems(sirali);

        bulguTable.setColumnResizePolicy(
            TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN
        );

        yenile();
    }

    public void setHaritaListener(Consumer<Bulgu> listener) {
        haritaListener = listener;
    }

    public void setTumHaritaListener(
            Consumer<List<Bulgu>> listener) {
        tumHaritaListener = listener;
    }

    public void setSeciliKonum(double enlem, double boylam) {
        seciliKonum = new MapCoordinate(enlem, boylam);
    }

    @FXML
    private void yenile() {

        try {

            bulgular.setAll(dao.listele());

            toplamLabel.setText(
                String.valueOf(bulgular.size()));

            kritikLabel.setText(String.valueOf(
                bulgular.stream()
                    .filter(b -> "KRITIK".equals(b.getOnem()))
                    .count()));

            incelenmediLabel.setText(String.valueOf(
                bulgular.stream()
                    .filter(b -> "INCELENMEDI".equals(b.getDurum()))
                    .count()));

            iliskiliLabel.setText(String.valueOf(
                bulgular.stream()
                    .filter(b -> "ILISKILI".equals(b.getDurum()))
                    .count()));

            messageLabel.setText(
                bulgular.size() + " bulgu listelendi.");

        } catch (SQLException e) {
            hataGoster("Bulgular yüklenemedi.", e);
        }
    }

    @FXML
    private void yeniBulgu() {
        formAc(null);
    }

    @FXML
    private void duzenle() {

        Bulgu b = seciliBulgu();

        if (b != null) formAc(b);
    }

    private void secenekSec(
            ComboBox<Secenek> combo, Integer id) {

        for (Secenek s : combo.getItems()) {

            if (Objects.equals(s.id(), id)) {
                combo.setValue(s);
                return;
            }
        }

        combo.getSelectionModel().selectFirst();
    }

    private void formAc(Bulgu mevcut) {

        try {

            List<KayipKisi> kisiler = kisiDAO.listele();

            if (kisiler.isEmpty()) {

                hataGoster(
                    "Önce bir kayıp kişi kaydı oluşturun.",
                    null);

                return;
            }

            List<AramaBolgesi> bolgeler = bolgeDAO.listele();

            Dialog<ButtonType> dialog = new Dialog<>();

            dialog.setTitle("PUSULA");

            dialog.setHeaderText(mevcut == null
                ? "Yeni bulgu kaydı oluştur"
                : "Bulgu kaydını düzenle");

            dialog.initOwner(
                bulguTable.getScene().getWindow());

            dialog.setResizable(true);

            ButtonType kaydet = new ButtonType(
                "Kaydet", ButtonBar.ButtonData.OK_DONE);

            ButtonType iptal = new ButtonType(
                "İptal", ButtonBar.ButtonData.CANCEL_CLOSE);

            DialogPane pane = dialog.getDialogPane();

            pane.getButtonTypes().addAll(kaydet, iptal);

            pane.setPrefWidth(780);
            pane.setPrefHeight(740);

            temaUygula(pane);

            TextField baslik = new TextField();

            baslik.setPromptText(
                "Örn. Orman yolunda bulunan mont");

            ComboBox<String> tur = new ComboBox<>();

            tur.getItems().addAll(
                "AYAK_IZI",
                "KIYAFET",
                "KISISEL_ESYA",
                "GOZLEM",
                "DIGER"
            );

            tur.setValue("DIGER");

            ComboBox<Secenek> kisi = new ComboBox<>();

            for (KayipKisi k : kisiler) {

                kisi.getItems().add(new Secenek(
                    k.getId(),
                    k.getTamAd() + " (#" + k.getId() + ")"
                ));
            }

            kisi.getSelectionModel().selectFirst();

            ComboBox<Secenek> ekip = new ComboBox<>();

            ekip.getItems().add(
                new Secenek(null, "Ekip belirtilmedi"));

            for (AramaEkibi e : ekipDAO.listele()) {

                ekip.getItems().add(new Secenek(
                    e.getId(), e.getEkipAdi()));
            }

            ekip.getSelectionModel().selectFirst();

            ComboBox<Secenek> bolge = new ComboBox<>();

            Runnable bolgeleriYukle = () -> {

                bolge.getItems().clear();

                bolge.getItems().add(
                    new Secenek(null, "Bölge belirtilmedi"));

                if (kisi.getValue() != null) {

                    for (AramaBolgesi b : bolgeler) {

                        if (b.getKayipKisiId() ==
                                kisi.getValue().id()) {

                            bolge.getItems().add(new Secenek(
                                b.getId(), b.getBolgeAdi()));
                        }
                    }
                }

                bolge.getSelectionModel().selectFirst();
            };

            kisi.valueProperty().addListener(
                (obs, eski, yeni) -> bolgeleriYukle.run());

            bolgeleriYukle.run();

            ComboBox<String> onem = new ComboBox<>();

            onem.getItems().addAll(
                "DUSUK", "NORMAL", "YUKSEK", "KRITIK");

            onem.setValue("NORMAL");

            ComboBox<String> durum = new ComboBox<>();

            durum.getItems().addAll(
                "INCELENMEDI",
                "INCELENIYOR",
                "ILISKILI",
                "ILISKISIZ"
            );

            durum.setValue("INCELENMEDI");

            DatePicker tarih = new DatePicker(LocalDate.now());

            TextField saat = new TextField(
                LocalTime.now().format(
                    DateTimeFormatter.ofPattern("HH:mm")));

            saat.setPromptText("Örn. 14:30");

            TextArea aciklama = new TextArea();

            aciklama.setWrapText(true);
            aciklama.setPrefRowCount(3);

            MapCoordinate[] konum = {null};

            if (mevcut != null) {

                baslik.setText(mevcut.getBaslik());

                tur.setValue(mevcut.getBulguTuru());

                secenekSec(kisi, mevcut.getKayipKisiId());
                secenekSec(ekip, mevcut.getEkipId());

                bolgeleriYukle.run();

                secenekSec(bolge, mevcut.getBolgeId());

                onem.setValue(mevcut.getOnem());
                durum.setValue(mevcut.getDurum());

                aciklama.setText(mevcut.getAciklama());

                if (mevcut.getTespitTarihi() != null) {

                    tarih.setValue(
                        mevcut.getTespitTarihi().toLocalDate());

                    saat.setText(
                        mevcut.getTespitTarihi()
                            .toLocalTime()
                            .format(
                                DateTimeFormatter.ofPattern("HH:mm")));
                }

                konum[0] = new MapCoordinate(
                    mevcut.getEnlem(),
                    mevcut.getBoylam());
            }

            Label konumBilgi = new Label();

            konumBilgi.setWrapText(true);

            Button konumButton = new Button(
                "Haritadan konum seç");

            konumButton.setMaxWidth(Double.MAX_VALUE);

            konumButton.getStyleClass().add(
                "primary-button");

            Runnable konumGuncelle = () -> {

                if (konum[0] == null) {

                    konumBilgi.setText(
                        "Henüz bulgu konumu seçilmedi.");

                    konumBilgi.setStyle(
                        "-fx-text-fill:#89949f;");

                } else {

                    konumBilgi.setText(
                        "Bulgu konumu başarıyla seçildi.");

                    konumBilgi.setStyle(
                        "-fx-text-fill:#55b881;");

                    konumButton.setText(
                        "Haritadan konumu değiştir");
                }
            };

            konumButton.setOnAction(event -> {

                MapCoordinate baslangic = konum[0];

                if (baslangic == null) {
                    baslangic = seciliKonum;
                }

                if (baslangic == null &&
                        kisi.getValue() != null) {

                    for (KayipKisi k : kisiler) {

                        if (k.getId() == kisi.getValue().id()) {

                            baslangic = new MapCoordinate(
                                k.getEnlem(), k.getBoylam());

                            break;
                        }
                    }
                }

                KonumSecici.sec(
                    pane.getScene().getWindow(),
                    baslangic
                ).ifPresent(c -> {

                    konum[0] = c;
                    konumGuncelle.run();
                });
            });

            konumGuncelle.run();

            VBox konumPanel = new VBox(
                8, konumButton, konumBilgi);

            GridPane grid = new GridPane();

            grid.setPadding(new Insets(20));
            grid.setHgap(18);
            grid.setVgap(12);

            ColumnConstraints sol = new ColumnConstraints();

            sol.setMinWidth(165);
            sol.setPrefWidth(180);

            ColumnConstraints sag = new ColumnConstraints();

            sag.setMinWidth(240);
            sag.setHgrow(Priority.ALWAYS);
            sag.setFillWidth(true);

            grid.getColumnConstraints().addAll(sol, sag);

            int s = 0;

            alanEkle(grid, s++, "Bulgu başlığı *", baslik);
            alanEkle(grid, s++, "Bulgu türü *", tur);
            alanEkle(grid, s++, "Kayıp kişi *", kisi);
            alanEkle(grid, s++, "Arama ekibi", ekip);
            alanEkle(grid, s++, "Arama bölgesi", bolge);
            alanEkle(grid, s++, "Bulgu konumu *", konumPanel);
            alanEkle(grid, s++, "Önem derecesi *", onem);
            alanEkle(grid, s++, "Durum *", durum);
            alanEkle(grid, s++, "Tespit tarihi *", tarih);
            alanEkle(grid, s++, "Tespit saati *", saat);
            alanEkle(grid, s++, "Açıklama", aciklama);

            Label zorunlu = new Label("* Zorunlu alanlar");

            zorunlu.getStyleClass().add("required-label");

            grid.add(zorunlu, 0, s++, 2, 1);

            Label hata = new Label();

            hata.setWrapText(true);
            hata.getStyleClass().add("error-label");

            grid.add(hata, 0, s, 2, 1);

            ScrollPane scroll = new ScrollPane(grid);

            scroll.setFitToWidth(true);

            scroll.setHbarPolicy(
                ScrollPane.ScrollBarPolicy.NEVER);

            pane.setContent(scroll);

            Node kaydetButton = pane.lookupButton(kaydet);

            kaydetButton.getStyleClass().add("primary-button");

            kaydetButton.addEventFilter(
                ActionEvent.ACTION, event -> {

                hata.setText("");

                try {

                    if (baslik.getText().isBlank() ||
                        baslik.getText().trim().length() > 100) {

                        throw new IllegalArgumentException(
                            "Bulgu başlığı 1-100 karakter olmalıdır.");
                    }

                    if (kisi.getValue() == null) {

                        throw new IllegalArgumentException(
                            "Kayıp kişi seçin.");
                    }

                    if (konum[0] == null) {

                        throw new IllegalArgumentException(
                            "Haritadan bulgu konumunu seçin.");
                    }

                    if (tarih.getValue() == null) {

                        throw new IllegalArgumentException(
                            "Tespit tarihini seçin.");
                    }

                    LocalTime tespitSaat;

                    try {

                        tespitSaat = LocalTime.parse(
                            saat.getText().trim(),
                            DateTimeFormatter
                                .ofPattern("HH:mm")
                                .withResolverStyle(
                                    ResolverStyle.STRICT));

                    } catch (Exception ex) {

                        throw new IllegalArgumentException(
                            "Saati 14:30 biçiminde girin.");
                    }

                    LocalDateTime tespit = LocalDateTime.of(
                        tarih.getValue(), tespitSaat);

                    if (tespit.isAfter(LocalDateTime.now())) {

                        throw new IllegalArgumentException(
                            "Tespit tarihi gelecekte olamaz.");
                    }

                    Bulgu b = new Bulgu();

                    if (mevcut != null) {
                        b.setId(mevcut.getId());
                    }

                    b.setBaslik(baslik.getText().trim());
                    b.setBulguTuru(tur.getValue());
                    b.setKayipKisiId(kisi.getValue().id());

                    b.setEkipId(ekip.getValue() == null
                        ? null : ekip.getValue().id());

                    b.setBolgeId(bolge.getValue() == null
                        ? null : bolge.getValue().id());

                    b.setEnlem(konum[0].getLatitude());
                    b.setBoylam(konum[0].getLongitude());

                    if (!b.koordinatlarGecerliMi()) {

                        throw new IllegalArgumentException(
                            "Seçilen konum geçersiz.");
                    }

                    b.setOnem(onem.getValue());
                    b.setDurum(durum.getValue());
                    b.setTespitTarihi(tespit);
                    b.setAciklama(aciklama.getText().trim());

                    boolean basarili = mevcut == null
                        ? dao.ekle(b)
                        : dao.guncelle(b);

                    if (!basarili) {
                        throw new SQLException(
                            "Kayıt tamamlanamadı.");
                    }

                } catch (IllegalArgumentException e) {

                    event.consume();
                    hata.setText(e.getMessage());
                    scroll.setVvalue(1);

                } catch (SQLException e) {

                    event.consume();
                    hata.setText("Veri tabanı kayıt hatası.");
                    e.printStackTrace();
                    scroll.setVvalue(1);
                }
            });

            dialog.showAndWait().ifPresent(result -> {

                if (result == kaydet) {
                    yenile();
                    messageLabel.setText("Bulgu kaydedildi.");
                }
            });

        } catch (SQLException e) {

            hataGoster("Bulgu formu açılamadı.", e);
        }
    }

    @FXML
    private void detayGoster() {

        Bulgu b = seciliBulgu();

        if (b == null) return;

        String mesafe = "Hesaplanamadı";

        try {

            for (KayipKisi k : kisiDAO.listele()) {

                if (k.getId() == b.getKayipKisiId()) {

                    mesafe = String.format(
                        Locale.US, "%.3f km",
                        b.mesafeHesapla(
                            k.getEnlem(), k.getBoylam()));

                    break;
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        Alert alert = new Alert(Alert.AlertType.INFORMATION);

        alert.setTitle("PUSULA");
        alert.setHeaderText(b.getBaslik());

        alert.setContentText(
            "Bulgu ID: " + b.getId() +
            "\nTür: " + b.getBulguTuru() +
            "\nKayıp kişi: " + bosDeger(b.getKayipKisiAdi()) +
            "\nEkip: " + bosDeger(b.getEkipAdi()) +
            "\nBölge: " + bosDeger(b.getBolgeAdi()) +
            "\nÖnem: " + b.getOnem() +
            "\nDurum: " + b.getDurum() +
            "\nTespit tarihi: " +
                (b.getTespitTarihi() == null
                    ? "-"
                    : b.getTespitTarihi().format(tarihFormati)) +
            "\nSon bilinen konuma uzaklık: " + mesafe +
            "\n\nAçıklama: " + bosDeger(b.getAciklama())
        );

        alert.getDialogPane().setMinWidth(500);

        temaUygula(alert.getDialogPane());

        alert.showAndWait();
    }

    @FXML
    private void durumDegistir() {

        Bulgu b = seciliBulgu();

        if (b == null) return;

        ChoiceDialog<String> dialog = new ChoiceDialog<>(
            b.getDurum(),
            "INCELENMEDI",
            "INCELENIYOR",
            "ILISKILI",
            "ILISKISIZ"
        );

        dialog.setTitle("PUSULA");
        dialog.setHeaderText("Bulgu durumunu değiştir");
        dialog.setContentText("Durum:");

        temaUygula(dialog.getDialogPane());

        dialog.showAndWait().ifPresent(durum -> {

            try {

                if (dao.durumGuncelle(b.getId(), durum)) {
                    yenile();
                } else {
                    hataGoster("Durum güncellenemedi.", null);
                }

            } catch (SQLException e) {
                hataGoster("Durum güncellenemedi.", e);
            }
        });
    }

    @FXML
    private void haritadaGoster() {

        Bulgu b = seciliBulgu();

        if (b != null && haritaListener != null) {
            haritaListener.accept(b);
        }
    }

    @FXML
    private void tumBulgulariGoster() {

        if (tumHaritaListener != null) {
            tumHaritaListener.accept(List.copyOf(bulgular));
        }
    }

    @FXML
    private void sil() {

        Bulgu b = seciliBulgu();

        if (b == null) return;

        ButtonType sil = new ButtonType(
            "Sil", ButtonBar.ButtonData.OK_DONE);

        ButtonType iptal = new ButtonType(
            "İptal", ButtonBar.ButtonData.CANCEL_CLOSE);

        Alert alert = new Alert(
            Alert.AlertType.CONFIRMATION,
            b.getBaslik() + " silinecek.",
            sil, iptal
        );

        alert.setTitle("PUSULA");
        alert.setHeaderText("Bulgu silinsin mi?");

        temaUygula(alert.getDialogPane());

        if (alert.showAndWait().orElse(iptal) != sil) {
            return;
        }

        try {

            if (dao.sil(b.getId())) {
                yenile();
            } else {
                hataGoster("Bulgu silinemedi.", null);
            }

        } catch (SQLException e) {
            hataGoster("Bulgu silinemedi.", e);
        }
    }

    private Bulgu seciliBulgu() {

        Bulgu b = bulguTable.getSelectionModel()
            .getSelectedItem();

        if (b == null) {
            messageLabel.setText("Önce bir bulgu seçin.");
        }

        return b;
    }

    private void alanEkle(
            GridPane grid, int satir,
            String baslik, Node alan) {

        Label label = new Label(baslik);

        label.setWrapText(true);
        label.setMinWidth(155);

        if (baslik.endsWith("*")) {
            label.getStyleClass().add("required-label");
        }

        if (alan instanceof Region region) {
            region.setMaxWidth(Double.MAX_VALUE);
        }

        GridPane.setHgrow(alan, Priority.ALWAYS);

        grid.add(label, 0, satir);
        grid.add(alan, 1, satir);
    }

    private String bosDeger(String deger) {

        return deger == null || deger.isBlank()
            ? "Belirtilmedi" : deger;
    }

    private void temaUygula(DialogPane pane) {

        var css = getClass().getResource("/css/form.css");

        if (css != null) {
            pane.getStylesheets().add(css.toExternalForm());
        }

        Node cancel = pane.lookupButton(ButtonType.CANCEL);

        if (cancel instanceof Button button) {
            button.setText("İptal");
        }
    }

    private void hataGoster(String mesaj, Exception e) {

        messageLabel.setText(mesaj);

        if (e != null) e.printStackTrace();

        Alert alert = new Alert(Alert.AlertType.ERROR);

        alert.setTitle("PUSULA");
        alert.setHeaderText("İşlem başarısız");
        alert.setContentText(mesaj);

        temaUygula(alert.getDialogPane());

        alert.showAndWait();
    }
}
