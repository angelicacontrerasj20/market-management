package org.codecraft.model;

import lombok.Data;
import java.time.LocalDate;

@Data
public class UserFileInfo {
    public Long fileTypeId;
    public String name;
    public Long userFileId; // user_document id if present
    public Boolean validation; // validated
    public LocalDate expirationDate;
}

