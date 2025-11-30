package org.codecraft.repository;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import org.codecraft.entity.UserDocument;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@ApplicationScoped
public class UserDocumentRepository {

    @Inject
    EntityManager em;

    public Long persist(UserDocument entity) {
        em.persist(entity);
        em.flush();
        return entity.getUserDocumentId();
    }

    public UserDocument findByUserIdAndTypeFileId(Long userId, Long typeFileId) {
        try {
            return em.createQuery("SELECT ud FROM UserDocument ud WHERE ud.userId = :uid AND ud.fileType.fileTypeId = :tfid", UserDocument.class)
                    .setParameter("uid", userId)
                    .setParameter("tfid", typeFileId)
                    .setMaxResults(1)
                    .getSingleResult();
        } catch (jakarta.persistence.NoResultException nre) {
            return null;
        }
    }

    public Long updateUrlAndExpiration(Long id, String url, LocalDate expiration) {
        try {
            UserDocument entity = em.find(UserDocument.class, id);
            if (entity == null) {
                return null;
            }
            // actualizar campos en la entidad gestionada
            entity.setUrl(url);
            entity.setDateExpiration(expiration);
            entity.setValidated(Boolean.FALSE);
            entity.setDateUpdated(LocalDateTime.now());
            // al ser una entidad gestionada, los cambios se persistirán al flush
            em.merge(entity);
            em.flush();
            return entity.getUserDocumentId();
        } catch (Exception e) {
            System.err.println("Error updating UserDocument: " + e.getMessage());
            return null;
        }
    }

    public UserDocument findById(Long id) {
        return em.find(UserDocument.class, id);
    }

    public List<UserDocument> findByUserId(Long userId) {
        try {
            return em.createQuery("SELECT ud FROM UserDocument ud WHERE ud.userId = :uid", UserDocument.class)
                    .setParameter("uid", userId)
                    .getResultList();
        } catch (Exception e) {
            System.err.println("Error in findByUserId: " + e.getMessage());
            return java.util.Collections.emptyList();
        }
    }
}
