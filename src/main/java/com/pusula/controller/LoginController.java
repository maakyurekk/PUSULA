
package com.pusula.controller;

import com.pusula.dao.KullaniciDAO;
import com.pusula.model.Kullanici;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.SQLException;

public class LoginController {

    @FXML
    private TextField usernameField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private Label messageLabel;

    private final KullaniciDAO kullaniciDAO =
        new KullaniciDAO();

    @FXML
    private void girisYap() {

        String username = usernameField.getText().trim();
        String password = passwordField.getText();

        if (username.isEmpty() || password.isEmpty()) {

            messageLabel.setText(
                "Kullanıcı adı ve şifre giriniz."
            );

            return;
        }

        try {

            Kullanici kullanici = kullaniciDAO.girisYap(
                username, password
            );

            if (kullanici == null) {

                messageLabel.setText(
                    "Kullanıcı adı veya şifre hatalı."
                );

                return;
            }

            FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/fxml/dashboard.fxml")
            );

            Parent root = loader.load();

            DashboardController controller =
                loader.getController();

            controller.setKullanici(kullanici);

            Stage stage = (Stage)
                usernameField.getScene().getWindow();

            stage.getScene().setRoot(root);
            stage.setTitle("PUSULA - Operasyon Merkezi");
            stage.setResizable(true);
            stage.setMaximized(true);

        } catch (SQLException e) {

            messageLabel.setText(
                "Veri tabanı bağlantı hatası."
            );

            e.printStackTrace();

        } catch (IOException e) {

            messageLabel.setText(
                "Operasyon merkezi açılamadı."
            );

            e.printStackTrace();
        }
    }

    @FXML
    private void kayitEkraniniAc() {

        try {

            Parent root = FXMLLoader.load(
                getClass().getResource("/fxml/register.fxml")
            );

            usernameField.getScene().setRoot(root);

        } catch (IOException e) {

            messageLabel.setText(
                "Kayıt ekranı açılamadı."
            );

            e.printStackTrace();
        }
    }
}
