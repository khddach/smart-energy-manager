package com.smartenergy.controller;

import com.smartenergy.model.Dispositivo;
import com.smartenergy.service.DispositivoService;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.DialogPane;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;
import javafx.stage.Modality;
import javafx.stage.StageStyle;

import java.net.URL;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.ResourceBundle;

public class DispositivoController implements Initializable {

    private final DispositivoService dispositivoService;

    @FXML
    private TableView<Dispositivo> tableDispositivos;

    @FXML
    private TableColumn<Dispositivo, String> colNombre;

    @FXML
    private TableColumn<Dispositivo, String> colTipo;

    @FXML
    private TableColumn<Dispositivo, String> colPotencia;

    @FXML
    private TableColumn<Dispositivo, String> colEstado;

    @FXML
    private Label detailId;

    @FXML
    private Label detailNombre;

    @FXML
    private Label detailTipo;

    @FXML
    private Label detailPotencia;

    @FXML
    private Label detailEstado;

    @FXML
    private Button btnNuevo;

    @FXML
    private Button btnEditar;

    @FXML
    private Button btnEliminar;

    @FXML
    private Label lblRecordCount;

    public DispositivoController(DispositivoService dispositivoService) {
        this.dispositivoService = Objects.requireNonNull(dispositivoService);
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        Objects.requireNonNull(tableDispositivos, "tableDispositivos");
        Objects.requireNonNull(lblRecordCount, "lblRecordCount");
        tableDispositivos.setItems(FXCollections.observableArrayList());

        colNombre.setCellValueFactory(data ->
                new SimpleStringProperty(nullToEmpty(data.getValue().getNombre())));
        colTipo.setCellValueFactory(data ->
                new SimpleStringProperty(nullToEmpty(data.getValue().getTipo())));
        colPotencia.setCellValueFactory(data -> {
            Double p = data.getValue().getPotenciaNominalW();
            return new SimpleStringProperty(p == null ? "—" : String.valueOf(p));
        });
        colEstado.setCellValueFactory(data -> {
            Boolean a = data.getValue().getActivo();
            String text = a == null || !a ? "Inactivo" : "Activo";
            return new SimpleStringProperty(text);
        });
        colEstado.setCellFactory(column -> new TableCell<Dispositivo, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setGraphic(null);
                    getStyleClass().removeAll("badge-activo", "badge-inactivo");
                } else {
                    setText(item);
                    getStyleClass().removeAll("badge-activo", "badge-inactivo");
                    getStyleClass().add("Activo".equals(item) ? "badge-activo" : "badge-inactivo");
                }
            }
        });

        tableDispositivos.getSelectionModel().selectedItemProperty().addListener((obs, oldV, selected) -> {
            if (selected == null) {
                clearDetail();
                btnEditar.setDisable(true);
                btnEliminar.setDisable(true);
            } else {
                fillDetail(selected);
                btnEditar.setDisable(false);
                btnEliminar.setDisable(false);
            }
        });

        refreshTable();
    }

    @FXML
    private void onNuevo() {
        Dispositivo draft = new Dispositivo();
        draft.setActivo(true);
        showDispositivoFormDialog(draft, true).ifPresent(d -> {
            try {
                dispositivoService.save(d);
                refreshTable();
                tableDispositivos.getSelectionModel().clearSelection();
            } catch (RuntimeException e) {
                showPersistenceError();
            }
        });
    }

    @FXML
    private void onEditar() {
        Dispositivo selected = tableDispositivos.getSelectionModel().getSelectedItem();
        if (selected == null) {
            return;
        }
        showDispositivoFormDialog(selected, false).ifPresent(d -> {
            try {
                dispositivoService.update(d);
                refreshTable();
                tableDispositivos.getSelectionModel().clearSelection();
            } catch (RuntimeException e) {
                showPersistenceError();
            }
        });
    }

    @FXML
    private void onEliminar() {
        Dispositivo selected = tableDispositivos.getSelectionModel().getSelectedItem();
        if (selected == null || selected.getId() == null) {
            return;
        }
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Eliminar dispositivo");
        confirm.setHeaderText("Confirmar eliminación");
        confirm.setContentText(
                "Vas a borrar de la base H2 el dispositivo «" + nullToEmpty(selected.getNombre())
                        + "». Esta acción no se puede deshacer.");
        confirm.initModality(Modality.APPLICATION_MODAL);
        ButtonType eliminar = new ButtonType("Eliminar", ButtonBar.ButtonData.OK_DONE);
        ButtonType cancelar = new ButtonType("Cancelar", ButtonBar.ButtonData.CANCEL_CLOSE);
        confirm.getButtonTypes().setAll(eliminar, cancelar);
        applyDialogStyles(confirm.getDialogPane());

        Optional<ButtonType> answer = confirm.showAndWait();
        if (answer.isPresent() && answer.get() == eliminar) {
            try {
                dispositivoService.delete(selected.getId());
                refreshTable();
                tableDispositivos.getSelectionModel().clearSelection();
            } catch (RuntimeException e) {
                showPersistenceError();
            }
        }
    }

    private void refreshTable() {
        try {
            List<Dispositivo> desdeBd = dispositivoService.findAll();
            tableDispositivos.getItems().setAll(desdeBd);
            lblRecordCount.setText(desdeBd.size()
                    + " dispositivo(s) · lista cargada con consulta real a H2 (sin datos embebidos en la UI)");
        } catch (RuntimeException e) {
            tableDispositivos.getItems().clear();
            lblRecordCount.setText("Error al cargar dispositivos");
            showPersistenceError();
        }
    }

    private void clearDetail() {
        detailId.setText("—");
        detailNombre.setText("—");
        detailTipo.setText("—");
        detailPotencia.setText("—");
        detailEstado.setText("—");
        detailEstado.getStyleClass().removeAll("detail-chip-activo", "detail-chip-inactivo");
    }

    private void fillDetail(Dispositivo d) {
        detailId.setText(d.getId() == null ? "—" : String.valueOf(d.getId()));
        detailNombre.setText(nullToEmpty(d.getNombre()));
        detailTipo.setText(nullToEmpty(d.getTipo()));
        Double p = d.getPotenciaNominalW();
        detailPotencia.setText(p == null ? "—" : String.valueOf(p));
        Boolean a = d.getActivo();
        boolean activo = a != null && a;
        detailEstado.setText(activo ? "Activo" : "Inactivo");
        detailEstado.getStyleClass().removeAll("detail-chip-activo", "detail-chip-inactivo");
        detailEstado.getStyleClass().add(activo ? "detail-chip-activo" : "detail-chip-inactivo");
    }

    /**
     * Formulario en un {@link Dialog} modal (equivalente práctico a ventana secundaria).
     * Para "Nuevo", {@code template} tiene id null; para edición se reutiliza la entidad seleccionada.
     */
    private Optional<Dispositivo> showDispositivoFormDialog(Dispositivo template, boolean isNew) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.initModality(Modality.APPLICATION_MODAL);
        dialog.initStyle(StageStyle.DECORATED);
        dialog.setTitle(isNew ? "Nuevo dispositivo" : "Editar dispositivo");
        dialog.setHeaderText(isNew ? "Datos del nuevo dispositivo" : "Modificar dispositivo");

        ButtonType guardarType = new ButtonType("Guardar", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(guardarType, ButtonType.CANCEL);

        TextField tfNombre = new TextField(nullToEmpty(template.getNombre()));
        TextField tfTipo = new TextField(nullToEmpty(template.getTipo()));
        TextField tfPotencia = new TextField(
                template.getPotenciaNominalW() == null ? "" : String.valueOf(template.getPotenciaNominalW()));
        CheckBox cbActivo = new CheckBox("Activo");
        cbActivo.setSelected(template.getActivo() == null || Boolean.TRUE.equals(template.getActivo()));

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.add(new Label("Nombre *"), 0, 0);
        grid.add(tfNombre, 1, 0);
        grid.add(new Label("Tipo"), 0, 1);
        grid.add(tfTipo, 1, 1);
        grid.add(new Label("Potencia (W)"), 0, 2);
        grid.add(tfPotencia, 1, 2);
        grid.add(cbActivo, 1, 3);
        GridPane.setColumnSpan(cbActivo, 2);
        GridPane.setHgrow(tfNombre, Priority.ALWAYS);

        DialogPane pane = dialog.getDialogPane();
        pane.setContent(grid);
        applyDialogStyles(pane);

        Button guardarBtn = (Button) pane.lookupButton(guardarType);
        guardarBtn.addEventFilter(ActionEvent.ACTION, event -> {
            if (tfNombre.getText() == null || tfNombre.getText().trim().isEmpty()) {
                event.consume();
                showValidationError("El nombre es obligatorio.");
                return;
            }
            if (tfTipo.getText() == null || tfTipo.getText().trim().isEmpty()) {
                event.consume();
                showValidationError("El tipo es obligatorio.");
                return;
            }
            String potStr = tfPotencia.getText() == null ? "" : tfPotencia.getText().trim();
            if (potStr.isEmpty()) {
                event.consume();
                showValidationError("La potencia nominal es obligatoria.");
                return;
            }
            try {
                double potencia = Double.parseDouble(potStr.replace(',', '.'));
                if (potencia <= 0) {
                    event.consume();
                    showValidationError("La potencia nominal debe ser un número positivo.");
                }
            } catch (NumberFormatException ex) {
                event.consume();
                showValidationError("Potencia inválida: usa un número positivo (ej. 150 o 2200).");
            }
        });

        Optional<ButtonType> result = dialog.showAndWait();
        if (result.isEmpty() || result.get() != guardarType) {
            return Optional.empty();
        }

        Dispositivo out = isNew ? new Dispositivo() : template;
        if (!isNew && template.getId() != null) {
            out.setId(template.getId());
        }
        out.setNombre(tfNombre.getText().trim());
        out.setTipo(tfTipo.getText().trim());
        String potStr = tfPotencia.getText() == null ? "" : tfPotencia.getText().trim();
        out.setPotenciaNominalW(Double.parseDouble(potStr.replace(',', '.')));
        out.setActivo(cbActivo.isSelected());
        return Optional.of(out);
    }

    private void showValidationError(String msg) {
        Alert alert = new Alert(Alert.AlertType.ERROR, msg);
        alert.setHeaderText("Validación de formulario");
        applyDialogStyles(alert.getDialogPane());
        alert.showAndWait();
    }

    private void showPersistenceError() {
        Alert alert = new Alert(Alert.AlertType.ERROR,
                "Ocurrió un error al guardar o recuperar datos. Intenta de nuevo.");
        alert.setHeaderText("Error de persistencia");
        applyDialogStyles(alert.getDialogPane());
        alert.showAndWait();
    }

    private static void applyDialogStyles(DialogPane pane) {
        URL css = DispositivoController.class.getResource("/styles/styles.css");
        if (css != null) {
            pane.getStylesheets().add(css.toExternalForm());
        }
    }

    private static String nullToEmpty(String s) {
        return s == null ? "" : s;
    }
}
