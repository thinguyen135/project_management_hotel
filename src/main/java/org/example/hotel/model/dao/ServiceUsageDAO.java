package org.example.hotel.model.dao;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import org.example.hotel.model.entity.ServiceUsage;
import org.example.hotel.util.JpaUtil;

import java.util.List;

public class ServiceUsageDAO extends GenericDAO<ServiceUsage> {
    public ServiceUsageDAO() { super(ServiceUsage.class); }


    // ── Tìm tất cả service usage theo booking ID ─────────────────────
    public List<ServiceUsage> findByBooking(int bookingId) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            return em.createQuery(
                            "SELECT su FROM ServiceUsage su " +
                                    "WHERE su.booking.bookingId = :bid",
                            ServiceUsage.class)
                    .setParameter("bid", bookingId)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    // ── Xóa tất cả service usage của một booking ─────────────────────
    public void deleteByBooking(int bookingId) {
        EntityManager em = JpaUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            em.createQuery(
                            "DELETE FROM ServiceUsage su " +
                                    "WHERE su.booking.bookingId = :bid")
                    .setParameter("bid", bookingId)
                    .executeUpdate();
            tx.commit();
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            throw e;
        } finally {
            em.close();
        }
    }
    public List<ServiceUsage> findAll() {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            return em.createQuery("SELECT u FROM ServiceUsage u", ServiceUsage.class)
                    .getResultList();
        } finally { em.close(); }
    }
}