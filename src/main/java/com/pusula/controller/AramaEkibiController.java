package com.pusula.controller;
import com.pusula.util.Gorunum;
import com.pusula.util.KayitFormu;
import com.pusula.util.Tema;
import com.pusula.util.DetayPenceresi;
import static com.pusula.util.KayitFormu.alan;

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

    @FXML private javafx.scene.layout.VBox seciliDetay;

    @FXML
    private void initialize() {
        javafx.application.Platform.runLater(() -> {
            Gorunum.panel(ekipTable, seciliDetay, x -> x.getEkipAdi()+" · "+x.getPersonelSayisi()+" personel · "+Gorunum.ad(x.getDurum())+"\nLider: "+Gorunum.ad(x.getEkipLideri())+"\nTelefon: "+Gorunum.ad(x.getTelefon())+"\nAçıklama: "+Gorunum.ad(x.getAciklama()));
            Gorunum.kolon(turColumn);
        });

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

                    setText(Gorunum.ad(item));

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

        KayitFormu form = new KayitFormu(ekipTable.getScene().getWindow(),
            KayitFormu.Tur.EKIP, mevcut != null);

        // FORM ALANLARI

        TextField adField = new TextField();

        adField.setPromptText(
            "Örn. Alfa Arama Ekibi"
        );

        TextField liderField = new TextField();

        liderField.setPromptText(
            "Ad ve soyad"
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
            "05XX XXX XX XX"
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
            "Ekiple ilgili notlar"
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
            "Haritadan seç"
        );

        Button konumSilButton = new Button(
            "Kaldır"
        );

        konumSilButton.getStyleClass().add(
            "tool-button"
        );

        Runnable konumuGuncelle = () -> {

            if (konum[0] == null) {

                konumLabel.setText(
                    "İsteğe bağlı"
                );

                konumLabel.setStyle(
                    "-fx-text-fill: -pusula-soluk;"
                );

                konumButton.setText(
                    "Haritadan seç"
                );

                konumSilButton.setDisable(true);

            } else {

                konumLabel.setText(
                    String.format(
                        Locale.US,
                        "%.6f, %.6f",
                        konum[0].getLatitude(),
                        konum[0].getLongitude()
                    )
                );

                konumLabel.setStyle(
                    "-fx-text-fill: #77dbb0;" +
                    "-fx-font-weight: bold;"
                );

                konumButton.setText(
                    "Konumu değiştir"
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
                form.pencere(),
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

        Gorunum.combo(durumCombo);
        form.satir(alan("Ekip adı *", adField), alan("Ekip lideri *", liderField));
        form.satir(alan("Ekip türü *", turCombo), alan("Personel sayısı *", personelField));
        form.satir(alan("Telefon", telefonField), alan("Durum", durumCombo));
        form.konum("Ekip konumu", konumLabel, konumButton, konumSilButton);
        form.satir(alan("Açıklama", aciklamaField));

        Label hataLabel = form.hata();
        Button kaydetButton = form.kaydetDugmesi();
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

                } catch (IllegalArgumentException e) {

                    event.consume();

                    hataLabel.setText(
                        e.getMessage()
                    );

                } catch (SQLException e) {

                    event.consume();

                    hataLabel.setText(
                        "Veri tabanı kayıt hatası."
                    );

                    e.printStackTrace();
                }
            }
        );

        if (form.goster()) {
            yenile();

            messageLabel.setText(
                duzenleme
                    ? "Ekip başarıyla güncellendi."
                    : "Yeni arama ekibi oluşturuldu."
            );
        }
    }

    @FXML
    private void detayGoster() {

        AramaEkibi ekip = seciliEkip();

        if (ekip == null) {
            return;
        }

        new DetayPenceresi(ekipTable.getScene().getWindow(), "Ekip ayrıntıları")
            .satir("Ekip adı", ekip.getEkipAdi())
            .satir("Ekip ID", ekip.getId())
            .satir("Ekip lideri", ekip.getEkipLideri())
            .satir("Ekip türü", ekip.getEkipTuru())
            .satir("Personel sayısı", ekip.getPersonelSayisi())
            .satir("Telefon", ekip.getTelefon())
            .satir("Durum", Gorunum.ad(ekip.getDurum()))
            .satir("Konum", ekip.konumuVarMi()
                ? String.format(Locale.US, "%.6f, %.6f", ekip.getEnlem(), ekip.getBoylam())
                : null)
            .satir("Açıklama", ekip.getAciklama())
            .goster();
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

        Tema.pencere(onay.getDialogPane());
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

        Tema.pencere(alert.getDialogPane());
        alert.showAndWait();
    }
}
