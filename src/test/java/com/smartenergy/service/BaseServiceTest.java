package com.smartenergy.service;

import com.smartenergy.dao.DispositivoDAOImpl;
import com.smartenergy.dao.LecturaDAOImpl;
import com.smartenergy.model.Dispositivo;
import com.smartenergy.model.Lectura;
import com.smartenergy.util.HibernateUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import org.junit.jupiter.api.BeforeEach;

import java.time.LocalDateTime;

abstract class BaseServiceTest {

    protected DispositivoService dispositivoService;
    protected LecturaService lecturaService;

    @BeforeEach
    void setUpServicesAndCleanDatabase() {
        dispositivoService = new DispositivoService(new DispositivoDAOImpl());
        lecturaService = new LecturaService(new LecturaDAOImpl());
        cleanDatabase();
    }

    protected Dispositivo crearDispositivo(String nombre, String tipo, double potenciaW, boolean activo) {
        Dispositivo d = new Dispositivo();
        d.setNombre(nombre);
        d.setTipo(tipo);
        d.setPotenciaNominalW(potenciaW);
        d.setActivo(activo);
        dispositivoService.save(d);
        return d;
    }

    protected Lectura crearLectura(Dispositivo dispositivo, double kwh, double eur, LocalDateTime fechaHora) {
        Lectura l = new Lectura();
        l.setDispositivo(dispositivo);
        l.setConsumoKwh(kwh);
        l.setCosteEuros(eur);
        l.setFechaHora(fechaHora);
        lecturaService.save(l);
        return l;
    }

    private void cleanDatabase() {
        EntityManager em = HibernateUtil.createEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            em.createQuery("DELETE FROM Lectura").executeUpdate();
            em.createQuery("DELETE FROM Dispositivo").executeUpdate();
            tx.commit();
        } catch (RuntimeException ex) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw ex;
        } finally {
            em.close();
        }
    }
}
