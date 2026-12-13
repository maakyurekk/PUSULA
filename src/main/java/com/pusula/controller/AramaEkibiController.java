
package com.pusula.controller;

import com.pusula.dao.AramaEkibiDAO;
import com.pusula.model.AramaEkibi;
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
import java.util.Locale;
import java.util.function.Consumer;

public class AramaEkibiController {

    @FXML private Label toplamLabel;
    @FXML private Label personelLabel;
    @FXML private Label hazirLabel;
    @FXML private Label gorevLabel;
    @FXML private Label messageLabel;

    @FXML private TextField aramaField;

    @FXML private TableView<AramaEkibi> ekipTable;

    @FXML private TableColumn<AramaEkibi, Number> idColumn;
    @FXML private TableColumn<AramaEkibi, String> adColumn;
    @FXML private TableColumn<AramaEkibi, String> liderColumn;
    @FXML private TableColumn<AramaEkibi, Number> personelColumn;
    @FXML private TableColumn<AramaEkibi, String> turColumn;
    @FXML private TableColumn<AramaEkibi, String> durumColumn;

    private final AramaEkibiDAO dao =
        new AramaEkibiDAO();

    private final ObservableList<AramaEkibi> ekipler =
        FXCollections.observableArrayList();

    private final Locale turkce =
        Locale.forLanguageTag("tr-TR");

    private Consumer<AramaEkibi> haritaListener;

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
                data.getValue().getEkipAdi()
            )
        );

        liderColumn.setCellValueFactory(data ->
            new SimpleStringProperty(
                data.getValue().getEkipLideri()
            )
        );

        personelColumn.setCellValueFactory(data ->
            new SimpleIntegerProperty(
                data.getValue().getPersonelSayisi()
            )
        );

        turColumn.setCellValueFactory(data ->
            new SimpleStringProperty(
                data.getValue().getEkipTuru()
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

                    String renk = switch (item) {

                        case "HAZIR" -> "#55b881";

                        case "GOREVDE" -> "#d99546";

                        case "DINLENIYOR" -> "#579bdf";

                        default -> "#89949f";
                    };

                    setStyle(
                        "-fx-text-fill: " + renk + ";" +
                        "-fx-font-weight: bold;"
                    );
                }
            }
        );

        FilteredList<AramaEkibi> filtreli =
            new FilteredList<>(ekipler, ekip -> true);

        aramaField.textProperty().addListener(
            (obs, eski, yeni) -> {

                String aranan = yeni == null
                    ? ""
                    : yeni.trim().toLowerCase(turkce);

                filtreli.setPredicate(ekip -> {

                    if (aranan.isEmpty()) {
                        return true;
                    }

                    String metin =
                        ekip.getEkipAdi() + " " +
                        ekip.getEkipLideri() + " " +
                        ekip.getEkipTuru() + " " +
                        ekip.getDurum();

                    return metin
                        .toLowerCase(turkce)
                        .contains(aranan);
                });
            }
        );

        SortedList<AramaEkibi> sirali =
            new SortedList<>(filtreli);

        sirali.comparatorProperty().bind(
            ekipTable.comparatorProperty()
        );

        ekipTable.setItems(sirali);

        ekipTable.setColumnResizePolicy(
            TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN
        );

        yenile();
    }

    // DASHBOARD BAGLANTISI

    public void setHaritaListener(
            Consumer<AramaEkibi> listener) {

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

            ekipler.setAll(dao.listele());

            int toplamPersonel = ekipler.stream()
                .mapToInt(AramaEkibi::getPersonelSayisi)
                .sum();

            long hazir = ekipler.stream()
                .filter(e ->
                    "HAZIR".equals(e.getDurum())
                )
                .count();

            long gorevde = ekipler.stream()
                .filter(e ->
                    "GOREVDE".equals(e.getDurum())
                )
                .count();

            toplamLabel.setText(
                String.valueOf(ekipler.size())
            );

            personelLabel.setText(
                String.valueOf(toplamPersonel)
            );

            hazirLabel.setText(
                String.valueOf(hazir)
            );

            gorevLabel.setText(
                String.valueOf(gorevde)
            );

            messageLabel.setText(
                ekipler.size() + " ekip listelendi."
            );

        } catch (SQLException e) {

            hataGoster(
                "Arama ekipleri yüklenemedi.",
                e
            );
        }
    }

    // YENI EKIP

    @FXML
    private void yeniEkip() {

        formAc(null);
    }

    // EKIP DUZENLEME

    @FXML
    private void duzenle() {

        AramaEkibi ekip = seciliEkip();

        if (ekip != null) {
            formAc(ekip);
        }
    }

    // EKIP KAYIT FORMU

    private void formAc(AramaEkibi mevcut) {

        boolean duzenleme = mevcut != null;

        Dialog<ButtonType> dialog =
            new Dialog<>();

        dialog.setTitle("PUSULA");

        dialog.setHeaderText(
            duzenleme
                ? "Arama ekibini düzenle"
                : "Yeni arama ekibi oluştur"
        );

        dialog.initOwner(
            ekipTable.getScene().getWindow()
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
        pane.setPrefHeight(700);

        pane.getStyleClass().add("team-dialog");

        var css = getClass().getResource(
            "/css/arama-ekipleri.css"
        );

        if (css != null) {

            pane.getStylesheets().add(
                css.toExternalForm()
            );
        }

        // FORM ALANLARI

        TextField adField = new TextField();

        adField.setPromptText(
            "Örn. Alfa Arama Ekibi"
        );

        TextField liderField = new TextField();

        liderField.setPromptText(
            "Ekip liderinin adı ve soyadı"
        );

        TextField personelField = new TextField();

        personelField.setPromptText(
            "Örn. 6"
        );

        ComboBox<String> turCombo =
            new ComboBox<>();

        turCombo.getItems().addAll(
            "Kara arama ekibi",
            "İHA ekibi",
            "Köpekli arama ekibi",
            "Sağlık ekibi",
            "Su altı arama ekibi",
            "Lojistik ekibi"
        );

        turCombo.setValue("Kara arama ekibi");

        TextField telefonField = new TextField();

        telefonField.setPromptText(
            "İletişim numarası (isteğe bağlı)"
        );

        ComboBox<String> durumCombo =
            new ComboBox<>();

        durumCombo.getItems().addAll(
            "HAZIR",
            "GOREVDE",
            "DINLENIYOR",
            "PASIF"
        );

        durumCombo.setValue("HAZIR");

        TextArea aciklamaField = new TextArea();

        aciklamaField.setPrefRowCount(3);
        aciklamaField.setWrapText(true);

        aciklamaField.setPromptText(
            "Ekibe ilişkin ek bilgiler..."
        );

        // HARITADAN KONUM SECIMI

        MapCoordinate[] konum = {null};

        if (duzenleme && mevcut.konumuVarMi()) {

            konum[0] = new MapCoordinate(
                mevcut.getEnlem(),
                mevcut.getBoylam()
            );
        }

        Label konumLabel = new Label();

        konumLabel.setWrapText(true);

        Button konumButton = new Button(
            "Haritadan konum seç"
        );

        konumButton.getStyleClass().add(
            "primary-button"
        );

        konumButton.setMaxWidth(
            Double.MAX_VALUE
        );

        Button konumSilButton = new Button(
            "Konumu kaldır"
        );

        konumSilButton.getStyleClass().add(
            "tool-button"
        );

        Runnable konumuGuncelle = () -> {

            if (konum[0] == null) {

                konumLabel.setText(
                    "Konum belirtilmedi. " +
                    "İsteğe bağlı olarak seçebilirsiniz."
                );

                konumLabel.setStyle(
                    "-fx-text-fill: #89949f;"
                );

                konumButton.setText(
                    "Haritadan konum seç"
                );

                konumSilButton.setDisable(true);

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

                konumSilButton.setDisable(false);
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

                konumuGuncelle.run();
            });
        });

        konumSilButton.setOnAction(event -> {

            konum[0] = null;

            konumuGuncelle.run();
        });

        HBox konumButonlari = new HBox(
            10,
            konumButton,
            konumSilButton
        );

        HBox.setHgrow(
            konumButton,
            Priority.ALWAYS
        );

        konumButonlari.setAlignment(
            Pos.CENTER_LEFT
        );

        VBox konumPaneli = new VBox(
            8,
            konumButonlari,
            konumLabel
        );

        konumuGuncelle.run();

        // MEVCUT EKIP BILGILERI

        if (duzenleme) {

            adField.setText(
                mevcut.getEkipAdi()
            );

            liderField.setText(
                mevcut.getEkipLideri()
            );

            personelField.setText(
                String.valueOf(
                    mevcut.getPersonelSayisi()
                )
            );

            turCombo.setValue(
                mevcut.getEkipTuru()
            );

            telefonField.setText(
                mevcut.getTelefon()
            );

            durumCombo.setValue(
                mevcut.getDurum()
            );

            aciklamaField.setText(
                mevcut.getAciklama()
            );
        }

        // FORM YERLESIMI

        GridPane grid = new GridPane();

        grid.setHgap(18);
        grid.setVgap(14);

        grid.setPadding(
            new Insets(20)
        );

        ColumnConstraints solKolon =
            new ColumnConstraints();

        solKolon.setMinWidth(165);
        solKolon.setPrefWidth(180);

        ColumnConstraints sagKolon =
            new ColumnConstraints();

        sagKolon.setMinWidth(220);

        sagKolon.setHgrow(
            Priority.ALWAYS
        );

        sagKolon.setFillWidth(true);

        grid.getColumnConstraints().addAll(
            solKolon,
            sagKolon
        );

        int satir = 0;

        alanEkle(
            grid, satir++,
            "Ekip adı *",
            adField
        );

        alanEkle(
            grid, satir++,
            "Ekip lideri *",
            liderField
        );

        alanEkle(
            grid, satir++,
            "Personel sayısı *",
            personelField
        );

        alanEkle(
            grid, satir++,
            "Ekip türü *",
            turCombo
        );

        alanEkle(
            grid, satir++,
            "Telefon",
            telefonField
        );

        alanEkle(
            grid, satir++,
            "Durum",
            durumCombo
        );

        alanEkle(
            grid, satir++,
            "Ekip konumu",
            konumPaneli
        );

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
            0, satir++, 2, 1
        );

        Label hataLabel = new Label();

        hataLabel.setWrapText(true);

        hataLabel.setStyle(
            "-fx-text-fill: #e65c5c;"
        );

        grid.add(
            hataLabel,
            0, satir, 2, 1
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

        pane.setContent(scrollPane);

        Node kaydetButton =
            pane.lookupButton(kaydetType);

        kaydetButton.getStyleClass().add(
            "primary-button"
        );

        pane.lookupButton(iptalType)
            .getStyleClass().add("tool-button");

        // KAYDETME ISLEMI

        kaydetButton.addEventFilter(
            ActionEvent.ACTION,
            event -> {

                hataLabel.setText("");

                try {

                    String ad =
                        adField.getText().trim();

                    String lider =
                        liderField.getText().trim();

                    String telefon =
                        telefonField.getText().trim();

                    if (ad.isEmpty()) {

                        throw new IllegalArgumentException(
                            "Ekip adı zorunludur."
                        );
                    }

                    if (lider.isEmpty()) {

                        throw new IllegalArgumentException(
                            "Ekip lideri zorunludur."
                        );
                    }

                    if (personelField.getText().isBlank()) {

                        throw new IllegalArgumentException(
                            "Personel sayısı zorunludur."
                        );
                    }

                    if (ad.length() > 100
                            || lider.length() > 100) {

                        throw new IllegalArgumentException(
                            "Ekip adı ve lider adı en fazla 100 karakter olabilir."
                        );
                    }

                    int personel = Integer.parseInt(
                        personelField.getText().trim()
                    );

                    if (personel < 1
                            || personel > 10000) {

                        throw new IllegalArgumentException(
                            "Personel sayısı 1 ile 10000 arasında olmalıdır."
                        );
                    }

                    if (turCombo.getValue() == null) {

                        throw new IllegalArgumentException(
                            "Ekip türünü seçin."
                        );
                    }

                    if (durumCombo.getValue() == null) {

                        throw new IllegalArgumentException(
                            "Ekip durumunu seçin."
                        );
                    }

                    if (telefon.length() > 20) {

                        throw new IllegalArgumentException(
                            "Telefon numarası en fazla 20 karakter olabilir."
                        );
                    }

                    AramaEkibi ekip =
                        new AramaEkibi();

                    if (duzenleme) {

                        ekip.setId(
                            mevcut.getId()
                        );
                    }

                    ekip.setEkipAdi(ad);

                    ekip.setEkipLideri(lider);

                    ekip.setPersonelSayisi(
                        personel
                    );

                    ekip.setEkipTuru(
                        turCombo.getValue()
                    );

                    ekip.setTelefon(telefon);

                    ekip.setDurum(
                        durumCombo.getValue()
                    );

                    ekip.setAciklama(
                        aciklamaField.getText().trim()
                    );

                    // KONUM ISTEGE BAGLI

                    if (konum[0] != null) {

                        double enlem =
                            konum[0].getLatitude();

                        double boylam =
                            konum[0].getLongitude();

                        if (!Double.isFinite(enlem)
                                || !Double.isFinite(boylam)
                                || Math.abs(enlem) > 85.05112878
                                || Math.abs(boylam) > 180) {

                            throw new IllegalArgumentException(
                                "Seçilen konum geçersiz."
                            );
                        }

                        ekip.setEnlem(enlem);
                        ekip.setBoylam(boylam);

                    } else {

                        ekip.setEnlem(null);
                        ekip.setBoylam(null);
                    }

                    boolean basarili = duzenleme
                        ? dao.guncelle(ekip)
                        : dao.ekle(ekip);

                    if (!basarili) {

                        throw new SQLException(
                            "Ekip kaydedilemedi."
                        );
                    }

                } catch (NumberFormatException e) {

                    event.consume();

                    hataLabel.setText(
                        "Personel sayısına tam sayı girin."
                    );

                    scrollPane.setVvalue(1);

                } catch (IllegalArgumentException e) {

                    event.consume();

                    hataLabel.setText(
                        e.getMessage()
                    );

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
                        ? "Ekip başarıyla güncellendi."
                        : "Yeni arama ekibi oluşturuldu."
                );
            }
        });
    }

    // FORM ALANI OLUSTURMA

    private void alanEkle(
            GridPane grid,
            int satir,
            String baslik,
            Node alan) {

        Label label = new Label(baslik);

        label.setWrapText(true);

        label.setMinWidth(155);

        if (baslik.endsWith("*")) {

            label.setStyle(
                "-fx-text-fill: #d99546;"
            );
        }

        if (alan instanceof Region region) {

            region.setMaxWidth(
                Double.MAX_VALUE
            );
        }

        GridPane.setHgrow(
            alan,
            Priority.ALWAYS
        );

        grid.add(label, 0, satir);
        grid.add(alan, 1, satir);
    }

    // EKIP DETAYLARI

    @FXML
    private void detayGoster() {

        AramaEkibi ekip = seciliEkip();

        if (ekip == null) {
            return;
        }

        Alert alert = new Alert(
            Alert.AlertType.INFORMATION
        );

        alert.setTitle("PUSULA");

        alert.setHeaderText(
            ekip.getEkipAdi()
        );

        String konumBilgisi =
            ekip.konumuVarMi()
                ? "Haritada kayıtlı konum mevcut."
                : "Konum belirtilmedi.";

        alert.setContentText(

            "Ekip ID: " + ekip.getId() +

            "\nEkip lideri: " +
            ekip.getEkipLideri() +

            "\nPersonel sayısı: " +
            ekip.getPersonelSayisi() +

            "\nEkip türü: " +
            ekip.getEkipTuru() +

            "\nTelefon: " +
            bosDeger(ekip.getTelefon()) +

            "\nDurum: " +
            ekip.getDurum() +

            "\nKonum: " +
            konumBilgisi +

            "\n\nAçıklama: " +
            bosDeger(ekip.getAciklama())
        );

        alert.getDialogPane().setMinWidth(480);

        alert.showAndWait();
    }

    // HARITADA GOSTER

    @FXML
    private void haritadaGoster() {

        AramaEkibi ekip = seciliEkip();

        if (ekip == null) {
            return;
        }

        if (!ekip.konumuVarMi()) {

            messageLabel.setText(
                "Bu ekibin kayıtlı konumu bulunmuyor."
            );

            return;
        }

        if (haritaListener != null) {

            haritaListener.accept(ekip);

        } else {

            messageLabel.setText(
                "Harita bağlantısı bulunamadı."
            );
        }
    }

    // EKIP SILME

    @FXML
    private void sil() {

        AramaEkibi ekip = seciliEkip();

        if (ekip == null) {
            return;
        }

        Alert onay = new Alert(
            Alert.AlertType.CONFIRMATION
        );

        onay.setTitle("PUSULA");

        onay.setHeaderText(
            "Arama ekibi silinsin mi?"
        );

        onay.setContentText(
            ekip.getEkipAdi() +
            " isimli ekip silinecek."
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

            if (dao.sil(ekip.getId())) {

                yenile();

                messageLabel.setText(
                    "Ekip başarıyla silindi."
                );

            } else {

                messageLabel.setText(
                    "Ekip silinemedi."
                );
            }

        } catch (SQLException e) {

            hataGoster(
                "Ekip silinemedi.",
                e
            );
        }
    }

    // YARDIMCI METOTLAR

    private AramaEkibi seciliEkip() {

        AramaEkibi ekip =
            ekipTable.getSelectionModel()
                .getSelectedItem();

        if (ekip == null) {

            messageLabel.setText(
                "Lütfen tablodan bir ekip seçin."
            );
        }

        return ekip;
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
