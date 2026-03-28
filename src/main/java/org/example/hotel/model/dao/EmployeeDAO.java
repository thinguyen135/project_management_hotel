package org.example.hotel.model.dao;

import jakarta.persistence.EntityManager;
import org.example.hotel.model.entity.Booking;
import org.example.hotel.model.entity.Employee;
import org.example.hotel.util.JpaUtil;

import java.util.List;

public class EmployeeDAO extends GenericDAO<Employee> {
    public EmployeeDAO() { super(Employee.class); }

    // ── Lấy tất cả nhân viên đang hoạt động ──────────────────────────
    public List<Employee> findAllActive() {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            return em.createQuery(
                            "SELECT e FROM Employee e WHERE e.isActive = true",
                            Employee.class)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    // ── Tìm kiếm theo tên (LIKE, không phân biệt hoa thường) ─────────
    public List<Employee> searchByName(String name) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            return em.createQuery(
                            "SELECT e FROM Employee e " +
                                    "WHERE LOWER(e.fullName) LIKE :kw",
                            Employee.class)
                    .setParameter("kw", "%" + name.toLowerCase() + "%")
                    .getResultList();
        } finally {
            em.close();
        }
    }

    // ── Tìm kiếm theo ID ─────────────────────────────────────────────
    public List<Employee> searchById(int id) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            return em.createQuery(
                            "SELECT e FROM Employee e " +
                                    "WHERE e.employeeId = :id",
                            Employee.class)
                    .setParameter("id", id)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    // ── Tìm kiếm theo số điện thoại (LIKE) ───────────────────────────
    public List<Employee> searchByPhone(String phone) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            return em.createQuery(
                            "SELECT e FROM Employee e " +
                                    "WHERE e.phone LIKE :kw",
                            Employee.class)
                    .setParameter("kw", "%" + phone + "%")
                    .getResultList();
        } finally {
            em.close();
        }
    }

    // ── Tìm chính xác theo số điện thoại (dùng cho validate trùng) ───
    public Employee findByPhone(String phone) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            List<Employee> result = em.createQuery(
                            "SELECT e FROM Employee e WHERE e.phone = :phone",
                            Employee.class)
                    .setParameter("phone", phone)
                    .getResultList();
            return result.isEmpty() ? null : result.get(0);
        } finally {
            em.close();
        }
    }

    // ── Tìm theo chức vụ (chỉ nhân viên đang hoạt động) ─────────────
    public List<Employee> findByPosition(String position) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            return em.createQuery(
                            "SELECT e FROM Employee e " +
                                    "WHERE e.position = :pos AND e.isActive = true",
                            Employee.class)
                    .setParameter("pos", position)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    /** Kiểm tra nhân viên còn phụ trách booking đang mở không */
    public boolean hasActiveBookings(int employeeId) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            Long count = em.createQuery(
                            "SELECT COUNT(b) FROM Booking b " +
                                    "WHERE b.employee.employeeId = :id " +
                                    "AND b.status IN :statuses", Long.class)
                    .setParameter("id", employeeId)
                    .setParameter("statuses",
                            List.of(Booking.BookingStatus.booked, Booking.BookingStatus.checked_in)) // ✅ enum
                    .getSingleResult();
            return count > 0;
        } finally { em.close(); }
    }
}