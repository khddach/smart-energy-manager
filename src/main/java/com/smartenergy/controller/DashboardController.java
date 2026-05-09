package com.smartenergy.controller;

import com.smartenergy.model.Lectura;
import com.smartenergy.service.ConsumoAlertaService;
import com.smartenergy.service.DispositivoService;
import com.smartenergy.service.LecturaService;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Label;

import java.net.URL;
import java.text.NumberFormat;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.TextStyle;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.ResourceBundle;
import java.util.function.Function;
import java.util.stream.Collectors;

public class DashboardController implements Initializable {

    private static final Locale LOCALE_ES = Locale.forLanguageTag("es-ES");

    private final LecturaService lecturaService;
    private final DispositivoService dispositivoService;
    private final ConsumoAlertaService consumoAlertaService;

    @FXML
    private Label lblMesActual;

    @FXML
    private Label lblKwhMes;

    @FXML
    private Label lblCosteMes;

    @FXML
    private Label lblDispositivosActivos;

    @FXML
    private BarChart<String, Number> barChart;

    @FXML
    private CategoryAxis xAxis;

    @FXML
    private NumberAxis yAxis;

    @FXML
    private Label lblChartHint;

    @FXML
    private Label lblAlertaConsumo;

    public DashboardController(LecturaService lecturaService, DispositivoService dispositivoService,
                               ConsumoAlertaService consumoAlertaService) {
        this.lecturaService = Objects.requireNonNull(lecturaService);
        this.dispositivoService = Objects.requireNonNull(dispositivoService);
        this.consumoAlertaService = Objects.requireNonNull(consumoAlertaService);
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        Objects.requireNonNull(lblMesActual, "lblMesActual");
        Objects.requireNonNull(lblKwhMes, "lblKwhMes");
        Objects.requireNonNull(lblCosteMes, "lblCosteMes");
        Objects.requireNonNull(lblDispositivosActivos, "lblDispositivosActivos");
        Objects.requireNonNull(barChart, "barChart");
        Objects.requireNonNull(xAxis, "xAxis");
        Objects.requireNonNull(yAxis, "yAxis");
        Objects.requireNonNull(lblAlertaConsumo, "lblAlertaConsumo");

        refresh();
    }

    public void refresh() {
        actualizarBannerAlerta();
        cargarResumenMesActual();
        cargarChartUltimos7Dias();
    }

    private void actualizarBannerAlerta() {
        if (consumoAlertaService.isAlertaActiva()) {
            lblAlertaConsumo.setVisible(true);
            lblAlertaConsumo.setManaged(true);
            lblAlertaConsumo.setText(consumoAlertaService.getMensajeActual());
        } else {
            lblAlertaConsumo.setVisible(false);
            lblAlertaConsumo.setManaged(false);
            lblAlertaConsumo.setText("");
        }
    }

    private void cargarResumenMesActual() {
        YearMonth ym = YearMonth.now();
        lblMesActual.setText("Mes: " + ym.getMonth().getDisplayName(TextStyle.FULL, LOCALE_ES) + " " + ym.getYear());

        LocalDateTime inicioMes = ym.atDay(1).atStartOfDay();
        LocalDateTime finMes = ym.atEndOfMonth().atTime(23, 59, 59);

        List<Lectura> lecturasMes = lecturaService.findByFechaBetween(inicioMes, finMes);

        double totalKwh = lecturasMes.stream()
                .map(Lectura::getConsumoKwh)
                .filter(Objects::nonNull)
                .mapToDouble(Double::doubleValue)
                .sum();

        double totalEur = lecturasMes.stream()
                .map(Lectura::getCosteEuros)
                .filter(Objects::nonNull)
                .mapToDouble(Double::doubleValue)
                .sum();

        long activos = dispositivoService.findAll().stream()
                .filter(d -> Boolean.TRUE.equals(d.getActivo()))
                .count();

        lblKwhMes.setText(formatNumber(totalKwh, 2) + " kWh");
        lblCosteMes.setText(formatCurrency(totalEur));
        lblDispositivosActivos.setText(String.valueOf(activos));
    }

    private void cargarChartUltimos7Dias() {
        LocalDate hoy = LocalDate.now();
        LocalDate inicio = hoy.minusDays(6);
        LocalDateTime desde = inicio.atStartOfDay();
        LocalDateTime hasta = hoy.atTime(23, 59, 59);

        List<Lectura> lecturas = lecturaService.findByFechaBetween(desde, hasta);

        Map<LocalDate, Double> sumaPorDia = lecturas.stream()
                .filter(l -> l.getFechaHora() != null && l.getConsumoKwh() != null)
                .filter(l -> {
                    LocalDate d = l.getFechaHora().toLocalDate();
                    return !d.isBefore(inicio) && !d.isAfter(hoy);
                })
                .collect(Collectors.groupingBy(
                        l -> l.getFechaHora().toLocalDate(),
                        Collectors.summingDouble(Lectura::getConsumoKwh)
                ));

        XYChart.Series<String, Number> series = new XYChart.Series<>();
        for (int i = 0; i < 7; i++) {
            LocalDate d = inicio.plusDays(i);
            DayOfWeek dow = d.getDayOfWeek();
            String label = dow.getDisplayName(TextStyle.FULL, LOCALE_ES);
            double kwh = sumaPorDia.getOrDefault(d, 0.0);
            series.getData().add(new XYChart.Data<>(capitalize(label), kwh));
        }

        barChart.getData().clear();
        barChart.setData(FXCollections.observableArrayList(series));
        yAxis.setForceZeroInRange(true);
    }

    private static String formatNumber(double value, int decimals) {
        NumberFormat nf = NumberFormat.getNumberInstance(LOCALE_ES);
        nf.setMinimumFractionDigits(decimals);
        nf.setMaximumFractionDigits(decimals);
        return nf.format(value);
    }

    private static String formatCurrency(double value) {
        NumberFormat nf = NumberFormat.getCurrencyInstance(LOCALE_ES);
        return nf.format(value);
    }

    private static String capitalize(String s) {
        if (s == null || s.isEmpty()) {
            return s;
        }
        return s.substring(0, 1).toUpperCase(LOCALE_ES) + s.substring(1);
    }
}

