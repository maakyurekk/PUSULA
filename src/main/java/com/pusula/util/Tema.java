package com.pusula.util;

import javafx.geometry.Rectangle2D;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.stage.Screen;
import javafx.stage.Window;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;

/** Yalnızca arayüz tercihini, mevcut Windows kullanıcısının profilinde saklar. */
public final class Tema {
    private Tema() {}

    private enum Palet {
        ORMAN("Orman", "orman", "#8fc9aa"),
        TURKUAZ("Turkuaz", "turkuaz", "#50ddc4"),
        MAVI("Mavi", "mavi", "#80b8ff"),
        LILA("Lila", "lila", "#c4a3ff"),
        TURUNCU("Turuncu", "turuncu", "#ffab52");

        final String ad;
        final String kod;
        final String renk;

        Palet(String ad, String kod, String renk) {
            this.ad = ad;
            this.kod = kod;
            this.renk = renk;
        }
    }

    private static Palet aktif = oku();

    private static Path dosya() {
        return Path.of(System.getProperty("user.home"), ".pusula", "tema.txt");
    }

    private static Palet oku() {
        try {
            if (Files.isRegularFile(dosya())) {
                String kod = Files.readString(dosya()).trim();
                return Arrays.stream(Palet.values()).filter(p -> p.kod.equals(kod))
                    .findFirst().orElse(Palet.ORMAN);
            }
        } catch (IOException | SecurityException e) {
            System.err.println("PUSULA tema tercihi okunamadı.");
        }
        return Palet.ORMAN;
    }

    public static void uygula(Parent kok) {
        kok.getStyleClass().removeIf(s -> s.startsWith("palet-"));
        kok.getStyleClass().add("palet-" + aktif.kod);
    }

    public static void menu(MenuButton menu, Parent kok, Label bildirim) {
        uygula(kok);
        Circle renk = new Circle(5, Color.web(aktif.renk));
        menu.setGraphic(renk);
        ToggleGroup grup = new ToggleGroup();
        for (Palet p : Palet.values()) {
            RadioMenuItem secim = new RadioMenuItem(p.ad, new Circle(5, Color.web(p.renk)));
            secim.setToggleGroup(grup);
            secim.setSelected(p == aktif);
            secim.setOnAction(e -> {
                secim.setSelected(true);
                aktif = p;
                renk.setFill(Color.web(p.renk));
                uygula(kok);
                try {
                    Files.createDirectories(dosya().getParent());
                    Files.writeString(dosya(), p.kod);
                    bildirim.setText(p.ad + " tema seçildi.");
                } catch (IOException | SecurityException ex) {
                    bildirim.setText("Tema uygulandı. Tercih yalnızca bu oturumda geçerli.");
                }
            });
            menu.getItems().add(secim);
        }
    }

    public static void durumSecimi(ChoiceDialog<String> dialog) {
        if (dialog.getDialogPane().lookup(".combo-box") instanceof ComboBox<?> kutu) {
            // ChoiceDialog<String> içindeki liste yine özgün durum kodlarını döndürür.
            @SuppressWarnings("unchecked")
            ComboBox<String> durum = (ComboBox<String>) kutu;
            Gorunum.combo(durum);
        }
    }

    public static void pencere(DialogPane panel) {
        uygula(panel);
        panel.setGraphic(null);
        panel.getStylesheets().add(Tema.class.getResource("/css/form.css").toExternalForm());
        if (panel.lookupButton(ButtonType.CANCEL) instanceof Button iptal) iptal.setText("İptal");
        if (panel.lookupButton(ButtonType.OK) instanceof Button onay) onay.setText("Tamam");
        for (ButtonType tur : panel.getButtonTypes()) {
            if (panel.lookupButton(tur) instanceof Button b && "Sil".equals(b.getText())) {
                b.getStyleClass().add("delete-action");
            }
        }
    }

    /** Formun açıldığı monitörün görev çubuğu dışındaki kullanılabilir alanı. */
    public static Rectangle2D ekran(Window sahip) {
        if (sahip == null) return Screen.getPrimary().getVisualBounds();
        return Screen.getScreensForRectangle(sahip.getX() + sahip.getWidth()/2,
                sahip.getY() + sahip.getHeight()/2, 1, 1).stream()
            .findFirst().orElse(Screen.getPrimary()).getVisualBounds();
    }
}
