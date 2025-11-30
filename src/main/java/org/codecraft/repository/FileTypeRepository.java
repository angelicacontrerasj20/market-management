package org.codecraft.repository;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.Query;
import java.util.List;
import org.codecraft.entity.FileType;
import org.codecraft.model.FileTypeModel;
import org.codecraft.model.FileTypeSimple;

@ApplicationScoped
public class FileTypeRepository {

    @Inject
    EntityManager em;

    public List<FileType> findAll() {
        return em.createQuery("SELECT f FROM FileType f", FileType.class).getResultList();
    }

    /**
     * Devuelve todos los tipos de archivo en forma simple (id, name).
     */
    public List<FileTypeSimple> findAllSimple() {
        try {
            String sql = "SELECT t.tipo_archivo_id as typeFileId, t.descripcion as name, t.requiere_validacion as validation FROM tipo_archivo t ORDER BY t.descripcion";
            Query q = em.createNativeQuery(sql);
            @SuppressWarnings("unchecked")
            List<Object[]> rows = q.getResultList();
            java.util.List<FileTypeSimple> result = new java.util.ArrayList<>();
            for (Object[] r : rows) {
                FileTypeSimple s = new FileTypeSimple();
                s.fileTypeId = ((Number) r[0]).longValue();
                s.name = (String) r[1];
                s.validation = (Boolean) r[2];
                result.add(s);
            }
            return result;
        } catch (Exception ex) {
            System.err.println("Error fetching all file types: " + ex.getMessage());
            return java.util.Collections.emptyList();
        }
    }

    /**
     * Devuelve los tipos de archivo relacionados con un tipo de vehículo específico.
     */
    public List<FileTypeModel> findAllSimpleByVehicleTypeId(Long vehicleTypeId) {
        try {
            String sql = "SELECT t.tipo_archivo_id as typeFileId, t.descripcion as description, t.requiere_validacion as requiresValidation " +
                    "FROM vehiculo_archivo ta " +
                    "JOIN tipo_archivo t ON t.tipo_archivo_id = ta.tipo_archivo_id " +
                    "WHERE ta.tipo_vehiculo_id = :vtid ORDER BY t.descripcion";
            Query q = em.createNativeQuery(sql);
            q.setParameter("vtid", vehicleTypeId);
            @SuppressWarnings("unchecked")
            List<Object[]> rows = q.getResultList();
            java.util.List<FileTypeModel> result = new java.util.ArrayList<>();
            for (Object[] r : rows) {
                FileTypeModel s = new FileTypeModel();
                s.fileTypeId = ((Number) r[0]).longValue();
                s.description = (String) r[1];
                s.requiresValidation = (Boolean) r[2];
                result.add(s);
            }
            return result;
        } catch (Exception ex) {
            System.err.println("Error fetching file types for vehicleTypeId=" + vehicleTypeId + ": " + ex.getMessage());
            return java.util.Collections.emptyList();
        }
    }

    // helper to fetch single file type simple by id
    public FileTypeSimple findSimpleById(Long typeFileId) {
        try {
            String sql = "SELECT t.tipo_archivo_id as typeFileId, t.descripcion as name FROM tipo_archivo t WHERE t.tipo_archivo_id = :tid";
            Query q = em.createNativeQuery(sql);
            q.setParameter("tid", typeFileId);
            Object[] r = (Object[]) q.getSingleResult();
            FileTypeSimple s = new FileTypeSimple();
            s.fileTypeId = ((Number) r[0]).longValue();
            s.name = (String) r[1];
            return s;
        } catch (Exception ex) {
            return null;
        }
    }

    // find entity by id
    public FileType findById(Long id) {
        if (id == null) return null;
        return em.find(FileType.class, id);
    }
}
