
package com.pusula.controller;

import com.pusula.dao.OperasyonLogDAO;
import com.pusula.model.OperasyonLog;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.FileChooser;

import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.beans.property.ReadOnlyLongWrapper;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;

import java.io.File;
import java.io.IOException;

import java.nio.file.Files;
import java.nio.charset.StandardCharsets;

import java.sql.SQLException;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import java.util.Locale;

public class OperasyonLogController {

    @FXML private TableView<OperasyonLog> logTable;

    @FXML private TableColumn<OperasyonLog, Number> idColumn;

    @FXML private TableColumn<OperasyonLog, String> tarihColumn;
    @FXML private TableColumn<OperasyonLog, String> kullaniciColumn;
    @FXML private TableColumn<OperasyonLog, String> modulColumn;
    @FXML private TableColumn<OperasyonLog, String> islemColumn;
    @FXML private TableColumn<OperasyonLog, String> hedefColumn;
    @FXML private TableColumn<OperasyonLog, String> aciklamaColumn;

    @FXML private ComboBox<String> modulCombo;
    @FXML private ComboBox<String> islemCombo;

    @FXML private DatePicker baslangicPicker;
    @FXML private DatePicker bitisPicker;

    @FXML private TextField aramaField;

    @FXML private Label toplamLabel;
    @FXML private Label bugunLabel;
    @FXML private Label listelenenLabel;
    @FXML private Label messageLabel;

    private final OperasyonLogDAO dao =
        new OperasyonLogDAO();

    private final ObservableList<OperasyonLog> loglar =
        FXCollections.observableArrayList();

    private FilteredList<OperasyonLog> filtreliLoglar;

    private static final DateTimeFormatter FORMAT =
        DateTimeFormatter.ofPattern(
            "dd.MM.yyyy HH:mm:ss"
        );

    @FXML
    private void initialize() {

        modulCombo.getItems().addAll(

            "TUMU",
            "OTURUM",
            "KAYIP_KISI",
            "ARAMA_EKIBI",
            "ARAMA_BOLGESI",
            "BULGU"
        );

        islemCombo.getItems().addAll(

            "TUMU",
            "GIRIS",
            "CIKIS",
            "OLUSTURMA",
            "GUNCELLEME",
            "SILME",
            "DURUM_DEGISIKLIGI",
            "GOREVLENDIRME"
        );

        modulCombo.setValue("TUMU");
        islemCombo.setValue("TUMU");

        idColumn.setCellValueFactory(c ->
            new ReadOnlyLongWrapper(
                c.getValue().getId()
            ));

        tarihColumn.setCellValueFactory(c ->
            new ReadOnlyStringWrapper(
                c.getValue().getIslemTarihi()
                    .format(FORMAT)
            ));

        kullaniciColumn.setCellValueFactory(c ->
            new ReadOnlyStringWrapper(
                c.getValue().getKullaniciAdi()
            ));

        modulColumn.setCellValueFactory(c ->
            new ReadOnlyStringWrapper(
                c.getValue().getModul()
            ));

        islemColumn.setCellValueFactory(c ->
            new ReadOnlyStringWrapper(
                c.getValue().getIslem()
            ));

        hedefColumn.setCellValueFactory(c ->
            new ReadOnlyStringWrapper(

                c.getValue().getHedefId() == null

                    ? "--"

                    : String.valueOf(
                        c.getValue().getHedefId()
                    )
            ));

        aciklamaColumn.setCellValueFactory(c ->
            new ReadOnlyStringWrapper(
                c.getValue().getAciklama()
            ));

        islemColumn.setCellFactory(column ->

            new TableCell<OperasyonLog, String>() {

                @Override
                protected void updateItem(
                        String item,
                        boolean empty) {

                    super.updateItem(item, empty);

                    setText(empty ? null : item);

                    if (empty || item == null) {

                        setStyle("");
                        return;
                    }

                    String renk = switch (item) {

                        case "GIRIS",
                             "OLUSTURMA" ->
                            "#55b881";

                        case "SILME" ->
                            "#e65c5c";

                        case "GUNCELLEME",
                             "DURUM_DEGISIKLIGI" ->
                            "#d99546";

                        case "GOREVLENDIRME" ->
                            "#579bdf";

                        default ->
                            "#89949f";
                    };

                    setStyle(
                        "-fx-text-fill: " + renk + ";"
                    );
                }
            }
        );

        filtreliLoglar =
            new FilteredList<>(loglar, l -> true);

        SortedList<OperasyonLog> sirali =
            new SortedList<>(filtreliLoglar);

        sirali.comparatorProperty().bind(
            logTable.comparatorProperty()
        );

        logTable.setItems(sirali);

        logTable.setColumnResizePolicy(
            TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN
        );

        aramaField.textProperty().addListener(
            (obs, eski, yeni) -> metinFiltrele()
        );

        logTable.setRowFactory(table -> {

            TableRow<OperasyonLog> row =
                new TableRow<>();

            row.setOnMouseClicked(event -> {

                if (event.getClickCount() == 2
                        && !row.isEmpty()) {

                    detayGoster();
                }
            });

            return row;
        });

        yenile();
    }

    @FXML
    private void yenile() {

        filtrele();
    }

    @FXML
    private void filtrele() {

        LocalDate baslangic =
            baslangicPicker.getValue();

        LocalDate bitis =
            bitisPicker.getValue();

        if (baslangic != null
                && bitis != null
                && baslangic.isAfter(bitis)) {

            messageLabel.setText(
                "Başlangıç tarihi bitişten sonra olamaz."
            );

            return;
        }

        try {

            loglar.setAll(

                dao.filtrele(

                    modulCombo.getValue(),

                    islemCombo.getValue(),

                    baslangic,

                    bitis
                )
            );

            toplamLabel.setText(
                String.valueOf(
                    dao.toplamKayitSayisi()
                )
            );

            bugunLabel.setText(
                String.valueOf(
                    dao.bugunkuKayitSayisi()
                )
            );

            metinFiltrele();

        } catch (SQLException e) {

            hataGoster(
                "Operasyon geçmişi yüklenemedi."
            );

            e.printStackTrace();
        }
    }

    private void metinFiltrele() {

        String arama = aramaField.getText()
            .trim()
            .toLowerCase(
                Locale.forLanguageTag("tr-TR")
            );

        filtreliLoglar.setPredicate(log -> {

            String metin =

                log.getKullaniciAdi() + " "

                + log.getModul() + " "

                + log.getIslem() + " "

                + log.getAciklama() + " "

                + log.getHedefId();

            return metin.toLowerCase(
                Locale.forLanguageTag("tr-TR")
            ).contains(arama);
        });

        listelenenLabel.setText(
            String.valueOf(filtreliLoglar.size())
        );

        messageLabel.setText(

            filtreliLoglar.size()

            + " işlem kaydı listelendi."
        );
    }

    @FXML
    private void filtreleriTemizle() {

        modulCombo.setValue("TUMU");

        islemCombo.setValue("TUMU");

        baslangicPicker.setValue(null);

        bitisPicker.setValue(null);

        aramaField.clear();

        filtrele();
    }

    @FXML
    private void detayGoster() {

        OperasyonLog log = logTable
            .getSelectionModel()
            .getSelectedItem();

        if (log == null) {

            messageLabel.setText(
                "Lütfen bir işlem seçin."
            );

            return;
        }

        Alert alert = new Alert(
            Alert.AlertType.INFORMATION
        );

        alert.setTitle("PUSULA");

        alert.setHeaderText("İşlem detayları");

        alert.setContentText(

            "Kayıt ID: " + log.getId()

            + "\nOperatör: "
            + log.getKullaniciAdi()

            + "\nModül: "
            + log.getModul()

            + "\nİşlem: "
            + log.getIslem()

            + "\nHedef ID: "
            + log.getHedefId()

            + "\nTarih: "
            + log.getIslemTarihi()
                .format(FORMAT)

            + "\n\nAçıklama:\n"
            + log.getAciklama()
        );

        alert.getDialogPane()
            .setPrefWidth(550);

        alert.showAndWait();
    }

    @FXML
    private void csvAktar() {

        if (logTable.getItems().isEmpty()) {

            messageLabel.setText(
                "Dışa aktarılacak kayıt bulunmuyor."
            );

            return;
        }

        FileChooser chooser =
            new FileChooser();

        chooser.setTitle(
            "Operasyon geçmişini dışa aktar"
        );

        chooser.setInitialFileName(

            "PUSULA_Operasyon_"

            + LocalDate.now()

            + ".csv"
        );

        chooser.getExtensionFilters().add(

            new FileChooser.ExtensionFilter(
                "CSV dosyası", "*.csv"
            )
        );

        File file = chooser.showSaveDialog(
            logTable.getScene().getWindow()
        );

        if (file == null) {
            return;
        }

        StringBuilder csv =
            new StringBuilder();

        // Excel Turkce karakter destegi
        csv.append('\uFEFF');

        csv.append(

            "ID;Tarih;Operatör;Modül;"

            + "İşlem;Hedef ID;Açıklama\r\n"
        );

        for (OperasyonLog log :
                logTable.getItems()) {

            csv.append(csvAlan(log.getId()))
                .append(';');

            csv.append(csvAlan(
                log.getIslemTarihi().format(FORMAT)
            )).append(';');

            csv.append(csvAlan(
                log.getKullaniciAdi()
            )).append(';');

            csv.append(csvAlan(
                log.getModul()
            )).append(';');

            csv.append(csvAlan(
                log.getIslem()
            )).append(';');

            csv.append(csvAlan(
                log.getHedefId()
            )).append(';');

            csv.append(csvAlan(
                log.getAciklama()
            )).append("\r\n");
        }

        try {

            Files.writeString(

                file.toPath(),

                csv.toString(),

                StandardCharsets.UTF_8
            );

            messageLabel.setText(

                "Rapor oluşturuldu: "

                + file.getName()
            );

        } catch (IOException e) {

            hataGoster(
                "CSV dosyası oluşturulamadı."
            );

            e.printStackTrace();
        }
    }

    private String csvAlan(Object deger) {

        String metin = deger == null

            ? ""

            : deger.toString();

        // Excel formul enjeksiyonunu onle
        String kontrol = metin.stripLeading();

        if (!kontrol.isEmpty()
                && "=+-@".indexOf(
                    kontrol.charAt(0)
                ) >= 0) {

            metin = "'" + metin;
        }

        return "\""

            + metin.replace("\"", "\"\"")

            + "\"";
    }

    private void hataGoster(String mesaj) {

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
