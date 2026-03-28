package org.example.hotel.model.dao;

import jakarta.persistence.EntityManager;
import org.example.hotel.model.entity.Room;
import org.example.hotel.util.JpaUtil;

import java.util.List;

public class RoomDAO extends GenericDAO<Room> {
    public RoomDAO() { super(Room.class); }

    // ── Lấy danh sách phòng đang trống ───────────────────────────────
    public List<Room> findAvailableRooms() {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            return em.createQuery(
                            "SELECT r FROM Room r WHERE r.status = :status",
                            Room.class)
                    .setParameter("status", Room.RoomStatus.available)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    // ── Tìm phòng theo tầng ───────────────────────────────────────────
    public List<Room> findByFloor(int floor) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            return em.createQuery(
                            "SELECT r FROM Room r WHERE r.floor = :floor",
                            Room.class)
                    .setParameter("floor", floor)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    // ── Tìm chính xác theo số phòng ──────────────────────────────────
    public Room findByNumber(String roomNumber) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            List<Room> result = em.createQuery(
                            "SELECT r FROM Room r WHERE r.roomNumber = :num",
                            Room.class)
                    .setParameter("num", roomNumber)
                    .getResultList();
            return result.isEmpty() ? null : result.get(0);
        } finally {
            em.close();
        }
    }

    // ── Tìm kiếm theo số phòng (LIKE) ────────────────────────────────
    public List<Room> searchByNumber(String keyword) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            return em.createQuery(
                            "SELECT r FROM Room r WHERE r.roomNumber LIKE :kw",
                            Room.class)
                    .setParameter("kw", "%" + keyword + "%")
                    .getResultList();
        } finally {
            em.close();
        }
    }
}