package org.codecraft.model;

import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class UserDocumentRequest {
    private Long userDocumentId;
    private Long userId;
    private Long fileTypeId;
    private String url;
    // en el JSON el campo se llama "validation" (boolean)
    private Boolean validated;
    private LocalDate dateExpiration;
    private Boolean active;
    private LocalDateTime dateCreated;
    private LocalDateTime dateUpdated;
}

