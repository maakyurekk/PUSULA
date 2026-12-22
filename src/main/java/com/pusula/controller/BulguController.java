package com.pusula.controller;
import com.pusula.util.Gorunum;
import com.pusula.util.KayitFormu;
import com.pusula.util.Tema;
import com.pusula.util.DetayPenceresi;
import static com.pusula.util.KayitFormu.alan;

import com.pusula.dao.*;
import com.pusula.model.*;
import com.pusula.map.*;

import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.*;
import javafx.collections.transformation.*;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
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

    @FXML private javafx.scene.layout.VBox seciliDetay;

    @FXML
    private void initialize() {
        javafx.application.Platform.runLater(() -> {
            Gorunum.panel(bulguTable, seciliDetay, x -> x.getBaslik()+" · "+Gorunum.ad(x.getOnem())+" · "+Gorunum.ad(x.getDurum())+"\nKişi: "+Gorunum.ad(x.getKayipKisiAdi())+" · Bölge: "+Gorunum.ad(x.getBolgeAdi())+"\nEkip: "+Gorunum.ad(x.getEkipAdi())+"\n"+Gorunum.ad(x.getAciklama()));
            Gorunum.kolon(turColumn);
            Gorunum.kolon(durumColumn);
        });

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

                    setText(Gorunum.ad(item));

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

            KayitFormu form = new KayitFormu(bulguTable.getScene().getWindow(),
                KayitFormu.Tur.BULGU, mevcut != null);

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
                "Haritadan seç");

            Runnable konumGuncelle = () -> {

                if (konum[0] == null) {

                    konumBilgi.setText(
                        "Henüz seçilmedi");

                    konumBilgi.setStyle(
                        "-fx-text-fill:-pusula-soluk;");

                } else {

                    konumBilgi.setText(
                        String.format(Locale.US, "%.6f, %.6f",
                            konum[0].getLatitude(), konum[0].getLongitude()));

                    konumBilgi.setStyle(
                        "-fx-text-fill:#77dbb0;");

                    konumButton.setText(
                        "Konumu değiştir");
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
                    form.pencere(),
                    baslangic
                ).ifPresent(c -> {

                    konum[0] = c;
                    konumGuncelle.run();
                });
            });

            konumGuncelle.run();

            Gorunum.combo(tur);
            Gorunum.combo(onem);
            Gorunum.combo(durum);
            aciklama.setPromptText("Bulgunun özellikleri ve gözlemler");
            form.satir(alan("Bulgu başlığı *", baslik), alan("Bulgu türü *", tur));
            form.satir(alan("Kayıp kişi *", kisi), alan("Arama ekibi", ekip), alan("Arama bölgesi", bolge));
            form.satir(alan("Önem derecesi *", onem), alan("Durum *", durum));
            form.satir(alan("Tespit tarihi *", tarih), alan("Tespit saati *", saat));
            form.konum("Bulgu konumu *", konumBilgi, konumButton);
            form.satir(alan("Açıklama", aciklama));

            Label hata = form.hata();
            Button kaydetButton = form.kaydetDugmesi();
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

                } catch (SQLException e) {

                    event.consume();
                    hata.setText("Veri tabanı kayıt hatası.");
                    e.printStackTrace();
                }
            });

            if (form.goster()) {
                yenile();
                messageLabel.setText("Bulgu kaydedildi.");
            }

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

        new DetayPenceresi(bulguTable.getScene().getWindow(), "Bulgu ayrıntıları")
            .satir("Başlık", b.getBaslik())
            .satir("Bulgu ID", b.getId())
            .satir("Tür", Gorunum.ad(b.getBulguTuru()))
            .satir("Kayıp kişi", b.getKayipKisiAdi())
            .satir("Ekip", b.getEkipAdi())
            .satir("Bölge", b.getBolgeAdi())
            .satir("Önem", Gorunum.ad(b.getOnem()))
            .satir("Durum", Gorunum.ad(b.getDurum()))
            .satir("Tespit tarihi", b.getTespitTarihi() == null
                ? null : b.getTespitTarihi().format(tarihFormati))
            .satir("Son bilinen konuma uzaklık", mesafe)
            .satir("Açıklama", b.getAciklama())
            .goster();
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
        dialog.setContentText("Durum");
        Tema.durumSecimi(dialog);

        Tema.pencere(dialog.getDialogPane());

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

        Tema.pencere(alert.getDialogPane());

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


    private void hataGoster(String mesaj, Exception e) {

        messageLabel.setText(mesaj);

        if (e != null) e.printStackTrace();

        Alert alert = new Alert(Alert.AlertType.ERROR);

        alert.setTitle("PUSULA");
        alert.setHeaderText("İşlem başarısız");
        alert.setContentText(mesaj);

        Tema.pencere(alert.getDialogPane());

        alert.showAndWait();
    }
}
