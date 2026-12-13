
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
import java.util.*;
import java.util.function.Consumer;

public class AramaBolgesiController {

    @FXML private Label toplamLabel;
    @FXML private Label alanLabel;
    @FXML private Label tamamlananLabel;
    @FXML private Label ilerlemeLabel;
    @FXML private Label messageLabel;

    @FXML private ProgressBar ilerlemeBar;
    @FXML private TextField aramaField;

    @FXML private TableView<AramaBolgesi> bolgeTable;

    @FXML private TableColumn<AramaBolgesi, Number> idColumn;
    @FXML private TableColumn<AramaBolgesi, String> adColumn;
    @FXML private TableColumn<AramaBolgesi, String> kisiColumn;
    @FXML private TableColumn<AramaBolgesi, String> ekipColumn;
    @FXML private TableColumn<AramaBolgesi, String> alanColumn;
    @FXML private TableColumn<AramaBolgesi, String> oncelikColumn;
    @FXML private TableColumn<AramaBolgesi, String> durumColumn;

    private final AramaBolgesiDAO dao =
        new AramaBolgesiDAO();

    private final KayipKisiDAO kisiDAO =
        new KayipKisiDAO();

    private final AramaEkibiDAO ekipDAO =
        new AramaEkibiDAO();

    private final ObservableList<AramaBolgesi> bolgeler =
        FXCollections.observableArrayList();

    private Consumer<AramaBolgesi> haritaListener;
    private Consumer<List<AramaBolgesi>> tumHaritaListener;
    private Runnable cizimListener;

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

        adColumn.setCellValueFactory(d ->
            new SimpleStringProperty(d.getValue().getBolgeAdi()));

        kisiColumn.setCellValueFactory(d ->
            new SimpleStringProperty(d.getValue().getKayipKisiAdi()));

        ekipColumn.setCellValueFactory(d ->
            new SimpleStringProperty(
                d.getValue().getEkipAdi() == null
                    ? "Atanmadı"
                    : d.getValue().getEkipAdi()));

        alanColumn.setCellValueFactory(d ->
            new SimpleStringProperty(
                String.format(Locale.US, "%.3f",
                    d.getValue().getAlanKm2())));

        oncelikColumn.setCellValueFactory(d ->
            new SimpleStringProperty(d.getValue().getOncelik()));

        durumColumn.setCellValueFactory(d ->
            new SimpleStringProperty(d.getValue().getDurum()));

        durumColumn.setCellFactory(column ->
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
                        case "TAMAMLANDI" -> "#55b881";
                        case "ARANIYOR" -> "#d99546";
                        default -> "#e4c454";
                    };

                    setStyle(
                        "-fx-text-fill:" + renk + ";" +
                        "-fx-font-weight:bold;"
                    );
                }
            });

        FilteredList<AramaBolgesi> filtreli =
            new FilteredList<>(bolgeler, b -> true);

        aramaField.textProperty().addListener((obs, eski, yeni) -> {

            String aranan = yeni == null
                ? ""
                : yeni.toLowerCase(Locale.forLanguageTag("tr-TR"));

            filtreli.setPredicate(b -> {

                String metin =
                    b.getBolgeAdi() + " " +
                    b.getKayipKisiAdi() + " " +
                    b.getEkipAdi() + " " +
                    b.getDurum();

                return metin.toLowerCase(
                    Locale.forLanguageTag("tr-TR")
                ).contains(aranan);
            });
        });

        SortedList<AramaBolgesi> sirali =
            new SortedList<>(filtreli);

        sirali.comparatorProperty().bind(
            bolgeTable.comparatorProperty()
        );

        bolgeTable.setItems(sirali);

        bolgeTable.setColumnResizePolicy(
            TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN
        );

        yenile();
    }

    public void setHaritaListener(
            Consumer<AramaBolgesi> listener) {
        haritaListener = listener;
    }

    public void setTumHaritaListener(
            Consumer<List<AramaBolgesi>> listener) {
        tumHaritaListener = listener;
    }

    public void setCizimListener(Runnable listener) {
        cizimListener = listener;
    }

    @FXML
    private void yenile() {

        try {

            bolgeler.setAll(dao.listele());

            long tamamlanan = bolgeler.stream()
                .filter(AramaBolgesi::arandiMi)
                .count();

            double alan = bolgeler.stream()
                .mapToDouble(AramaBolgesi::getAlanKm2)
                .sum();

            double ilerleme = bolgeler.isEmpty()
                ? 0
                : (double) tamamlanan / bolgeler.size();

            toplamLabel.setText(
                String.valueOf(bolgeler.size()));

            alanLabel.setText(
                String.format(Locale.US, "%.3f km²", alan));

            tamamlananLabel.setText(
                String.valueOf(tamamlanan));

            ilerlemeLabel.setText(
                Math.round(ilerleme * 100) + "%");

            ilerlemeBar.setProgress(ilerleme);

            messageLabel.setText(
                bolgeler.size() + " bölge listelendi.");

        } catch (SQLException e) {
            hataGoster("Bölgeler yüklenemedi.", e);
        }
    }

    @FXML
    private void yeniBolge() {
        formAc(null, null, null);
    }

    @FXML
    private void haritadanCiz() {

        if (cizimListener != null) {
            cizimListener.run();
        } else {
            yeniBolge();
        }
    }

    public void koordinatlardanOlustur(
            MapCoordinate birinci,
            MapCoordinate ikinci) {

        formAc(null, birinci, ikinci);
    }

    @FXML
    private void duzenle() {

        AramaBolgesi b = seciliBolge();

        if (b != null) {
            formAc(b, null, null);
        }
    }

    private List<Secenek> ekipSecenekleri()
            throws SQLException {

        List<Secenek> sonuc = new ArrayList<>();

        sonuc.add(new Secenek(null, "Ekip atanmadı"));

        for (AramaEkibi e : ekipDAO.listele()) {

            sonuc.add(new Secenek(
                e.getId(),
                e.getEkipAdi() + " - " + e.getDurum()
            ));
        }

        return sonuc;
    }

    private void secenekSec(
            ComboBox<Secenek> combo,
            Integer id) {

        for (Secenek s : combo.getItems()) {

            if (Objects.equals(s.id(), id)) {
                combo.setValue(s);
                return;
            }
        }

        combo.getSelectionModel().selectFirst();
    }

    private void formAc(
            AramaBolgesi mevcut,
            MapCoordinate birinci,
            MapCoordinate ikinci) {

        try {

            List<KayipKisi> kisiler = kisiDAO.listele();

            if (kisiler.isEmpty()) {

                hataGoster(
                    "Önce bir kayıp kişi kaydı oluşturun.",
                    null
                );

                return;
            }

            Dialog<ButtonType> dialog = new Dialog<>();

            dialog.setTitle("PUSULA");

            dialog.setHeaderText(mevcut == null
                ? "Yeni arama bölgesi oluştur"
                : "Arama bölgesini düzenle");

            dialog.initOwner(
                bolgeTable.getScene().getWindow());

            dialog.setResizable(true);

            ButtonType kaydet = new ButtonType(
                "Kaydet", ButtonBar.ButtonData.OK_DONE);

            ButtonType iptal = new ButtonType(
                "İptal", ButtonBar.ButtonData.CANCEL_CLOSE);

            DialogPane pane = dialog.getDialogPane();

            pane.getButtonTypes().addAll(kaydet, iptal);

            pane.setPrefWidth(780);
            pane.setPrefHeight(680);

            temaUygula(pane);

            TextField ad = new TextField();

            ad.setPromptText("Örn. Sektör A-01");

            ComboBox<Secenek> kisi = new ComboBox<>();

            for (KayipKisi k : kisiler) {

                kisi.getItems().add(new Secenek(
                    k.getId(),
                    k.getTamAd() + " (#" + k.getId() + ")"
                ));
            }

            kisi.getSelectionModel().selectFirst();

            ComboBox<Secenek> ekip = new ComboBox<>();

            ekip.getItems().setAll(ekipSecenekleri());
            ekip.getSelectionModel().selectFirst();

            ComboBox<String> oncelik = new ComboBox<>();

            oncelik.getItems().addAll(
                "DUSUK", "NORMAL", "YUKSEK", "KRITIK");

            oncelik.setValue("NORMAL");

            ComboBox<String> durum = new ComboBox<>();

            durum.getItems().addAll(
                "BEKLIYOR", "ARANIYOR", "TAMAMLANDI");

            durum.setValue("BEKLIYOR");

            TextArea aciklama = new TextArea();

            aciklama.setWrapText(true);
            aciklama.setPrefRowCount(3);

            BolgeSecici.Sonuc[] secim = {null};

            if (birinci != null && ikinci != null) {

                secim[0] = new BolgeSecici.Sonuc(
                    birinci, ikinci);
            }

            if (mevcut != null) {

                ad.setText(mevcut.getBolgeAdi());

                secenekSec(kisi, mevcut.getKayipKisiId());
                secenekSec(ekip, mevcut.getEkipId());

                oncelik.setValue(mevcut.getOncelik());
                durum.setValue(mevcut.getDurum());

                aciklama.setText(mevcut.getAciklama());

                secim[0] = new BolgeSecici.Sonuc(
                    new MapCoordinate(
                        mevcut.getKuzey(),
                        mevcut.getBati()),
                    new MapCoordinate(
                        mevcut.getGuney(),
                        mevcut.getDogu())
                );
            }

            Label bolgeBilgi = new Label();

            bolgeBilgi.setWrapText(true);

            Button bolgeButton = new Button(
                "Haritadan bölge seç");

            bolgeButton.setMaxWidth(Double.MAX_VALUE);

            bolgeButton.getStyleClass().add(
                "primary-button");

            Runnable bilgiGuncelle = () -> {

                if (secim[0] == null) {

                    bolgeBilgi.setText(
                        "Henüz arama bölgesi seçilmedi.");

                    bolgeBilgi.setStyle(
                        "-fx-text-fill:#89949f;");

                    return;
                }

                AramaBolgesi gecici = new AramaBolgesi();

                gecici.koordinatlariAyarla(
                    secim[0].birinci().getLatitude(),
                    secim[0].birinci().getLongitude(),
                    secim[0].ikinci().getLatitude(),
                    secim[0].ikinci().getLongitude()
                );

                bolgeBilgi.setText(String.format(
                    Locale.US,
                    "Bölge seçildi. Alan: %.3f km²",
                    gecici.getAlanKm2()
                ));

                bolgeBilgi.setStyle(
                    "-fx-text-fill:#55b881;");

                bolgeButton.setText(
                    "Haritadan bölgeyi değiştir");
            };

            bolgeButton.setOnAction(event -> {

                MapCoordinate merkez = null;

                if (secim[0] != null) {

                    merkez = new MapCoordinate(
                        (secim[0].birinci().getLatitude() +
                         secim[0].ikinci().getLatitude()) / 2,

                        (secim[0].birinci().getLongitude() +
                         secim[0].ikinci().getLongitude()) / 2
                    );

                } else if (kisi.getValue() != null) {

                    for (KayipKisi k : kisiler) {

                        if (k.getId() == kisi.getValue().id()) {

                            merkez = new MapCoordinate(
                                k.getEnlem(),
                                k.getBoylam());

                            break;
                        }
                    }
                }

                BolgeSecici.sec(
                    pane.getScene().getWindow(),
                    merkez,
                    secim[0]
                ).ifPresent(s -> {

                    secim[0] = s;
                    bilgiGuncelle.run();
                });
            });

            bilgiGuncelle.run();

            VBox bolgePanel = new VBox(
                8, bolgeButton, bolgeBilgi);

            GridPane grid = formGrid();

            alanEkle(grid, 0, "Bölge adı *", ad);
            alanEkle(grid, 1, "Kayıp kişi *", kisi);
            alanEkle(grid, 2, "Arama ekibi", ekip);
            alanEkle(grid, 3, "Arama bölgesi *", bolgePanel);
            alanEkle(grid, 4, "Öncelik *", oncelik);
            alanEkle(grid, 5, "Durum *", durum);
            alanEkle(grid, 6, "Açıklama", aciklama);

            Label zorunlu = new Label("* Zorunlu alanlar");

            zorunlu.getStyleClass().add("required-label");

            grid.add(zorunlu, 0, 7, 2, 1);

            Label hata = new Label();

            hata.setWrapText(true);
            hata.getStyleClass().add("error-label");

            grid.add(hata, 0, 8, 2, 1);

            ScrollPane scroll = new ScrollPane(grid);

            scroll.setFitToWidth(true);
            scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);

            pane.setContent(scroll);

            Node kaydetButton = pane.lookupButton(kaydet);

            kaydetButton.getStyleClass().add("primary-button");

            kaydetButton.addEventFilter(
                ActionEvent.ACTION, event -> {

                hata.setText("");

                try {

                    if (ad.getText().isBlank() ||
                        ad.getText().trim().length() > 100) {

                        throw new IllegalArgumentException(
                            "Bölge adı 1-100 karakter olmalıdır.");
                    }

                    if (kisi.getValue() == null) {

                        throw new IllegalArgumentException(
                            "Kayıp kişi seçin.");
                    }

                    if (secim[0] == null) {

                        throw new IllegalArgumentException(
                            "Haritadan arama bölgesi seçin.");
                    }

                    Integer ekipId = ekip.getValue() == null
                        ? null
                        : ekip.getValue().id();

                    if ("ARANIYOR".equals(durum.getValue())
                            && ekipId == null) {

                        throw new IllegalArgumentException(
                            "Aranan bölgeye ekip atanmalıdır.");
                    }

                    AramaBolgesi b = new AramaBolgesi();

                    if (mevcut != null) {
                        b.setId(mevcut.getId());
                    }

                    b.setBolgeAdi(ad.getText().trim());
                    b.setKayipKisiId(kisi.getValue().id());
                    b.setEkipId(ekipId);

                    b.koordinatlariAyarla(
                        secim[0].birinci().getLatitude(),
                        secim[0].birinci().getLongitude(),
                        secim[0].ikinci().getLatitude(),
                        secim[0].ikinci().getLongitude()
                    );

                    if (!b.koordinatlarGecerliMi()) {

                        throw new IllegalArgumentException(
                            "Geçersiz arama bölgesi.");
                    }

                    b.setOncelik(oncelik.getValue());
                    b.setDurum(durum.getValue());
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
                    messageLabel.setText("Bölge kaydedildi.");
                }
            });

        } catch (SQLException e) {

            hataGoster("Kayıt formu açılamadı.", e);
        }
    }

    @FXML
    private void ekipAta() {

        AramaBolgesi b = seciliBolge();

        if (b == null) return;

        try {

            ChoiceDialog<Secenek> dialog =
                new ChoiceDialog<>();

            dialog.getItems().setAll(ekipSecenekleri());

            for (Secenek s : dialog.getItems()) {

                if (Objects.equals(s.id(), b.getEkipId())) {
                    dialog.setSelectedItem(s);
                    break;
                }
            }

            dialog.setTitle("PUSULA");
            dialog.setHeaderText("Arama ekibi ata");
            dialog.setContentText("Ekip:");

            temaUygula(dialog.getDialogPane());

            dialog.showAndWait().ifPresent(s -> {

                if (s.id() == null &&
                    "ARANIYOR".equals(b.getDurum())) {

                    hataGoster(
                        "Aranan bölgenin ekibi kaldırılamaz.",
                        null);

                    return;
                }

                try {

                    if (dao.ekipAta(b.getId(), s.id())) {
                        yenile();
                    } else {
                        hataGoster("Ekip atanamadı.", null);
                    }

                } catch (SQLException e) {
                    hataGoster("Ekip atanamadı.", e);
                }
            });

        } catch (SQLException e) {
            hataGoster("Ekipler yüklenemedi.", e);
        }
    }

    @FXML
    private void durumDegistir() {

        AramaBolgesi b = seciliBolge();

        if (b == null) return;

        ChoiceDialog<String> dialog = new ChoiceDialog<>(
            b.getDurum(),
            "BEKLIYOR", "ARANIYOR", "TAMAMLANDI"
        );

        dialog.setTitle("PUSULA");
        dialog.setHeaderText("Bölge durumunu değiştir");
        dialog.setContentText("Durum:");

        temaUygula(dialog.getDialogPane());

        dialog.showAndWait().ifPresent(durum -> {

            if ("ARANIYOR".equals(durum)
                    && b.getEkipId() == null) {

                hataGoster("Önce ekip atayın.", null);
                return;
            }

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

        AramaBolgesi b = seciliBolge();

        if (b != null && haritaListener != null) {
            haritaListener.accept(b);
        }
    }

    @FXML
    private void tumBolgeleriGoster() {

        if (tumHaritaListener != null) {
            tumHaritaListener.accept(List.copyOf(bolgeler));
        }
    }

    @FXML
    private void sil() {

        AramaBolgesi b = seciliBolge();

        if (b == null) return;

        ButtonType sil = new ButtonType(
            "Sil", ButtonBar.ButtonData.OK_DONE);

        ButtonType iptal = new ButtonType(
            "İptal", ButtonBar.ButtonData.CANCEL_CLOSE);

        Alert alert = new Alert(
            Alert.AlertType.CONFIRMATION,
            b.getBolgeAdi() + " silinecek.",
            sil, iptal
        );

        alert.setTitle("PUSULA");
        alert.setHeaderText("Bölge silinsin mi?");

        temaUygula(alert.getDialogPane());

        if (alert.showAndWait().orElse(iptal) != sil) {
            return;
        }

        try {

            if (dao.sil(b.getId())) {
                yenile();
            } else {
                hataGoster("Bölge silinemedi.", null);
            }

        } catch (SQLException e) {
            hataGoster("Bölge silinemedi.", e);
        }
    }

    private AramaBolgesi seciliBolge() {

        AramaBolgesi b =
            bolgeTable.getSelectionModel().getSelectedItem();

        if (b == null) {
            messageLabel.setText("Önce bir bölge seçin.");
        }

        return b;
    }

    private GridPane formGrid() {

        GridPane grid = new GridPane();

        grid.setPadding(new Insets(20));
        grid.setHgap(18);
        grid.setVgap(14);

        ColumnConstraints sol = new ColumnConstraints();

        sol.setMinWidth(165);
        sol.setPrefWidth(180);

        ColumnConstraints sag = new ColumnConstraints();

        sag.setMinWidth(240);
        sag.setHgrow(Priority.ALWAYS);
        sag.setFillWidth(true);

        grid.getColumnConstraints().addAll(sol, sag);

        return grid;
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
