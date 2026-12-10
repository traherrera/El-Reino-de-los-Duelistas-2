package com.example.el_reino_de_los_duelistas;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;

public class App extends Application {

    @Override
    public void start(Stage stage) throws IOException {
        URL fxmlUrl = localizarRecurso("main-view.fxml", "view/main-view.fxml");
        if (fxmlUrl == null) {
            throw new IOException("No se encontró main-view.fxml en resources.");
        }

        FXMLLoader fxmlLoader = new FXMLLoader(fxmlUrl);
        Scene scene = new Scene(fxmlLoader.load(), 980, 660);

        URL cssUrl = localizarRecurso("styles.css", "view/styles.css");
        if (cssUrl != null) {
            scene.getStylesheets().add(cssUrl.toExternalForm());
        }

        stage.setTitle("El Reino de los Duelistas");
        stage.setScene(scene);
        stage.show();
    }

    private URL localizarRecurso(String... rutasRelativas) {
        for (String ruta : rutasRelativas) {
            URL url = App.class.getResource(ruta);
            if (url != null) {
                return url;
            }
            url = App.class.getResource("/com/example/el_reino_de_los_duelistas/" + ruta);
            if (url != null) {
                return url;
            }
        }
        return null;
    }
}