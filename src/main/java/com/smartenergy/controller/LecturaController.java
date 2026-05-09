package com.smartenergy.controller;

import com.smartenergy.model.Dispositivo;
import com.smartenergy.model.Lectura;
import com.smartenergy.service.ConsumoAlertaService;
import com.smartenergy.service.DispositivoService;
import com.smartenergy.service.LecturaService;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Dialog;
import javafx.scene.control.DialogPane;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.stage.Modality;
import javafx.stage.StageStyle;
import javafx.stage.FileChooser;
import javafx.util.StringConverter;

import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.FormatStyle;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.ResourceBundle;

public class LecturaController implements Initializable {

    public static final double PRECIO_KWH_EUR = 0.18;

    private static final DateTimeFormatter FECHA_HORA_TABLA =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final LecturaService lecturaService;
    private final DispositivoService dispositivoService;
    private final ConsumoAlertaService consumoAlertaService;

    @FXML
    private TableView<Lectura> tableLecturas;

    @FXML
    private TableColumn<Lectura, String> colFechaHora;

    @FXML
    private TableColumn<Lectura, String> colDispositivo;

    @FXML
    private TableColumn<Lectura, String> colKwh;

    @FXML
    private TableColumn<Lectura, String> colCoste;

    @FXML
    private ComboBox<DispositivoFiltroOpcion> comboDispositivoFiltro;

    @FXML
    private DatePicker dateDesde;

    @FXML
    private DatePicker dateHasta;

    @FXML
    private Label lblHint;

    @FXML
    private Label lblTotalKwh;

    @FXML
    private Label lblTotalEuros;

    @FXML
    private Button btnNuevaLectura;

    @FXML
    private Button btnExportarCsv;

    public LecturaController(LecturaService lecturaService, DispositivoService dispositivoService,
                             ConsumoAlertaService consumoAlertaService) {
        this.lecturaService = Objects.requireNonNull(lecturaService);
        this.dispositivoService = Objects.requireNonNull(dispositivoService);
        this.consumoAlertaService = Objects.requireNonNull(consumoAlertaService);
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        Objects.requireNonNull(tableLecturas, "tableLecturas");
        Objects.requireNonNull(comboDispositivoFiltro, "comboDispositivoFiltro");
        Objects.requireNonNull(dateDesde, "dateDesde");
        Objects.requireNonNull(dateHasta, "dateHasta");
        Objects.requireNonNull(lblTotalKwh, "lblTotalKwh");
        Objects.requireNonNull(lblTotalEuros, "lblTotalEuros");

        tableLecturas.setItems(FXCollections.observableArrayList());

        colFechaHora.setCellValueFactory(data -> {
            LocalDateTime fh = data.getValue().getFechaHora();
            String text = fh == null ? "—" : FECHA_HORA_TABLA.format(fh);
            return new SimpleStringProperty(text);
        });
        colDispositivo.setCellValueFactory(data -> {
            Dispositivo d = data.getValue().getDispositivo();
            String nombre = d == null ? null : d.getNombre();
            return new SimpleStringProperty(nombre == null || nombre.isEmpty() ? "—" : nombre);
        });
        colKwh.setCellValueFactory(data -> {
            Double k = data.getValue().getConsumoKwh();
            return new SimpleStringProperty(k == null ? "—" : formatNumber(k, 3));
        });
        colCoste.setCellValueFactory(data -> {
            Double c = data.getValue().getCosteEuros();
            return new SimpleStringProperty(c == null ? "—" : formatNumber(c, 3) + " €");
        });

        configurarComboFiltro();

        LocalDate hoy = LocalDate.now();
        dateDesde.setValue(hoy.minusDays(30));
        dateHasta.setValue(hoy);

        comboDispositivoFiltro.valueProperty().addListener((o, a, b) -> aplicarFiltros());
        dateDesde.valueProperty().addListener((o, a, b) -> aplicarFiltros());
        dateHasta.valueProperty().addListener((o, a, b) -> aplicarFiltros());

        aplicarFiltros();
    }

    private void configurarComboFiltro() {
        comboDispositivoFiltro.setConverter(new StringConverter<>() {
            @Override
            public String toString(DispositivoFiltroOpcion object) {
                return object == null ? "" : object.etiqueta();
            }

            @Override
            public DispositivoFiltroOpcion fromString(String string) {
                return null;
            }
        });
        recargarComboDispositivos();
        comboDispositivoFiltro.getSelectionModel().selectFirst();
    }

    private void recargarComboDispositivos() {
        DispositivoFiltroOpcion seleccion = comboDispositivoFiltro.getValue();
        comboDispositivoFiltro.getItems().clear();
        comboDispositivoFiltro.getItems().add(DispositivoFiltroOpcion.todos());
        try {
            for (Dispositivo d : dispositivoService.findAll()) {
                if (d.getId() != null && d.getNombre() != null) {
                    comboDispositivoFiltro.getItems().add(new DispositivoFiltroOpcion(d.getId(), d.getNombre()));
                }
            }
        } catch (RuntimeException e) {
            showPersistenceError();
        }
        if (seleccion != null && comboDispositivoFiltro.getItems().contains(seleccion)) {
            comboDispositivoFiltro.setValue(seleccion);
        } else {
            comboDispositivoFiltro.getSelectionModel().selectFirst();
        }
    }

    @FXML
    private void onAplicarFiltros() {
        aplicarFiltros();
    }

    private void aplicarFiltros() {
        LocalDate desde = dateDesde.getValue();
        LocalDate hasta = dateHasta.getValue();
        if (desde == null || hasta == null) {
            lblHint.setText("Selecciona fechas desde/hasta.");
            tableLecturas.getItems().clear();
            actualizarTotales(List.of());
            return;
        }
        LocalDate d0 = desde;
        LocalDate d1 = hasta;
        if (d0.isAfter(d1)) {
            LocalDate tmp = d0;
            d0 = d1;
            d1 = tmp;
        }
        LocalDateTime inicio = d0.atStartOfDay();
        // Evitamos LocalTime.MAX (incluye nanosegundos) para que el BETWEEN funcione de forma consistente en H2.
        LocalDateTime fin = d1.atTime(23, 59, 59);

        DispositivoFiltroOpcion filtro = comboDispositivoFiltro.getValue();
        Long dispositivoId = filtro != null ? filtro.id() : null;

        try {
            List<Lectura> lecturas;
            if (dispositivoId == null) {
                lecturas = lecturaService.findByFechaBetween(inicio, fin);
            } else {
                lecturas = lecturaService.findByDispositivoAndFechaBetween(dispositivoId, inicio, fin);
            }

            tableLecturas.getItems().setAll(lecturas);
            lblHint.setText(lecturas.size() + " lectura(s) · consulta H2 con filtro de fechas"
                    + (dispositivoId == null ? "" : " y dispositivo"));
            actualizarTotales(lecturas);
        } catch (RuntimeException e) {
            tableLecturas.getItems().clear();
            actualizarTotales(List.of());
            lblHint.setText("Error al aplicar filtros.");
            showPersistenceError();
        }
    }

    private void actualizarTotales(List<Lectura> lecturas) {
        double sumKwh = 0;
        double sumEur = 0;
        for (Lectura l : lecturas) {
            if (l.getConsumoKwh() != null) {
                sumKwh += l.getConsumoKwh();
            }
            if (l.getCosteEuros() != null) {
                sumEur += l.getCosteEuros();
            }
        }
        lblTotalKwh.setText(formatNumber(sumKwh, 3));
        lblTotalEuros.setText(formatNumber(sumEur, 3) + " €");
    }

    @FXML
    private void onNuevaLectura() {
        List<Dispositivo> dispositivos;
        try {
            dispositivos = dispositivoService.findAll().stream()
                    .filter(d -> d.getId() != null)
                    .toList();
        } catch (RuntimeException e) {
            showPersistenceError();
            return;
        }
        if (dispositivos.isEmpty()) {
            Alert a = new Alert(Alert.AlertType.INFORMATION, "Crea al menos un dispositivo antes de registrar lecturas.");
            a.setHeaderText(null);
            applyDialogStyles(a.getDialogPane());
            a.showAndWait();
            return;
        }

        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.initModality(Modality.APPLICATION_MODAL);
        dialog.initStyle(StageStyle.DECORATED);
        dialog.setTitle("Nueva lectura");
        dialog.setHeaderText("Registrar consumo");

        ButtonType guardarType = new ButtonType("Guardar", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(guardarType, ButtonType.CANCEL);

        ComboBox<Dispositivo> comboDisp = new ComboBox<>(FXCollections.observableArrayList(dispositivos));
        comboDisp.setConverter(new StringConverter<>() {
            @Override
            public String toString(Dispositivo object) {
                return object == null ? "" : Objects.toString(object.getNombre(), "");
            }

            @Override
            public Dispositivo fromString(String string) {
                return null;
            }
        });
        comboDisp.setPrefWidth(280);
        comboDisp.getSelectionModel().selectFirst();

        TextField tfKwh = new TextField();
        tfKwh.setPromptText("Ej. 1,25");

        LocalDateTime now = LocalDateTime.now().withNano(0);
        DatePicker dpFecha = new DatePicker(now.toLocalDate());
        Spinner<Integer> spHora = new Spinner<>(new SpinnerValueFactory.IntegerSpinnerValueFactory(0, 23, now.getHour()));
        Spinner<Integer> spMinuto =
                new Spinner<>(new SpinnerValueFactory.IntegerSpinnerValueFactory(0, 59, now.getMinute()));
        spHora.setEditable(false);
        spMinuto.setEditable(false);
        spHora.setPrefWidth(72);
        spMinuto.setPrefWidth(72);

        Label lblCosteCalc = new Label("Coste estimado: —");
        lblCosteCalc.getStyleClass().add("dialog-cost-hint");

        Runnable actualizarCosteEtiqueta = () -> {
            Double k = parseKwh(tfKwh.getText());
            if (k == null) {
                lblCosteCalc.setText("Coste estimado: —");
            } else {
                lblCosteCalc.setText("Coste estimado: " + formatNumber(k * PRECIO_KWH_EUR, 3) + " € (× "
                        + formatNumber(PRECIO_KWH_EUR, 2) + " €/kWh)");
            }
        };
        tfKwh.textProperty().addListener((obs, o, n) -> actualizarCosteEtiqueta.run());
        actualizarCosteEtiqueta.run();

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.add(new Label("Dispositivo *"), 0, 0);
        grid.add(comboDisp, 1, 0);
        grid.add(new Label("Consumo (kWh) *"), 0, 1);
        grid.add(tfKwh, 1, 1);
        grid.add(new Label("Fecha"), 0, 2);
        grid.add(dpFecha, 1, 2);
        Label lh = new Label("Hora");
        GridPane.setColumnIndex(lh, 0);
        GridPane.setRowIndex(lh, 3);
        grid.getChildren().add(lh);
        HBox horaBox = new HBox(8, spHora, new Label(":"), spMinuto);
        grid.add(horaBox, 1, 3);
        GridPane.setColumnSpan(lblCosteCalc, 2);
        grid.add(lblCosteCalc, 0, 4);
        GridPane.setHgrow(comboDisp, Priority.ALWAYS);
        GridPane.setHgrow(tfKwh, Priority.ALWAYS);

        DialogPane pane = dialog.getDialogPane();
        pane.setContent(grid);
        applyDialogStyles(pane);

        Button guardarBtn = (Button) pane.lookupButton(guardarType);
        guardarBtn.addEventFilter(ActionEvent.ACTION, event -> {
            if (comboDisp.getValue() == null || comboDisp.getValue().getId() == null) {
                event.consume();
                showValidationError("Debes seleccionar un dispositivo.");
                return;
            }
            String kwhRaw = tfKwh.getText() == null ? "" : tfKwh.getText().trim();
            if (kwhRaw.isEmpty()) {
                event.consume();
                showValidationError("El consumo en kWh es obligatorio.");
                return;
            }
            Double kwh = parseKwh(tfKwh.getText());
            if (kwh == null || kwh <= 0) {
                event.consume();
                showValidationError("El consumo kWh debe ser un número positivo.");
                return;
            }
            if (dpFecha.getValue() == null) {
                event.consume();
                showValidationError("La fecha de lectura es obligatoria.");
                return;
            }

            LocalDateTime fechaHora = LocalDateTime.of(
                    dpFecha.getValue(), LocalTime.of(spHora.getValue(), spMinuto.getValue()));
            if (fechaHora.isAfter(LocalDateTime.now())) {
                event.consume();
                showValidationError("La fecha/hora de la lectura no puede ser futura.");
            }
        });

        Optional<ButtonType> result = dialog.showAndWait();
        if (result.isEmpty() || result.get() != guardarType) {
            return;
        }

        Dispositivo disp = comboDisp.getValue();
        Double kwh = parseKwh(tfKwh.getText());
        LocalDate fecha = dpFecha.getValue();
        LocalDateTime fechaHora = LocalDateTime.of(fecha, LocalTime.of(spHora.getValue(), spMinuto.getValue()));

        Lectura lectura = new Lectura();
        lectura.setDispositivo(disp);
        lectura.setConsumoKwh(kwh);
        lectura.setFechaHora(fechaHora);
        lectura.setCosteEuros(round5(kwh * PRECIO_KWH_EUR));

        try {
            lecturaService.save(lectura);
            consumoAlertaService.recalcularAlerta();
            recargarComboDispositivos();
            aplicarFiltros();
        } catch (RuntimeException e) {
            showPersistenceError();
        }
    }

    @FXML
    private void onExportarCsv() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Guardar lecturas filtradas (CSV)");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV (*.csv)", "*.csv"));
        chooser.setInitialFileName("lecturas_filtradas_" + LocalDate.now() + ".csv");

        File target = chooser.showSaveDialog(
                tableLecturas != null && tableLecturas.getScene() != null ? tableLecturas.getScene().getWindow() : null
        );
        if (target == null) {
            return;
        }

        StringBuilder csv = new StringBuilder();
        csv.append("fecha_hora;dispositivo;consumo_kwh;coste_euros").append(System.lineSeparator());
        for (Lectura l : tableLecturas.getItems()) {
            String fh = l.getFechaHora() == null ? "" : FECHA_HORA_TABLA.format(l.getFechaHora());
            String disp = "";
            if (l.getDispositivo() != null && l.getDispositivo().getNombre() != null) {
                disp = l.getDispositivo().getNombre();
            }
            String kwh = l.getConsumoKwh() == null ? "" : formatNumber(l.getConsumoKwh(), 3);
            String eur = l.getCosteEuros() == null ? "" : formatNumber(l.getCosteEuros(), 3);

            csv.append(escapeCsv(fh)).append(';')
                    .append(escapeCsv(disp)).append(';')
                    .append(escapeCsv(kwh)).append(';')
                    .append(escapeCsv(eur))
                    .append(System.lineSeparator());
        }

        try {
            Files.writeString(target.toPath(), csv.toString(), StandardCharsets.UTF_8);
            Alert ok = new Alert(Alert.AlertType.INFORMATION,
                    "CSV exportado correctamente en:\n" + target.getAbsolutePath());
            ok.setHeaderText("Exportación completada");
            applyDialogStyles(ok.getDialogPane());
            ok.showAndWait();
        } catch (IOException e) {
            Alert err = new Alert(Alert.AlertType.ERROR,
                    "No se pudo guardar el fichero CSV. Verifica permisos e inténtalo de nuevo.");
            err.setHeaderText("Error al exportar CSV");
            applyDialogStyles(err.getDialogPane());
            err.showAndWait();
        }
    }

    private static Double parseKwh(String raw) {
        if (raw == null) {
            return null;
        }
        String t = raw.trim().replace(',', '.');
        if (t.isEmpty()) {
            return null;
        }
        try {
            return Double.parseDouble(t);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static double round5(double v) {
        return Math.round(v * 100_000.0) / 100_000.0;
    }

    private static String formatNumber(double value, int fractionDigits) {
        java.text.NumberFormat nf = java.text.NumberFormat.getNumberInstance(Locale.forLanguageTag("es-ES"));
        nf.setMinimumFractionDigits(fractionDigits);
        nf.setMaximumFractionDigits(fractionDigits);
        return nf.format(value);
    }

    private static String escapeCsv(String v) {
        if (v == null) {
            return "";
        }
        boolean mustQuote = v.contains(";") || v.contains("\"") || v.contains("\n") || v.contains("\r");
        if (!mustQuote) {
            return v;
        }
        return "\"" + v.replace("\"", "\"\"") + "\"";
    }

    private void showValidationError(String msg) {
        Alert alert = new Alert(Alert.AlertType.ERROR, msg);
        alert.setHeaderText("Validación de formulario");
        applyDialogStyles(alert.getDialogPane());
        alert.showAndWait();
    }

    private void showPersistenceError() {
        Alert alert = new Alert(Alert.AlertType.ERROR,
                "Ocurrió un error de persistencia al acceder a los datos. Intenta de nuevo.");
        alert.setHeaderText("Error de persistencia");
        applyDialogStyles(alert.getDialogPane());
        alert.showAndWait();
    }

    private static void applyDialogStyles(DialogPane pane) {
        URL css = LecturaController.class.getResource("/styles/styles.css");
        if (css != null) {
            pane.getStylesheets().add(css.toExternalForm());
        }
    }

    private record DispositivoFiltroOpcion(Long id, String etiqueta) {
        static DispositivoFiltroOpcion todos() {
            return new DispositivoFiltroOpcion(null, "Todos los dispositivos");
        }
    }
}
