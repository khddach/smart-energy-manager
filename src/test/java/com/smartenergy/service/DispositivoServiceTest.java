package com.smartenergy.service;

import com.smartenergy.model.Dispositivo;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

class DispositivoServiceTest extends BaseServiceTest {

    @Test
    void crearYBuscarPorId() {
        Dispositivo creado = crearDispositivo("Frigorifico test", "Frigorifico", 150.0, true);

        Dispositivo encontrado = dispositivoService.findById(creado.getId());

        assertNotNull(encontrado);
        assertEquals("Frigorifico test", encontrado.getNombre());
        assertEquals("Frigorifico", encontrado.getTipo());
        assertEquals(150.0, encontrado.getPotenciaNominalW());
        assertEquals(Boolean.TRUE, encontrado.getActivo());
    }

    @Test
    void eliminarDispositivoEliminaLecturasEnCascada() {
        Dispositivo d = crearDispositivo("Aire test", "Climatizacion", 2200.0, true);

        crearLectura(d, 2.1, 0.378, LocalDateTime.now().minusHours(2));
        crearLectura(d, 1.9, 0.342, LocalDateTime.now().minusHours(1));

        dispositivoService.delete(d.getId());

        assertNull(dispositivoService.findById(d.getId()));
        assertEquals(0, lecturaService.findByDispositivo(d.getId()).size(),
                "Al borrar dispositivo, sus lecturas deben eliminarse en cascada.");
    }
}
