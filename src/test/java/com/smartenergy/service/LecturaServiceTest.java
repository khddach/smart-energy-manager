package com.smartenergy.service;

import com.smartenergy.model.Dispositivo;
import com.smartenergy.model.Lectura;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class LecturaServiceTest extends BaseServiceTest {

    @Test
    void crearLecturaYBuscarPorId() {
        Dispositivo d = crearDispositivo("Lavadora test", "Lavado", 2000.0, true);
        Lectura creada = crearLectura(d, 1.25, 0.225, LocalDateTime.now().minusHours(3));

        Lectura encontrada = lecturaService.findById(creada.getId());

        assertNotNull(encontrada);
        assertEquals(creada.getId(), encontrada.getId());
        assertEquals(1.25, encontrada.getConsumoKwh());
        assertEquals(0.225, encontrada.getCosteEuros());
        assertEquals(d.getId(), encontrada.getDispositivo().getId());
    }

    @Test
    void calcularConsumoTotalPorDispositivo() {
        Dispositivo d = crearDispositivo("Termo test", "Calefaccion", 1800.0, true);

        crearLectura(d, 1.40, 0.252, LocalDateTime.now().minusHours(8));
        crearLectura(d, 0.80, 0.144, LocalDateTime.now().minusHours(4));
        crearLectura(d, 0.30, 0.054, LocalDateTime.now().minusHours(1));

        double total = lecturaService.calcularConsumoTotalPorDispositivo(d.getId());

        assertEquals(2.50, total, 0.0001);
    }
}
