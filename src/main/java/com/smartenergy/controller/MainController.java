package com.smartenergy.controller;

import com.smartenergy.service.DispositivoService;
import com.smartenergy.service.LecturaService;
import com.smartenergy.service.ConsumoAlertaService;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.layout.StackPane;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.URL;
import java.util.Objects;
import java.util.ResourceBundle;

public class MainController implements Initializable {

    private static final String FXML_PANEL = "/fxml/dashboard.fxml";
    private static final String FXML_DISPOSITIVOS = "/fxml/dispositivos.fxml";
    private static final String FXML_LECTURAS = "/fxml/lecturas.fxml";

    private final DispositivoService dispositivoService;
    private final LecturaService lecturaService;
    private final ConsumoAlertaService consumoAlertaService;

    @FXML
    private StackPane contentPane;

    @FXML
    private Button btnPanel;

    @FXML
    private Button btnDispositivos;

    @FXML
    private Button btnLecturas;

    public MainController(DispositivoService dispositivoService, LecturaService lecturaService,
                          ConsumoAlertaService consumoAlertaService) {
        this.dispositivoService = Objects.requireNonNull(dispositivoService);
        this.lecturaService = Objects.requireNonNull(lecturaService);
        this.consumoAlertaService = Objects.requireNonNull(consumoAlertaService);
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        Objects.requireNonNull(contentPane, "FXML: debe existir fx:id=\"contentPane\" en main.fxml");
        Objects.requireNonNull(btnPanel, "FXML: debe existir fx:id=\"btnPanel\" en main.fxml");
        Objects.requireNonNull(btnDispositivos, "FXML: debe existir fx:id=\"btnDispositivos\" en main.fxml");
        Objects.requireNonNull(btnLecturas, "FXML: debe existir fx:id=\"btnLecturas\" en main.fxml");
        showPanel();
    }

    @FXML
    private void showPanel() {
        loadIntoContent(FXML_PANEL);
        updateNavStyles(btnPanel);
    }

    @FXML
    private void showDispositivos() {
        loadIntoContent(FXML_DISPOSITIVOS);
        updateNavStyles(btnDispositivos);
    }

    @FXML
    private void showLecturas() {
        loadIntoContent(FXML_LECTURAS);
        updateNavStyles(btnLecturas);
    }

    private void loadIntoContent(String resourcePath) {
        URL url = getClass().getResource(resourcePath);
        if (url == null) {
            throw new IllegalStateException("Recurso FXML no encontrado: " + resourcePath);
        }
        try {
            FXMLLoader loader = new FXMLLoader(url);
            if (FXML_PANEL.equals(resourcePath) || FXML_DISPOSITIVOS.equals(resourcePath) || FXML_LECTURAS.equals(resourcePath)) {
                loader.setControllerFactory(this::createChildController);
            }
            Parent view = loader.load();
            Object controller = loader.getController();
            if (controller instanceof DashboardController dashboardController) {
                dashboardController.refresh();
            }
            contentPane.getChildren().setAll(view);
        } catch (IOException e) {
            throw new UncheckedIOException("Error al cargar " + resourcePath, e);
        }
    }

    private Object createChildController(Class<?> type) {
        if (type == DashboardController.class) {
            return new DashboardController(lecturaService, dispositivoService, consumoAlertaService);
        }
        if (type == DispositivoController.class) {
            return new DispositivoController(dispositivoService);
        }
        if (type == LecturaController.class) {
            return new LecturaController(lecturaService, dispositivoService, consumoAlertaService);
        }
        try {
            return type.getDeclaredConstructor().newInstance();
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("No se pudo crear el controlador: " + type.getName(), e);
        }
    }

    private void updateNavStyles(Button selected) {
        clearNavSelection(btnPanel);
        clearNavSelection(btnDispositivos);
        clearNavSelection(btnLecturas);
        if (!selected.getStyleClass().contains("nav-button-selected")) {
            selected.getStyleClass().add("nav-button-selected");
        }
    }

    private void clearNavSelection(Button button) {
        button.getStyleClass().removeAll("nav-button-selected");
        if (!button.getStyleClass().contains("nav-button")) {
            button.getStyleClass().add("nav-button");
        }
    }
}
