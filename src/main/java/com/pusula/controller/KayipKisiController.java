package com.pusula.controller;
import com.pusula.util.Gorunum;
import com.pusula.util.KayitFormu;
import com.pusula.util.Tema;
import com.pusula.util.DetayPenceresi;
import static com.pusula.util.KayitFormu.alan;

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

    @FXML private javafx.scene.layout.VBox seciliDetay;

    @FXML
    private void initialize() {
        javafx.application.Platform.runLater(() -> {
            Gorunum.panel(kisiTable, seciliDetay, x -> x.getTamAd()+" · "+x.getYas()+" yaş · "+Gorunum.ad(x.getDurum())+"\nSon görülen yer: "+Gorunum.ad(x.getSonGorulenYer())+"\nKıyafet: "+Gorunum.ad(x.getKiyafet())+"\nAçıklama: "+Gorunum.ad(x.getAciklama()));
        });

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

                    setText(Gorunum.ad(item));

                    if ("BULUNDU".equals(item)) {

                        setStyle(
                            "-fx-text-fill: #77dbb0;" +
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

        KayitFormu form = new KayitFormu(kisiTable.getScene().getWindow(),
            KayitFormu.Tur.KISI, mevcut != null);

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
            "Henüz seçilmedi"
        );

        konumLabel.setWrapText(true);

        konumLabel.setStyle(
            "-fx-text-fill: -pusula-soluk;"
        );

        Button konumButton = new Button(
            "Haritadan seç"
        );

        Runnable konumYazisiniGuncelle = () -> {

            if (konum[0] == null) {

                konumLabel.setText(
                    "Henüz seçilmedi"
                );

                konumLabel.setStyle(
                    "-fx-text-fill: -pusula-soluk;"
                );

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

                konumYazisiniGuncelle.run();
            });
        });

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
            "Saç, göz rengi ve ayırt edici özellikler"
        );

        kiyafetField.setPromptText(
            "Son görüldüğünde giydikleri"
        );

        Gorunum.combo(durumCombo);
        aciklamaField.setPromptText("Aramaya yardımcı olabilecek ek bilgiler");
        form.satir(alan("Ad *", adField), alan("Soyad *", soyadField), alan("Durum", durumCombo));
        form.satir(alan("Yaş *", yasField), alan("Cinsiyet", cinsiyetCombo),
            alan("Boy (cm)", boyField), alan("Kilo (kg)", kiloField));
        form.satir(alan("Fiziksel özellikler", fizikselField), alan("Kıyafet", kiyafetField));
        form.satir(alan("Kaybolma tarihi *", tarihPicker), alan("Saat (SS:DD) *", saatField),
            alan("Son görülen yer", yerField));
        form.konum("Son bilinen konum *", konumLabel, konumButton);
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

                } catch (IllegalArgumentException e) {

                    event.consume();

                    hataLabel.setText(e.getMessage());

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
                    ? "Kayıt başarıyla güncellendi."
                    : "Yeni kayıp kişi kaydedildi."
            );
        }
    }

    @FXML
    private void detayGoster() {

        KayipKisi kisi = seciliKisi();

        if (kisi == null) {
            return;
        }

        new DetayPenceresi(kisiTable.getScene().getWindow(), "Kayıp kişi ayrıntıları")
            .satir("Ad soyad", kisi.getTamAd())
            .satir("Kayıt ID", kisi.getId())
            .satir("Durum", Gorunum.ad(kisi.getDurum()))
            .satir("Yaş", kisi.getYas())
            .satir("Cinsiyet", kisi.getCinsiyet())
            .satir("Boy", kisi.getBoy() > 0 ? kisi.getBoy() + " cm" : null)
            .satir("Kilo", kisi.getKilo() > 0 ? kisi.getKilo() + " kg" : null)
            .satir("Fiziksel özellikler", kisi.getFizikselOzellikler())
            .satir("Kıyafet", kisi.getKiyafet())
            .satir("Kaybolma tarihi", kisi.getKaybolmaTarihi() == null
                ? null : kisi.getKaybolmaTarihi().format(tarihFormati))
            .satir("Son görülen yer", kisi.getSonGorulenYer())
            .satir("Açıklama", kisi.getAciklama())
            .goster();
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

        Tema.pencere(onay.getDialogPane());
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
