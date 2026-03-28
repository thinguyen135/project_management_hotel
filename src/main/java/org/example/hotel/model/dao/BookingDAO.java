package org.example.hotel.model.dao;

import jakarta.persistence.EntityManager;
import org.example.hotel.model.entity.Booking;
import org.example.hotel.util.JpaUtil;

import java.time.LocalDateTime;
import java.util.List;

public class BookingDAO extends GenericDAO<Booking> {
    public BookingDAO() { super(Booking.class); }

    private static final String FETCH =
            "SELECT DISTINCT b FROM Booking b " +
                    "LEFT JOIN FETCH b.customer " +
                    "LEFT JOIN FETCH b.room r " +
                    "LEFT JOIN FETCH r.roomType " +
                    "LEFT JOIN FETCH b.employee ";

    @Override
    public List<Booking> findAll() {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            return em.createQuery(FETCH + "ORDER BY b.bookingDate DESC", Booking.class).getResultList();
        } finally { em.close(); }
    }

    public List<Booking> findActiveBookings() {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            return em.createQuery(FETCH + "WHERE b.status IN :s ORDER BY b.checkIn ASC", Booking.class)
                    .setParameter("s", List.of(Booking.BookingStatus.booked, Booking.BookingStatus.checked_in))
                    .getResultList();
        } finally { em.close(); }
    }

    public List<Booking> findByCustomer(int customerId) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            return em.createQuery(FETCH + "WHERE b.customer.customerId = :cid ORDER BY b.bookingDate DESC", Booking.class)
                    .setParameter("cid", customerId).getResultList();
        } finally { em.close(); }
    }

    // ── Tìm theo booking ID ───────────────────────────────────────────
    public List<Booking> searchByBookingId(int bookingId) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            return em.createQuery(FETCH + "WHERE b.bookingId = :bid", Booking.class)
                    .setParameter("bid", bookingId).getResultList();
        } finally { em.close(); }
    }

    // ── Tìm theo tên khách hàng (LIKE) ────────────────────────────────
    public List<Booking> searchByCustomerName(String name) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            return em.createQuery(FETCH + "WHERE LOWER(b.customer.fullName) LIKE :kw ORDER BY b.bookingDate DESC", Booking.class)
                    .setParameter("kw", "%" + name.toLowerCase() + "%").getResultList();
        } finally { em.close(); }
    }

    // ── Tìm theo ID khách hàng ────────────────────────────────────────
    public List<Booking> searchByCustomerId(int customerId) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            return em.createQuery(FETCH + "WHERE b.customer.customerId = :cid ORDER BY b.bookingDate DESC", Booking.class)
                    .setParameter("cid", customerId).getResultList();
        } finally { em.close(); }
    }

    // ── Tìm theo số phòng (LIKE) ──────────────────────────────────────
    public List<Booking> searchByRoomNumber(String roomNumber) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            return em.createQuery(FETCH + "WHERE b.room.roomNumber LIKE :kw ORDER BY b.bookingDate DESC", Booking.class)
                    .setParameter("kw", "%" + roomNumber + "%").getResultList();
        } finally { em.close(); }
    }

    public boolean isRoomAvailable(int roomId, LocalDateTime checkIn, LocalDateTime checkOut) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            Long count = em.createQuery(
                            "SELECT COUNT(b) FROM Booking b WHERE b.room.roomId = :rid " +
                                    "AND b.status NOT IN :ex AND NOT (b.checkOut <= :ci OR b.checkIn >= :co)", Long.class)
                    .setParameter("rid", roomId)
                    .setParameter("ex", List.of(Booking.BookingStatus.cancelled, Booking.BookingStatus.checked_out))
                    .setParameter("ci", checkIn).setParameter("co", checkOut).getSingleResult();
            return count == 0;
        } finally { em.close(); }
    }
}