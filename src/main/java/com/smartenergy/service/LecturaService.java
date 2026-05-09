package com.smartenergy.service;

import com.smartenergy.dao.LecturaDAO;
import com.smartenergy.model.Lectura;

import java.time.LocalDateTime;
import java.util.List;

public class LecturaService {

    private final LecturaDAO lecturaDAO;

    public LecturaService(LecturaDAO lecturaDAO) {
        this.lecturaDAO = lecturaDAO;
    }

    public void save(Lectura lectura) {
        lecturaDAO.save(lectura);
    }

    public void update(Lectura lectura) {
        lecturaDAO.update(lectura);
    }

    public void delete(Long id) {
        lecturaDAO.delete(id);
    }

    public Lectura findById(Long id) {
        return lecturaDAO.findById(id);
    }

    public List<Lectura> findAll() {
        return lecturaDAO.findAll();
    }

    public List<Lectura> findByDispositivo(Long dispositivoId) {
        return lecturaDAO.findByDispositivo(dispositivoId);
    }

    public List<Lectura> findByFechaBetween(LocalDateTime desde, LocalDateTime hasta) {
        return lecturaDAO.findByFechaBetween(desde, hasta);
    }

    public List<Lectura> findByDispositivoAndFechaBetween(Long dispositivoId, LocalDateTime desde,
                                                          LocalDateTime hasta) {
        return lecturaDAO.findByDispositivoAndFechaBetween(dispositivoId, desde, hasta);
    }

    public Double calcularConsumoTotalPorDispositivo(Long dispositivoId) {
        return lecturaDAO.calcularConsumoTotalPorDispositivo(dispositivoId);
    }
}
