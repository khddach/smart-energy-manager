package com.smartenergy;

import com.smartenergy.dao.DispositivoDAOImpl;
import com.smartenergy.dao.LecturaDAOImpl;
import com.smartenergy.service.DataInitializer;
import com.smartenergy.service.ConsumoAlertaService;
import com.smartenergy.service.DispositivoService;
import com.smartenergy.service.LecturaService;
import com.smartenergy.controller.MainController;
import com.smartenergy.util.HibernateUtil;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class App extends Application {

    private static final String MAIN_FXML = "/fxml/main.fxml";

    @Override
    public void start(Stage stage) throws IOException {
        DispositivoService dispositivoService = new DispositivoService(new DispositivoDAOImpl());
        LecturaService lecturaService = new LecturaService(new LecturaDAOImpl());
        ConsumoAlertaService consumoAlertaService = new ConsumoAlertaService(lecturaService);
        new DataInitializer(dispositivoService, lecturaService).initializeIfEmpty();
        consumoAlertaService.recalcularAlerta();

        FXMLLoader loader = new FXMLLoader(App.class.getResource(MAIN_FXML));
        loader.setControllerFactory(type -> {
            if (type == MainController.class) {
                return new MainController(dispositivoService, lecturaService, consumoAlertaService);
            }
            try {
                return type.getDeclaredConstructor().newInstance();
            } catch (ReflectiveOperationException e) {
                throw new IllegalStateException(e);
            }
        });
        Scene scene = new Scene(loader.load(), 920, 640);
        scene.getStylesheets().add(App.class.getResource("/styles/styles.css").toExternalForm());

        stage.setTitle("Smart Energy Manager");
        stage.setMinWidth(700);
        stage.setMinHeight(480);
        stage.setScene(scene);
        stage.show();
    }

    @Override
    public void stop() {
        HibernateUtil.shutdown();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
