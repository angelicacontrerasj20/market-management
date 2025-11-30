package org.codecraft.service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.codecraft.model.*;
import org.codecraft.entity.Store;
import org.codecraft.repository.StoreRepository;
import org.springframework.beans.BeanUtils;
import org.codecraft.util.GeneralValidation;

@ApplicationScoped
public class StoreService {

    @Inject
    StoreRepository repository;

    @Transactional
    public GeneralResponse create(StoreRequest req) {
        if (req == null) return GeneralResponse.validation("Request body is required");
        if (req.getAdminId() == null || req.getName() == null || req.getName().isBlank()) {
            return GeneralResponse.validation("userId and name are required");
        }
        try {
            // Check uniqueness: an admin can only have one store
            if (repository.existsByAdminId(req.getAdminId())) {
                return GeneralResponse.validation("A store already exists for this adminId");
            }
            Store entity = new Store();
            BeanUtils.copyProperties(req, entity);
            // Validate description length (max 100)
            if (!GeneralValidation.isValidLength(req.getDescription(), 100)) {
                return GeneralResponse.validation("description length must be at most 100 characters");
            }
            entity.setDescription(req.getDescription());
            entity.setActive(true);
            Long id = repository.persist(entity);
            StoreResponse resp = new StoreResponse();
            resp.storeId = id;
            return GeneralResponse.success(resp);
        } catch (Exception e) {
            return GeneralResponse.error(e.getMessage());
        }
    }

    @Transactional
    public GeneralResponse update(Long id, StoreRequest req) {
        if (id == null) return GeneralResponse.validation("id is required");
        if (req == null) return GeneralResponse.validation("Request body is required");
        try {
            Store entity = new Store();
            BeanUtils.copyProperties(req, entity);
            // Validate description length (max 100) on update
            if (!GeneralValidation.isValidLength(req.getDescription(), 100)) {
                return GeneralResponse.validation("description length must be at most 100 characters");
            }
            entity.setDescription(req.getDescription());
            Long updatedId = repository.update(id, entity);
            if (updatedId == null) {
                return GeneralResponse.of(ResponseCode.NOT_FOUND, null);
            }
            StoreResponse resp = new StoreResponse();
            resp.storeId = updatedId;
            return GeneralResponse.success(resp);
        } catch (Exception e) {
            return GeneralResponse.error(e.getMessage());
        }
    }

    public GeneralResponse getById(Long id) {
        if (id == null) return GeneralResponse.validation("id is required");
        Store s = repository.findById(id);
        if (s == null) return GeneralResponse.of(org.codecraft.model.ResponseCode.NOT_FOUND, null);
        StoreDetailModel d = new StoreDetailModel();
        BeanUtils.copyProperties(s, d);
        return GeneralResponse.success(d);
    }
}
