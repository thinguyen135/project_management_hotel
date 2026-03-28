package org.example.hotel.model.dao;

import jakarta.persistence.EntityManager;
import org.example.hotel.model.entity.Invoice;
import org.example.hotel.util.JpaUtil;

import java.util.List;

public class InvoiceDAO extends GenericDAO<Invoice> {
    public InvoiceDAO() { super(Invoice.class); }

    // ── Tìm hóa đơn theo booking ID ──────────────────────────────────
    public Invoice findByBookingId(int bookingId) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            List<Invoice> result = em.createQuery(
                            "SELECT i FROM Invoice i " +
                                    "LEFT JOIN FETCH i.booking b " +
                                    "LEFT JOIN FETCH b.customer " +
                                    "LEFT JOIN FETCH b.room " +
                                    "WHERE b.bookingId = :bid",
                            Invoice.class)
                    .setParameter("bid", bookingId)
                    .getResultList();
            return result.isEmpty() ? null : result.get(0);
        } finally {
            em.close();
        }
    }

    // ── Tìm hóa đơn theo tên khách hàng (LIKE, không phân biệt hoa thường) ──
    public List<Invoice> searchByCustomerName(String name) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            return em.createQuery(
                            "SELECT i FROM Invoice i " +
                                    "LEFT JOIN FETCH i.booking b " +
                                    "LEFT JOIN FETCH b.customer c " +
                                    "LEFT JOIN FETCH b.room " +
                                    "WHERE LOWER(c.fullName) LIKE :kw " +
                                    "ORDER BY i.createdAt DESC",
                            Invoice.class)
                    .setParameter("kw", "%" + name.toLowerCase() + "%")
                    .getResultList();
        } finally {
            em.close();
        }
    }

    // ── Tìm hóa đơn theo ID khách hàng ───────────────────────────────
    public List<Invoice> searchByCustomerId(int customerId) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            return em.createQuery(
                            "SELECT i FROM Invoice i " +
                                    "LEFT JOIN FETCH i.booking b " +
                                    "LEFT JOIN FETCH b.customer c " +
                                    "LEFT JOIN FETCH b.room " +
                                    "WHERE c.customerId = :cid " +
                                    "ORDER BY i.createdAt DESC",
                            Invoice.class)
                    .setParameter("cid", customerId)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    // ── Tìm hóa đơn theo số phòng (LIKE) ─────────────────────────────
    public List<Invoice> searchByRoomNumber(String roomNumber) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            return em.createQuery(
                            "SELECT i FROM Invoice i " +
                                    "LEFT JOIN FETCH i.booking b " +
                                    "LEFT JOIN FETCH b.customer " +
                                    "LEFT JOIN FETCH b.room r " +
                                    "WHERE r.roomNumber LIKE :kw " +
                                    "ORDER BY i.createdAt DESC",
                            Invoice.class)
                    .setParameter("kw", "%" + roomNumber + "%")
                    .getResultList();
        } finally {
            em.close();
        }
    }

    // ── Tìm hóa đơn theo ID hóa đơn ─────────────────────────────────
    public List<Invoice> searchByInvoiceId(int invoiceId) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            return em.createQuery(
                            "SELECT i FROM Invoice i " +
                                    "LEFT JOIN FETCH i.booking b " +
                                    "LEFT JOIN FETCH b.customer " +
                                    "LEFT JOIN FETCH b.room " +
                                    "WHERE i.invoiceId = :id " +
                                    "ORDER BY i.createdAt DESC",
                            Invoice.class)
                    .setParameter("id", invoiceId)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    /**
     * Tìm kiếm tổng hợp: tự động phát hiện loại keyword.
     * - Nếu keyword là số nguyên → tìm theo invoiceId VÀ customerId
     * - Nếu không → tìm theo tên khách hàng và số phòng
     */
    public List<Invoice> search(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return findAll();
        }
        String trimmed = keyword.trim();
        if (trimmed.matches("\\d+")) {
            int id = Integer.parseInt(trimmed);
            EntityManager em = JpaUtil.getEntityManager();
            try {
                return em.createQuery(
                                "SELECT i FROM Invoice i " +
                                        "LEFT JOIN FETCH i.booking b " +
                                        "LEFT JOIN FETCH b.customer c " +
                                        "LEFT JOIN FETCH b.room r " +
                                        "WHERE i.invoiceId = :iid " +
                                        "OR c.customerId = :cid " +
                                        "ORDER BY i.createdAt DESC",
                                Invoice.class)
                        .setParameter("iid", id)
                        .setParameter("cid", id)
                        .getResultList();
            } finally {
                em.close();
            }
        } else {
            EntityManager em = JpaUtil.getEntityManager();
            try {
                String kw = "%" + trimmed.toLowerCase() + "%";
                return em.createQuery(
                                "SELECT i FROM Invoice i " +
                                        "LEFT JOIN FETCH i.booking b " +
                                        "LEFT JOIN FETCH b.customer c " +
                                        "LEFT JOIN FETCH b.room r " +
                                        "WHERE LOWER(c.fullName) LIKE :kw " +
                                        "OR r.roomNumber LIKE :roomKw " +
                                        "ORDER BY i.createdAt DESC",
                                Invoice.class)
                        .setParameter("kw", kw)
                        .setParameter("roomKw", "%" + trimmed + "%")
                        .getResultList();
            } finally {
                em.close();
            }
        }
    }
}