package com.smartenergy.service;

import com.smartenergy.model.Dispositivo;
import com.smartenergy.model.Lectura;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public final class DataInitializer {

    private static final double PRECIO_KWH_EUR = 0.168;

    private final DispositivoService dispositivoService;
    private final LecturaService lecturaService;

    public DataInitializer(DispositivoService dispositivoService, LecturaService lecturaService) {
        this.dispositivoService = dispositivoService;
        this.lecturaService = lecturaService;
    }

    public void initializeIfEmpty() {
        if (!dispositivoService.findAll().isEmpty()) {
            return;
        }

        List<Dispositivo> dispositivos = crearDispositivosEjemplo();
        for (Dispositivo d : dispositivos) {
            dispositivoService.save(d);
        }

        List<Lectura> lecturas = crearLecturasEjemplo(dispositivos);
        for (Lectura l : lecturas) {
            lecturaService.save(l);
        }
    }

    private static List<Dispositivo> crearDispositivosEjemplo() {
        List<Dispositivo> list = new ArrayList<>();

        Dispositivo frigorifico = new Dispositivo();
        frigorifico.setNombre("Frigorífico cocina");
        frigorifico.setTipo("Frigorífico");
        frigorifico.setPotenciaNominalW(150.0);
        frigorifico.setActivo(true);
        list.add(frigorifico);

        Dispositivo aire = new Dispositivo();
        aire.setNombre("Aire acondicionado salón");
        aire.setTipo("Climatización");
        aire.setPotenciaNominalW(2200.0);
        aire.setActivo(true);
        list.add(aire);

        Dispositivo lavadora = new Dispositivo();
        lavadora.setNombre("Lavadora");
        lavadora.setTipo("Lavado");
        lavadora.setPotenciaNominalW(2000.0);
        lavadora.setActivo(true);
        list.add(lavadora);

        Dispositivo tv = new Dispositivo();
        tv.setNombre("Televisor salón");
        tv.setTipo("Entretenimiento");
        tv.setPotenciaNominalW(120.0);
        tv.setActivo(true);
        list.add(tv);

        return list;
    }

    private static List<Lectura> crearLecturasEjemplo(List<Dispositivo> dispositivos) {
        ThreadLocalRandom rnd = ThreadLocalRandom.current();
        LocalDateTime fin = LocalDateTime.now().truncatedTo(ChronoUnit.MINUTES);
        LocalDateTime inicio = fin.minusDays(7);
        long minutosTotal = ChronoUnit.MINUTES.between(inicio, fin);
        if (minutosTotal < 1) {
            minutosTotal = 1;
        }

        List<Lectura> lecturas = new ArrayList<>();
        for (int i = 0; i < 20; i++) {
            LocalDateTime fechaHora = inicio.plusMinutes((minutosTotal * i) / 19);
            Dispositivo d = dispositivos.get(i % dispositivos.size());
            double consumoKwh = consumoPorTipo(d, rnd);

            Lectura lectura = new Lectura();
            lectura.setFechaHora(fechaHora);
            lectura.setConsumoKwh(consumoKwh);
            lectura.setCosteEuros(consumoKwh * PRECIO_KWH_EUR);
            lectura.setDispositivo(d);
            lecturas.add(lectura);
        }
        return lecturas;
    }

    private static double consumoPorTipo(Dispositivo d, ThreadLocalRandom rnd) {
        String tipo = d.getTipo() != null ? d.getTipo() : "";
        return switch (tipo) {
            case "Frigorífico" -> round3(rnd.nextDouble(0.12, 0.18));
            case "Climatización" -> round3(rnd.nextDouble(1.8, 2.6));
            case "Lavado" -> round3(rnd.nextDouble(0.75, 1.25));
            case "Entretenimiento" -> round3(rnd.nextDouble(0.04, 0.12));
            default -> round3(rnd.nextDouble(0.05, 0.5));
        };
    }

    private static double round3(double value) {
        return Math.round(value * 1000.0) / 1000.0;
    }
}
