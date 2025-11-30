package org.codecraft.service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.codecraft.entity.VehicleType;
import org.codecraft.model.FileTypeModel;
import org.codecraft.model.VehicleTypeModel;
import org.codecraft.repository.VehicleTypeRepository;
import org.codecraft.model.VehicleTypeResponse;
import org.springframework.beans.BeanUtils;

import java.util.List;
import java.util.stream.Collectors;

@ApplicationScoped
public class VehicleTypeService {

    @Inject
    VehicleTypeRepository repository;

    @Inject
    FileTypeService fileTypeService;

    public List<VehicleTypeResponse> listAll() {
        return repository.findAll().stream().map(e -> {
            VehicleTypeResponse resp = new VehicleTypeResponse();
            resp.typeVehicleId = e.getTypeVehicleId();
            resp.name = e.getDescription();
            // Obtener los tipos de archivo asociados a este tipo de vehículo
            List<FileTypeModel> files = fileTypeService.findAllSimpleByVehicleTypeId(e.getTypeVehicleId());
            resp.fileType = files;
            return resp;
        }).collect(Collectors.toList());
    }

    public VehicleTypeModel findById(Long vehicleTypeId) {
        if (vehicleTypeId == null) {
            return null;
        }
        try {
            VehicleType vehicleType = repository.findById(vehicleTypeId);
            if (vehicleType == null) {
                return null;
            }
            VehicleTypeModel model = new VehicleTypeModel();
            // BeanUtils.copyProperties expects (source, target)
            BeanUtils.copyProperties(vehicleType, model);
            return model;
        } catch (Exception e) {
            // Log simple; replace with logger if available
            System.err.println("Error in findByUserIdAndTypeFileId: " + e.getMessage());
            return null;
        }
    }

    // Expose entity lookup for internal use (returns managed entity or null)
    public VehicleType findEntityById(Long vehicleTypeId) {
        if (vehicleTypeId == null) return null;
        try {
            return repository.findById(vehicleTypeId);
        } catch (Exception e) {
            System.err.println("Error in findEntityById: " + e.getMessage());
            return null;
        }
    }
}
