package com.smartenergy.controller;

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

    private static final String FXML_PANEL = "/fxml/panel.fxml";
    private static final String FXML_DISPOSITIVOS = "/fxml/dispositivos.fxml";
    private static final String FXML_LECTURAS = "/fxml/lecturas.fxml";

    @FXML
    private StackPane contentPane;

    @FXML
    private Button btnPanel;

    @FXML
    private Button btnDispositivos;

    @FXML
    private Button btnLecturas;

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
            Parent view = new FXMLLoader(url).load();
            contentPane.getChildren().setAll(view);
        } catch (IOException e) {
            throw new UncheckedIOException("Error al cargar " + resourcePath, e);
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
