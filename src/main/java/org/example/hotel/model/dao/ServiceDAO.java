package org.example.hotel.model.dao;

import jakarta.persistence.EntityManager;
import org.example.hotel.model.entity.Service;
import org.example.hotel.util.JpaUtil;

import java.util.List;

public class ServiceDAO extends GenericDAO<Service> {
    public ServiceDAO() { super(Service.class); }

    // ── Tìm kiếm theo tên dịch vụ (LIKE, không phân biệt hoa thường) ─
    public List<Service> searchByName(String name) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            return em.createQuery(
                            "SELECT s FROM Service s " +
                                    "WHERE LOWER(s.serviceName) LIKE :kw",
                            Service.class)
                    .setParameter("kw", "%" + name.toLowerCase() + "%")
                    .getResultList();
        } finally {
            em.close();
        }
    }

    // ── Tìm kiếm theo ID dịch vụ ─────────────────────────────────────
    public List<Service> searchById(int id) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            return em.createQuery(
                            "SELECT s FROM Service s " +
                                    "WHERE s.serviceId = :id",
                            Service.class)
                    .setParameter("id", id)
                    .getResultList();
        } finally {
            em.close();
        }
    }
    /** Lấy danh sách dịch vụ còn active */
    public List<Service> findAllActive() {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            return em.createQuery(
                    "SELECT s FROM Service s WHERE s.isActive = true",
                    Service.class).getResultList();
        } finally { em.close(); }
    }

    /** Kiểm tra dịch vụ đang được dùng trong ServiceUsage không */
    public boolean isInUse(int serviceId) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            Long count = em.createQuery(
                            "SELECT COUNT(u) FROM ServiceUsage u " +
                                    "WHERE u.service.serviceId = :id", Long.class)
                    .setParameter("id", serviceId)
                    .getSingleResult();
            return count > 0;
        } finally { em.close(); }
    }

}