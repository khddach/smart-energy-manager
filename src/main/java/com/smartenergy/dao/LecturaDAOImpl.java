package com.smartenergy.dao;

import com.smartenergy.model.Dispositivo;
import com.smartenergy.model.Lectura;
import com.smartenergy.util.HibernateUtil;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;

import java.time.LocalDateTime;
import java.util.List;

public class LecturaDAOImpl implements LecturaDAO {

    private static final String JPQL_FIND_ALL =
            "SELECT l FROM Lectura l JOIN FETCH l.dispositivo ORDER BY l.fechaHora";

    private static final String JPQL_FIND_BY_DISPOSITIVO =
            "SELECT l FROM Lectura l JOIN FETCH l.dispositivo WHERE l.dispositivo.id = :dispositivoId ORDER BY l.fechaHora";

    private static final String JPQL_FIND_BY_FECHA_BETWEEN =
            "SELECT l FROM Lectura l JOIN FETCH l.dispositivo WHERE l.fechaHora BETWEEN :desde AND :hasta ORDER BY l.fechaHora";

    private static final String JPQL_FIND_BY_DISP_AND_FECHA =
            "SELECT l FROM Lectura l JOIN FETCH l.dispositivo WHERE l.dispositivo.id = :dispositivoId "
                    + "AND l.fechaHora BETWEEN :desde AND :hasta ORDER BY l.fechaHora";

    private static final String JPQL_SUM_CONSUMO_BY_DISPOSITIVO =
            "SELECT SUM(l.consumoKwh) FROM Lectura l WHERE l.dispositivo.id = :dispositivoId";

    @Override
    public void save(Lectura lectura) {
        EntityManager em = HibernateUtil.createEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            if (lectura.getDispositivo() != null && lectura.getDispositivo().getId() != null) {
                Dispositivo managed = em.find(Dispositivo.class, lectura.getDispositivo().getId());
                lectura.setDispositivo(managed);
            }
            em.persist(lectura);
            tx.commit();
        } catch (RuntimeException e) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw e;
        } finally {
            em.close();
        }
    }

    @Override
    public void update(Lectura lectura) {
        EntityManager em = HibernateUtil.createEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            em.merge(lectura);
            tx.commit();
        } catch (RuntimeException e) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw e;
        } finally {
            em.close();
        }
    }

    @Override
    public void delete(Long id) {
        EntityManager em = HibernateUtil.createEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            Lectura existing = em.find(Lectura.class, id);
            if (existing != null) {
                em.remove(existing);
            }
            tx.commit();
        } catch (RuntimeException e) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw e;
        } finally {
            em.close();
        }
    }

    @Override
    public Lectura findById(Long id) {
        EntityManager em = HibernateUtil.createEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            Lectura result = em.find(Lectura.class, id);
            tx.commit();
            return result;
        } catch (RuntimeException e) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw e;
        } finally {
            em.close();
        }
    }

    @Override
    public List<Lectura> findAll() {
        EntityManager em = HibernateUtil.createEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            List<Lectura> result = em.createQuery(JPQL_FIND_ALL, Lectura.class)
                    .getResultList();
            tx.commit();
            return result;
        } catch (RuntimeException e) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw e;
        } finally {
            em.close();
        }
    }

    @Override
    public List<Lectura> findByDispositivo(Long dispositivoId) {
        EntityManager em = HibernateUtil.createEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            List<Lectura> result = em.createQuery(JPQL_FIND_BY_DISPOSITIVO, Lectura.class)
                    .setParameter("dispositivoId", dispositivoId)
                    .getResultList();
            tx.commit();
            return result;
        } catch (RuntimeException e) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw e;
        } finally {
            em.close();
        }
    }

    @Override
    public List<Lectura> findByFechaBetween(LocalDateTime desde, LocalDateTime hasta) {
        EntityManager em = HibernateUtil.createEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            List<Lectura> result = em.createQuery(JPQL_FIND_BY_FECHA_BETWEEN, Lectura.class)
                    .setParameter("desde", desde)
                    .setParameter("hasta", hasta)
                    .getResultList();
            tx.commit();
            return result;
        } catch (RuntimeException e) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw e;
        } finally {
            em.close();
        }
    }

    @Override
    public List<Lectura> findByDispositivoAndFechaBetween(Long dispositivoId, LocalDateTime desde,
                                                         LocalDateTime hasta) {
        EntityManager em = HibernateUtil.createEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            List<Lectura> result = em.createQuery(JPQL_FIND_BY_DISP_AND_FECHA, Lectura.class)
                    .setParameter("dispositivoId", dispositivoId)
                    .setParameter("desde", desde)
                    .setParameter("hasta", hasta)
                    .getResultList();
            tx.commit();
            return result;
        } catch (RuntimeException e) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw e;
        } finally {
            em.close();
        }
    }

    @Override
    public Double calcularConsumoTotalPorDispositivo(Long dispositivoId) {
        EntityManager em = HibernateUtil.createEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            Double total = em.createQuery(JPQL_SUM_CONSUMO_BY_DISPOSITIVO, Double.class)
                    .setParameter("dispositivoId", dispositivoId)
                    .getSingleResult();
            tx.commit();
            return total != null ? total : 0.0;
        } catch (RuntimeException e) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw e;
        } finally {
            em.close();
        }
    }
}
