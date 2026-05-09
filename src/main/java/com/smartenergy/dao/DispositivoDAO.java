package com.smartenergy.dao;

import com.smartenergy.model.Dispositivo;

import java.util.List;

public interface DispositivoDAO {

    void save(Dispositivo dispositivo);

    void update(Dispositivo dispositivo);

    void delete(Long id);

    Dispositivo findById(Long id);

    List<Dispositivo> findAll();
}
