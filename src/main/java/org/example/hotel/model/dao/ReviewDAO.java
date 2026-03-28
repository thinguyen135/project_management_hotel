package org.example.hotel.model.dao;

import jakarta.persistence.EntityManager;
import org.example.hotel.model.entity.Review;
import org.example.hotel.util.JpaUtil;

import java.util.List;

public class ReviewDAO extends GenericDAO<Review> {
    public ReviewDAO() { super(Review.class); }


    public Review findByBookingId(int bookingId) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            List<Review> r = em.createQuery(
                            "SELECT r FROM Review r WHERE r.booking.bookingId = :bid", Review.class)
                    .setParameter("bid", bookingId).getResultList();
            return r.isEmpty() ? null : r.get(0);
        } finally { em.close(); }
    }

    public List<Review> findByCustomer(int customerId) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            return em.createQuery(
                            "SELECT r FROM Review r WHERE r.customer.customerId = :cid ORDER BY r.reviewDate DESC", Review.class)
                    .setParameter("cid", customerId).getResultList();
        } finally { em.close(); }
    }

    public List<Review> findVisible() {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            return em.createQuery(
                            "SELECT r FROM Review r WHERE r.status = :s ORDER BY r.reviewDate DESC", Review.class)
                    .setParameter("s", Review.ReviewStatus.visible).getResultList();
        } finally { em.close(); }
    }

    public List<Review> findByRating(int rating) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            return em.createQuery(
                            "SELECT r FROM Review r WHERE r.rating = :rating ORDER BY r.reviewDate DESC", Review.class)
                    .setParameter("rating", rating).getResultList();
        } finally { em.close(); }
    }

    // ── Tìm theo tên khách hàng (LIKE) ────────────────────────────────
    public List<Review> searchByCustomerName(String name) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            return em.createQuery(
                            "SELECT r FROM Review r WHERE LOWER(r.customer.fullName) LIKE :kw ORDER BY r.reviewDate DESC", Review.class)
                    .setParameter("kw", "%" + name.toLowerCase() + "%").getResultList();
        } finally { em.close(); }
    }

    // ── Tìm theo ID khách hàng ────────────────────────────────────────
    public List<Review> searchByCustomerId(int customerId) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            return em.createQuery(
                            "SELECT r FROM Review r WHERE r.customer.customerId = :cid ORDER BY r.reviewDate DESC", Review.class)
                    .setParameter("cid", customerId).getResultList();
        } finally { em.close(); }
    }

    // ── Tìm theo số phòng (LIKE) ──────────────────────────────────────
    public List<Review> searchByRoomNumber(String roomNumber) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            return em.createQuery(
                            "SELECT r FROM Review r WHERE r.booking.room.roomNumber LIKE :kw ORDER BY r.reviewDate DESC", Review.class)
                    .setParameter("kw", "%" + roomNumber + "%").getResultList();
        } finally { em.close(); }
    }

    // ── Tìm theo nội dung bình luận (LIKE) ────────────────────────────
    public List<Review> searchByComment(String keyword) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            return em.createQuery(
                            "SELECT r FROM Review r WHERE LOWER(r.comment) LIKE :kw ORDER BY r.reviewDate DESC", Review.class)
                    .setParameter("kw", "%" + keyword.toLowerCase() + "%").getResultList();
        } finally { em.close(); }
    }

    // ── Tìm theo booking ID ───────────────────────────────────────────
    public List<Review> searchByBookingId(int bookingId) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            return em.createQuery(
                            "SELECT r FROM Review r WHERE r.booking.bookingId = :bid", Review.class)
                    .setParameter("bid", bookingId).getResultList();
        } finally { em.close(); }
    }

    public Double getAverageRating() {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            return em.createQuery(
                            "SELECT AVG(r.rating) FROM Review r WHERE r.status = :s", Double.class)
                    .setParameter("s", Review.ReviewStatus.visible).getSingleResult();
        } finally { em.close(); }
    }

    public Long countByRating(int rating) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            return em.createQuery(
                            "SELECT COUNT(r) FROM Review r WHERE r.rating = :rating AND r.status = :s", Long.class)
                    .setParameter("rating", rating).setParameter("s", Review.ReviewStatus.visible).getSingleResult();
        } finally { em.close(); }
    }
}