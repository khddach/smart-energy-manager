package com.smartenergy.dao;

import com.smartenergy.model.Lectura;

import java.time.LocalDateTime;
import java.util.List;

public interface LecturaDAO {

    void save(Lectura lectura);

    void update(Lectura lectura);

    void delete(Long id);

    Lectura findById(Long id);

    List<Lectura> findAll();

    List<Lectura> findByDispositivo(Long dispositivoId);

    List<Lectura> findByFechaBetween(LocalDateTime desde, LocalDateTime hasta);

    List<Lectura> findByDispositivoAndFechaBetween(Long dispositivoId, LocalDateTime desde, LocalDateTime hasta);

    Double calcularConsumoTotalPorDispositivo(Long dispositivoId);
}
