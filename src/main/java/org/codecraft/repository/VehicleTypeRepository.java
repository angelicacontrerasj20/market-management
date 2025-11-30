package org.codecraft.repository;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import java.util.List;
import org.codecraft.entity.VehicleType;

@ApplicationScoped
public class VehicleTypeRepository {

    @Inject
    EntityManager em;

    public List<VehicleType> findAll() {
        try {
            TypedQuery<VehicleType> q = em.createQuery("SELECT v FROM VehicleType v ORDER BY v.description ASC", VehicleType.class);
            return q.getResultList();
        } catch (Exception ex) {
            System.err.println("Error fetching VehicleType list: " + ex.getMessage());
            return java.util.Collections.emptyList();
        }
    }

    public VehicleType findById(Long id) {
        return em.find(VehicleType.class, id);
    }
}
