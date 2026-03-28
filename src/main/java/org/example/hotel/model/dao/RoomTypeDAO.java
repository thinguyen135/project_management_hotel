package org.example.hotel.model.dao;

import jakarta.persistence.EntityManager;
import org.example.hotel.model.entity.RoomType;
import org.example.hotel.util.JpaUtil;

import java.util.List;

public class RoomTypeDAO extends GenericDAO<RoomType> {
    public RoomTypeDAO() { super(RoomType.class); }

    public RoomType findByName(String name) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            List<RoomType> result = em.createQuery(
                            "SELECT r FROM RoomType r WHERE r.typeName = :name",
                            RoomType.class)
                    .setParameter("name", name)
                    .getResultList();
            return result.isEmpty() ? null : result.get(0);
        } finally {
            em.close();
        }
    }
}
