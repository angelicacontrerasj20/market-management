package org.codecraft.service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.codecraft.entity.VehicleType;
import org.codecraft.model.*;
import org.codecraft.repository.UserVehicleRepository;
import org.codecraft.entity.UserVehicle;
import org.springframework.beans.BeanUtils;

import java.util.List;
import java.util.stream.Collectors;

@ApplicationScoped
public class UserVehicleService {

    @Inject
    UserVehicleRepository repository;

    @Inject
    UserDocumentService userDocumentService;

    @Inject
    VehicleTypeService vehicleTypeService;

    @Inject
    FileTypeService fileTypeService;


    @Transactional
    public GeneralResponse create(UserVehicleRequest model) {
        try {
            UserVehicle entity = new UserVehicle();
            BeanUtils.copyProperties(model, entity, "vehicleType");
            entity.setActive(true);
            // validate vehicle type exists and use managed entity
            if (model.getTypeVehicleId() == null) {
                return GeneralResponse.validation("typeVehicleId is required");
            }
            // check duplicates
            boolean exists = repository.existsByUserIdAndVehicleTypeId(model.getUserId(), model.getTypeVehicleId());
            if (exists) {
                return GeneralResponse.validation("User already has a vehicle of this type");
            }
            // get managed VehicleType
            VehicleType vt = vehicleTypeService.findEntityById(model.getTypeVehicleId());
            if (vt == null) {
                return GeneralResponse.validation("typeVehicleId not found: " + model.getTypeVehicleId());
            }
            entity.setVehicleType(vt);
            Long id = repository.persist(entity);
            UserVehicleResponse resp = new UserVehicleResponse();
            resp.userVehicleId = id;
            return GeneralResponse.success(resp);
        } catch (IllegalArgumentException iae) {
            // datos inválidos en entrada -> respuesta de validación
            return GeneralResponse.validation(iae.getMessage());
        } catch (Exception e) {
            // Handle unique constraint race
            if (e instanceof jakarta.persistence.PersistenceException || e.getCause() instanceof jakarta.persistence.PersistenceException) {
                return GeneralResponse.validation("User already has a vehicle of this type");
            }
            return GeneralResponse.error(e.getMessage());
        }
    }

    @Transactional
    public GeneralResponse patchActive(Long id, Boolean active) {
        if (active == null) {
            return GeneralResponse.validation("'active' field is required");
        }
        UserVehicle existing = repository.findById(id);
        if (existing == null) {
            return GeneralResponse.of(ResponseCode.NOT_FOUND, null);
        }
        try {
            int updated = repository.updateActive(id, active);
            if (updated > 0) {
                return GeneralResponse.success(existing.getUserVehicleId());
            } else {
                return GeneralResponse.error("No rows updated");
            }
        } catch (Exception e) {
            return GeneralResponse.error(e.getMessage());
        }
    }

    public UserVehiclesResponse getUserVehicles(Long userId) {
        UserVehiclesResponse resp = new UserVehiclesResponse();
        resp.userId = userId;
        List<UserVehicle> uvs = repository.findByUserId(userId);
        resp.typeVehicle = uvs.stream().map(uv -> {
            UserVehicleItem item = new UserVehicleItem();
            item.userVehicleId = uv.getUserVehicleId();
            item.typeVehicleId = uv.getVehicleType().getTypeVehicleId();
            // obtener nombre del tipo de vehiculo
            VehicleTypeModel vt = vehicleTypeService.findById(uv.getVehicleType().getTypeVehicleId());
            item.name = vt != null ? vt.getDescription() : null;
            // obtener file types asociados a este tipo de vehiculo
            List<FileTypeModel> fileTypes = fileTypeService.findAllSimpleByVehicleTypeId(uv.getVehicleType().getTypeVehicleId());
            // para cada file type, buscar si existe un UserDocument para este user y tipo archivo
            item.fileType = fileTypes.stream().map(ft -> {
                UserFileInfo fi = new UserFileInfo();
                fi.fileTypeId = ft.fileTypeId;
                fi.name = ft.description;
                UserDocumentRequest ud = userDocumentService.findByUserIdAndTypeFileId(userId, ft.fileTypeId);
                if (ud != null) {
                    fi.userFileId = ud.getUserDocumentId();
                    fi.validation = ud.getValidated();
                    fi.expirationDate = ud.getDateExpiration();
                }
                return fi;
            }).collect(Collectors.toList());
            return item;
        }).collect(Collectors.toList());
        return resp;
    }
}
