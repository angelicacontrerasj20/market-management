package org.codecraft.model;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class StoreDetailModel {
    private Long storeId;
    private Long adminId;
    private String name;
    private String phone;
    private String email;
    private String description;
    private Boolean active;
    private LocalDateTime dateCreated;
    private LocalDateTime dateUpdated;
}

