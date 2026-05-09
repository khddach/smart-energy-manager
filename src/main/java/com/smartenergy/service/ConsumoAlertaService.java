package com.smartenergy.service;

import com.smartenergy.model.Lectura;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

public class ConsumoAlertaService {

    private final LecturaService lecturaService;

    private volatile boolean alertaActiva;
    private volatile String mensajeActual = "";

    public ConsumoAlertaService(LecturaService lecturaService) {
        this.lecturaService = Objects.requireNonNull(lecturaService);
    }

    public synchronized void recalcularAlerta() {
        List<Lectura> lecturas = lecturaService.findAll();

        Map<Long, List<Lectura>> porDispositivo = lecturas.stream()
                .filter(l -> l.getDispositivo() != null && l.getDispositivo().getId() != null)
                .collect(Collectors.groupingBy(l -> l.getDispositivo().getId()));

        List<String> alertas = new ArrayList<>();

        for (List<Lectura> lecturasDisp : porDispositivo.values()) {
            Lectura ultima = lecturasDisp.stream()
                    .filter(l -> l.getFechaHora() != null && l.getConsumoKwh() != null)
                    .max(Comparator.comparing(Lectura::getFechaHora))
                    .orElse(null);

            if (ultima == null) {
                continue;
            }

            List<Lectura> historicas = lecturasDisp.stream()
                    .filter(l -> l != ultima)
                    .filter(l -> l.getConsumoKwh() != null)
                    .toList();

            if (historicas.isEmpty()) {
                continue;
            }

            double mediaHistorica = historicas.stream()
                    .mapToDouble(Lectura::getConsumoKwh)
                    .average()
                    .orElse(0.0);

            double consumoUltimo = ultima.getConsumoKwh();
            if (mediaHistorica > 0 && consumoUltimo > (mediaHistorica * 1.5)) {
                String nombre = ultima.getDispositivo().getNombre() == null
                        ? "Dispositivo #" + ultima.getDispositivo().getId()
                        : ultima.getDispositivo().getNombre();
                alertas.add(nombre + ": última lectura " + format(consumoUltimo)
                        + " kWh (media " + format(mediaHistorica) + " kWh)");
            }
        }

        if (alertas.isEmpty()) {
            alertaActiva = false;
            mensajeActual = "";
        } else {
            alertaActiva = true;
            mensajeActual = "Consumo anómalo detectado (>" + "150% media histórica): " + String.join(" | ", alertas);
        }
    }

    public boolean isAlertaActiva() {
        return alertaActiva;
    }

    public String getMensajeActual() {
        return mensajeActual;
    }

    private static String format(double n) {
        return String.format(java.util.Locale.US, "%.3f", n);
    }
}

