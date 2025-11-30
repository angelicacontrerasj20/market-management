package org.codecraft.service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.codecraft.entity.FileType;
import org.codecraft.model.*;
import org.codecraft.repository.UserDocumentRepository;
import org.codecraft.entity.UserDocument;
import org.springframework.beans.BeanUtils;

import java.util.Objects;
import java.util.List;
import java.util.stream.Collectors;

@ApplicationScoped
public class UserDocumentService {

    @Inject
    UserDocumentRepository repository;

    @Inject
    FileTypeService fileTypeService;

    @Transactional
    public GeneralResponse create(UserDocumentRequest req) {
        if (req == null) {
            return GeneralResponse.validation("Request body is required");
        }
        if (req.getUserId() == null || req.getFileTypeId() == null || req.getUrl() == null) {
            return GeneralResponse.validation("userId, typeFileId and url are required");
        }
        try {
            UserDocument entity = new UserDocument();
            BeanUtils.copyProperties(req, entity, "fileType");
            BeanUtils.copyProperties(req, entity);
            entity.setActive(true);
            FileTypeModel fileTypeModel = fileTypeService.findById(req.getFileTypeId());
            if(fileTypeModel == null){
                return GeneralResponse.validation("file type is invalid");
            }
            FileType fileType = new FileType();
            BeanUtils.copyProperties(fileTypeModel, fileType);
            entity.setFileType(fileType);
            Long id = repository.persist(entity);
            UserDocumentResponse resp = new UserDocumentResponse();
            resp.userDocumentId = id;
            return GeneralResponse.success(resp);
        } catch (IllegalArgumentException iae) {
            return GeneralResponse.validation(iae.getMessage());
        } catch (Exception e) {
            return GeneralResponse.error(e.getMessage());
        }
    }

    public UserDocumentRequest findByUserIdAndTypeFileId(Long userId, Long typeFileId) {
        if (userId == null || typeFileId == null) {
            return null;
        }
        try {
            UserDocument userDocument = repository.findByUserIdAndTypeFileId(userId, typeFileId);
            if (userDocument == null) {
                return null;
            }
            UserDocumentRequest model = new UserDocumentRequest();
            // BeanUtils.copyProperties expects (source, target)
            BeanUtils.copyProperties(userDocument, model);
            return model;
        } catch (Exception e) {
            // Log simple; replace with logger if available
            return null;
        }
    }

    @Transactional
    public GeneralResponse updateUrlAndExpiration(Long id, UserDocumentRequest model) {
        if (id == null) {
            return GeneralResponse.validation("id is required");
        }
        if (Objects.isNull(model) || model.getUrl().isBlank()) {
            return GeneralResponse.validation("url is required");
        }
        try {
            UserDocument existing = repository.findById(id);
            if (existing == null) {
                return GeneralResponse.of(ResponseCode.NOT_FOUND, null);
            }
            Long updatedId = repository.updateUrlAndExpiration(id, model.getUrl(), model.getDateExpiration());
            if (updatedId != null) {
                UserDocumentResponse resp = new UserDocumentResponse();
                resp.userDocumentId = updatedId;
                return GeneralResponse.success(resp);
            } else {
                return GeneralResponse.error("No rows updated");
            }
        } catch (Exception e) {
            return GeneralResponse.error(e.getMessage());
        }
    }

    public GeneralResponse findByUserId(Long userId) {
        // Return a GeneralResponse with data = List<UserDocumentRequest>
        try {
            if (userId == null) {
                return GeneralResponse.validation("userId is required");
            }
            List<UserDocument> list = repository.findByUserId(userId);
            List<UserDocumentRequest> dtoList = list.stream().map(ud -> {
                UserDocumentRequest model = new UserDocumentRequest();
                BeanUtils.copyProperties(ud, model, "fileType");
                model.setFileTypeId(ud.getFileType().getFileTypeId());
                return model;
            }).collect(Collectors.toList());
            return GeneralResponse.success(dtoList);
        } catch (Exception e) {
            System.err.println("Error in findByUserId: " + e.getMessage());
            return GeneralResponse.error(e.getMessage());
        }
    }

    public GeneralResponse findById(Long id) {
        try {
            if (id == null) {
                return GeneralResponse.of(ResponseCode.NOT_FOUND, null);
            }
            UserDocument ud = repository.findById(id);
            if (ud == null) {
                return GeneralResponse.of(ResponseCode.NOT_FOUND, null);
            }
            UserDocumentRequest model = new UserDocumentRequest();
            BeanUtils.copyProperties(ud, model, "fileType");
            model.setFileTypeId(ud.getFileType().getFileTypeId());
            return GeneralResponse.success(model);
        } catch (Exception e) {
            System.err.println("Error in findById: " + e.getMessage());
            return GeneralResponse.error(e.getMessage());
        }
    }
}
