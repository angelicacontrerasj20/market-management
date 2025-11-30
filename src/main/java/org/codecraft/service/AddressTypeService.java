package org.codecraft.service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.codecraft.repository.AddressTypeRepository;
import org.codecraft.model.AddressTypeModel;
import org.codecraft.entity.AddressType;
import org.springframework.beans.BeanUtils;

import java.util.List;
import java.util.stream.Collectors;

@ApplicationScoped
public class AddressTypeService {

    @Inject
    AddressTypeRepository repository;

    public List<AddressTypeModel> listAll() {
        return repository.findAll().stream().map(e -> {
            AddressTypeModel m = new AddressTypeModel();
            BeanUtils.copyProperties(e, m);
            return m;
        }).collect(Collectors.toList());
    }

    public AddressTypeModel findById(Long id) {
        AddressType entity = repository.findById(id);
        if (entity == null) {
            return null;
        }
        AddressTypeModel model = new AddressTypeModel();
        BeanUtils.copyProperties(entity, model);
        return model;
    }
}
