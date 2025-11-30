package org.codecraft.service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.PersistenceException;
import jakarta.transaction.Transactional;
import org.springframework.beans.BeanUtils;
import org.codecraft.model.*;
import org.codecraft.repository.UserAddressRepository;
import org.codecraft.entity.UserAddress;
import org.codecraft.repository.AddressTypeRepository;
import org.codecraft.entity.AddressType;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@ApplicationScoped
public class UserAddressService {

    @Inject
    UserAddressRepository repository;

    @Inject
    AddressTypeService addressTypeService;

    @Inject
    AddressTypeRepository addressTypeRepository;

    @Transactional
    public GeneralResponse create(UserAddressRequest model) {
        try {
            UserAddress entity = new UserAddress();
            // Copiamos propiedades básicas
            BeanUtils.copyProperties(model, entity, "addressType");
            // Resolver la relación AddressType a partir del id dentro del request
            if (model.getAddressType() == null || model.getAddressType().getAddressTypeId() == null) {
                return GeneralResponse.validation("addressType.addressTypeId is required");
            }
            Long atId = model.getAddressType().getAddressTypeId();
            // Use repository to obtain a managed AddressType entity (avoid detached/transient entity)
            AddressType atEntity = addressTypeRepository.findById(atId);
            if (atEntity == null) {
                return GeneralResponse.validation("addressTypeId not found: " + atId);
            }
            // Check duplicate (userId, addressType)
            List<UserAddress> list = repository.findByUserIdAndAddressTypeId(model.getUserId(), atId);
            if(list.size()>0){
                return GeneralResponse.validation("Address of this type already exists for the user");
            }
            // Assign the managed entity
            entity.setAddressType(atEntity);
            Long addressId = repository.persist(entity);
            // Verify the entity was actually persisted (defensive check)
            UserAddress persisted = repository.findById(addressId);
            if (persisted == null) {
                // This is unexpected: the persist did not result in a visible row
                return GeneralResponse.error("Failed to persist address (no row found after persist)");
            }
            UserAddressResponse resp = new UserAddressResponse();
            resp.addressId = addressId;
            return GeneralResponse.success(resp);
        } catch (IllegalArgumentException iae) {
            // datos inválidos en entrada -> respuesta de validación
            return GeneralResponse.validation(iae.getMessage());
        } catch (Exception e) {
            // Si es por constraint unique (condición de carrera), devolver validación
            if (e instanceof PersistenceException || e.getCause() instanceof PersistenceException) {
                return GeneralResponse.validation(e.getMessage());
            }
            // error inesperado -> respuesta de error genérico
            return GeneralResponse.error(e.getMessage());
        }
    }

    public Optional<UserAddressRequest> findIdByUserIdAndAddressId(Long userId, Long addressId) {
        return repository.findIdByUserIdAndAddressId(userId, addressId)
                .map(entity -> {
                    UserAddressRequest model = new UserAddressRequest();
                    // Avoid copying the entity relationship directly (AddressType -> AddressTypeModel)
                    BeanUtils.copyProperties(entity, model, "addressType");
                    if (entity.getAddressType() != null) {
                        AddressTypeModel atm = new AddressTypeModel();
                        BeanUtils.copyProperties(entity.getAddressType(), atm);
                        model.setAddressType(atm);
                    }
                    return model;
                });
    }

    @Transactional
    public GeneralResponse update(Long id, UserAddressRequest request) {
        try {
            UserAddress entity = repository.findById(id);
            // validar existencia
            if (entity == null) {
                return GeneralResponse.of(ResponseCode.NOT_FOUND, null);
            }
            // Evitar sobrescribir campos inmutables/clave primaria desde el request.
            // No modificar: addressId, userId, typeAddressId, dateCreated, dateUpdated
            String[] ignore = new String[]{"addressId", "userId", "typeAddress", "dateCreated", "dateUpdated"};
            // Copiar solo los campos permitidos desde request a la entidad, evitando los ignorados.
            BeanUtils.copyProperties(request, entity, ignore);
            // Actualizar fecha de modificación
            entity.setDateUpdated(LocalDateTime.now());
            UserAddress updated = repository.update(entity);
            UserAddressResponse resp = new UserAddressResponse();
            BeanUtils.copyProperties(updated, resp);
            return GeneralResponse.success(resp);
        } catch (Exception e) {
            return GeneralResponse.error(e.getMessage());
        }
    }

    public List<UserAddressRequest> findByUserId(Long userId) {
        return repository.findByUserId(userId).stream()
                .map(e -> {
                    UserAddressRequest r = new UserAddressRequest();
                    // copy properties excluding the relation, then map relation manually
                    BeanUtils.copyProperties(e, r, "addressType");
                    if (e.getAddressType() != null) {
                        AddressTypeModel atm = new AddressTypeModel();
                        BeanUtils.copyProperties(e.getAddressType(), atm);
                        r.setAddressType(atm);
                    }
                    return r;
                })
                .collect(Collectors.toList());
    }
}
