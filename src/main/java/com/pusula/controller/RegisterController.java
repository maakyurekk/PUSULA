
package com.pusula.controller;

import com.pusula.dao.KullaniciDAO;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.*;

import java.io.IOException;
import java.sql.SQLException;

public class RegisterController {

    @FXML
    private TextField adField;

    @FXML
    private TextField soyadField;

    @FXML
    private TextField usernameField;

    @FXML
    private TextField emailField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private PasswordField confirmPasswordField;

    @FXML
    private Label messageLabel;

    private final KullaniciDAO kullaniciDAO =
        new KullaniciDAO();

    @FXML
    private void kayitOl() {

        String ad = adField.getText().trim();
        String soyad = soyadField.getText().trim();
        String username = usernameField.getText().trim();
        String email = emailField.getText().trim();
        String password = passwordField.getText();
        String confirm = confirmPasswordField.getText();

        if (ad.isEmpty() || soyad.isEmpty()
                || username.isEmpty() || email.isEmpty()
                || password.isEmpty() || confirm.isEmpty()) {

            messageLabel.setText(
                "Lütfen bütün alanları doldurun."
            );

            return;
        }

        if (ad.length() > 50 || soyad.length() > 50
                || username.length() > 50
                || email.length() > 100) {

            messageLabel.setText(
                "Girilen bilgiler çok uzun."
            );

            return;
        }

        if (!email.matches(
                "^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {

            messageLabel.setText(
                "Geçerli bir e-posta adresi girin."
            );

            return;
        }

        if (password.length() < 8) {

            messageLabel.setText(
                "Şifre en az 8 karakter olmalıdır."
            );

            return;
        }

        if (!password.equals(confirm)) {

            messageLabel.setText(
                "Girdiğiniz şifreler eşleşmiyor."
            );

            return;
        }

        try {

            boolean sonuc = kullaniciDAO.kayitOl(
                ad, soyad, username, email, password
            );

            if (sonuc) {

                Alert alert = new Alert(
                    Alert.AlertType.INFORMATION
                );

                alert.setTitle("PUSULA");
                alert.setHeaderText("Kayıt başarılı");
                alert.setContentText(
                    "Hesabınız oluşturuldu. Giriş yapabilirsiniz."
                );

                alert.showAndWait();

                girisEkraninaDon();
            }

        } catch (SQLException e) {

            if (e.getErrorCode() == 1062) {

                messageLabel.setText(
                    "Kullanıcı adı veya e-posta zaten kayıtlı."
                );

            } else {

                messageLabel.setText(
                    "Veri tabanı bağlantı hatası."
                );

                e.printStackTrace();
            }
        }
    }

    @FXML
    private void girisEkraninaDon() {

        try {

            Parent root = FXMLLoader.load(
                getClass().getResource("/fxml/login.fxml")
            );

            adField.getScene().setRoot(root);

        } catch (IOException e) {

            messageLabel.setText(
                "Giriş ekranı açılamadı."
            );

            e.printStackTrace();
        }
    }
}
