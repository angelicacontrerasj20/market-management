package org.codecraft.model;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class VehicleTypeModel {
    private Long typeVehicleId;
    private String description;
    private LocalDateTime dateCreated;
    private LocalDateTime dateUpdated;
}

