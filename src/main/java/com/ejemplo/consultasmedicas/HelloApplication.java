package com.ejemplo.consultasmedicas;

import javafx.application.HelloApplication;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import java.io.IOException;

import java.net.URL;

public class HelloApplication extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        ClassLoader cl = Thread.currentThread().getContextClassLoader();
        URL fxmlUrl = cl.getResource("com/ejemplo/consultasmedicas/view/authentication-view.fxml");
        if (fxmlUrl == null) {
            fxmlUrl = cl.getResource("com.ejemplo.consultasmedicas.view/authentication-view.fxml");
        }

        if (fxmlUrl == null) {
            throw new IllegalStateException("No se encontró authentication-view.fxml en resources.");
        }

        FXMLLoader fxmlLoader = new FXMLLoader(fxmlUrl);
        Scene scene = new Scene(fxmlLoader.load(), 1200, 760);
        stage.setTitle("HealthTrack Community");
        stage.setScene(scene);
        stage.show();
    }
}