package org.codecraft.model;

import lombok.Data;
import java.util.List;

@Data
public class VehicleTypeResponse {
    public Long typeVehicleId;
    public String name;
    public List<FileTypeModel> fileType;
}

