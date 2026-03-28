package org.example.hotel.model.dao;


import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import org.example.hotel.util.JpaUtil;

import java.util.List;

public class GenericDAO<T> {
    private final Class<T> clazz;

    public GenericDAO(Class<T> clazz) {
        this.clazz = clazz;
    }

    // ── CREATE ────────────────────────────────────────────────────────
    public void save(T entity) {
        EntityManager em = JpaUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            em.persist(entity);
            tx.commit();
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    // ── UPDATE ────────────────────────────────────────────────────────
    public T update(T entity) {
        EntityManager em = JpaUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            T merged = em.merge(entity);
            tx.commit();
            return merged;
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    // ── DELETE ────────────────────────────────────────────────────────
    public void delete(T entity) {
        EntityManager em = JpaUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            T managed = em.contains(entity) ? entity : em.merge(entity);
            em.remove(managed);
            tx.commit();
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    // ── FIND BY ID ────────────────────────────────────────────────────
    public T findById(Integer id) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            return em.find(clazz, id);
        } finally {
            em.close();
        }
    }

    // ── FIND ALL ──────────────────────────────────────────────────────
    public List<T> findAll() {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            return em.createQuery(
                            "SELECT e FROM " + clazz.getSimpleName() + " e", clazz)
                    .getResultList();
        } finally {
            em.close();
        }
    }
}