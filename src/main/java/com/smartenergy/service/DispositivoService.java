package com.smartenergy.service;

import com.smartenergy.dao.DispositivoDAO;
import com.smartenergy.model.Dispositivo;

import java.util.List;

public class DispositivoService {

    private final DispositivoDAO dispositivoDAO;

    public DispositivoService(DispositivoDAO dispositivoDAO) {
        this.dispositivoDAO = dispositivoDAO;
    }

    public void save(Dispositivo dispositivo) {
        dispositivoDAO.save(dispositivo);
    }

    public void update(Dispositivo dispositivo) {
        dispositivoDAO.update(dispositivo);
    }

    public void delete(Long id) {
        dispositivoDAO.delete(id);
    }

    public Dispositivo findById(Long id) {
        return dispositivoDAO.findById(id);
    }

    public List<Dispositivo> findAll() {
        return dispositivoDAO.findAll();
    }
}
