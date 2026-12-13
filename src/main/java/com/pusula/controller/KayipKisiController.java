
package com.pusula.controller;

import com.pusula.dao.KayipKisiDAO;
import com.pusula.model.KayipKisi;
import com.pusula.map.MapCoordinate;
import com.pusula.map.KonumSecici;

import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;

import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.sql.SQLException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

import java.util.Locale;
import java.util.function.Consumer;

public class KayipKisiController {

    @FXML private Label toplamLabel;
    @FXML private Label arananLabel;
    @FXML private Label bulunanLabel;
    @FXML private Label messageLabel;

    @FXML private TextField aramaField;

    @FXML private TableView<KayipKisi> kisiTable;

    @FXML private TableColumn<KayipKisi, Number> idColumn;
    @FXML private TableColumn<KayipKisi, String> adColumn;
    @FXML private TableColumn<KayipKisi, Number> yasColumn;
    @FXML private TableColumn<KayipKisi, String> tarihColumn;
    @FXML private TableColumn<KayipKisi, String> yerColumn;
    @FXML private TableColumn<KayipKisi, String> durumColumn;

    private final KayipKisiDAO dao =
        new KayipKisiDAO();

    private final ObservableList<KayipKisi> kisiler =
        FXCollections.observableArrayList();

    private final DateTimeFormatter tarihFormati =
        DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    private final Locale turkce =
        Locale.forLanguageTag("tr-TR");

    private Consumer<KayipKisi> haritaListener;

    private MapCoordinate seciliKonum;

    // BASLANGIC

    @FXML
    private void initialize() {

        idColumn.setCellValueFactory(data ->
            new SimpleIntegerProperty(
                data.getValue().getId()
            )
        );

        adColumn.setCellValueFactory(data ->
            new SimpleStringProperty(
                data.getValue().getTamAd()
            )
        );

        yasColumn.setCellValueFactory(data ->
            new SimpleIntegerProperty(
                data.getValue().getYas()
            )
        );

        tarihColumn.setCellValueFactory(data ->
            new SimpleStringProperty(
                data.getValue().getKaybolmaTarihi() == null
                    ? "-"
                    : data.getValue()
                        .getKaybolmaTarihi()
                        .format(tarihFormati)
            )
        );

        yerColumn.setCellValueFactory(data ->
            new SimpleStringProperty(
                data.getValue().getSonGorulenYer()
            )
        );

        durumColumn.setCellValueFactory(data ->
            new SimpleStringProperty(
                data.getValue().getDurum()
            )
        );

        durumColumn.setCellFactory(column ->
            new TableCell<>() {

                @Override
                protected void updateItem(
                        String item,
                        boolean empty) {

                    super.updateItem(item, empty);

                    if (empty || item == null) {

                        setText(null);
                        setStyle("");
                        return;
                    }

                    setText(item);

                    if ("BULUNDU".equals(item)) {

                        setStyle(
                            "-fx-text-fill: #55b881;" +
                            "-fx-font-weight: bold;"
                        );

                    } else {

                        setStyle(
                            "-fx-text-fill: #e65c5c;" +
                            "-fx-font-weight: bold;"
                        );
                    }
                }
            }
        );

        FilteredList<KayipKisi> filtreli =
            new FilteredList<>(kisiler, kisi -> true);

        aramaField.textProperty().addListener(
            (obs, eski, yeni) -> {

                String aranan = yeni == null
                    ? ""
                    : yeni.toLowerCase(turkce).trim();

                filtreli.setPredicate(kisi -> {

                    if (aranan.isEmpty()) {
                        return true;
                    }

                    String metin =
                        kisi.getTamAd() + " " +
                        kisi.getSonGorulenYer() + " " +
                        kisi.getDurum();

                    return metin
                        .toLowerCase(turkce)
                        .contains(aranan);
                });
            }
        );

        SortedList<KayipKisi> sirali =
            new SortedList<>(filtreli);

        sirali.comparatorProperty().bind(
            kisiTable.comparatorProperty()
        );

        kisiTable.setItems(sirali);

        kisiTable.setColumnResizePolicy(
            TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN
        );

        kisiTable.setRowFactory(table -> {

            TableRow<KayipKisi> row =
                new TableRow<>();

            row.setOnMouseClicked(event -> {

                if (event.getClickCount() == 2
                        && !row.isEmpty()) {

                    kisiTable.getSelectionModel()
                        .select(row.getItem());

                    detayGoster();
                }
            });

            return row;
        });

        yenile();
    }

    // DASHBOARD BAGLANTISI

    public void setHaritaListener(
            Consumer<KayipKisi> listener) {

        this.haritaListener = listener;
    }

    public void setSeciliKonum(
            double enlem,
            double boylam) {

        this.seciliKonum =
            new MapCoordinate(enlem, boylam);
    }

    // VERILERI YUKLE

    @FXML
    private void yenile() {

        try {

            kisiler.setAll(dao.listele());

            long aranan = kisiler.stream()
                .filter(k ->
                    "ARANIYOR".equals(k.getDurum())
                )
                .count();

            long bulunan = kisiler.stream()
                .filter(k ->
                    "BULUNDU".equals(k.getDurum())
                )
                .count();

            toplamLabel.setText(
                String.valueOf(kisiler.size())
            );

            arananLabel.setText(
                String.valueOf(aranan)
            );

            bulunanLabel.setText(
                String.valueOf(bulunan)
            );

            messageLabel.setText(
                kisiler.size() + " kişi listelendi."
            );

        } catch (SQLException e) {

            hataGoster(
                "Kayıp kişi kayıtları yüklenemedi.",
                e
            );
        }
    }

    // YENI KAYIT

    @FXML
    private void yeniKayit() {

        formAc(null);
    }

    // KAYIT DUZENLEME

    @FXML
    private void duzenle() {

        KayipKisi kisi = seciliKisi();

        if (kisi != null) {
            formAc(kisi);
        }
    }

    // KAYIT FORMU

    private void formAc(KayipKisi mevcut) {

        boolean duzenleme = mevcut != null;

        Dialog<ButtonType> dialog =
            new Dialog<>();

        dialog.setTitle("PUSULA");

        dialog.setHeaderText(
            duzenleme
                ? "Kayıp kişi kaydını düzenle"
                : "Yeni kayıp kişi kaydı"
        );

        dialog.initOwner(
            kisiTable.getScene().getWindow()
        );

        dialog.setResizable(true);

        ButtonType kaydetType = new ButtonType(
            "Kaydet",
            ButtonBar.ButtonData.OK_DONE
        );

        ButtonType iptalType = new ButtonType(
            "İptal",
            ButtonBar.ButtonData.CANCEL_CLOSE
        );

        DialogPane pane = dialog.getDialogPane();

        pane.getButtonTypes().addAll(
            kaydetType,
            iptalType
        );

        pane.setPrefWidth(760);
        pane.setPrefHeight(750);

        pane.getStyleClass().add("record-dialog");

        var css = getClass().getResource(
            "/css/kayip-kisiler.css"
        );

        if (css != null) {
            pane.getStylesheets().add(
                css.toExternalForm()
            );
        }

        // FORM ALANLARI

        TextField adField = new TextField();
        TextField soyadField = new TextField();
        TextField yasField = new TextField();

        ComboBox<String> cinsiyetCombo =
            new ComboBox<>();

        cinsiyetCombo.getItems().addAll(
            "Erkek",
            "Kadın",
            "Belirtilmedi"
        );

        cinsiyetCombo.setValue("Belirtilmedi");

        TextField boyField = new TextField();
        TextField kiloField = new TextField();

        TextArea fizikselField = new TextArea();

        fizikselField.setPrefRowCount(2);
        fizikselField.setWrapText(true);

        TextField kiyafetField = new TextField();

        DatePicker tarihPicker =
            new DatePicker(LocalDate.now());

        TextField saatField = new TextField(
            LocalTime.now().format(
                DateTimeFormatter.ofPattern("HH:mm")
            )
        );

        TextField yerField = new TextField();

        ComboBox<String> durumCombo =
            new ComboBox<>();

        durumCombo.getItems().addAll(
            "ARANIYOR",
            "BULUNDU"
        );

        durumCombo.setValue("ARANIYOR");

        TextArea aciklamaField = new TextArea();

        aciklamaField.setPrefRowCount(3);
        aciklamaField.setWrapText(true);

        // KONUM BILGISI

        MapCoordinate[] konum = {null};

        if (duzenleme) {

            konum[0] = new MapCoordinate(
                mevcut.getEnlem(),
                mevcut.getBoylam()
            );
        }

        Label konumLabel = new Label(
            "Henüz konum seçilmedi."
        );

        konumLabel.setWrapText(true);

        konumLabel.setStyle(
            "-fx-text-fill: #a5afb9;"
        );

        Button konumButton = new Button(
            "Haritadan konum seç"
        );

        konumButton.setMaxWidth(Double.MAX_VALUE);

        konumButton.getStyleClass().add(
            "primary-button"
        );

        Runnable konumYazisiniGuncelle = () -> {

            if (konum[0] == null) {

                konumLabel.setText(
                    "Henüz konum seçilmedi."
                );

                konumLabel.setStyle(
                    "-fx-text-fill: #a5afb9;"
                );

            } else {

                konumLabel.setText(
                    String.format(
                        Locale.US,
                        "Konum seçildi: %.6f, %.6f",
                        konum[0].getLatitude(),
                        konum[0].getLongitude()
                    )
                );

                konumLabel.setStyle(
                    "-fx-text-fill: #55b881;" +
                    "-fx-font-weight: bold;"
                );

                konumButton.setText(
                    "Haritadan konumu değiştir"
                );
            }
        };

        konumButton.setOnAction(event -> {

            MapCoordinate baslangic =
                konum[0] != null
                    ? konum[0]
                    : seciliKonum;

            KonumSecici.sec(
                pane.getScene().getWindow(),
                baslangic
            ).ifPresent(coordinate -> {

                konum[0] = coordinate;

                konumYazisiniGuncelle.run();
            });
        });

        VBox konumPaneli = new VBox(
            8,
            konumButton,
            konumLabel
        );

        konumPaneli.setMaxWidth(
            Double.MAX_VALUE
        );

        konumYazisiniGuncelle.run();

        // DUZENLEMEDE MEVCUT BILGILER

        if (duzenleme) {

            adField.setText(mevcut.getAd());

            soyadField.setText(mevcut.getSoyad());

            yasField.setText(
                String.valueOf(mevcut.getYas())
            );

            if (mevcut.getCinsiyet() != null
                    && !mevcut.getCinsiyet().isBlank()) {

                cinsiyetCombo.setValue(
                    mevcut.getCinsiyet()
                );
            }

            boyField.setText(
                mevcut.getBoy() > 0
                    ? String.valueOf(mevcut.getBoy())
                    : ""
            );

            kiloField.setText(
                mevcut.getKilo() > 0
                    ? String.valueOf(mevcut.getKilo())
                    : ""
            );

            fizikselField.setText(
                mevcut.getFizikselOzellikler()
            );

            kiyafetField.setText(
                mevcut.getKiyafet()
            );

            if (mevcut.getKaybolmaTarihi() != null) {

                tarihPicker.setValue(
                    mevcut.getKaybolmaTarihi()
                        .toLocalDate()
                );

                saatField.setText(
                    mevcut.getKaybolmaTarihi()
                        .toLocalTime()
                        .format(
                            DateTimeFormatter.ofPattern(
                                "HH:mm"
                            )
                        )
                );
            }

            yerField.setText(
                mevcut.getSonGorulenYer()
            );

            durumCombo.setValue(
                mevcut.getDurum()
            );

            aciklamaField.setText(
                mevcut.getAciklama()
            );
        }

        // ALAN IPUCLARI

        adField.setPromptText("Kişinin adı");

        soyadField.setPromptText("Kişinin soyadı");

        yasField.setPromptText("Örn. 35");

        boyField.setPromptText("Örn. 175");

        kiloField.setPromptText("Örn. 70");

        saatField.setPromptText("SS:DD");

        yerField.setPromptText(
            "Mahalle, sokak veya bölge adı"
        );

        fizikselField.setPromptText(
            "Saç rengi, göz rengi, ayırt edici özellikler"
        );

        kiyafetField.setPromptText(
            "Son görüldüğünde giydiği kıyafet"
        );

        // FORM YERLESIMI

        GridPane grid = new GridPane();

        grid.setHgap(18);
        grid.setVgap(12);

        grid.setPadding(
            new Insets(15, 20, 15, 20)
        );

        ColumnConstraints solKolon =
            new ColumnConstraints();

        solKolon.setMinWidth(170);
        solKolon.setPrefWidth(185);

        ColumnConstraints sagKolon =
            new ColumnConstraints();

        sagKolon.setMinWidth(220);
        sagKolon.setHgrow(Priority.ALWAYS);
        sagKolon.setFillWidth(true);

        grid.getColumnConstraints().addAll(
            solKolon,
            sagKolon
        );

        int satir = 0;

        alanEkle(grid, satir++, "Ad *", adField);

        alanEkle(grid, satir++, "Soyad *", soyadField);

        alanEkle(grid, satir++, "Yaş *", yasField);

        alanEkle(grid, satir++, "Cinsiyet", cinsiyetCombo);

        alanEkle(grid, satir++, "Boy (cm)", boyField);

        alanEkle(grid, satir++, "Kilo (kg)", kiloField);

        alanEkle(
            grid, satir++,
            "Fiziksel özellikler",
            fizikselField
        );

        alanEkle(grid, satir++, "Kıyafet", kiyafetField);

        alanEkle(
            grid, satir++,
            "Kaybolma tarihi *",
            tarihPicker
        );

        alanEkle(
            grid, satir++,
            "Saat (SS:DD) *",
            saatField
        );

        alanEkle(
            grid, satir++,
            "Son görülen yer",
            yerField
        );

        alanEkle(
            grid, satir++,
            "Son bilinen konum *",
            konumPaneli
        );

        alanEkle(grid, satir++, "Durum", durumCombo);

        alanEkle(
            grid, satir++,
            "Açıklama",
            aciklamaField
        );

        Label zorunluLabel = new Label(
            "* Zorunlu alanlar"
        );

        zorunluLabel.setStyle(
            "-fx-text-fill: #d99546;"
        );

        grid.add(
            zorunluLabel,
            0,
            satir++,
            2,
            1
        );

        Label hataLabel = new Label();

        hataLabel.setWrapText(true);

        hataLabel.setStyle(
            "-fx-text-fill: #e65c5c;"
        );

        grid.add(
            hataLabel,
            0,
            satir,
            2,
            1
        );

        ScrollPane scrollPane =
            new ScrollPane(grid);

        scrollPane.setFitToWidth(true);

        scrollPane.setHbarPolicy(
            ScrollPane.ScrollBarPolicy.NEVER
        );

        scrollPane.setVbarPolicy(
            ScrollPane.ScrollBarPolicy.AS_NEEDED
        );

        scrollPane.setPrefViewportHeight(570);

        pane.setContent(scrollPane);

        Node kaydetButton =
            pane.lookupButton(kaydetType);

        kaydetButton.getStyleClass().add(
            "primary-button"
        );

        pane.lookupButton(iptalType)
            .getStyleClass().add("tool-button");

        // KAYDETME VE DOGRULAMA

        kaydetButton.addEventFilter(
            ActionEvent.ACTION,
            event -> {

                hataLabel.setText("");

                try {

                    String ad =
                        adField.getText().trim();

                    String soyad =
                        soyadField.getText().trim();

                    if (ad.isEmpty()
                            || soyad.isEmpty()) {

                        throw new IllegalArgumentException(
                            "Ad ve soyad zorunludur."
                        );
                    }

                    if (ad.length() > 50
                            || soyad.length() > 50) {

                        throw new IllegalArgumentException(
                            "Ad ve soyad en fazla 50 karakter olabilir."
                        );
                    }

                    if (yasField.getText().isBlank()) {

                        throw new IllegalArgumentException(
                            "Yaş alanı zorunludur."
                        );
                    }

                    int yas = Integer.parseInt(
                        yasField.getText().trim()
                    );

                    if (yas < 0 || yas > 120) {

                        throw new IllegalArgumentException(
                            "Yaş 0 ile 120 arasında olmalıdır."
                        );
                    }

                    int boy = boyField.getText().isBlank()
                        ? 0
                        : Integer.parseInt(
                            boyField.getText().trim()
                        );

                    int kilo = kiloField.getText().isBlank()
                        ? 0
                        : Integer.parseInt(
                            kiloField.getText().trim()
                        );

                    if (boy < 0 || boy > 300) {

                        throw new IllegalArgumentException(
                            "Geçerli bir boy değeri girin."
                        );
                    }

                    if (kilo < 0 || kilo > 700) {

                        throw new IllegalArgumentException(
                            "Geçerli bir kilo değeri girin."
                        );
                    }

                    if (tarihPicker.getValue() == null) {

                        throw new IllegalArgumentException(
                            "Kaybolma tarihini seçin."
                        );
                    }

                    LocalTime saat;

                    try {

                        saat = LocalTime.parse(
                            saatField.getText().trim(),
                            DateTimeFormatter.ofPattern("HH:mm")
                        );

                    } catch (Exception ex) {

                        throw new IllegalArgumentException(
                            "Saati 14:30 biçiminde girin."
                        );
                    }

                    LocalDateTime kaybolmaTarihi =
                        LocalDateTime.of(
                            tarihPicker.getValue(),
                            saat
                        );

                    if (kaybolmaTarihi.isAfter(
                            LocalDateTime.now())) {

                        throw new IllegalArgumentException(
                            "Kaybolma tarihi gelecekte olamaz."
                        );
                    }

                    if (konum[0] == null) {

                        throw new IllegalArgumentException(
                            "Haritadan son bilinen konumu seçin."
                        );
                    }

                    double enlem =
                        konum[0].getLatitude();

                    double boylam =
                        konum[0].getLongitude();

                    if (!Double.isFinite(enlem)
                            || !Double.isFinite(boylam)
                            || Math.abs(enlem) > 85.05112878
                            || Math.abs(boylam) > 180) {

                        throw new IllegalArgumentException(
                            "Seçilen harita konumu geçersiz."
                        );
                    }

                    if (yerField.getText().length() > 255) {

                        throw new IllegalArgumentException(
                            "Son görülen yer en fazla 255 karakter olabilir."
                        );
                    }

                    KayipKisi kisi = new KayipKisi();

                    if (duzenleme) {
                        kisi.setId(mevcut.getId());
                    }

                    kisi.setAd(ad);
                    kisi.setSoyad(soyad);
                    kisi.setYas(yas);

                    kisi.setCinsiyet(
                        cinsiyetCombo.getValue()
                    );

                    kisi.setBoy(boy);
                    kisi.setKilo(kilo);

                    kisi.setFizikselOzellikler(
                        fizikselField.getText().trim()
                    );

                    kisi.setKiyafet(
                        kiyafetField.getText().trim()
                    );

                    kisi.setKaybolmaTarihi(
                        kaybolmaTarihi
                    );

                    kisi.setSonGorulenYer(
                        yerField.getText().trim()
                    );

                    kisi.setEnlem(enlem);
                    kisi.setBoylam(boylam);

                    kisi.setDurum(
                        durumCombo.getValue()
                    );

                    kisi.setAciklama(
                        aciklamaField.getText().trim()
                    );

                    boolean basarili = duzenleme
                        ? dao.guncelle(kisi)
                        : dao.ekle(kisi);

                    if (!basarili) {

                        throw new SQLException(
                            "Kayıt işlemi tamamlanamadı."
                        );
                    }

                } catch (NumberFormatException e) {

                    event.consume();

                    hataLabel.setText(
                        "Yaş, boy ve kilo alanlarına sayı girin."
                    );

                    scrollPane.setVvalue(1);

                } catch (IllegalArgumentException e) {

                    event.consume();

                    hataLabel.setText(e.getMessage());

                    scrollPane.setVvalue(1);

                } catch (SQLException e) {

                    event.consume();

                    hataLabel.setText(
                        "Veri tabanı kayıt hatası."
                    );

                    e.printStackTrace();

                    scrollPane.setVvalue(1);
                }
            }
        );

        dialog.showAndWait().ifPresent(result -> {

            if (result == kaydetType) {

                yenile();

                messageLabel.setText(
                    duzenleme
                        ? "Kayıt başarıyla güncellendi."
                        : "Yeni kayıp kişi kaydedildi."
                );
            }
        });
    }

    // FORM YERLESIM YARDIMCISI

    private void alanEkle(
            GridPane grid,
            int satir,
            String baslik,
            Node alan) {

        Label label = new Label(baslik);

        label.setWrapText(true);

        label.setMinWidth(160);

        if (baslik.endsWith("*")) {

            label.setStyle(
                "-fx-text-fill: #d99546;"
            );
        }

        if (alan instanceof Region region) {

            region.setMaxWidth(Double.MAX_VALUE);
        }

        GridPane.setHgrow(
            alan,
            Priority.ALWAYS
        );

        grid.add(label, 0, satir);
        grid.add(alan, 1, satir);
    }

    // DETAY GOSTER

    @FXML
    private void detayGoster() {

        KayipKisi kisi = seciliKisi();

        if (kisi == null) {
            return;
        }

        Alert alert = new Alert(
            Alert.AlertType.INFORMATION
        );

        alert.setTitle("PUSULA");

        alert.setHeaderText(
            kisi.getTamAd()
        );

        String detay =

            "Kayıt ID: " + kisi.getId() +

            "\nYaş: " + kisi.getYas() +

            "\nCinsiyet: " +
            bosDeger(kisi.getCinsiyet()) +

            "\nBoy: " +
            (kisi.getBoy() > 0
                ? kisi.getBoy() + " cm"
                : "Belirtilmedi") +

            "\nKilo: " +
            (kisi.getKilo() > 0
                ? kisi.getKilo() + " kg"
                : "Belirtilmedi") +

            "\nFiziksel özellikler: " +
            bosDeger(kisi.getFizikselOzellikler()) +

            "\nKıyafet: " +
            bosDeger(kisi.getKiyafet()) +

            "\nKaybolma tarihi: " +
            (kisi.getKaybolmaTarihi() == null
                ? "-"
                : kisi.getKaybolmaTarihi()
                    .format(tarihFormati)) +

            "\nSon görülen yer: " +
            bosDeger(kisi.getSonGorulenYer()) +

            "\nDurum: " + kisi.getDurum() +

            "\n\nAçıklama: " +
            bosDeger(kisi.getAciklama());

        alert.setContentText(detay);

        alert.getDialogPane().setMinWidth(480);

        alert.showAndWait();
    }

    // HARITADA GOSTER

    @FXML
    private void haritadaGoster() {

        KayipKisi kisi = seciliKisi();

        if (kisi == null) {
            return;
        }

        if (haritaListener != null) {

            haritaListener.accept(kisi);

        } else {

            messageLabel.setText(
                "Harita bağlantısı bulunamadı."
            );
        }
    }

    // KAYIT SILME

    @FXML
    private void sil() {

        KayipKisi kisi = seciliKisi();

        if (kisi == null) {
            return;
        }

        Alert onay = new Alert(
            Alert.AlertType.CONFIRMATION
        );

        onay.setTitle("PUSULA");

        onay.setHeaderText(
            "Kayıt silinsin mi?"
        );

        onay.setContentText(
            kisi.getTamAd() +
            " isimli kişinin kaydı silinecek."
        );

        ButtonType silType = new ButtonType(
            "Sil",
            ButtonBar.ButtonData.OK_DONE
        );

        ButtonType iptalType = new ButtonType(
            "İptal",
            ButtonBar.ButtonData.CANCEL_CLOSE
        );

        onay.getButtonTypes().setAll(
            silType,
            iptalType
        );

        if (onay.showAndWait().orElse(iptalType)
                != silType) {

            return;
        }

        try {

            if (dao.sil(kisi.getId())) {

                yenile();

                messageLabel.setText(
                    "Kayıt başarıyla silindi."
                );

            } else {

                messageLabel.setText(
                    "Kayıt silinemedi."
                );
            }

        } catch (SQLException e) {

            if (e.getErrorCode() == 1451) {

                hataGoster(
                    "Bu kişiye bağlı arama bölgeleri veya bulgular bulunduğu için kayıt silinemez.",
                    e
                );

            } else {

                hataGoster(
                    "Kayıt silinemedi.",
                    e
                );
            }
        }
    }

    // YARDIMCI METOTLAR

    private KayipKisi seciliKisi() {

        KayipKisi kisi =
            kisiTable.getSelectionModel()
                .getSelectedItem();

        if (kisi == null) {

            messageLabel.setText(
                "Lütfen tablodan bir kişi seçin."
            );
        }

        return kisi;
    }

    private String bosDeger(String deger) {

        return deger == null || deger.isBlank()
            ? "Belirtilmedi"
            : deger;
    }

    private void hataGoster(
            String mesaj,
            Exception e) {

        messageLabel.setText(mesaj);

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
