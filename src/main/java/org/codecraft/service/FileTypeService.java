package org.codecraft.service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.codecraft.model.FileTypeSimple;
import org.codecraft.repository.FileTypeRepository;
import org.codecraft.model.FileTypeModel;
import org.codecraft.entity.FileType;
import org.springframework.beans.BeanUtils;

import java.util.List;
import java.util.stream.Collectors;

@ApplicationScoped
public class FileTypeService {

    @Inject
    FileTypeRepository repository;

    public List<FileTypeModel> listAll() {
        return repository.findAll().stream().map(e -> {
            FileTypeModel m = new FileTypeModel();
            BeanUtils.copyProperties(e, m);
            return m;
        }).collect(Collectors.toList());
    }

    public List<FileTypeModel> findAllSimpleByVehicleTypeId(Long typeVehicleId) {
        List<FileTypeModel> files = repository.findAllSimpleByVehicleTypeId(typeVehicleId);
        return repository.findAllSimpleByVehicleTypeId(typeVehicleId).stream().map(e -> {
            FileTypeModel m = new FileTypeModel();
            BeanUtils.copyProperties(e, m);
            return m;
        }).collect(Collectors.toList());
    }


    public FileTypeModel findById(Long fileTypeId) {
        if (fileTypeId == null) return null;
        FileType entity = repository.findById(fileTypeId);
        if (entity == null) return null;
        FileTypeModel model = new FileTypeModel();
        BeanUtils.copyProperties(entity, model);
        return model;
    }
}
