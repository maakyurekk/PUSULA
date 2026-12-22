
package com.pusula;

import com.pusula.util.Tema;
import com.pusula.util.Database;
import javafx.scene.control.Alert;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class Main extends Application {

    @Override
    public void start(Stage stage) throws Exception {

        if (Database.demo()) {
            try (var c = Database.getConnection()) {
                // Create the isolated sample database before the login screen.
            } catch (java.sql.SQLException e) {
                new Alert(Alert.AlertType.ERROR, "Sunum veritabanı açılamadı: " + e.getMessage()).showAndWait();
                javafx.application.Platform.exit();
                return;
            }
        }
        FXMLLoader loader = new FXMLLoader(
            getClass().getResource("/fxml/login.fxml")
        );

        Scene scene = new Scene(loader.load(), 960, 580);

        Tema.uygula(scene.getRoot());
        scene.rootProperty().addListener((obs, onceki, yeni) -> Tema.uygula(yeni));

        stage.setTitle(Database.demo() ? "PUSULA - Sunum Sürümü" : "PUSULA");
        stage.setScene(scene);
        stage.setResizable(false);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
