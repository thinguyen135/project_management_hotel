package org.example.hotel.model.dao;

import jakarta.persistence.EntityManager;
import org.example.hotel.model.entity.Booking;
import org.example.hotel.model.entity.Customer;
import org.example.hotel.util.JpaUtil;

import java.util.List;


public class CustomerDAO extends GenericDAO<Customer> {
    public CustomerDAO() { super(Customer.class); }

    // ── Tìm kiếm theo tên (LIKE, không phân biệt hoa thường) ─────────
    public List<Customer> searchByName(String name) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            return em.createQuery(
                            "SELECT c FROM Customer c " +
                                    "WHERE LOWER(c.fullName) LIKE :kw",
                            Customer.class)
                    .setParameter("kw", "%" + name.toLowerCase() + "%")
                    .getResultList();
        } finally {
            em.close();
        }
    }

    // ── Tìm kiếm theo ID ─────────────────────────────────────────────
    public List<Customer> searchById(int id) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            return em.createQuery(
                            "SELECT c FROM Customer c " +
                                    "WHERE c.customerId = :id",
                            Customer.class)
                    .setParameter("id", id)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    // ── Tìm kiếm theo số điện thoại ──────────────────────────────────
    public List<Customer> searchByPhone(String phone) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            return em.createQuery(
                            "SELECT c FROM Customer c " +
                                    "WHERE c.phone LIKE :kw",
                            Customer.class)
                    .setParameter("kw", "%" + phone + "%")
                    .getResultList();
        } finally {
            em.close();
        }
    }

    // ── Tìm kiếm theo email ──────────────────────────────────────────
    public List<Customer> searchByEmail(String email) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            return em.createQuery(
                            "SELECT c FROM Customer c " +
                                    "WHERE LOWER(c.email) LIKE :kw",
                            Customer.class)
                    .setParameter("kw", "%" + email.toLowerCase() + "%")
                    .getResultList();
        } finally {
            em.close();
        }
    }

    // ── Tìm kiếm theo số CMND/CCCD ───────────────────────────────────
    public List<Customer> searchByIdentity(String identityNumber) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            return em.createQuery(
                            "SELECT c FROM Customer c " +
                                    "WHERE c.identityNumber LIKE :kw",
                            Customer.class)
                    .setParameter("kw", "%" + identityNumber + "%")
                    .getResultList();
        } finally {
            em.close();
        }
    }

    // ── Tìm chính xác theo số điện thoại (dùng cho validate trùng) ───
    public Customer findByPhone(String phone) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            List<Customer> result = em.createQuery(
                            "SELECT c FROM Customer c WHERE c.phone = :phone",
                            Customer.class)
                    .setParameter("phone", phone)
                    .getResultList();
            return result.isEmpty() ? null : result.get(0);
        } finally {
            em.close();
        }
    }

    // ── Tìm chính xác theo CMND/CCCD (dùng cho validate trùng) ──────
    public Customer findByIdentity(String identityNumber) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            List<Customer> result = em.createQuery(
                            "SELECT c FROM Customer c WHERE c.identityNumber = :id",
                            Customer.class)
                    .setParameter("id", identityNumber)
                    .getResultList();
            return result.isEmpty() ? null : result.get(0);
        } finally {
            em.close();
        }
    }

    /** Lấy danh sách khách đang active (isActive = true) */
    public List<Customer> findAllActive() {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            return em.createQuery(
                    "SELECT c FROM Customer c WHERE c.isActive = true",
                    Customer.class).getResultList();
        } finally { em.close(); }
    }

    /** Kiểm tra khách còn booking booked/checked_in không */
    public boolean hasActiveBookings(int customerId) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            Long count = em.createQuery(
                            "SELECT COUNT(b) FROM Booking b " +
                                    "WHERE b.customer.customerId = :id " +
                                    "AND b.status IN :statuses", Long.class)  // ✅ dùng named param
                    .setParameter("id", customerId)
                    .setParameter("statuses",
                            List.of(Booking.BookingStatus.booked, Booking.BookingStatus.checked_in)) // ✅ enum value
                    .getSingleResult();
            return count > 0;
        } finally { em.close(); }
    }
}