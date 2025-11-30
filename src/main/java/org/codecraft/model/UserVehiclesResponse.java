package org.codecraft.model;

import lombok.Data;
import java.util.List;

@Data
public class UserVehiclesResponse {
    public Long userId;
    public List<UserVehicleItem> typeVehicle;
}

