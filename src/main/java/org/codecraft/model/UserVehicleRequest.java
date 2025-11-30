package org.codecraft.model;

import lombok.Data;

@Data
public class UserVehicleRequest {
    private Long userId;
    private Long typeVehicleId;
}

