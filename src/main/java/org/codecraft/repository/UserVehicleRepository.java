package org.codecraft.repository;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.Query;
import org.codecraft.entity.UserVehicle;

@ApplicationScoped
public class UserVehicleRepository {

    @Inject
    EntityManager em;

    public Long persist(UserVehicle entity) {
        em.persist(entity);
        em.flush();
        return entity.getUserVehicleId();
    }

    public UserVehicle findById(Long id) {
        return em.find(UserVehicle.class, id);
    }

    public int updateActive(Long id, boolean active) {
        Query q = em.createQuery("UPDATE UserVehicle u SET u.active = :active, u.dateUpdated = CURRENT_TIMESTAMP WHERE u.userVehicleId = :id");
        q.setParameter("active", active);
        q.setParameter("id", id);
        int updated = q.executeUpdate();
        em.flush();
        return updated;
    }

    public java.util.List<org.codecraft.entity.UserVehicle> findByUserId(Long userId) {
        return em.createQuery("SELECT uv FROM UserVehicle uv WHERE uv.userId = :uid", org.codecraft.entity.UserVehicle.class)
                .setParameter("uid", userId)
                .getResultList();
    }

    public boolean existsByUserIdAndVehicleTypeId(Long userId, Long vehicleTypeId) {
        try {
            Long count = em.createQuery("SELECT count(uv) FROM UserVehicle uv WHERE uv.userId = :uid AND uv.vehicleType.typeVehicleId = :vtid", Long.class)
                    .setParameter("uid", userId)
                    .setParameter("vtid", vehicleTypeId)
                    .getSingleResult();
            return count != null && count > 0;
        } catch (Exception e) {
            System.err.println("Error checking existsByUserIdAndVehicleTypeId: " + e.getMessage());
            return false;
        }
    }
}
