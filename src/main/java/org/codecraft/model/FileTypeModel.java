package org.codecraft.model;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class FileTypeModel {
    public Long fileTypeId;
    public String description;
    public Boolean requiresValidation;
}

