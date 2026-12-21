package com.kerjainaja;

import atlantafx.base.theme.PrimerLight;
import com.kerjainaja.service.AppContext;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;

import java.io.InputStream;
import java.net.URL;

public class MainApp extends Application {
    @Override
    public void start(Stage stage) throws Exception {
        Application.setUserAgentStylesheet(new PrimerLight().getUserAgentStylesheet());
        AppContext.get();

        URL fxml = MainApp.class.getResource("/fxml/MainLayout.fxml");
        if (fxml == null) {
            throw new IllegalStateException("MainLayout.fxml tidak ditemukan di classpath.");
        }
        Parent root = FXMLLoader.load(fxml);

        Scene scene = new Scene(root, 1440, 900);
        URL css = MainApp.class.getResource("/css/kerjainaja.css");
        if (css != null) {
            scene.getStylesheets().add(css.toExternalForm());
        }

        stage.setTitle("KerjainAja — Marketplace Jasa Mahasiswa");
        stage.setMinWidth(1024);
        stage.setMinHeight(680);
        stage.setScene(scene);
        InputStream icon = MainApp.class.getResourceAsStream("/images/favicon.png");
        if (icon != null) {
            stage.getIcons().add(new Image(icon));
        }
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
