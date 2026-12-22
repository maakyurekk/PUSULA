package com.pusula.util;

import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;

import java.util.function.Function;

public final class Gorunum {

    private Gorunum() {
    }

    // VERİTABANI KODLARINI TÜRKÇE GÖSTERME

    public static String ad(String kod) {

        if (kod == null || kod.isBlank()) {
            return "—";
        }

        return switch (kod) {

            case "TUMU" -> "Tümü";

            // EKİP DURUMLARI

            case "GOREVDE" -> "Görevde";
            case "DINLENIYOR" -> "Dinleniyor";
            case "HAZIR" -> "Hazır";
            case "PASIF" -> "Pasif";

            // KAYIP KİŞİ VE BÖLGE DURUMLARI

            case "ARANIYOR" -> "Aranıyor";
            case "BULUNDU" -> "Bulundu";
            case "TAMAMLANDI" -> "Tamamlandı";
            case "BEKLIYOR" -> "Bekliyor";

            // ÖNCELİK SEVİYELERİ

            case "KRITIK" -> "Kritik";
            case "YUKSEK" -> "Yüksek";
            case "NORMAL" -> "Normal";
            case "DUSUK" -> "Düşük";
            case "ORTA" -> "Orta";

            // BULGU TÜRLERİ

            case "KISISEL_ESYA" -> "Kişisel eşya";
            case "KIYAFET" -> "Kıyafet";
            case "AYAK_IZI" -> "Ayak izi";
            case "GOZLEM" -> "Gözlem";
            case "DIGER" -> "Diğer";

            // BULGU DURUMLARI

            case "INCELENMEDI" -> "İncelenmedi";
            case "INCELENIYOR" -> "İnceleniyor";
            case "ILISKILI" -> "İlişkili";
            case "ILISKISIZ" -> "İlişkisiz";

            // OTURUM İŞLEMLERİ

            case "OTURUM" -> "Oturum";
            case "GIRIS" -> "Giriş";
            case "CIKIS" -> "Çıkış";

            // OPERASYON GEÇMİŞİ

            case "OLUSTURMA" -> "Oluşturma";
            case "SILME" -> "Silme";
            case "GUNCELLEME" -> "Güncelleme";

            case "DURUM_DEGISIKLIGI" ->
                "Durum değişikliği";

            case "GOREVLENDIRME" ->
                "Görevlendirme";

            // MODÜLLER

            case "ARAMA_BOLGESI" -> "Arama bölgesi";
            case "ARAMA_EKIBI" -> "Arama ekibi";
            case "KAYIP_KISI" -> "Kayıp kişi";
            case "BULGU" -> "Bulgu";

            default -> kod;
        };
    }

    // TABLO SÜTUNLARINI TÜRKÇELEŞTİRME

    public static <T> void kolon(
            TableColumn<T, String> kolon) {

        kolon.setCellFactory(c -> new TableCell<>() {

            @Override
            protected void updateItem(
                    String deger,
                    boolean bos) {

                super.updateItem(deger, bos);

                setText(
                    bos ? null : ad(deger)
                );

                setTooltip(
                    bos || deger == null
                        ? null
                        : new Tooltip(getText())
                );
            }
        });
    }

    // AÇILIR LİSTELERİ TÜRKÇELEŞTİRME

    public static void combo(
            ComboBox<String> kutu) {

        kutu.setButtonCell(
            secenekHucresi()
        );

        kutu.setCellFactory(
            liste -> secenekHucresi()
        );

        kutu.setConverter(
            new StringConverter<>() {

                @Override
                public String toString(String kod) {

                    return kod == null
                        ? ""
                        : ad(kod);
                }

                @Override
                public String fromString(String metin) {

                    return kutu.getItems()
                        .stream()
                        .filter(kod ->
                            ad(kod).equals(metin)
                        )
                        .findFirst()
                        .orElse(metin);
                }
            }
        );
    }

    // AÇILIR LİSTE HÜCRELERİ

    private static ListCell<String>
            secenekHucresi() {

        return new ListCell<>() {

            @Override
            protected void updateItem(
                    String kod,
                    boolean bos) {

                super.updateItem(kod, bos);

                setText(
                    bos || kod == null
                        ? null
                        : ad(kod)
                );
            }
        };
    }

    // SEÇİLİ KAYIT DETAY PANELİ

    public static <T> void panel(
            TableView<T> tablo,
            VBox panel,
            Function<T, String> ozet) {

        Label baslik =
            new Label("SEÇİLİ KAYIT");

        baslik.getStyleClass().add(
            "detail-heading"
        );

        // DETAY METNİ

        Label metin = new Label();

        metin.setWrapText(true);

        metin.setMinWidth(0);

        metin.setMaxWidth(
            Double.MAX_VALUE
        );

        // KAYDIRILABİLİR DETAY ALANI

        ScrollPane detay =
            new ScrollPane(metin);

        detay.setFitToWidth(true);

        detay.setHbarPolicy(
            ScrollPane.ScrollBarPolicy.NEVER
        );

        detay.setPrefViewportHeight(84);

        detay.setMinHeight(76);

        detay.setMaxHeight(96);

        detay.getStyleClass().add(
            "detail-scroll"
        );

        panel.getChildren().setAll(
            baslik,
            detay
        );

        // TABLO SEÇİMİNİ TAKİP ET

        var secim = tablo
            .getSelectionModel()
            .selectedItemProperty();

        // KAYIT SEÇİLMEDİĞİNDE PANELİ GİZLE

        panel.visibleProperty().bind(
            secim.isNotNull()
        );

        panel.managedProperty().bind(
            panel.visibleProperty()
        );

        // DETAYLARI GÜNCELLE

        Runnable guncelle = () -> {

            T kayit = secim.get();

            metin.setText(
                kayit == null
                    ? ""
                    : ozet.apply(kayit)
            );

            detay.setVvalue(0);
        };

        // SEÇİM DEĞİŞİKLİKLERİNİ DİNLE

        secim.addListener(
            (obs, eski, yeni) ->
                guncelle.run()
        );

        guncelle.run();
    }
}