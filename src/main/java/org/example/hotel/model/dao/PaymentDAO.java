package org.example.hotel.model.dao;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import org.example.hotel.model.entity.Payment;
import org.example.hotel.util.JpaUtil;

import java.util.List;

public class PaymentDAO extends GenericDAO<Payment> {
    public PaymentDAO() { super(Payment.class); }

    // ── Tìm thanh toán theo invoice ID ───────────────────────────────
    public List<Payment> findByInvoice(int invoiceId) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            return em.createQuery(
                            "SELECT p FROM Payment p " +
                                    "WHERE p.invoice.invoiceId = :iid",
                            Payment.class)
                    .setParameter("iid", invoiceId)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    // ── Xóa tất cả payment theo invoice ID ───────────────────────────
    public void deleteByInvoice(int invoiceId) {
        EntityManager em = JpaUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            em.createQuery(
                            "DELETE FROM Payment p WHERE p.invoice.invoiceId = :iid")
                    .setParameter("iid", invoiceId)
                    .executeUpdate();
            tx.commit();
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            throw e;
        } finally {
            em.close();
        }
    }
}